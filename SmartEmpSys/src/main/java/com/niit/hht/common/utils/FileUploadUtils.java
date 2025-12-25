package com.niit.hht.common.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUploadUtils {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     * @param file 文件
     * @return 文件访问路径
     */
    public String upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 创建上传目录
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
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
        File dest = new File(uploadDir, filename);
        file.transferTo(dest);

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
        File file = new File(uploadPath, filename);
        
        return file.exists() && file.delete();
    }
}
