package com.niit.hht.common.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.service.BatchExportService;
import com.niit.hht.common.service.ProgressTracker;
import com.niit.hht.common.service.dto.ProgressInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 批量导出接口
 * 提供导出状态查询和文件下载功能
 * 
 * Requirements: 7.3
 */
@Slf4j
@RestController
@RequestMapping("/api/batch/export")
@Api(tags = "批量导出")
public class BatchExportController {

    private final BatchExportService batchExportService;
    private final ProgressTracker progressTracker;

    @Autowired
    public BatchExportController(BatchExportService batchExportService, 
                                  ProgressTracker progressTracker) {
        this.batchExportService = batchExportService;
        this.progressTracker = progressTracker;
    }

    /**
     * 查询导出任务状态
     * @param taskId 任务ID
     * @return 导出状态信息
     */
    @GetMapping("/status/{taskId}")
    @ApiOperation("查询导出任务状态")
    public Result<Map<String, Object>> getExportStatus(
            @ApiParam(value = "任务ID", required = true) 
            @PathVariable String taskId) {
        
        if (taskId == null || taskId.trim().isEmpty()) {
            return Result.failure("任务ID不能为空");
        }
        
        ProgressInfo progress = progressTracker.getProgress(taskId);
        
        if (progress == null) {
            return Result.failure("任务不存在或已过期");
        }
        
        Map<String, Object> statusInfo = new HashMap<>();
        statusInfo.put("taskId", progress.getTaskId());
        statusInfo.put("status", progress.getStatus());
        statusInfo.put("percentage", progress.getPercentage());
        statusInfo.put("processedCount", progress.getProcessedCount());
        statusInfo.put("totalCount", progress.getTotalCount());
        statusInfo.put("estimatedRemainingSeconds", progress.getEstimatedRemainingSeconds());
        
        // 如果已完成，添加下载链接
        if (ProgressInfo.STATUS_COMPLETED.equals(progress.getStatus())) {
            statusInfo.put("downloadUrl", progress.getDownloadUrl());
            statusInfo.put("fileName", progress.getFileName());
        }
        
        // 如果失败，添加失败原因
        if (ProgressInfo.STATUS_FAILED.equals(progress.getStatus())) {
            statusInfo.put("failReasons", progress.getFailReasons());
        }
        
        return Result.success(statusInfo);
    }


    /**
     * 下载导出文件（通过任务ID）
     * @param taskId 任务ID
     * @return 文件下载响应
     */
    @GetMapping("/download/{taskId}")
    @ApiOperation("下载导出文件（通过任务ID）")
    public ResponseEntity<Resource> downloadByTaskId(
            @ApiParam(value = "任务ID", required = true) 
            @PathVariable String taskId) {
        
        if (taskId == null || taskId.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        // 检查任务状态
        ProgressInfo progress = progressTracker.getProgress(taskId);
        if (progress == null) {
            log.warn("Export task not found: {}", taskId);
            return ResponseEntity.notFound().build();
        }
        
        if (!ProgressInfo.STATUS_COMPLETED.equals(progress.getStatus())) {
            log.warn("Export task not completed: {}, status: {}", taskId, progress.getStatus());
            return ResponseEntity.badRequest().build();
        }
        
        // 获取文件
        File file = batchExportService.getExportFile(taskId);
        if (file == null || !file.exists()) {
            log.warn("Export file not found for task: {}", taskId);
            return ResponseEntity.notFound().build();
        }
        
        return createFileDownloadResponse(file, progress.getFileName());
    }

    /**
     * 下载导出文件（通过文件名）
     * @param fileName 文件名
     * @return 文件下载响应
     */
    @GetMapping("/download/file/{fileName}")
    @ApiOperation("下载导出文件（通过文件名）")
    public ResponseEntity<Resource> downloadByFileName(
            @ApiParam(value = "文件名", required = true) 
            @PathVariable String fileName) {
        
        if (fileName == null || fileName.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        // 获取文件
        File file = batchExportService.getExportFileByName(fileName);
        if (file == null || !file.exists()) {
            log.warn("Export file not found: {}", fileName);
            return ResponseEntity.notFound().build();
        }
        
        return createFileDownloadResponse(file, fileName);
    }

    /**
     * 创建文件下载响应
     */
    private ResponseEntity<Resource> createFileDownloadResponse(File file, String fileName) {
        try {
            Resource resource = new FileSystemResource(file);
            
            // 编码文件名以支持中文
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString())
                    .replace("+", "%20");
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName)
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.length()))
                    .body(resource);
        } catch (Exception e) {
            log.error("Failed to create download response for file: {}", fileName, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 手动清理过期导出文件
     * @return 清理结果
     */
    @PostMapping("/cleanup")
    @ApiOperation("手动清理过期导出文件")
    public Result<Map<String, Object>> cleanupExpiredFiles() {
        int deletedCount = batchExportService.cleanupExpiredFilesManually();
        
        Map<String, Object> result = new HashMap<>();
        result.put("deletedCount", deletedCount);
        result.put("message", "清理完成，删除了 " + deletedCount + " 个过期文件");
        
        return Result.success(result);
    }

    /**
     * 获取导出配置信息
     * @return 配置信息
     */
    @GetMapping("/config")
    @ApiOperation("获取导出配置信息")
    public Result<Map<String, Object>> getExportConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("asyncExportThreshold", batchExportService.getAsyncExportThreshold());
        
        return Result.success(config);
    }
}
