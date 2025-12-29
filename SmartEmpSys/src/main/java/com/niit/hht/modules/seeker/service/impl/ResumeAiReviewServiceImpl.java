package com.niit.hht.modules.seeker.service.impl;

import com.niit.hht.common.service.DeepSeekService;
import com.niit.hht.modules.seeker.dto.ResumeDTO;
import com.niit.hht.modules.seeker.service.ResumeAiReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * AI简历点评服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeAiReviewServiceImpl implements ResumeAiReviewService {

    private final DeepSeekService deepSeekService;
    
    private static final String SYSTEM_PROMPT = 
        "你是一位资深的HR和职业规划专家，拥有10年以上的招聘经验。请对用户提供的简历进行专业、全面的点评。\n\n" +
        "点评要求：\n" +
        "1. 从HR的视角分析简历的优缺点\n" +
        "2. 给出具体、可操作的改进建议\n" +
        "3. 语气友好、鼓励，但也要指出问题\n" +
        "4. 使用Markdown格式输出，结构清晰\n\n" +
        "请按以下结构输出点评：\n\n" +
        "## 总体评分\n" +
        "给出1-100分的评分，并简要说明理由\n\n" +
        "## 亮点\n" +
        "列出简历中做得好的地方（3-5点）\n\n" +
        "## 待改进\n" +
        "列出需要改进的地方（3-5点），每点都要给出具体建议\n\n" +
        "## 各模块点评\n\n" +
        "### 基本信息\n" +
        "点评联系方式、期望职位等是否完整合理\n\n" +
        "### 自我评价\n" +
        "点评自我评价的质量，是否突出个人特色\n\n" +
        "### 教育背景\n" +
        "点评教育信息的呈现方式\n\n" +
        "### 工作经历\n" +
        "点评工作经历的描述是否使用STAR法则，是否量化成果\n\n" +
        "### 项目经历\n" +
        "点评项目描述是否清晰，技术栈是否明确\n\n" +
        "### 技能特长\n" +
        "点评技能列表是否与目标职位匹配\n\n" +
        "## 优化建议\n" +
        "给出3-5条最重要的优化建议，帮助求职者提升简历竞争力\n\n" +
        "## 求职建议\n" +
        "根据简历内容，给出针对性的求职方向建议";

    @Override
    public String reviewResume(ResumeDTO dto) {
        // 构建简历文本
        StringBuilder resumeText = new StringBuilder();
        
        // 基本信息
        resumeText.append("【基本信息】\n");
        if (dto.getRealName() != null) resumeText.append("姓名: ").append(dto.getRealName()).append("\n");
        if (dto.getPhone() != null) resumeText.append("电话: ").append(dto.getPhone()).append("\n");
        if (dto.getEmail() != null) resumeText.append("邮箱: ").append(dto.getEmail()).append("\n");
        if (dto.getExpectedPosition() != null) resumeText.append("期望职位: ").append(dto.getExpectedPosition()).append("\n");
        if (dto.getExpectedSalary() != null) resumeText.append("期望薪资: ").append(dto.getExpectedSalary()).append("\n");
        if (dto.getExpectedCity() != null) resumeText.append("期望城市: ").append(dto.getExpectedCity()).append("\n");
        
        // 自我评价
        if (dto.getSummary() != null && !dto.getSummary().isEmpty()) {
            resumeText.append("\n【自我评价】\n").append(dto.getSummary()).append("\n");
        }
        
        // 教育背景
        if (dto.getEducations() != null && !dto.getEducations().isEmpty()) {
            resumeText.append("\n【教育背景】\n");
            dto.getEducations().forEach(edu -> {
                resumeText.append("- ").append(edu.getSchoolName())
                    .append(" | ").append(edu.getMajor())
                    .append(" | ").append(edu.getDegree())
                    .append(" | ").append(formatDate(edu.getStartDate()))
                    .append(" - ").append(formatDate(edu.getEndDate()))
                    .append("\n");
            });
        }
        
        // 工作经历
        if (dto.getWorkExperiences() != null && !dto.getWorkExperiences().isEmpty()) {
            resumeText.append("\n【工作经历】\n");
            dto.getWorkExperiences().forEach(work -> {
                resumeText.append("- ").append(work.getCompanyName())
                    .append(" | ").append(work.getPosition())
                    .append(" | ").append(formatDate(work.getStartDate()))
                    .append(" - ").append(work.getIsCurrent() != null && work.getIsCurrent() == 1 ? "至今" : formatDate(work.getEndDate()))
                    .append("\n");
                if (work.getDescription() != null && !work.getDescription().isEmpty()) {
                    resumeText.append("  工作描述: ").append(work.getDescription()).append("\n");
                }
            });
        }
        
        // 项目经历
        if (dto.getProjects() != null && !dto.getProjects().isEmpty()) {
            resumeText.append("\n【项目经历】\n");
            dto.getProjects().forEach(proj -> {
                resumeText.append("- ").append(proj.getProjectName())
                    .append(" | ").append(proj.getRole())
                    .append(" | ").append(formatDate(proj.getStartDate()))
                    .append(" - ").append(formatDate(proj.getEndDate()))
                    .append("\n");
                if (proj.getDescription() != null && !proj.getDescription().isEmpty()) {
                    resumeText.append("  项目描述: ").append(proj.getDescription()).append("\n");
                }
            });
        }
        
        // 技能特长
        if (dto.getSkills() != null && !dto.getSkills().isEmpty()) {
            resumeText.append("\n【技能特长】\n");
            dto.getSkills().forEach(skill -> {
                resumeText.append("- ").append(skill.getSkillName());
                if (skill.getLevel() != null) {
                    resumeText.append(" (").append(skill.getLevel()).append(")");
                }
                resumeText.append("\n");
            });
        }
        
        // 调用AI点评
        String review = deepSeekService.chat(SYSTEM_PROMPT, "请点评以下简历:\n\n" + resumeText.toString());
        
        if (review == null || review.isEmpty()) {
            throw new RuntimeException("AI点评失败，请稍后重试");
        }
        
        return review;
    }
    
    private String formatDate(Object date) {
        if (date == null) return "";
        String dateStr = date.toString();
        if (dateStr.length() >= 7) {
            return dateStr.substring(0, 7);
        }
        return dateStr;
    }
}
