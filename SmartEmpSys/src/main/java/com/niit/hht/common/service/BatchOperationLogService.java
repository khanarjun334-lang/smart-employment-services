package com.niit.hht.common.service;

import com.niit.hht.common.entity.BatchOperationLog;
import com.niit.hht.common.entity.BatchOperationLog.OperationStatus;
import com.niit.hht.common.entity.BatchOperationLog.OperationType;
import com.niit.hht.common.mapper.BatchOperationLogMapper;
import com.niit.hht.common.service.dto.BatchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 批量操作日志服务
 * 记录所有批量操作的执行信息
 * 
 * **Validates: Requirements 4.5**
 */
@Slf4j
@Service
public class BatchOperationLogService {

    private final BatchOperationLogMapper logMapper;

    @Autowired
    public BatchOperationLogService(BatchOperationLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    /**
     * 记录批量操作日志
     * 
     * @param taskId 任务ID
     * @param operationType 操作类型
     * @param tableName 表名
     * @param description 操作描述
     * @param result 操作结果
     * @param operatorId 操作用户ID
     * @param operatorName 操作用户名
     */
    public void logOperation(String taskId, OperationType operationType, String tableName,
                            String description, BatchResult<?> result,
                            Long operatorId, String operatorName) {
        try {
            BatchOperationLog logEntry = new BatchOperationLog();
            logEntry.setTaskId(taskId);
            logEntry.setOperationType(operationType.getCode());
            logEntry.setTableName(tableName);
            logEntry.setDescription(description);
            logEntry.setTotalCount(result.getTotalCount());
            logEntry.setSuccessCount(result.getSuccessCount());
            logEntry.setFailCount(result.getFailCount());
            logEntry.setCostTime(result.getCostTime());
            logEntry.setStatus(determineStatus(result));
            logEntry.setFailReason(buildFailReason(result.getFailReasons()));
            logEntry.setOperatorId(operatorId);
            logEntry.setOperatorName(operatorName);
            logEntry.setOperatorIp(getClientIp());
            logEntry.setCreateTime(LocalDateTime.now());

            logMapper.insert(logEntry);
            log.debug("批量操作日志已记录: taskId={}, type={}, table={}", taskId, operationType, tableName);
        } catch (Exception e) {
            log.error("记录批量操作日志失败: taskId={}", taskId, e);
        }
    }

    /**
     * 异步记录批量操作日志
     */
    @Async
    public void logOperationAsync(String taskId, OperationType operationType, String tableName,
                                  String description, BatchResult<?> result,
                                  Long operatorId, String operatorName) {
        logOperation(taskId, operationType, tableName, description, result, operatorId, operatorName);
    }

    /**
     * 记录批量插入日志
     */
    public void logInsert(String taskId, String tableName, BatchResult<?> result,
                         Long operatorId, String operatorName) {
        logOperation(taskId, OperationType.INSERT, tableName, 
                    "批量插入" + result.getTotalCount() + "条数据", 
                    result, operatorId, operatorName);
    }

    /**
     * 记录批量更新日志
     */
    public void logUpdate(String taskId, String tableName, BatchResult<?> result,
                         Long operatorId, String operatorName) {
        logOperation(taskId, OperationType.UPDATE, tableName,
                    "批量更新" + result.getTotalCount() + "条数据",
                    result, operatorId, operatorName);
    }

    /**
     * 记录批量删除日志
     */
    public void logDelete(String taskId, String tableName, BatchResult<?> result,
                         Long operatorId, String operatorName) {
        logOperation(taskId, OperationType.DELETE, tableName,
                    "批量删除" + result.getTotalCount() + "条数据",
                    result, operatorId, operatorName);
    }

    /**
     * 记录批量导入日志
     */
    public void logImport(String taskId, String tableName, BatchResult<?> result,
                         Long operatorId, String operatorName) {
        logOperation(taskId, OperationType.IMPORT, tableName,
                    "批量导入" + result.getTotalCount() + "条数据",
                    result, operatorId, operatorName);
    }

    /**
     * 记录批量导出日志
     */
    public void logExport(String taskId, String tableName, BatchResult<?> result,
                         Long operatorId, String operatorName) {
        logOperation(taskId, OperationType.EXPORT, tableName,
                    "批量导出" + result.getTotalCount() + "条数据",
                    result, operatorId, operatorName);
    }

    /**
     * 根据结果确定操作状态
     */
    private String determineStatus(BatchResult<?> result) {
        if (result.getFailCount() == 0 && result.getSuccessCount() > 0) {
            return OperationStatus.SUCCESS.getCode();
        } else if (result.getSuccessCount() > 0 && result.getFailCount() > 0) {
            return OperationStatus.PARTIAL_SUCCESS.getCode();
        } else if (result.getMessage() != null && result.getMessage().contains("超时")) {
            return OperationStatus.TIMEOUT.getCode();
        } else {
            return OperationStatus.FAILED.getCode();
        }
    }

    /**
     * 构建失败原因摘要
     */
    private String buildFailReason(List<String> failReasons) {
        if (failReasons == null || failReasons.isEmpty()) {
            return null;
        }
        
        StringBuilder sb = new StringBuilder();
        int count = Math.min(failReasons.size(), 5); // 最多取5条
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(failReasons.get(i));
        }
        
        if (failReasons.size() > 5) {
            sb.append("... 等").append(failReasons.size()).append("条错误");
        }
        
        // 限制长度为500字符
        if (sb.length() > 500) {
            return sb.substring(0, 497) + "...";
        }
        return sb.toString();
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("Proxy-Client-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("WL-Proxy-Client-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                // 多个代理时取第一个IP
                if (ip != null && ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        } catch (Exception e) {
            log.debug("获取客户端IP失败", e);
        }
        return "unknown";
    }

    /**
     * 查询操作日志（按任务ID）
     */
    public BatchOperationLog getByTaskId(String taskId) {
        return logMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<BatchOperationLog>()
                .eq("task_id", taskId)
        );
    }
}
