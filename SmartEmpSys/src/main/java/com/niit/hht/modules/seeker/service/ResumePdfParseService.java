package com.niit.hht.modules.seeker.service;

import com.niit.hht.modules.seeker.dto.ParsedResumeDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * PDF简历解析服务接口
 */
public interface ResumePdfParseService {
    
    /**
     * 解析PDF简历文件
     * @param file PDF文件
     * @return 解析后的简历数据
     * @throws RuntimeException 解析失败时抛出异常
     */
    ParsedResumeDTO parsePdfResume(MultipartFile file);
}
