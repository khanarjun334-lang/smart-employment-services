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

    // 个人信息字段
    private String avatar;  // 头像
    private String realName;  // 姓名
    private String email;  // 邮箱
    private String phone;  // 电话
    private String expectedPosition;  // 期望职位
    private String expectedSalary;  // 期望薪资
    private String expectedCity;  // 期望城市
    private String address;  // 现居地址
    private Integer hideAvatar;  // 是否隐藏头像
    private String summary;  // 自我评价

    // 扩展字段 - 简历附属信息
    private List<ResumeWorkExpDTO> workExperiences;  // 工作经历
    private List<ResumeEducationDTO> educations;  // 教育经历
    private List<ResumeProjectDTO> projects;  // 项目经历
    private List<ResumeSkillDTO> skills;  // 技能特长
}
