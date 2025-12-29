package com.niit.hht.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 批量操作日志实体
 * 记录所有批量操作的执行信息，包括操作类型、数据量、耗时、成功数、失败数
 * 
 * @see com.niit.hht.common.service.BatchOperationLogService
 */
@Data
@TableName("batch_operation_log")
public class BatchOperationLog {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID（UUID）
     */
    private String taskId;

    /**
     * 操作类型：INSERT, UPDATE, DELETE, IMPORT, EXPORT
     */
    private String operationType;

    /**
     * 操作目标表名
     */
    private String tableName;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 总数据量
     */
    private Integer totalCount;

    /**
     * 成功数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer failCount;

    /**
     * 耗时（毫秒）
     */
    private Long costTime;

    /**
     * 操作状态：SUCCESS, PARTIAL_SUCCESS, FAILED, TIMEOUT
     */
    private String status;

    /**
     * 失败原因摘要（最多500字符）
     */
    private String failReason;

    /**
     * 操作用户ID
     */
    private Long operatorId;

    /**
     * 操作用户名
     */
    private String operatorName;

    /**
     * 操作IP地址
     */
    private String operatorIp;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 操作类型枚举
     */
    public enum OperationType {
        INSERT("INSERT", "批量插入"),
        UPDATE("UPDATE", "批量更新"),
        DELETE("DELETE", "批量删除"),
        IMPORT("IMPORT", "批量导入"),
        EXPORT("EXPORT", "批量导出");

        private final String code;
        private final String desc;

        OperationType(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public String getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 操作状态枚举
     */
    public enum OperationStatus {
        SUCCESS("SUCCESS", "成功"),
        PARTIAL_SUCCESS("PARTIAL_SUCCESS", "部分成功"),
        FAILED("FAILED", "失败"),
        TIMEOUT("TIMEOUT", "超时");

        private final String code;
        private final String desc;

        OperationStatus(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public String getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }
}
