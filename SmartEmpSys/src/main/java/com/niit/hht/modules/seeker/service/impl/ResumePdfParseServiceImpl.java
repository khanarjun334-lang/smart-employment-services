package com.niit.hht.modules.seeker.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.hht.common.service.DeepSeekService;
import com.niit.hht.modules.seeker.dto.*;
import com.niit.hht.modules.seeker.service.ResumePdfParseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PDF简历解析服务实现 - 使用DeepSeek AI
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumePdfParseServiceImpl implements ResumePdfParseService {

    private final DeepSeekService deepSeekService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private static final String SYSTEM_PROMPT = 
        "你是一个专业的简历解析助手。请从用户提供的简历文本中提取结构化信息，并以JSON格式返回。\n\n" +
        "请严格按照以下JSON格式返回，不要添加任何其他内容:\n" +
        "{\n" +
        "    \"realName\": \"姓名\",\n" +
        "    \"phone\": \"手机号码\",\n" +
        "    \"email\": \"邮箱地址\",\n" +
        "    \"expectedPosition\": \"期望职位\",\n" +
        "    \"expectedSalary\": \"期望薪资\",\n" +
        "    \"expectedCity\": \"期望城市\",\n" +
        "    \"summary\": \"自我评价/个人简介的完整内容\",\n" +
        "    \"educations\": [\n" +
        "        {\n" +
        "            \"schoolName\": \"学校名称\",\n" +
        "            \"major\": \"专业\",\n" +
        "            \"degree\": \"学历(大专/本科/硕士/博士)\",\n" +
        "            \"startDate\": \"开始时间(格式:2020-09)\",\n" +
        "            \"endDate\": \"结束时间(格式:2024-06)\"\n" +
        "        }\n" +
        "    ],\n" +
        "    \"workExperiences\": [\n" +
        "        {\n" +
        "            \"companyName\": \"公司名称\",\n" +
        "            \"position\": \"职位\",\n" +
        "            \"startDate\": \"开始时间(格式:2020-09)\",\n" +
        "            \"endDate\": \"结束时间(格式:2024-06，如果是至今则为null)\",\n" +
        "            \"isCurrent\": 0,\n" +
        "            \"description\": \"工作描述\"\n" +
        "        }\n" +
        "    ],\n" +
        "    \"projects\": [\n" +
        "        {\n" +
        "            \"projectName\": \"项目名称\",\n" +
        "            \"role\": \"担任角色\",\n" +
        "            \"startDate\": \"开始时间(格式:2020-09)\",\n" +
        "            \"endDate\": \"结束时间(格式:2024-06)\",\n" +
        "            \"description\": \"项目描述，包括项目简介、技术栈、主要职责和亮点\"\n" +
        "        }\n" +
        "    ],\n" +
        "    \"skills\": [\n" +
        "        {\n" +
        "            \"skillName\": \"技能名称\",\n" +
        "            \"level\": \"熟练程度(了解/熟悉/熟练/精通)\",\n" +
        "            \"description\": \"技能描述(重要！必须填写)，从简历中提取该技能的使用经验、应用场景、掌握程度说明等\"\n" +
        "        }\n" +
        "    ]\n" +
        "}\n\n" +
        "注意事项:\n" +
        "1. 如果某个字段在简历中找不到，设为null或空字符串\n" +
        "2. 日期格式统一为 YYYY-MM\n" +
        "3. 项目描述要完整，包含项目简介、使用的技术栈、主要职责\n" +
        "4. 【重要】技能描述必须填写！从简历的技能特长、项目经历、工作经历中提取该技能的使用经验和应用场景。如果简历中有\"熟练使用XXX进行YYY\"这样的描述，请提取到对应技能的description字段\n" +
        "5. 只返回JSON，不要有任何解释文字";

    @Override
    public ParsedResumeDTO parsePdfResume(MultipartFile file) {
        try {
            // 1. 提取PDF文本
            String text = extractTextFromPdf(file);
            
            if (text == null || text.trim().length() < 50) {
                throw new RuntimeException("暂不支持扫描件格式的PDF，请上传文字版PDF");
            }
            
            // 2. 调用AI解析
            String aiResponse = deepSeekService.chat(SYSTEM_PROMPT, "请解析以下简历内容:\n\n" + text);
            
            if (aiResponse == null || aiResponse.isEmpty()) {
                throw new RuntimeException("AI解析失败，请重试");
            }
            
            // 3. 解析AI返回的JSON
            ParsedResumeDTO dto = parseAiResponse(aiResponse);
            dto.setRawText(text);
            
            return dto;
            
        } catch (IOException e) {
            log.error("PDF解析失败", e);
            throw new RuntimeException("PDF文件无法解析，请检查文件是否损坏");
        }
    }
    
    /**
     * 从PDF提取文本
     */
    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        }
    }
    
    /**
     * 解析AI返回的JSON
     */
    @SuppressWarnings("unchecked")
    private ParsedResumeDTO parseAiResponse(String response) {
        try {
            // 提取JSON部分（AI可能返回带有markdown代码块的内容）
            String json = response;
            if (response.contains("```json")) {
                json = response.substring(response.indexOf("```json") + 7);
                json = json.substring(0, json.indexOf("```"));
            } else if (response.contains("```")) {
                json = response.substring(response.indexOf("```") + 3);
                json = json.substring(0, json.indexOf("```"));
            }
            json = json.trim();
            
            Map<String, Object> data = objectMapper.readValue(json, Map.class);
            
            ParsedResumeDTO dto = new ParsedResumeDTO();
            dto.setRealName(getString(data, "realName"));
            dto.setPhone(getString(data, "phone"));
            dto.setEmail(getString(data, "email"));
            dto.setExpectedPosition(getString(data, "expectedPosition"));
            dto.setExpectedSalary(getString(data, "expectedSalary"));
            dto.setExpectedCity(getString(data, "expectedCity"));
            dto.setSummary(getString(data, "summary"));
            
            // 解析教育背景
            List<Map<String, Object>> eduList = (List<Map<String, Object>>) data.get("educations");
            if (eduList != null) {
                List<ResumeEducationDTO> educations = new ArrayList<>();
                for (Map<String, Object> edu : eduList) {
                    ResumeEducationDTO e = new ResumeEducationDTO();
                    e.setSchoolName(getString(edu, "schoolName"));
                    e.setMajor(getString(edu, "major"));
                    e.setDegree(getString(edu, "degree"));
                    e.setStartDate(parseDate(getString(edu, "startDate")));
                    e.setEndDate(parseDate(getString(edu, "endDate")));
                    educations.add(e);
                }
                dto.setEducations(educations);
            }
            
            // 解析工作经历
            List<Map<String, Object>> workList = (List<Map<String, Object>>) data.get("workExperiences");
            if (workList != null) {
                List<ResumeWorkExpDTO> works = new ArrayList<>();
                for (Map<String, Object> work : workList) {
                    ResumeWorkExpDTO w = new ResumeWorkExpDTO();
                    w.setCompanyName(getString(work, "companyName"));
                    w.setPosition(getString(work, "position"));
                    w.setStartDate(parseDate(getString(work, "startDate")));
                    w.setEndDate(parseDate(getString(work, "endDate")));
                    w.setIsCurrent(getInt(work, "isCurrent"));
                    w.setDescription(getString(work, "description"));
                    works.add(w);
                }
                dto.setWorkExperiences(works);
            }
            
            // 解析项目经历
            List<Map<String, Object>> projList = (List<Map<String, Object>>) data.get("projects");
            if (projList != null) {
                List<ResumeProjectDTO> projects = new ArrayList<>();
                for (Map<String, Object> proj : projList) {
                    ResumeProjectDTO p = new ResumeProjectDTO();
                    p.setProjectName(getString(proj, "projectName"));
                    p.setRole(getString(proj, "role"));
                    p.setStartDate(parseDate(getString(proj, "startDate")));
                    p.setEndDate(parseDate(getString(proj, "endDate")));
                    p.setDescription(getString(proj, "description"));
                    projects.add(p);
                }
                dto.setProjects(projects);
            }
            
            // 解析技能
            List<Map<String, Object>> skillList = (List<Map<String, Object>>) data.get("skills");
            if (skillList != null) {
                List<ResumeSkillDTO> skills = new ArrayList<>();
                for (Map<String, Object> skill : skillList) {
                    ResumeSkillDTO s = new ResumeSkillDTO();
                    s.setSkillName(getString(skill, "skillName"));
                    s.setLevel(getString(skill, "level"));
                    String desc = getString(skill, "description");
                    s.setDescription(desc);
                    log.info("解析技能: {} - {} - 描述: {}", s.getSkillName(), s.getLevel(), desc);
                    skills.add(s);
                }
                dto.setSkills(skills);
            }
            
            return dto;
            
        } catch (Exception e) {
            log.error("解析AI响应失败: {}", response, e);
            throw new RuntimeException("解析AI响应失败，请重试");
        }
    }
    
    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
    
    private Integer getInt(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return 0;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (Exception e) {
            return 0;
        }
    }
    
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty() || "null".equals(dateStr)) {
            return null;
        }
        try {
            // 支持 YYYY-MM 格式
            if (dateStr.matches("\\d{4}-\\d{2}")) {
                return LocalDate.parse(dateStr + "-01");
            }
            // 支持 YYYY-MM-DD 格式
            if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(dateStr);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
