package com.niit.hht.common.exception;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 批量导入异常类
 * 用于封装批量导入过程中的错误信息
 */
@Getter
public class BatchImportException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /** 失败记录列表 */
    private final List<FailedRecord> failedRecords;
    
    /** 总记录数 */
    private final int totalRecords;
    
    /** 成功记录数 */
    private final int successCount;
    
    /** 失败记录数 */
    private final int failureCount;
    
    /** 操作ID */
    private final String operationId;
    
    public BatchImportException(String message) {
        super(message);
        this.failedRecords = new ArrayList<>();
        this.totalRecords = 0;
        this.successCount = 0;
        this.failureCount = 0;
        this.operationId = null;
    }
    
    public BatchImportException(String message, Throwable cause) {
        super(message, cause);
        this.failedRecords = new ArrayList<>();
        this.totalRecords = 0;
        this.successCount = 0;
        this.failureCount = 0;
        this.operationId = null;
    }
    
    public BatchImportException(String message, Throwable cause, String operationId, 
                                 int totalRecords, int successCount, List<FailedRecord> failedRecords) {
        super(message, cause);
        this.operationId = operationId;
        this.totalRecords = totalRecords;
        this.successCount = successCount;
        this.failedRecords = failedRecords != null ? new ArrayList<>(failedRecords) : new ArrayList<>();
        this.failureCount = this.failedRecords.size();
    }
    
    public BatchImportException(String message, String operationId, int totalRecords, 
                                 int successCount, List<FailedRecord> failedRecords) {
        super(message);
        this.operationId = operationId;
        this.totalRecords = totalRecords;
        this.successCount = successCount;
        this.failedRecords = failedRecords != null ? new ArrayList<>(failedRecords) : new ArrayList<>();
        this.failureCount = this.failedRecords.size();
    }
    
    /** 获取不可变的失败记录列表 */
    public List<FailedRecord> getFailedRecords() {
        return Collections.unmodifiableList(failedRecords);
    }
    
    /** 获取成功率 */
    public double getSuccessRate() {
        if (totalRecords == 0) return 0.0;
        return (double) successCount / totalRecords * 100;
    }
    
    /** 是否有失败记录 */
    public boolean hasFailures() {
        return !failedRecords.isEmpty();
    }

    /**
     * 失败记录详情
     */
    @Getter
    public static class FailedRecord {
        /** 行号（Excel中的行号） */
        private final int rowNumber;
        /** 原始数据（可选） */
        private final Object originalData;
        /** 错误消息 */
        private final String errorMessage;
        /** 错误类型 */
        private final ErrorType errorType;
        /** 字段名（如果是字段级别的错误） */
        private final String fieldName;
        
        public FailedRecord(int rowNumber, String errorMessage) {
            this(rowNumber, null, errorMessage, ErrorType.UNKNOWN, null);
        }
        
        public FailedRecord(int rowNumber, String errorMessage, ErrorType errorType) {
            this(rowNumber, null, errorMessage, errorType, null);
        }
        
        public FailedRecord(int rowNumber, Object originalData, String errorMessage, 
                           ErrorType errorType, String fieldName) {
            this.rowNumber = rowNumber;
            this.originalData = originalData;
            this.errorMessage = errorMessage;
            this.errorType = errorType;
            this.fieldName = fieldName;
        }
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Row ").append(rowNumber).append(": ");
            if (fieldName != null) {
                sb.append("[").append(fieldName).append("] ");
            }
            sb.append(errorMessage).append(" (").append(errorType).append(")");
            return sb.toString();
        }
    }
    
    /** 错误类型枚举 */
    public enum ErrorType {
        VALIDATION_ERROR,      // 数据验证错误
        DUPLICATE_ERROR,       // 重复数据错误
        FORMAT_ERROR,          // 数据格式错误
        REQUIRED_FIELD_MISSING,// 必填字段缺失
        DATABASE_ERROR,        // 数据库错误
        BUSINESS_RULE_ERROR,   // 业务规则错误
        UNKNOWN                // 未知错误
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("BatchImportException: ").append(getMessage());
        sb.append("\n  Operation ID: ").append(operationId);
        sb.append("\n  Total: ").append(totalRecords);
        sb.append(", Success: ").append(successCount);
        sb.append(", Failures: ").append(failureCount);
        sb.append(String.format(", Rate: %.2f%%", getSuccessRate()));
        return sb.toString();
    }
}
