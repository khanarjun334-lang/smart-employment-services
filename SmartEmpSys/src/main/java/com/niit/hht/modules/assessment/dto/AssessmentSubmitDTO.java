package com.niit.hht.modules.assessment.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 测评提交DTO
 */
@Data
public class AssessmentSubmitDTO {

    /**
     * 问卷ID
     */
    @NotNull(message = "问卷ID不能为空")
    private Long questionnaireId;

    /**
     * 答案列表
     */
    @NotEmpty(message = "答案不能为空")
    private List<AnswerItem> answers;

    /**
     * 完成时间（秒）
     */
    private Integer completeTime;

    /**
     * 答案项
     */
    @Data
    public static class AnswerItem {
        /**
         * 题目ID
         */
        @NotNull(message = "题目ID不能为空")
        private Long questionId;

        /**
         * 答案（选项如A/B/C/D，或多选如A,B,C）
         */
        @NotNull(message = "答案不能为空")
        private String answer;
    }
}
