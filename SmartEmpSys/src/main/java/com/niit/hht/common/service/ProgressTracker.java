package com.niit.hht.common.service;

import com.niit.hht.common.service.dto.BatchResult;
import com.niit.hht.common.service.dto.ProgressInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 进度追踪器
 * 使用Redis存储进度信息，支持分布式环境
 * 
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5
 */
@Slf4j
@Component
public class ProgressTracker {

    private static final String PROGRESS_KEY_PREFIX = "batch:progress:";
    private static final long PROGRESS_EXPIRE_HOURS = 24;
    private static final int MAX_FAIL_REASONS = 50;

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public ProgressTracker(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        log.info("ProgressTracker initialized with Redis storage, expire time: {} hours", PROGRESS_EXPIRE_HOURS);
    }

    /**
     * 创建新任务
     * @param operationType 操作类型
     * @param totalCount 总数量
     * @return 任务ID
     */
    public String createTask(String operationType, int totalCount) {
        String taskId = UUID.randomUUID().toString();
        
        ProgressInfo progress = new ProgressInfo();
        progress.setTaskId(taskId);
        progress.setOperationType(operationType);
        progress.setStatus(ProgressInfo.STATUS_PENDING);
        progress.setTotalCount(totalCount);
        progress.setProcessedCount(0);
        progress.setSuccessCount(0);
        progress.setFailCount(0);
        progress.setPercentage(0);
        progress.setEstimatedRemainingSeconds(0);
        progress.setStartTime(LocalDateTime.now());
        progress.setFailReasons(new ArrayList<>());
        
        saveProgress(taskId, progress);
        
        log.info("Created task: {}, type: {}, totalCount: {}", taskId, operationType, totalCount);
        return taskId;
    }

    /**
     * 开始任务
     * @param taskId 任务ID
     */
    public void startTask(String taskId) {
        ProgressInfo progress = getProgress(taskId);
        if (progress != null) {
            progress.setStatus(ProgressInfo.STATUS_RUNNING);
            progress.setStartTime(LocalDateTime.now());
            saveProgress(taskId, progress);
            log.debug("Task started: {}", taskId);
        }
    }

    /**
     * 更新进度
     * @param taskId 任务ID
     * @param processedCount 已处理数量
     * @param successCount 成功数量
     * @param failCount 失败数量
     */
    public void updateProgress(String taskId, int processedCount, int successCount, int failCount) {
        ProgressInfo progress = getProgress(taskId);
        if (progress == null) {
            log.warn("Task not found: {}", taskId);
            return;
        }
        
        progress.setProcessedCount(processedCount);
        progress.setSuccessCount(successCount);
        progress.setFailCount(failCount);
        progress.setStatus(ProgressInfo.STATUS_RUNNING);
        
        // 计算进度百分比
        if (progress.getTotalCount() > 0) {
            int percentage = (processedCount * 100) / progress.getTotalCount();
            progress.setPercentage(Math.min(percentage, 100));
            
            // 计算预计剩余时间
            if (processedCount > 0 && progress.getStartTime() != null) {
                long elapsedSeconds = java.time.Duration.between(
                        progress.getStartTime(), LocalDateTime.now()).getSeconds();
                if (elapsedSeconds > 0) {
                    double rate = (double) processedCount / elapsedSeconds;
                    int remaining = progress.getTotalCount() - processedCount;
                    progress.setEstimatedRemainingSeconds(rate > 0 ? (long) (remaining / rate) : 0);
                }
            }
        }
        
        saveProgress(taskId, progress);
        log.debug("Progress updated: {}, processed: {}/{}, success: {}, fail: {}", 
                taskId, processedCount, progress.getTotalCount(), successCount, failCount);
    }

    /**
     * 增量更新进度
     * @param taskId 任务ID
     * @param processedIncrement 处理增量
     * @param successIncrement 成功增量
     * @param failIncrement 失败增量
     */
    public void incrementProgress(String taskId, int processedIncrement, int successIncrement, int failIncrement) {
        ProgressInfo progress = getProgress(taskId);
        if (progress == null) {
            log.warn("Task not found: {}", taskId);
            return;
        }
        
        updateProgress(taskId, 
                progress.getProcessedCount() + processedIncrement,
                progress.getSuccessCount() + successIncrement,
                progress.getFailCount() + failIncrement);
    }

