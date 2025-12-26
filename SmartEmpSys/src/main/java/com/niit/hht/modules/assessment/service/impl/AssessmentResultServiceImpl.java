package com.niit.hht.modules.assessment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.modules.assessment.dto.AssessmentResultDTO;
import com.niit.hht.modules.assessment.dto.AssessmentSubmitDTO;
import com.niit.hht.modules.assessment.entity.AssessmentQuestion;
import com.niit.hht.modules.assessment.entity.AssessmentQuestionnaire;
import com.niit.hht.modules.assessment.entity.AssessmentResult;
import com.niit.hht.modules.assessment.mapper.AssessmentQuestionMapper;
import com.niit.hht.modules.assessment.mapper.AssessmentQuestionnaireMapper;
import com.niit.hht.modules.assessment.mapper.AssessmentResultMapper;
import com.niit.hht.modules.assessment.service.AssessmentResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssessmentResultServiceImpl extends ServiceImpl<AssessmentResultMapper, AssessmentResult> implements AssessmentResultService {

    private final AssessmentQuestionnaireMapper questionnaireMapper;
    private final AssessmentQuestionMapper questionMapper;
    private final ObjectMapper objectMapper;

    /**
     * 提交测评并计算结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssessmentResultDTO submitAssessment(AssessmentSubmitDTO submitDTO, Long userId) {
        // 1. 验证问卷是否存在
        AssessmentQuestionnaire questionnaire = questionnaireMapper.selectById(submitDTO.getQuestionnaireId());
        if (questionnaire == null) {
            throw new BusinessException("问卷不存在");
        }
        if (questionnaire.getStatus() != 1) {
            throw new BusinessException("问卷已禁用");
        }

        // 2. 获取问卷的所有题目
        List<AssessmentQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<AssessmentQuestion>()
                        .eq(AssessmentQuestion::getQuestionnaireId, submitDTO.getQuestionnaireId())
                        .orderByAsc(AssessmentQuestion::getSortOrder)
        );

        // 3. 计算分数
        Map<String, BigDecimal> dimensionScores = new HashMap<>();
        BigDecimal totalScore = BigDecimal.ZERO;

        for (AssessmentSubmitDTO.AnswerItem answerItem : submitDTO.getAnswers()) {
            AssessmentQuestion question = questions.stream()
                    .filter(q -> q.getId().equals(answerItem.getQuestionId()))
                    .findFirst()
                    .orElse(null);

            if (question != null && question.getScoreRule() != null) {
                try {
                    // 解析计分规则 {"A": {"score": 5, "dimension": "E"}, "B": {"score": 3, "dimension": "I"}}
                    Map<String, Map<String, Object>> scoreRule = objectMapper.readValue(
                            question.getScoreRule(),
                            new TypeReference<Map<String, Map<String, Object>>>() {}
                    );

                    Map<String, Object> answerRule = scoreRule.get(answerItem.getAnswer());
                    if (answerRule != null) {
                        // 获取分数
                        Object scoreObj = answerRule.get("score");
                        BigDecimal score = scoreObj != null ? new BigDecimal(scoreObj.toString()) : BigDecimal.ZERO;
                        totalScore = totalScore.add(score);

                        // 获取维度并累加
                        String dimension = (String) answerRule.get("dimension");
                        if (dimension != null) {
                            dimensionScores.merge(dimension, score, BigDecimal::add);
                        }
                    }
                } catch (JsonProcessingException e) {
                    // 计分规则解析失败，跳过
                }
            }
        }

        // 4. 生成结果类型和建议
        String resultType = generateResultType(dimensionScores, questionnaire.getType());
        String resultContent = generateResultContent(resultType, questionnaire.getType());
        String careerSuggestion = generateCareerSuggestion(resultType, questionnaire.getType());

        // 5. 保存结果
        AssessmentResult result = new AssessmentResult();
        result.setUserId(userId);
        result.setQuestionnaireId(submitDTO.getQuestionnaireId());
        try {
            result.setAnswers(objectMapper.writeValueAsString(submitDTO.getAnswers()));
            result.setDimensionScores(objectMapper.writeValueAsString(dimensionScores));
        } catch (JsonProcessingException e) {
            throw new BusinessException("数据序列化失败");
        }
        result.setTotalScore(totalScore);
        result.setResultType(resultType);
        result.setResultContent(resultContent);
        result.setCareerSuggestion(careerSuggestion);
        result.setCompleteTime(submitDTO.getCompleteTime());
        result.setCreateTime(LocalDateTime.now());

        this.save(result);

        // 6. 返回结果DTO
        return convertToDTO(result, questionnaire);
    }

    /**
     * 获取用户测评历史
     */
    @Override
    public IPage<AssessmentResultDTO> getUserResults(Long userId, Integer page, Integer size) {
        Page<AssessmentResult> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<AssessmentResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentResult::getUserId, userId)
                .orderByDesc(AssessmentResult::getCreateTime);

        IPage<AssessmentResult> resultPage = this.page(pageParam, wrapper);

        Page<AssessmentResultDTO> dtoPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<AssessmentResultDTO> dtoList = resultPage.getRecords().stream()
                .map(result -> {
                    AssessmentQuestionnaire questionnaire = questionnaireMapper.selectById(result.getQuestionnaireId());
                    return convertToDTO(result, questionnaire);
                })
                .collect(Collectors.toList());
        dtoPage.setRecords(dtoList);

        return dtoPage;
    }

    /**
     * 获取测评结果详情
     */
    @Override
    public AssessmentResultDTO getResultDetail(Long resultId, Long userId) {
        AssessmentResult result = this.getById(resultId);
        if (result == null) {
            throw new BusinessException("测评结果不存在");
        }
        if (!result.getUserId().equals(userId)) {
            throw new BusinessException("无权限查看");
        }

        AssessmentQuestionnaire questionnaire = questionnaireMapper.selectById(result.getQuestionnaireId());
        return convertToDTO(result, questionnaire);
    }

    /**
     * 生成结果类型
     */
    private String generateResultType(Map<String, BigDecimal> dimensionScores, Integer questionnaireType) {
        if (dimensionScores.isEmpty()) {
            return "未知";
        }

        // 根据问卷类型生成不同的结果类型
        if (questionnaireType == 2) {
            // MBTI性格测试
            StringBuilder mbti = new StringBuilder();
            mbti.append(compareDimension(dimensionScores, "E", "I"));
            mbti.append(compareDimension(dimensionScores, "S", "N"));
            mbti.append(compareDimension(dimensionScores, "T", "F"));
            mbti.append(compareDimension(dimensionScores, "J", "P"));
            return mbti.toString();
        } else if (questionnaireType == 1) {
            // 职业兴趣测试 - 返回得分最高的维度
            return dimensionScores.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("未知");
        }

        return "综合型";
    }

    /**
     * 比较两个维度的得分
     */
    private String compareDimension(Map<String, BigDecimal> scores, String dim1, String dim2) {
        BigDecimal score1 = scores.getOrDefault(dim1, BigDecimal.ZERO);
        BigDecimal score2 = scores.getOrDefault(dim2, BigDecimal.ZERO);
        return score1.compareTo(score2) >= 0 ? dim1 : dim2;
    }

    /**
     * 生成结果描述
     */
    private String generateResultContent(String resultType, Integer questionnaireType) {
        // 简化实现，实际应该从数据库或配置中获取
        if (questionnaireType == 2) {
            // MBTI描述
            Map<String, String> mbtiDescriptions = new HashMap<>();
            mbtiDescriptions.put("INTJ", "建筑师型 - 富有想象力和战略性的思想家，一切皆在计划之中。");
            mbtiDescriptions.put("INTP", "逻辑学家型 - 具有创造力的发明家，对知识有着止不住的渴望。");
            mbtiDescriptions.put("ENTJ", "指挥官型 - 大胆、富有想象力且意志强大的领导者。");
            mbtiDescriptions.put("ENTP", "辩论家型 - 聪明好奇的思想者，不会放弃任何智力上的挑战。");
            mbtiDescriptions.put("INFJ", "提倡者型 - 安静而神秘，同时鼓舞人心且不知疲倦的理想主义者。");
            mbtiDescriptions.put("INFP", "调停者型 - 诗意、善良的利他主义者，总是热情地为正当理由提供帮助。");
            mbtiDescriptions.put("ENFJ", "主人公型 - 富有魅力、鼓舞人心的领导者，能够吸引听众。");
            mbtiDescriptions.put("ENFP", "竞选者型 - 热情、有创造力、社交能力强的自由精神。");
            mbtiDescriptions.put("ISTJ", "物流师型 - 实际且注重事实的个人，可靠性不容怀疑。");
            mbtiDescriptions.put("ISFJ", "守卫者型 - 非常专注且温暖的保护者，时刻准备着保护爱着的人。");
            mbtiDescriptions.put("ESTJ", "总经理型 - 出色的管理者，在管理事情或人的方面无与伦比。");
            mbtiDescriptions.put("ESFJ", "执政官型 - 极有同情心、爱交际、受欢迎的人，总是热心帮助。");
            mbtiDescriptions.put("ISTP", "鉴赏家型 - 大胆而实际的实验家，擅长使用各种形式的工具。");
            mbtiDescriptions.put("ISFP", "探险家型 - 灵活有魅力的艺术家，时刻准备着探索和体验新事物。");
            mbtiDescriptions.put("ESTP", "企业家型 - 聪明、精力充沛、善于感知的人，真正享受生活在边缘。");
            mbtiDescriptions.put("ESFP", "表演者型 - 自发的、精力充沛的、热情的表演者，生活永远不会无聊。");
            return mbtiDescriptions.getOrDefault(resultType, "您的性格类型独特，具有多元化的特质。");
        }
        return "根据您的测评结果，您在该领域表现出色。";
    }

    /**
     * 生成职业建议
     */
    private String generateCareerSuggestion(String resultType, Integer questionnaireType) {
        if (questionnaireType == 2) {
            Map<String, String> mbtiCareers = new HashMap<>();
            mbtiCareers.put("INTJ", "适合职业：科学家、工程师、战略规划师、投资分析师、软件架构师");
            mbtiCareers.put("INTP", "适合职业：程序员、数据分析师、研究员、哲学家、技术顾问");
            mbtiCareers.put("ENTJ", "适合职业：CEO、企业家、律师、管理顾问、项目经理");
            mbtiCareers.put("ENTP", "适合职业：创业者、营销策划、产品经理、记者、演员");
            mbtiCareers.put("INFJ", "适合职业：心理咨询师、作家、人力资源、社会工作者、教师");
            mbtiCareers.put("INFP", "适合职业：作家、艺术家、心理咨询师、社会工作者、图书管理员");
            mbtiCareers.put("ENFJ", "适合职业：教师、人力资源经理、销售经理、公关专员、培训师");
            mbtiCareers.put("ENFP", "适合职业：记者、广告创意、演员、咨询师、活动策划");
            mbtiCareers.put("ISTJ", "适合职业：会计师、审计师、行政管理、军人、法官");
            mbtiCareers.put("ISFJ", "适合职业：护士、教师、行政助理、社会工作者、图书管理员");
            mbtiCareers.put("ESTJ", "适合职业：经理、军官、法官、财务总监、项目经理");
            mbtiCareers.put("ESFJ", "适合职业：护士、教师、销售代表、人力资源、客服经理");
            mbtiCareers.put("ISTP", "适合职业：工程师、飞行员、程序员、机械师、法医");
            mbtiCareers.put("ISFP", "适合职业：艺术家、设计师、厨师、护士、兽医");
            mbtiCareers.put("ESTP", "适合职业：销售、企业家、运动员、警察、消防员");
            mbtiCareers.put("ESFP", "适合职业：演员、销售、活动策划、导游、公关");
            return mbtiCareers.getOrDefault(resultType, "建议根据个人兴趣和能力选择适合的职业方向。");
        }
        return "建议结合个人兴趣和市场需求，选择适合的职业发展方向。";
    }

    /**
     * 转换为DTO
     */
    private AssessmentResultDTO convertToDTO(AssessmentResult result, AssessmentQuestionnaire questionnaire) {
        AssessmentResultDTO dto = new AssessmentResultDTO();
        dto.setId(result.getId());
        dto.setUserId(result.getUserId());
        dto.setQuestionnaireId(result.getQuestionnaireId());
        dto.setAnswers(result.getAnswers());
        dto.setTotalScore(result.getTotalScore());
        dto.setDimensionScores(result.getDimensionScores());
        dto.setResultType(result.getResultType());
        dto.setResultContent(result.getResultContent());
        dto.setCareerSuggestion(result.getCareerSuggestion());
        dto.setCompleteTime(result.getCompleteTime());
        dto.setCreateTime(result.getCreateTime());

        if (questionnaire != null) {
            dto.setQuestionnaireTitle(questionnaire.getTitle());
            dto.setQuestionnaireType(questionnaire.getType());
        }

        // 解析维度得分
        if (result.getDimensionScores() != null) {
            try {
                dto.setDimensionScoreMap(objectMapper.readValue(
                        result.getDimensionScores(),
                        new TypeReference<Map<String, BigDecimal>>() {}
                ));
            } catch (JsonProcessingException e) {
                // 忽略解析错误
            }
        }

        return dto;
    }
}
