package com.niit.hht.modules.seeker.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 简历DTO
 */
@Data
public class ResumeDTO {

    private Long id;

    private Long userId;

    @NotBlank(message = "简历名称不能为空")
    private String resumeName;

    private Long templateId;

    private Integer isDefault;  // 是否默认简历

    private Integer isPublic;  // 是否公开

    private Integer viewCount;

    private Integer downloadCount;

    private Integer completeness;  // 完整度百分比

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // 扩展字段 - 简历附属信息
    private List<ResumeWorkExpDTO> workExperiences;  // 工作经历
    private List<ResumeEducationDTO> educations;  // 教育经历
    private List<ResumeProjectDTO> projects;  // 项目经历
    private List<ResumeSkillDTO> skills;  // 技能特长
}