    /**
     * 添加失败原因
     * @param taskId 任务ID
     * @param reason 失败原因
     */
    public void addFailReason(String taskId, String reason) {
        ProgressInfo progress = getProgress(taskId);
        if (progress == null) {
            log.warn("Task not found: {}", taskId);
            return;
        }
        
        List<String> failReasons = progress.getFailReasons();
        if (failReasons == null) {
            failReasons = new ArrayList<>();
            progress.setFailReasons(failReasons);
        }
        
        // 限制失败原因数量
        if (failReasons.size() < MAX_FAIL_REASONS) {
            failReasons.add(reason);
            saveProgress(taskId, progress);
            log.debug("Added fail reason to task {}: {}", taskId, reason);
        }
    }

    /**
     * 完成任务
     * @param taskId 任务ID
     * @param result 批量操作结果
     */
    public void completeTask(String taskId, BatchResult<?> result) {
        ProgressInfo progress = getProgress(taskId);
        if (progress == null) {
            log.warn("Task not found: {}", taskId);
            return;
        }
        
        progress.setStatus(result.isSuccess() ? ProgressInfo.STATUS_COMPLETED : ProgressInfo.STATUS_FAILED);
        progress.setProcessedCount(result.getTotalCount());
        progress.setSuccessCount(result.getSuccessCount());
        progress.setFailCount(result.getFailCount());
        progress.setPercentage(100);
        progress.setEstimatedRemainingSeconds(0);
        progress.setEndTime(LocalDateTime.now());
        
        // 合并失败原因
        if (result.getFailReasons() != null && !result.getFailReasons().isEmpty()) {
            List<String> failReasons = progress.getFailReasons();
            if (failReasons == null) {
                failReasons = new ArrayList<>();
                progress.setFailReasons(failReasons);
            }
            for (String reason : result.getFailReasons()) {
                if (failReasons.size() < MAX_FAIL_REASONS) {
                    failReasons.add(reason);
                }
            }
        }
        
        saveProgress(taskId, progress);
        log.info("Task completed: {}, success: {}, fail: {}, status: {}", 
                taskId, result.getSuccessCount(), result.getFailCount(), progress.getStatus());
    }

    /**
     * 标记任务失败
     * @param taskId 任务ID
     * @param errorMessage 错误信息
     */
    public void failTask(String taskId, String errorMessage) {
        ProgressInfo progress = getProgress(taskId);
        if (progress == null) {
            log.warn("Task not found: {}", taskId);
            return;
        }
        
        progress.setStatus(ProgressInfo.STATUS_FAILED);
        progress.setEndTime(LocalDateTime.now());
        addFailReason(taskId, errorMessage);
        
        saveProgress(taskId, progress);
        log.error("Task failed: {}, error: {}", taskId, errorMessage);
    }

    /**
     * 获取进度信息
     * @param taskId 任务ID
     * @return 进度信息
     */
    public ProgressInfo getProgress(String taskId) {
        if (taskId == null || taskId.isEmpty()) {
            return null;
        }
        
        String key = PROGRESS_KEY_PREFIX + taskId;
        Object value = redisTemplate.opsForValue().get(key);
        
        if (value instanceof ProgressInfo) {
            return (ProgressInfo) value;
        }
        
        return null;
    }

    /**
     * 检查任务是否存在
     * @param taskId 任务ID
     * @return 是否存在
     */
    public boolean taskExists(String taskId) {
        if (taskId == null || taskId.isEmpty()) {
            return false;
        }
        String key = PROGRESS_KEY_PREFIX + taskId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 删除任务进度
     * @param taskId 任务ID
     */
    public void deleteTask(String taskId) {
        if (taskId == null || taskId.isEmpty()) {
            return;
        }
        String key = PROGRESS_KEY_PREFIX + taskId;
        redisTemplate.delete(key);
        log.debug("Task deleted: {}", taskId);
    }

    /**
     * 保存进度信息到Redis
     */
    private void saveProgress(String taskId, ProgressInfo progress) {
        String key = PROGRESS_KEY_PREFIX + taskId;
        redisTemplate.opsForValue().set(key, progress, PROGRESS_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    /**
     * 获取进度过期时间（小时）
     */
    public long getProgressExpireHours() {
        return PROGRESS_EXPIRE_HOURS;
    }
}
