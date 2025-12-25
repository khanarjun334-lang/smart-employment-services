package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.ResumeProject;
import com.niit.hht.modules.seeker.service.ResumeProjectService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "简历项目经验管理")
@RestController
@RequestMapping("/api/admin/resume-projects")
public class ResumeProjectAdminController {

    private final ResumeProjectService resumeProjectService;

    public ResumeProjectAdminController(ResumeProjectService resumeProjectService) {
        this.resumeProjectService = resumeProjectService;
    }

    @GetMapping
    public Result<PageResult<ResumeProject>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Long resumeId) {
        Page<ResumeProject> p = new Page<>(page, size);
        LambdaQueryWrapper<ResumeProject> wrapper = new LambdaQueryWrapper<>();
        if (resumeId != null) {
            wrapper.eq(ResumeProject::getResumeId, resumeId);
        }
        Page<ResumeProject> result = resumeProjectService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ResumeProject> detail(@PathVariable Long id) {
        return Result.success(resumeProjectService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ResumeProject project) {
        resumeProjectService.save(project);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ResumeProject project) {
        project.setId(id);
        resumeProjectService.updateById(project);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeProjectService.removeById(id);
        return Result.success();
    }
}
