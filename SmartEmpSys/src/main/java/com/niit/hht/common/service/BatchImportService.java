package com.niit.hht.common.service;

import com.niit.hht.common.config.BatchOperationConfig;
import com.niit.hht.common.exception.BatchImportException;
import com.niit.hht.common.exception.BatchImportException.ErrorType;
import com.niit.hht.common.exception.BatchImportException.FailedRecord;
import com.niit.hht.common.utils.PasswordCacheUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 通用批量导入服务
 * 提供线程池和批量处理能力，支持各种表的批量导入
 * 
 * 优化特性：
 * - 密码加密复用：相同密码只加密一次
 * - 进度追踪：支持实时查询导入进度
 * - 动态配置：通过配置文件调整参数
 */
@Slf4j
@Service
public class BatchImportService {

    /** 单次最大导入数量 */
    public static final int MAX_IMPORT_SIZE = 50000;
    
    /** 默认密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    @Autowired
    private BatchOperationConfig config;

    @Autowired
    private PasswordCacheUtils passwordCacheUtils;

    @Autowired
    private ProgressTracker progressTracker;

    @Autowired
    @Qualifier("batchOperationExecutor")
    private Executor batchOperationExecutor;

    private ThreadPoolExecutor executor;

    @PostConstruct
    public void init() {
        int cpuCores = Runtime.getRuntime().availableProcessors();
        int corePoolSize = cpuCores * config.getCorePoolSizeMultiplier();
        int maxPoolSize = cpuCores * config.getMaxPoolSizeMultiplier();
        
        executor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                config.getKeepAliveSeconds(),
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(config.getQueueCapacity()),
                new ThreadFactory() {
                    private final AtomicInteger counter = new AtomicInteger(1);
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "batch-import-" + counter.getAndIncrement());
                        t.setDaemon(true);
                        return t;
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        log.info("批量导入线程池初始化完成，核心线程数: {}, 最大线程数: {}, 队列容量: {}", 
                corePoolSize, maxPoolSize, config.getQueueCapacity());
    }

    @PreDestroy
    public void destroy() {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            log.info("批量导入线程池已关闭");
        }
        // 清理密码缓存
        passwordCacheUtils.clearCache();
    }

    /**
     * 批量导入数据
     *
     * @param dataList      原始数据列表
     * @param validator     数据校验器，返回错误信息（null表示校验通过）
     * @param batchSaver    批量保存函数
     * @param <T>           数据类型
     * @return 导入结果
     */
    public <T> ImportResult<T> batchImport(
            List<T> dataList,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver) {
        return batchImport(dataList, validator, batchSaver, config.getDefaultBatchSize());
    }

    /**
     * 批量导入数据（自定义批次大小）
     *
     * @param dataList      原始数据列表
     * @param validator     数据校验器，返回错误信息（null表示校验通过）
     * @param batchSaver    批量保存函数
     * @param batchSize     每批处理数量
     * @param <T>           数据类型
     * @return 导入结果
     */
    public <T> ImportResult<T> batchImport(
            List<T> dataList,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver,
            int batchSize) {
        return batchImportWithProgress(null, dataList, validator, batchSaver, batchSize);
    }

    /**
     * 批量导入数据（带进度追踪）
     *
     * @param operationType 操作类型（用于进度追踪）
     * @param dataList      原始数据列表
     * @param validator     数据校验器，返回错误信息（null表示校验通过）
     * @param batchSaver    批量保存函数
     * @param <T>           数据类型
     * @return 导入结果（包含taskId）
     */
    public <T> ImportResult<T> batchImportWithProgress(
            String operationType,
            List<T> dataList,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver) {
        return batchImportWithProgress(operationType, dataList, validator, batchSaver, config.getDefaultBatchSize());
    }

