package com.niit.hht.common.service;

import com.niit.hht.common.config.BatchOperationConfig;
import com.niit.hht.common.entity.BatchOperationLog.OperationType;
import com.niit.hht.common.service.dto.BatchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 通用批量操作服务
 * 提供线程池、分批处理、进度追踪等核心能力
 */
@Slf4j
@Service
public class BatchOperationService {

    private final JdbcTemplate jdbcTemplate;
    private final BatchOperationConfig config;
    private final Executor batchOperationExecutor;
    private BatchOperationLogService logService;

    @Autowired
    public BatchOperationService(
            JdbcTemplate jdbcTemplate,
            BatchOperationConfig config,
            @Qualifier("batchOperationExecutor") Executor batchOperationExecutor) {
        this.jdbcTemplate = jdbcTemplate;
        this.config = config;
        this.batchOperationExecutor = batchOperationExecutor;
        log.info("BatchOperationService initialized with batchSize={}, failureThreshold={}%",
                config.getDefaultBatchSize(), config.getFailureThreshold());
    }

    /**
     * 设置日志服务（使用setter注入避免循环依赖）
     */
    @Autowired
    @Lazy
    public void setLogService(BatchOperationLogService logService) {
        this.logService = logService;
    }

    /**
     * 批量插入数据
     * @param tableName 表名
     * @param dataList 数据列表
     * @param columnMapper 列映射器，将对象转换为列名-值的Map
     * @return 操作结果
     */
    public <T> BatchResult<T> batchInsert(String tableName, List<T> dataList,
                                          Function<T, Map<String, Object>> columnMapper) {
        BatchResult<T> result = new BatchResult<>();
        result.setTaskId(UUID.randomUUID().toString());
        
        if (dataList == null || dataList.isEmpty()) {
            result.setMessage("数据列表为空");
            result.setSuccess(false);
            return result;
        }

        long startTime = System.currentTimeMillis();
        result.setTotalCount(dataList.size());
        
        int batchSize = config.getDefaultBatchSize();
        List<List<T>> batches = splitList(dataList, batchSize);
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        List<String> failReasons = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch latch = new CountDownLatch(batches.size());

        log.info("开始批量插入，表: {}, 总数: {}, 批次数: {}", tableName, dataList.size(), batches.size());

        for (List<T> batch : batches) {
            batchOperationExecutor.execute(() -> {
                try {
                    int inserted = executeBatchInsert(tableName, batch, columnMapper);
                    successCount.addAndGet(inserted);
                } catch (Exception e) {
                    log.error("批量插入失败", e);
                    failCount.addAndGet(batch.size());
                    if (failReasons.size() < 50) {
                        failReasons.add("批量插入失败: " + e.getMessage());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            boolean completed = latch.await(10, TimeUnit.MINUTES);
            if (!completed) {
                log.warn("批量插入超时");
                result.setMessage("操作超时，部分数据可能未处理完成");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("批量插入被中断", e);
            result.setMessage("操作被中断");
        }

        long costTime = System.currentTimeMillis() - startTime;
        result.setSuccessCount(successCount.get());
        result.setFailCount(failCount.get());
        result.setFailReasons(failReasons);
        result.setCostTime(costTime);
        result.setSuccess(failCount.get() == 0);

        log.info("批量插入完成，成功: {}, 失败: {}, 耗时: {}ms", 
                successCount.get(), failCount.get(), costTime);

        // 记录操作日志
        logOperationAsync(result.getTaskId(), OperationType.INSERT, tableName, result, null, null);

        return result;
    }


    /**
     * 执行单批次插入
     */
    @Transactional
    protected <T> int executeBatchInsert(String tableName, List<T> batch,
                                         Function<T, Map<String, Object>> columnMapper) {
        if (batch.isEmpty()) {
            return 0;
        }

        // 获取第一条数据的列信息
        Map<String, Object> firstRow = columnMapper.apply(batch.get(0));
        List<String> columns = new ArrayList<>(firstRow.keySet());
        
        // 构建SQL
        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(tableName).append(" (");
        sql.append(String.join(", ", columns));
        sql.append(") VALUES ");

        List<Object> params = new ArrayList<>();
        List<String> valuePlaceholders = new ArrayList<>();

        for (T item : batch) {
            Map<String, Object> row = columnMapper.apply(item);
            StringBuilder placeholder = new StringBuilder("(");
            List<String> questionMarks = new ArrayList<>();
            for (String column : columns) {
                questionMarks.add("?");
                params.add(row.get(column));
            }
            placeholder.append(String.join(", ", questionMarks));
            placeholder.append(")");
            valuePlaceholders.add(placeholder.toString());
        }

        sql.append(String.join(", ", valuePlaceholders));

        return jdbcTemplate.update(sql.toString(), params.toArray());
    }

    /**
     * 批量更新数据
     * @param tableName 表名
     * @param ids ID列表
     * @param updateFields 更新字段
     * @return 操作结果
     */
    public BatchResult<Long> batchUpdate(String tableName, List<Long> ids,
                                         Map<String, Object> updateFields) {
        BatchResult<Long> result = new BatchResult<>();
        result.setTaskId(UUID.randomUUID().toString());

        if (ids == null || ids.isEmpty()) {
            result.setMessage("ID列表为空");
            result.setSuccess(false);
            return result;
        }

        if (updateFields == null || updateFields.isEmpty()) {
            result.setMessage("更新字段为空");
            result.setSuccess(false);
            return result;
        }

        long startTime = System.currentTimeMillis();
        result.setTotalCount(ids.size());

        // 验证ID有效性
        List<Long> validIds = validateIds(tableName, ids);
        List<Long> invalidIds = ids.stream()
                .filter(id -> !validIds.contains(id))
                .collect(Collectors.toList());
        result.setInvalidIds(invalidIds);

        if (validIds.isEmpty()) {
            result.setMessage("所有ID无效");
            result.setSuccess(false);
            result.setCostTime(System.currentTimeMillis() - startTime);
            return result;
        }

        int batchSize = config.getDefaultBatchSize();
        List<List<Long>> batches = splitList(validIds, batchSize);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        List<String> failReasons = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch latch = new CountDownLatch(batches.size());

        log.info("开始批量更新，表: {}, 有效ID数: {}, 无效ID数: {}, 批次数: {}",
                tableName, validIds.size(), invalidIds.size(), batches.size());

        for (List<Long> batch : batches) {
            batchOperationExecutor.execute(() -> {
                try {
                    int updated = executeBatchUpdate(tableName, batch, updateFields);
                    successCount.addAndGet(updated);
                } catch (Exception e) {
                    log.error("批量更新失败", e);
                    failCount.addAndGet(batch.size());
                    if (failReasons.size() < 50) {
                        failReasons.add("批量更新失败: " + e.getMessage());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            boolean completed = latch.await(10, TimeUnit.MINUTES);
            if (!completed) {
                log.warn("批量更新超时");
                result.setMessage("操作超时，部分数据可能未处理完成");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("批量更新被中断", e);
            result.setMessage("操作被中断");
        }

        long costTime = System.currentTimeMillis() - startTime;
        result.setSuccessCount(successCount.get());
        result.setFailCount(failCount.get() + invalidIds.size());
        result.setFailReasons(failReasons);
        result.setCostTime(costTime);
        result.setSuccess(failCount.get() == 0);

        if (!invalidIds.isEmpty()) {
            result.getFailReasons().add(0, "无效ID数量: " + invalidIds.size());
        }

        log.info("批量更新完成，成功: {}, 失败: {}, 无效ID: {}, 耗时: {}ms",
                successCount.get(), failCount.get(), invalidIds.size(), costTime);

        // 记录操作日志
        logOperationAsync(result.getTaskId(), OperationType.UPDATE, tableName, result, null, null);

        return result;
    }


    /**
     * 执行单批次更新
     */
    @Transactional
    protected int executeBatchUpdate(String tableName, List<Long> ids,
                                     Map<String, Object> updateFields) {
        if (ids.isEmpty()) {
            return 0;
        }

        // 构建SET子句
        List<String> setClauses = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        for (Map.Entry<String, Object> entry : updateFields.entrySet()) {
            setClauses.add(entry.getKey() + " = ?");
            params.add(entry.getValue());
        }

        // 构建IN子句
        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(", "));
        params.addAll(ids);

        String sql = String.format("UPDATE %s SET %s WHERE id IN (%s)",
                tableName, String.join(", ", setClauses), placeholders);

        return jdbcTemplate.update(sql, params.toArray());
    }

    /**
     * 批量删除数据
     * @param tableName 表名
     * @param ids ID列表
     * @param softDelete 是否软删除
     * @return 操作结果
     */
    public BatchResult<Long> batchDelete(String tableName, List<Long> ids, boolean softDelete) {
        return batchDelete(tableName, ids, softDelete, null);
    }

    /**
     * 批量删除数据（带关联检查）
     * @param tableName 表名
     * @param ids ID列表
     * @param softDelete 是否软删除
     * @param relationChecker 关联检查器，返回关联信息（null表示无关联）
     * @return 操作结果
     */
    public BatchResult<Long> batchDelete(String tableName, List<Long> ids, boolean softDelete,
                                         Function<List<Long>, Map<Long, String>> relationChecker) {
        BatchResult<Long> result = new BatchResult<>();
        result.setTaskId(UUID.randomUUID().toString());

        if (ids == null || ids.isEmpty()) {
            result.setMessage("ID列表为空");
            result.setSuccess(false);
            return result;
        }

        long startTime = System.currentTimeMillis();
        result.setTotalCount(ids.size());

        // 验证ID有效性
        List<Long> validIds = validateIds(tableName, ids);
        List<Long> invalidIds = ids.stream()
                .filter(id -> !validIds.contains(id))
                .collect(Collectors.toList());
        result.setInvalidIds(invalidIds);

        if (validIds.isEmpty()) {
            result.setMessage("所有ID无效");
            result.setSuccess(false);
            result.setCostTime(System.currentTimeMillis() - startTime);
            return result;
        }

        // 关联数据检查
        List<String> failReasons = Collections.synchronizedList(new ArrayList<>());
        List<Long> deletableIds = new ArrayList<>(validIds);
        
        if (relationChecker != null) {
            Map<Long, String> relations = relationChecker.apply(validIds);
            if (relations != null && !relations.isEmpty()) {
                for (Map.Entry<Long, String> entry : relations.entrySet()) {
                    deletableIds.remove(entry.getKey());
                    if (failReasons.size() < 50) {
                        failReasons.add("ID " + entry.getKey() + " 存在关联: " + entry.getValue());
                    }
                }
            }
        }

        if (deletableIds.isEmpty()) {
            result.setMessage("所有数据存在关联，无法删除");
            result.setFailReasons(failReasons);
            result.setSuccess(false);
            result.setCostTime(System.currentTimeMillis() - startTime);
            return result;
        }

        int batchSize = config.getDefaultBatchSize();
        List<List<Long>> batches = splitList(deletableIds, batchSize);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(batches.size());

        log.info("开始批量删除，表: {}, 可删除ID数: {}, 软删除: {}, 批次数: {}",
                tableName, deletableIds.size(), softDelete, batches.size());

        for (List<Long> batch : batches) {
            batchOperationExecutor.execute(() -> {
                try {
                    int deleted = executeBatchDelete(tableName, batch, softDelete);
                    successCount.addAndGet(deleted);
                } catch (Exception e) {
                    log.error("批量删除失败", e);
                    failCount.addAndGet(batch.size());
                    if (failReasons.size() < 50) {
                        failReasons.add("批量删除失败: " + e.getMessage());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            boolean completed = latch.await(10, TimeUnit.MINUTES);
            if (!completed) {
                log.warn("批量删除超时");
                result.setMessage("操作超时，部分数据可能未处理完成");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("批量删除被中断", e);
            result.setMessage("操作被中断");
        }

        long costTime = System.currentTimeMillis() - startTime;
        result.setSuccessCount(successCount.get());
        result.setFailCount(failCount.get() + invalidIds.size() + (validIds.size() - deletableIds.size()));
        result.setFailReasons(failReasons);
        result.setCostTime(costTime);
        result.setSuccess(failCount.get() == 0);

        log.info("批量删除完成，成功: {}, 失败: {}, 耗时: {}ms",
                successCount.get(), result.getFailCount(), costTime);

        // 记录操作日志
        logOperationAsync(result.getTaskId(), OperationType.DELETE, tableName, result, null, null);

        return result;
    }


    /**
     * 执行单批次删除
     */
    @Transactional
    protected int executeBatchDelete(String tableName, List<Long> ids, boolean softDelete) {
        if (ids.isEmpty()) {
            return 0;
        }

        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(", "));
        String sql;

        if (softDelete) {
            // 软删除：更新deleted字段
            sql = String.format("UPDATE %s SET deleted = 1 WHERE id IN (%s) AND deleted = 0",
                    tableName, placeholders);
        } else {
            // 物理删除
            sql = String.format("DELETE FROM %s WHERE id IN (%s)", tableName, placeholders);
        }

        return jdbcTemplate.update(sql, ids.toArray());
    }

    /**
     * 验证ID有效性
     */
    protected List<Long> validateIds(String tableName, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(", "));
        String sql = String.format("SELECT id FROM %s WHERE id IN (%s)", tableName, placeholders);

        return jdbcTemplate.queryForList(sql, Long.class, ids.toArray());
    }

    /**
     * 检查关联数据
     * @param foreignKeyTable 外键表名
     * @param foreignKeyColumn 外键列名
     * @param ids 要检查的ID列表
     * @return 存在关联的ID及其关联信息
     */
    public Map<Long, String> checkRelations(String foreignKeyTable, String foreignKeyColumn, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }

        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(", "));
        String sql = String.format(
                "SELECT %s, COUNT(*) as cnt FROM %s WHERE %s IN (%s) GROUP BY %s",
                foreignKeyColumn, foreignKeyTable, foreignKeyColumn, placeholders, foreignKeyColumn);

        Map<Long, String> relations = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            Long id = rs.getLong(1);
            int count = rs.getInt(2);
            relations.put(id, foreignKeyTable + "表中有" + count + "条关联数据");
        }, ids.toArray());

        return relations;
    }

    /**
     * 分割列表
     */
    public <T> List<List<T>> splitList(List<T> list, int batchSize) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(new ArrayList<>(list.subList(i, Math.min(i + batchSize, list.size()))));
        }
        return batches;
    }

    /**
     * 获取配置
     */
    public BatchOperationConfig getConfig() {
        return config;
    }

    /**
     * 检查是否超过失败阈值
     */
    public boolean isExceedFailureThreshold(int failCount, int totalCount) {
        if (totalCount == 0) {
            return false;
        }
        int failureRate = (failCount * 100) / totalCount;
        return failureRate >= config.getFailureThreshold();
    }

    /**
     * 异步记录操作日志
     * @param taskId 任务ID
     * @param operationType 操作类型
     * @param tableName 表名
     * @param result 操作结果
     * @param operatorId 操作用户ID（可为null）
     * @param operatorName 操作用户名（可为null）
     */
    private void logOperationAsync(String taskId, OperationType operationType, String tableName,
                                   BatchResult<?> result, Long operatorId, String operatorName) {
        if (logService != null) {
            try {
                logService.logOperationAsync(taskId, operationType, tableName,
                        operationType.getDesc() + result.getTotalCount() + "条数据",
                        result, operatorId, operatorName);
            } catch (Exception e) {
                log.warn("记录操作日志失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 批量插入数据（带操作日志）
     * @param tableName 表名
     * @param dataList 数据列表
     * @param columnMapper 列映射器
     * @param operatorId 操作用户ID
     * @param operatorName 操作用户名
     * @return 操作结果
     */
    public <T> BatchResult<T> batchInsertWithLog(String tableName, List<T> dataList,
                                                  Function<T, Map<String, Object>> columnMapper,
                                                  Long operatorId, String operatorName) {
        BatchResult<T> result = batchInsert(tableName, dataList, columnMapper);
        if (logService != null) {
            logService.logInsert(result.getTaskId(), tableName, result, operatorId, operatorName);
        }
        return result;
    }

    /**
     * 批量更新数据（带操作日志）
     * @param tableName 表名
     * @param ids ID列表
     * @param updateFields 更新字段
     * @param operatorId 操作用户ID
     * @param operatorName 操作用户名
     * @return 操作结果
     */
    public BatchResult<Long> batchUpdateWithLog(String tableName, List<Long> ids,
                                                 Map<String, Object> updateFields,
                                                 Long operatorId, String operatorName) {
        BatchResult<Long> result = batchUpdate(tableName, ids, updateFields);
        if (logService != null) {
            logService.logUpdate(result.getTaskId(), tableName, result, operatorId, operatorName);
        }
        return result;
    }

    /**
     * 批量删除数据（带操作日志）
     * @param tableName 表名
     * @param ids ID列表
     * @param softDelete 是否软删除
     * @param operatorId 操作用户ID
     * @param operatorName 操作用户名
     * @return 操作结果
     */
    public BatchResult<Long> batchDeleteWithLog(String tableName, List<Long> ids, boolean softDelete,
                                                 Long operatorId, String operatorName) {
        BatchResult<Long> result = batchDelete(tableName, ids, softDelete);
        if (logService != null) {
            logService.logDelete(result.getTaskId(), tableName, result, operatorId, operatorName);
        }
        return result;
    }
}
