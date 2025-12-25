package com.niit.hht.modules.assessment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.assessment.entity.AssessmentQuestionnaire;
import com.niit.hht.modules.assessment.service.AssessmentQuestionnaireService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "测评问卷管理")
@RestController
@RequestMapping("/api/admin/assessments/questionnaires")
public class AssessmentQuestionnaireAdminController {

    private final AssessmentQuestionnaireService questionnaireService;

    public AssessmentQuestionnaireAdminController(AssessmentQuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    @GetMapping
    public Result<PageResult<AssessmentQuestionnaire>> page(@RequestParam(defaultValue = "1") long page,
                                                            @RequestParam(defaultValue = "10") long size,
                                                            @RequestParam(required = false) String title,
                                                            @RequestParam(required = false) Integer type) {
        Page<AssessmentQuestionnaire> p = new Page<>(page, size);
        LambdaQueryWrapper<AssessmentQuestionnaire> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(title)) {
            wrapper.like(AssessmentQuestionnaire::getTitle, title);
        }
        if (type != null) {
            wrapper.eq(AssessmentQuestionnaire::getType, type);
        }
        Page<AssessmentQuestionnaire> result = questionnaireService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<AssessmentQuestionnaire> detail(@PathVariable Long id) {
        return Result.success(questionnaireService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody AssessmentQuestionnaire questionnaire) {
        questionnaireService.save(questionnaire);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody AssessmentQuestionnaire questionnaire) {
        questionnaire.setId(id);
        questionnaireService.updateById(questionnaire);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionnaireService.removeById(id);
        return Result.success();
    }
}
