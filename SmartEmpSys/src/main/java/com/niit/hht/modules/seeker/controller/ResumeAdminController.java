package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.service.ResumeService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "简历管理")
@RestController
@RequestMapping("/api/admin/resumes")
public class ResumeAdminController {

    private final ResumeService resumeService;

    public ResumeAdminController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping
    public Result<PageResult<Resume>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String resumeName,
                                           @RequestParam(required = false) Long userId) {
        Page<Resume> p = new Page<>(page, size);
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(resumeName)) {
            wrapper.like(Resume::getResumeName, resumeName);
        }
        if (userId != null) {
            wrapper.eq(Resume::getUserId, userId);
        }
        Page<Resume> result = resumeService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<Resume> detail(@PathVariable Long id) {
        Resume resume = resumeService.getById(id);
        return Result.success(resume);
    }

    @PostMapping
    public Result<Void> create(@RequestBody Resume resume) {
        resumeService.save(resume);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Resume resume) {
        resume.setId(id);
        resumeService.updateById(resume);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeService.removeById(id);
        return Result.success();
    }
}
