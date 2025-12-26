package com.niit.hht.modules.assessment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.assessment.dto.AssessmentResultDTO;
import com.niit.hht.modules.assessment.dto.AssessmentSubmitDTO;
import com.niit.hht.modules.assessment.entity.AssessmentResult;

public interface AssessmentResultService extends IService<AssessmentResult> {

    /**
     * 提交测评并计算结果
     */
    AssessmentResultDTO submitAssessment(AssessmentSubmitDTO submitDTO, Long userId);

    /**
     * 获取用户测评历史
     */
    IPage<AssessmentResultDTO> getUserResults(Long userId, Integer page, Integer size);

    /**
     * 获取测评结果详情
     */
    AssessmentResultDTO getResultDetail(Long resultId, Long userId);
}
