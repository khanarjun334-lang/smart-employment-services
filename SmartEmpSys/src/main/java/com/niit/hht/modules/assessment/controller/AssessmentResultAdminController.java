package com.niit.hht.modules.assessment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.assessment.entity.AssessmentResult;
import com.niit.hht.modules.assessment.service.AssessmentResultService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "测评结果管理")
@RestController
@RequestMapping("/api/admin/assessments/results")
public class AssessmentResultAdminController {

    private final AssessmentResultService resultService;

    public AssessmentResultAdminController(AssessmentResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping
    public Result<PageResult<AssessmentResult>> page(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) Long userId,
                                                     @RequestParam(required = false) Long questionnaireId) {
        Page<AssessmentResult> p = new Page<>(page, size);
        LambdaQueryWrapper<AssessmentResult> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(AssessmentResult::getUserId, userId);
        }
        if (questionnaireId != null) {
            wrapper.eq(AssessmentResult::getQuestionnaireId, questionnaireId);
        }
        Page<AssessmentResult> result = resultService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<AssessmentResult> detail(@PathVariable Long id) {
        return Result.success(resultService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody AssessmentResult assessmentResult) {
        resultService.save(assessmentResult);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody AssessmentResult assessmentResult) {
        assessmentResult.setId(id);
        resultService.updateById(assessmentResult);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resultService.removeById(id);
        return Result.success();
    }
}
