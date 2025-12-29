package com.niit.hht.common.service.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 批量操作结果
 */
@Data
public class BatchResult<T> {
    /** 任务ID */
    private String taskId;
    
    /** 成功数量 */
    private int successCount;
    
    /** 失败数量 */
    private int failCount;
    
    /** 总数量 */
    private int totalCount;
    
    /** 失败原因列表（最多50条） */
    private List<String> failReasons = new ArrayList<>();
    
    /** 无效ID列表 */
    private List<Long> invalidIds = new ArrayList<>();
    
    /** 提示信息 */
    private String message;
    
    /** 耗时（毫秒） */
    private long costTime;
    
    /** 是否成功 */
    private boolean success;

    public static <T> BatchResult<T> success(int successCount, int totalCount) {
        BatchResult<T> result = new BatchResult<>();
        result.setSuccessCount(successCount);
        result.setTotalCount(totalCount);
        result.setSuccess(true);
        return result;
    }

    public static <T> BatchResult<T> fail(String message) {
        BatchResult<T> result = new BatchResult<>();
        result.setMessage(message);
        result.setSuccess(false);
        return result;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        if (taskId != null) {
            map.put("taskId", taskId);
        }
        map.put("successCount", successCount);
        map.put("failCount", failCount);
        map.put("totalCount", totalCount);
        if (!failReasons.isEmpty()) {
            map.put("failReasons", failReasons);
        }
        if (!invalidIds.isEmpty()) {
            map.put("invalidIds", invalidIds);
        }
        if (message != null) {
            map.put("message", message);
        }
        map.put("costTime", costTime);
        map.put("success", success);
        return map;
    }
}