    /**
     * 批量导入数据（带进度追踪和自定义批次大小）
     *
     * @param operationType 操作类型（用于进度追踪，null则不追踪）
     * @param dataList      原始数据列表
     * @param validator     数据校验器，返回错误信息（null表示校验通过）
     * @param batchSaver    批量保存函数
     * @param batchSize     每批处理数量
     * @param <T>           数据类型
     * @return 导入结果
     */
    public <T> ImportResult<T> batchImportWithProgress(
            String operationType,
            List<T> dataList,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver,
            int batchSize) {

        ImportResult<T> result = new ImportResult<>();

        if (dataList == null || dataList.isEmpty()) {
            result.setMessage("导入数据为空");
            return result;
        }

        if (dataList.size() > MAX_IMPORT_SIZE) {
            result.setMessage("单次导入不能超过" + MAX_IMPORT_SIZE + "条");
            return result;
        }

        // 创建进度追踪任务
        String taskId = null;
        if (operationType != null && !operationType.isEmpty()) {
            taskId = progressTracker.createTask(operationType, dataList.size());
            result.setTaskId(taskId);
            progressTracker.startTask(taskId);
        }

        long startTime = System.currentTimeMillis();
        log.info("开始批量导入，数据量: {}, taskId: {}", dataList.size(), taskId);

        // 1. 数据校验（单线程，收集有效数据）
        List<T> validDataList = Collections.synchronizedList(new ArrayList<>());
        List<String> failReasons = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger failCount = new AtomicInteger(0);

        for (T data : dataList) {
            String error = validator.apply(data);
            if (error != null) {
                failCount.incrementAndGet();
                if (failReasons.size() < 50) {
                    failReasons.add(error);
                }
            } else {
                validDataList.add(data);
            }
        }

        if (validDataList.isEmpty()) {
            result.setSuccessCount(0);
            result.setFailCount(failCount.get());
            result.setFailReasons(failReasons);
            result.setMessage("所有数据校验失败");
            
            // 更新进度为失败
            if (taskId != null) {
                progressTracker.updateProgress(taskId, dataList.size(), 0, failCount.get());
                for (String reason : failReasons) {
                    progressTracker.addFailReason(taskId, reason);
                }
            }
            return result;
        }

        // 2. 分批并行处理
        List<List<T>> batches = splitList(validDataList, batchSize);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger processedCount = new AtomicInteger(failCount.get()); // 包含校验失败的
        CountDownLatch latch = new CountDownLatch(batches.size());
        
        final String finalTaskId = taskId;

        for (List<T> batch : batches) {
            executor.submit(() -> {
                try {
                    batchSaver.accept(batch);
                    successCount.addAndGet(batch.size());
                    
                    // 更新进度
                    int processed = processedCount.addAndGet(batch.size());
                    if (finalTaskId != null) {
                        progressTracker.updateProgress(finalTaskId, processed, 
                                successCount.get(), failCount.get());
                    }
                } catch (Exception e) {
                    log.error("批量保存失败", e);
                    failCount.addAndGet(batch.size());
                    processedCount.addAndGet(batch.size());
                    if (failReasons.size() < 50) {
                        failReasons.add("批量保存失败: " + e.getMessage());
                    }
                    if (finalTaskId != null) {
                        progressTracker.addFailReason(finalTaskId, "批量保存失败: " + e.getMessage());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有批次完成
        try {
            boolean completed = latch.await(10, TimeUnit.MINUTES);
            if (!completed) {
                log.warn("批量导入超时，部分任务可能未完成");
                result.setMessage("导入超时，部分数据可能未处理完成");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("批量导入被中断", e);
            result.setMessage("导入被中断");
        }

        long costTime = System.currentTimeMillis() - startTime;
        log.info("批量导入完成，成功: {}, 失败: {}, 耗时: {}ms", 
                successCount.get(), failCount.get(), costTime);

        result.setSuccessCount(successCount.get());
        result.setFailCount(failCount.get());
        result.setTotalCount(dataList.size());
        result.setFailReasons(failReasons.size() > 20 ? failReasons.subList(0, 20) : failReasons);
        result.setCostTime(costTime);
        result.setSuccess(failCount.get() == 0);

        // 完成进度追踪
        if (taskId != null) {
            com.niit.hht.common.service.dto.BatchResult<T> batchResult = 
                    new com.niit.hht.common.service.dto.BatchResult<>();
            batchResult.setTaskId(taskId);
            batchResult.setSuccessCount(successCount.get());
            batchResult.setFailCount(failCount.get());
            batchResult.setTotalCount(dataList.size());
            batchResult.setFailReasons(result.getFailReasons());
            batchResult.setCostTime(costTime);
            batchResult.setSuccess(failCount.get() == 0);
            progressTracker.completeTask(taskId, batchResult);
        }

        return result;
    }

    /**
     * 批量导入数据（带密码加密优化）
     * 相同密码只加密一次并复用加密结果
     *
     * @param operationType     操作类型（用于进度追踪）
     * @param dataList          原始数据列表
     * @param validator         数据校验器，返回错误信息（null表示校验通过）
     * @param passwordExtractor 密码提取器，从数据中提取密码
     * @param passwordSetter    密码设置器，将加密后的密码设置回数据
     * @param batchSaver        批量保存函数
     * @param <T>               数据类型
     * @return 导入结果
     */
    public <T> ImportResult<T> batchImportWithPasswordOptimization(
            String operationType,
            List<T> dataList,
            Function<T, String> validator,
            Function<T, String> passwordExtractor,
            BiConsumer<T, String> passwordSetter,
            Consumer<List<T>> batchSaver) {
        
        return batchImportWithPasswordOptimization(operationType, dataList, validator, 
                passwordExtractor, passwordSetter, batchSaver, config.getDefaultBatchSize());
    }

    /**
     * 批量导入数据（带密码加密优化和自定义批次大小）
     * 相同密码只加密一次并复用加密结果
     *
     * @param operationType     操作类型（用于进度追踪）
     * @param dataList          原始数据列表
     * @param validator         数据校验器，返回错误信息（null表示校验通过）
     * @param passwordExtractor 密码提取器，从数据中提取密码
     * @param passwordSetter    密码设置器，将加密后的密码设置回数据
     * @param batchSaver        批量保存函数
     * @param batchSize         每批处理数量
     * @param <T>               数据类型
     * @return 导入结果
     */
    public <T> ImportResult<T> batchImportWithPasswordOptimization(
            String operationType,
            List<T> dataList,
            Function<T, String> validator,
            Function<T, String> passwordExtractor,
            BiConsumer<T, String> passwordSetter,
            Consumer<List<T>> batchSaver,
            int batchSize) {

        if (dataList == null || dataList.isEmpty()) {
            ImportResult<T> result = new ImportResult<>();
            result.setMessage("导入数据为空");
            return result;
        }

        log.info("开始密码加密优化处理，数据量: {}", dataList.size());
        long encryptStartTime = System.currentTimeMillis();

        // 预热默认密码缓存
        passwordCacheUtils.warmUpCache(DEFAULT_PASSWORD);

        // 统计密码使用情况
        Map<String, Integer> passwordUsageCount = new HashMap<>();
        for (T data : dataList) {
            String password = passwordExtractor.apply(data);
            if (password == null || password.isEmpty()) {
                password = DEFAULT_PASSWORD;
            }
            passwordUsageCount.merge(password, 1, Integer::sum);
        }
        
        log.info("密码统计完成，不同密码数量: {}, 默认密码使用次数: {}", 
                passwordUsageCount.size(), passwordUsageCount.getOrDefault(DEFAULT_PASSWORD, 0));

        // 对所有数据进行密码加密（使用缓存）
        for (T data : dataList) {
            String rawPassword = passwordExtractor.apply(data);
            String encodedPassword = passwordCacheUtils.encodeWithCache(
                    rawPassword == null || rawPassword.isEmpty() ? DEFAULT_PASSWORD : rawPassword);
            passwordSetter.accept(data, encodedPassword);
        }

        long encryptTime = System.currentTimeMillis() - encryptStartTime;
        log.info("密码加密完成，耗时: {}ms, 缓存大小: {}", encryptTime, passwordCacheUtils.getCacheSize());

        // 使用带进度追踪的批量导入
        ImportResult<T> result = batchImportWithProgress(operationType, dataList, validator, batchSaver, batchSize);
        
        // 清理密码缓存（释放内存）
        passwordCacheUtils.clearCache();
        
        return result;
    }

    /**
     * 获取加密后的默认密码
     * @return 加密后的默认密码
     */
    public String getEncodedDefaultPassword() {
        return passwordCacheUtils.getEncodedDefaultPassword();
    }

    /**
     * 获取加密后的密码（带缓存）
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public String encodePasswordWithCache(String rawPassword) {
        return passwordCacheUtils.encodeWithCache(rawPassword);
    }

    /**
     * 分割列表
     */
    private <T> List<List<T>> splitList(List<T> list, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(new ArrayList<>(list.subList(i, Math.min(i + batchSize, list.size()))));
        }
        return batches;
    }

    /**
     * 获取线程池状态
     */
    public Map<String, Object> getPoolStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("activeCount", executor.getActiveCount());
        status.put("poolSize", executor.getPoolSize());
        status.put("queueSize", executor.getQueue().size());
        status.put("completedTaskCount", executor.getCompletedTaskCount());
        status.put("taskCount", executor.getTaskCount());
        return status;
    }

    /**
     * 批量导入数据（带事务支持，失败时全部回滚）
     * 适用于需要保证数据一致性的场景
     *
     * @param operationType 操作类型
     * @param dataList      原始数据列表
     * @param validator     数据校验器
     * @param batchSaver    批量保存函数
     * @param <T>           数据类型
     * @return 导入结果
     * @throws BatchImportException 当导入失败时抛出，包含详细错误信息
     */
    @Transactional(rollbackFor = Exception.class)
    public <T> ImportResult<T> batchImportWithTransaction(
            String operationType,
            List<T> dataList,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver) throws BatchImportException {
        
        return batchImportWithTransaction(operationType, dataList, validator, batchSaver, 
                config.getDefaultBatchSize(), true);
    }

    /**
     * 批量导入数据（带事务支持，可配置失败策略）
     *
     * @param operationType    操作类型
     * @param dataList         原始数据列表
     * @param validator        数据校验器
     * @param batchSaver       批量保存函数
     * @param batchSize        批次大小
     * @param rollbackOnFailure 失败时是否回滚（true=全部回滚，false=部分成功）
     * @param <T>              数据类型
     * @return 导入结果
     * @throws BatchImportException 当rollbackOnFailure=true且有失败时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public <T> ImportResult<T> batchImportWithTransaction(
            String operationType,
            List<T> dataList,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver,
            int batchSize,
            boolean rollbackOnFailure) throws BatchImportException {

        ImportResult<T> result = new ImportResult<>();
        List<FailedRecord> failedRecords = new ArrayList<>();

        if (dataList == null || dataList.isEmpty()) {
            result.setMessage("导入数据为空");
            return result;
        }

        if (dataList.size() > MAX_IMPORT_SIZE) {
            result.setMessage("单次导入不能超过" + MAX_IMPORT_SIZE + "条");
            return result;
        }

        String taskId = null;
        if (operationType != null && !operationType.isEmpty()) {
            taskId = progressTracker.createTask(operationType, dataList.size());
            result.setTaskId(taskId);
            progressTracker.startTask(taskId);
        }

        long startTime = System.currentTimeMillis();
        log.info("开始事务批量导入，数据量: {}, taskId: {}, rollbackOnFailure: {}", 
                dataList.size(), taskId, rollbackOnFailure);

        // 数据校验
        List<T> validDataList = new ArrayList<>();
        int rowNumber = 1;
        for (T data : dataList) {
            String error = validator.apply(data);
            if (error != null) {
                failedRecords.add(new FailedRecord(rowNumber, error, ErrorType.VALIDATION_ERROR));
            } else {
                validDataList.add(data);
            }
            rowNumber++;
        }

        // 如果有校验失败且需要回滚，抛出异常
        if (!failedRecords.isEmpty() && rollbackOnFailure) {
            throw new BatchImportException(
                "数据校验失败，共" + failedRecords.size() + "条记录有误",
                taskId, dataList.size(), 0, failedRecords);
        }

        // 分批保存（同步执行，保证事务）
        int successCount = 0;
        List<List<T>> batches = splitList(validDataList, batchSize);
        
        for (int i = 0; i < batches.size(); i++) {
            List<T> batch = batches.get(i);
            try {
                batchSaver.accept(batch);
                successCount += batch.size();
                
                if (taskId != null) {
                    int processed = failedRecords.size() + successCount;
                    progressTracker.updateProgress(taskId, processed, successCount, failedRecords.size());
                }
            } catch (Exception e) {
                log.error("批次{}保存失败", i + 1, e);
                if (rollbackOnFailure) {
                    throw new BatchImportException(
                        "批量保存失败: " + e.getMessage(), e, taskId, 
                        dataList.size(), successCount, failedRecords);
                }
                // 记录失败的批次
                int batchStartRow = failedRecords.size() + successCount + 1;
                for (int j = 0; j < batch.size(); j++) {
                    failedRecords.add(new FailedRecord(
                        batchStartRow + j, e.getMessage(), ErrorType.DATABASE_ERROR));
                }
            }
        }

        long costTime = System.currentTimeMillis() - startTime;
        log.info("事务批量导入完成，成功: {}, 失败: {}, 耗时: {}ms", 
                successCount, failedRecords.size(), costTime);

        result.setSuccessCount(successCount);
        result.setFailCount(failedRecords.size());
        result.setTotalCount(dataList.size());
        result.setFailReasons(failedRecords.stream()
                .limit(20)
                .map(FailedRecord::getErrorMessage)
                .collect(java.util.stream.Collectors.toList()));
        result.setCostTime(costTime);
        result.setSuccess(failedRecords.isEmpty());

        if (taskId != null) {
            com.niit.hht.common.service.dto.BatchResult<T> batchResult = 
                    new com.niit.hht.common.service.dto.BatchResult<>();
            batchResult.setTaskId(taskId);
            batchResult.setSuccessCount(successCount);
            batchResult.setFailCount(failedRecords.size());
            batchResult.setTotalCount(dataList.size());
            batchResult.setFailReasons(result.getFailReasons());
            batchResult.setCostTime(costTime);
            batchResult.setSuccess(failedRecords.isEmpty());
            progressTracker.completeTask(taskId, batchResult);
        }

        return result;
    }

    /**
     * 将ImportResult转换为BatchImportException（用于错误报告生成）
     */
    public <T> BatchImportException toException(ImportResult<T> result, String message) {
        List<FailedRecord> failedRecords = new ArrayList<>();
        int rowNum = 1;
        for (String reason : result.getFailReasons()) {
            failedRecords.add(new FailedRecord(rowNum++, reason, ErrorType.UNKNOWN));
        }
        return new BatchImportException(
            message != null ? message : "批量导入失败",
            result.getTaskId(),
            result.getTotalCount(),
            result.getSuccessCount(),
            failedRecords
        );
    }

    /**
     * 导入结果
     */
    @Data
    public static class ImportResult<T> {
        /** 任务ID（用于进度查询） */
        private String taskId;
        /** 成功数量 */
        private int successCount = 0;
        /** 失败数量 */
        private int failCount = 0;
        /** 总数量 */
        private int totalCount = 0;
        /** 失败原因列表 */
        private List<String> failReasons = new ArrayList<>();
        /** 提示信息 */
        private String message;
        /** 耗时（毫秒） */
        private long costTime;
        /** 是否成功 */
        private boolean success = true;

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            if (taskId != null) {
                map.put("taskId", taskId);
            }
            map.put("successCount", successCount);
            map.put("failCount", failCount);
            map.put("totalCount", totalCount);
            map.put("failReasons", failReasons);
            if (message != null) {
                map.put("message", message);
            }
            map.put("costTime", costTime);
            map.put("success", success);
            return map;
        }
    }
}
