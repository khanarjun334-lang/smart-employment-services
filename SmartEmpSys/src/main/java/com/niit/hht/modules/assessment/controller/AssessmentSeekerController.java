package com.niit.hht.modules.assessment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.assessment.dto.*;
import com.niit.hht.modules.assessment.entity.AssessmentQuestion;
import com.niit.hht.modules.assessment.entity.AssessmentQuestionnaire;
import com.niit.hht.modules.assessment.service.AssessmentQuestionService;
import com.niit.hht.modules.assessment.service.AssessmentQuestionnaireService;
import com.niit.hht.modules.assessment.service.AssessmentResultService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 求职者端测评控制器
 */
@Api(tags = "求职者-职业测评")
@RestController
@RequestMapping("/api/seeker/assessments")
@RequiredArgsConstructor
public class AssessmentSeekerController {

    private final AssessmentQuestionnaireService questionnaireService;
    private final AssessmentQuestionService questionService;
    private final AssessmentResultService resultService;
    private final ObjectMapper objectMapper;

    /**
     * 获取可用测评列表
     */
    @ApiOperation("获取可用测评列表")
    @GetMapping
    public Result<IPage<AssessmentQuestionnaireDTO>> getAvailableAssessments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer type) {
        
        Page<AssessmentQuestionnaire> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<AssessmentQuestionnaire> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentQuestionnaire::getStatus, 1);  // 只查询启用的
        
        if (type != null) {
            wrapper.eq(AssessmentQuestionnaire::getType, type);
        }
        
        wrapper.orderByDesc(AssessmentQuestionnaire::getCreateTime);
        
        IPage<AssessmentQuestionnaire> questionnairePage = questionnaireService.page(pageParam, wrapper);
        
        // 转换为DTO
        Page<AssessmentQuestionnaireDTO> resultPage = new Page<>(
                questionnairePage.getCurrent(), 
                questionnairePage.getSize(), 
                questionnairePage.getTotal()
        );
        
        List<AssessmentQuestionnaireDTO> dtoList = questionnairePage.getRecords().stream()
                .map(this::convertQuestionnaireToDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return Result.success(resultPage);
    }

    /**
     * 获取测评详情（含题目）
     */
    @ApiOperation("获取测评详情")
    @GetMapping("/{id}")
    public Result<AssessmentQuestionnaireDTO> getAssessmentDetail(@PathVariable Long id) {
        AssessmentQuestionnaire questionnaire = questionnaireService.getById(id);
        if (questionnaire == null) {
            return Result.failure("测评问卷不存在");
        }
        
        if (questionnaire.getStatus() != 1) {
            return Result.failure("测评问卷已禁用");
        }
        
        AssessmentQuestionnaireDTO dto = convertQuestionnaireToDTO(questionnaire);
        
        // 获取题目列表
        List<AssessmentQuestion> questions = questionService.lambdaQuery()
                .eq(AssessmentQuestion::getQuestionnaireId, id)
                .orderByAsc(AssessmentQuestion::getSortOrder)
                .list();
        
        List<AssessmentQuestionDTO> questionDTOs = questions.stream()
                .map(this::convertQuestionToDTO)
                .collect(Collectors.toList());
        
        dto.setQuestions(questionDTOs);
        
        return Result.success(dto);
    }

    /**
     * 提交测评
     */
    @ApiOperation("提交测评")
    @PostMapping("/{id}/submit")
    public Result<AssessmentResultDTO> submitAssessment(
            @PathVariable Long id,
            @Valid @RequestBody AssessmentSubmitDTO submitDTO) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 确保问卷ID一致
        submitDTO.setQuestionnaireId(id);
        
        AssessmentResultDTO result = resultService.submitAssessment(submitDTO, userId);
        return Result.success(result);
    }

    /**
     * 获取我的测评结果列表
     */
    @ApiOperation("获取我的测评结果")
    @GetMapping("/results")
    public Result<IPage<AssessmentResultDTO>> getMyResults(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<AssessmentResultDTO> results = resultService.getUserResults(userId, page, size);
        return Result.success(results);
    }

    /**
     * 获取测评结果详情
     */
    @ApiOperation("获取测评结果详情")
    @GetMapping("/results/{resultId}")
    public Result<AssessmentResultDTO> getResultDetail(@PathVariable Long resultId) {
        Long userId = SecurityUtils.getCurrentUserId();
        AssessmentResultDTO result = resultService.getResultDetail(resultId, userId);
        return Result.success(result);
    }

    /**
     * 转换问卷实体为DTO
     */
    private AssessmentQuestionnaireDTO convertQuestionnaireToDTO(AssessmentQuestionnaire questionnaire) {
        AssessmentQuestionnaireDTO dto = new AssessmentQuestionnaireDTO();
        BeanUtils.copyProperties(questionnaire, dto);
        return dto;
    }

    /**
     * 转换题目实体为DTO
     */
    private AssessmentQuestionDTO convertQuestionToDTO(AssessmentQuestion question) {
        AssessmentQuestionDTO dto = new AssessmentQuestionDTO();
        dto.setId(question.getId());
        dto.setQuestionnaireId(question.getQuestionnaireId());
        dto.setQuestionContent(question.getQuestionContent());
        dto.setQuestionType(question.getQuestionType());
        dto.setOptions(question.getOptions());
        dto.setSortOrder(question.getSortOrder());
        // 不返回计分规则给前端
        // dto.setScoreRule(question.getScoreRule());
        
        // 解析选项JSON
        if (question.getOptions() != null) {
            try {
                List<AssessmentQuestionDTO.OptionItem> optionList = objectMapper.readValue(
                        question.getOptions(),
                        new TypeReference<List<AssessmentQuestionDTO.OptionItem>>() {}
                );
                dto.setOptionList(optionList);
            } catch (JsonProcessingException e) {
                // 忽略解析错误
            }
        }
        
        return dto;
    }
}
