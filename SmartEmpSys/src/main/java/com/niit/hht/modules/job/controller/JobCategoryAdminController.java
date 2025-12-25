package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobCategory;
import com.niit.hht.modules.job.service.JobCategoryService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "职位分类管理")
@RestController
@RequestMapping("/api/admin/job-categories")
public class JobCategoryAdminController {

    private final JobCategoryService jobCategoryService;

    public JobCategoryAdminController(JobCategoryService jobCategoryService) {
        this.jobCategoryService = jobCategoryService;
    }

    @GetMapping
    public Result<PageResult<JobCategory>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long parentId) {
        Page<JobCategory> p = new Page<>(page, size);
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        if (parentId != null) {
            wrapper.eq(JobCategory::getParentId, parentId);
        }
        Page<JobCategory> result = jobCategoryService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobCategory> detail(@PathVariable Long id) {
        return Result.success(jobCategoryService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobCategory category) {
        jobCategoryService.save(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobCategory category) {
        category.setId(id);
        jobCategoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobCategoryService.removeById(id);
        return Result.success();
    }
}
