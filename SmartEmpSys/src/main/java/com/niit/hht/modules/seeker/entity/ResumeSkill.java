package com.niit.hht.modules.seeker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("resume_skill")
public class ResumeSkill {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resumeId;

    private String skillName;

    private Integer proficiency;

    private String level;  // 熟练程度文字

    private String description;  // 技能描述

    private Integer sortOrder;
}
