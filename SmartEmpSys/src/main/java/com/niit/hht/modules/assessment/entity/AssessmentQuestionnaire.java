package com.niit.hht.modules.assessment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("assessment_questionnaire")
public class AssessmentQuestionnaire {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private Integer type;

    private Integer questionCount;

    private Integer timeLimit;

    private Integer status;

    private LocalDateTime createTime;
}
