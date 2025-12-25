package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.ResumeEducation;
import com.niit.hht.modules.seeker.service.ResumeEducationService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "简历教育经历管理")
@RestController
@RequestMapping("/api/admin/resume-educations")
public class ResumeEducationAdminController {

    private final ResumeEducationService resumeEducationService;

    public ResumeEducationAdminController(ResumeEducationService resumeEducationService) {
        this.resumeEducationService = resumeEducationService;
    }

    @GetMapping
    public Result<PageResult<ResumeEducation>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) Long resumeId) {
        Page<ResumeEducation> p = new Page<>(page, size);
        LambdaQueryWrapper<ResumeEducation> wrapper = new LambdaQueryWrapper<>();
        if (resumeId != null) {
            wrapper.eq(ResumeEducation::getResumeId, resumeId);
        }
        Page<ResumeEducation> result = resumeEducationService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ResumeEducation> detail(@PathVariable Long id) {
        return Result.success(resumeEducationService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ResumeEducation education) {
        resumeEducationService.save(education);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ResumeEducation education) {
        education.setId(id);
        resumeEducationService.updateById(education);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeEducationService.removeById(id);
        return Result.success();
    }
}
