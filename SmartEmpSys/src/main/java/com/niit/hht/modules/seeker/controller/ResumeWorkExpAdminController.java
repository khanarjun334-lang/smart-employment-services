package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.ResumeWorkExp;
import com.niit.hht.modules.seeker.service.ResumeWorkExpService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "简历工作经验管理")
@RestController
@RequestMapping("/api/admin/resume-work-exp")
public class ResumeWorkExpAdminController {

    private final ResumeWorkExpService resumeWorkExpService;

    public ResumeWorkExpAdminController(ResumeWorkExpService resumeWorkExpService) {
        this.resumeWorkExpService = resumeWorkExpService;
    }

    @GetMapping
    public Result<PageResult<ResumeWorkExp>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Long resumeId) {
        Page<ResumeWorkExp> p = new Page<>(page, size);
        LambdaQueryWrapper<ResumeWorkExp> wrapper = new LambdaQueryWrapper<>();
        if (resumeId != null) {
            wrapper.eq(ResumeWorkExp::getResumeId, resumeId);
        }
        Page<ResumeWorkExp> result = resumeWorkExpService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ResumeWorkExp> detail(@PathVariable Long id) {
        return Result.success(resumeWorkExpService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ResumeWorkExp workExp) {
        resumeWorkExpService.save(workExp);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ResumeWorkExp workExp) {
        workExp.setId(id);
        resumeWorkExpService.updateById(workExp);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeWorkExpService.removeById(id);
        return Result.success();
    }
}
