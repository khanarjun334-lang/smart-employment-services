package com.niit.hht.modules.system.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.FileUploadUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用文件上传控制器
 */
@Api(tags = "文件上传")
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FileController {

    private final FileUploadUtils fileUploadUtils;

    /**
     * 通用文件上传接口
     */
    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.failure("请选择要上传的文件");
            }
            
            // 检查文件类型
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.failure("文件名不能为空");
            }
            
            // 上传文件
            String url = fileUploadUtils.upload(file);
            
            Map<String, String> data = new HashMap<>();
            data.put("url", url);
            data.put("name", originalFilename);
            
            log.info("文件上传成功: {}", url);
            return Result.success(data);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.failure("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 图片上传接口（带类型校验）
     */
    @ApiOperation("上传图片")
    @PostMapping("/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.failure("请选择要上传的图片");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.failure("只能上传图片文件");
            }
            
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.failure("文件名不能为空");
            }
            
            // 检查文件大小 (最大 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.failure("图片大小不能超过5MB");
            }
            
            // 上传文件
            String url = fileUploadUtils.upload(file);
            
            Map<String, String> data = new HashMap<>();
            data.put("url", url);
            data.put("name", originalFilename);
            
            log.info("图片上传成功: {}", url);
            return Result.success(data);
        } catch (Exception e) {
            log.error("图片上传失败", e);
            return Result.failure("图片上传失败: " + e.getMessage());
        }
    }
}
