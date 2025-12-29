package com.niit.hht.common.service.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 进度信息
 */
@Data
public class ProgressInfo {
    /** 任务ID */
    private String taskId;
    
    /** 操作类型 */
    private String operationType;
    
    /** 状态：PENDING, RUNNING, COMPLETED, FAILED */
    private String status;
    
    /** 总数量 */
    private int totalCount;
    
    /** 已处理数量 */
    private int processedCount;
    
    /** 成功数量 */
    private int successCount;
    
    /** 失败数量 */
    private int failCount;
    
    /** 进度百分比 */
    private int percentage;
    
    /** 预计剩余时间（秒） */
    private long estimatedRemainingSeconds;
    
    /** 开始时间 */
    private LocalDateTime startTime;
    
    /** 完成时间 */
    private LocalDateTime endTime;
    
    /** 失败原因列表 */
    private List<String> failReasons = new ArrayList<>();

    /** 下载链接（用于导出任务） */
    private String downloadUrl;

    /** 文件名（用于导出任务） */
    private String fileName;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
}
