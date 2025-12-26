package com.niit.hht.modules.assessment.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 测评问卷DTO
 */
@Data
public class AssessmentQuestionnaireDTO {

    private Long id;

    /**
     * 问卷标题
     */
    private String title;

    /**
     * 问卷描述
     */
    private String description;

    /**
     * 问卷类型：1-职业兴趣 2-性格测试 3-能力评估
     */
    private Integer type;

    /**
     * 题目数量
     */
    private Integer questionCount;

    /**
     * 时间限制（分钟）
     */
    private Integer timeLimit;

    /**
     * 状态：0-禁用 1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 题目列表（获取详情时填充）
     */
    private List<AssessmentQuestionDTO> questions;
}
