package com.niit.hht.modules.seeker.dto;

import lombok.Data;

/**
 * 技能特长DTO
 */
@Data
public class ResumeSkillDTO {

    private Long id;

    private Long resumeId;

    private String skillName;

    private Integer proficiency;  // 熟练度:1-了解,2-熟悉,3-精通

    private String level;  // 熟练程度文字：了解/熟悉/熟练/精通

    private String description;  // 技能描述

    private Integer sortOrder;
}
