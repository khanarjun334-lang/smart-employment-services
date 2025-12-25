package com.niit.hht.modules.assessment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("assessment_question")
public class AssessmentQuestion {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long questionnaireId;

    private String questionContent;

    private Integer questionType;

    private String options;

    private String scoreRule;

    private Integer sortOrder;
}
