package com.niit.hht.modules.assessment.dto;

import lombok.Data;

import java.util.List;

/**
 * 测评题目DTO
 */
@Data
public class AssessmentQuestionDTO {

    private Long id;

    /**
     * 问卷ID
     */
    private Long questionnaireId;

    /**
     * 题目内容
     */
    private String questionContent;

    /**
     * 题目类型：1-单选 2-多选 3-量表
     */
    private Integer questionType;

    /**
     * 选项列表（JSON解析后）
     */
    private List<OptionItem> optionList;

    /**
     * 原始选项JSON
     */
    private String options;

    /**
     * 计分规则JSON
     */
    private String scoreRule;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 选项项
     */
    @Data
    public static class OptionItem {
        private String key;      // 选项标识 A/B/C/D
        private String value;    // 选项内容
        private Integer score;   // 选项分数（可选）
    }
}
