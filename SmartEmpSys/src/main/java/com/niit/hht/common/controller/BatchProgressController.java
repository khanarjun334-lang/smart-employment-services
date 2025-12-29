package com.niit.hht.common.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.service.ProgressTracker;
import com.niit.hht.common.service.dto.ProgressInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 批量操作进度查询接口
 * 
 * Requirements: 5.2
 */
@Slf4j
@RestController
@RequestMapping("/api/batch")
@Api(tags = "批量操作进度")
public class BatchProgressController {

    private final ProgressTracker progressTracker;

    @Autowired
    public BatchProgressController(ProgressTracker progressTracker) {
        this.progressTracker = progressTracker;
    }

    /**
     * 查询批量操作进度
     * @param taskId 任务ID
     * @return 进度信息
     */
    @GetMapping("/progress/{taskId}")
    @ApiOperation("查询批量操作进度")
    public Result<ProgressInfo> getProgress(
            @ApiParam(value = "任务ID", required = true) 
            @PathVariable String taskId) {
        
        if (taskId == null || taskId.trim().isEmpty()) {
            return Result.failure("任务ID不能为空");
        }
        
        ProgressInfo progress = progressTracker.getProgress(taskId);
        
        if (progress == null) {
            return Result.failure("任务不存在或已过期");
        }
        
        return Result.success(progress);
    }

    /**
     * 检查任务是否存在
     * @param taskId 任务ID
     * @return 是否存在
     */
    @GetMapping("/progress/{taskId}/exists")
    @ApiOperation("检查任务是否存在")
    public Result<Boolean> taskExists(
            @ApiParam(value = "任务ID", required = true) 
            @PathVariable String taskId) {
        
        if (taskId == null || taskId.trim().isEmpty()) {
            return Result.failure("任务ID不能为空");
        }
        
        boolean exists = progressTracker.taskExists(taskId);
        return Result.success(exists);
    }
}
