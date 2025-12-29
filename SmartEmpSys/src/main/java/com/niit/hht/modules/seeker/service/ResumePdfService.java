package com.niit.hht.modules.seeker.service;

import com.niit.hht.modules.seeker.dto.ResumeDTO;

/**
 * 简历PDF生成服务接口
 */
public interface ResumePdfService {
    
    /**
     * 生成简历PDF
     * @param resumeDTO 简历数据
     * @return PDF字节数组
     */
    byte[] generatePdf(ResumeDTO resumeDTO);
    
    /**
     * 根据简历ID生成PDF
     * @param resumeId 简历ID
     * @param userId 用户ID（用于权限验证）
     * @return PDF字节数组
     */
    byte[] generatePdfById(Long resumeId, Long userId);
}
