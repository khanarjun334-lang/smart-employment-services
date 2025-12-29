package com.niit.hht.modules.seeker.dto;

import lombok.Data;
import java.util.List;

/**
 * PDF简历解析结果DTO
 */
@Data
public class ParsedResumeDTO {
    
    /** 姓名 */
    private String realName;
    
    /** 电话 */
    private String phone;
    
    /** 邮箱 */
    private String email;
    
    /** 期望职位 */
    private String expectedPosition;
    
    /** 期望薪资 */
    private String expectedSalary;
    
    /** 期望城市 */
    private String expectedCity;
    
    /** 自我评价 */
    private String summary;
    
    /** 教育背景列表 */
    private List<ResumeEducationDTO> educations;
    
    /** 工作经历列表 */
    private List<ResumeWorkExpDTO> workExperiences;
    
    /** 项目经历列表 */
    private List<ResumeProjectDTO> projects;
    
    /** 技能列表 */
    private List<ResumeSkillDTO> skills;
    
    /** 原始提取文本（用于调试和用户参考） */
    private String rawText;
}
