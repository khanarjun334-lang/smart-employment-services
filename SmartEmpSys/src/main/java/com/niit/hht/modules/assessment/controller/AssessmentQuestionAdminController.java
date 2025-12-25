package com.niit.hht.modules.assessment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.assessment.entity.AssessmentQuestion;
import com.niit.hht.modules.assessment.service.AssessmentQuestionService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "测评题目管理")
@RestController
@RequestMapping("/api/admin/assessments/questions")
public class AssessmentQuestionAdminController {

    private final AssessmentQuestionService questionService;

    public AssessmentQuestionAdminController(AssessmentQuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public Result<PageResult<AssessmentQuestion>> page(@RequestParam(defaultValue = "1") long page,
                                                       @RequestParam(defaultValue = "10") long size,
                                                       @RequestParam(required = false) Long questionnaireId) {
        Page<AssessmentQuestion> p = new Page<>(page, size);
        LambdaQueryWrapper<AssessmentQuestion> wrapper = new LambdaQueryWrapper<>();
        if (questionnaireId != null) {
            wrapper.eq(AssessmentQuestion::getQuestionnaireId, questionnaireId);
        }
        Page<AssessmentQuestion> result = questionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<AssessmentQuestion> detail(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody AssessmentQuestion question) {
        questionService.save(question);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody AssessmentQuestion question) {
        question.setId(id);
        questionService.updateById(question);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.removeById(id);
        return Result.success();
    }
}
