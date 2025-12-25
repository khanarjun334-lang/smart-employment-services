package com.niit.hht.modules.assessment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("assessment_result")
public class AssessmentResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long questionnaireId;

    private String answers;

    private BigDecimal totalScore;

    private String dimensionScores;

    private String resultType;

    private String resultContent;

    private String careerSuggestion;

    private Integer completeTime;

    private LocalDateTime createTime;
}
