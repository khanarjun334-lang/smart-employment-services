package com.niit.hht.common.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUploadUtils {

    @Value("${file.upload-path}")
    private String uploadPath;
    
    private Path absoluteUploadPath;
    
    @PostConstruct
    public void init() {
        // 将相对路径转换为绝对路径
        try {
            // 获取项目根目录的绝对路径
            Path currentPath = Paths.get("").toAbsolutePath();
            absoluteUploadPath = currentPath.resolve(uploadPath.replace("./", "")).normalize();
            
            // 确保目录存在
            if (!Files.exists(absoluteUploadPath)) {
                Files.createDirectories(absoluteUploadPath);
            }
            
            System.out.println("文件上传目录: " + absoluteUploadPath.toString());
        } catch (IOException e) {
            throw new RuntimeException("创建上传目录失败", e);
        }
    }

    /**
     * 上传文件
     * @param file 文件
     * @return 文件访问路径
     */
    public String upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 确保上传目录存在
        if (!Files.exists(absoluteUploadPath)) {
            Files.createDirectories(absoluteUploadPath);
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 生成唯一文件名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + extension;

        // 保存文件
        Path destPath = absoluteUploadPath.resolve(filename);
        file.transferTo(destPath.toFile());

        // 返回访问路径
        return "/uploads/" + filename;
    }

    /**
     * 删除文件
     */
    public boolean delete(String filePath) {
        if (filePath == null || !filePath.startsWith("/uploads/")) {
            return false;
        }
        
        String filename = filePath.substring("/uploads/".length());
        Path file = absoluteUploadPath.resolve(filename);
        
        try {
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }
}
