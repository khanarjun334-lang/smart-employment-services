package com.niit.hht.modules.assessment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 测评结果DTO
 */
@Data
public class AssessmentResultDTO {

    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 问卷ID
     */
    private Long questionnaireId;

    /**
     * 问卷标题
     */
    private String questionnaireTitle;

    /**
     * 问卷类型
     */
    private Integer questionnaireType;

    /**
     * 答案JSON
     */
    private String answers;

    /**
     * 总分
     */
    private BigDecimal totalScore;

    /**
     * 维度得分（JSON解析后）
     */
    private Map<String, BigDecimal> dimensionScoreMap;

    /**
     * 维度得分JSON
     */
    private String dimensionScores;

    /**
     * 结果类型（如MBTI类型：INTJ）
     */
    private String resultType;

    /**
     * 结果描述
     */
    private String resultContent;

    /**
     * 职业建议
     */
    private String careerSuggestion;

    /**
     * 完成时间（秒）
     */
    private Integer completeTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
