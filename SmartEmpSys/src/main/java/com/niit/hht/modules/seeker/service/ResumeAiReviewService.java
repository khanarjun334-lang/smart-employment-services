package com.niit.hht.modules.seeker.service;

import com.niit.hht.modules.seeker.dto.ResumeDTO;

/**
 * AI简历点评服务接口
 */
public interface ResumeAiReviewService {
    
    /**
     * AI点评简历
     * @param resumeDTO 简历数据
     * @return 点评结果（Markdown格式）
     */
    String reviewResume(ResumeDTO resumeDTO);
}
