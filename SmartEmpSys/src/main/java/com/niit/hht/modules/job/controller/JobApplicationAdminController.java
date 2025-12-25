package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.service.JobApplicationService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "职位投递管理")
@RestController
@RequestMapping("/api/admin/job-applications")
public class JobApplicationAdminController {

    private final JobApplicationService jobApplicationService;

    public JobApplicationAdminController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @GetMapping
    public Result<PageResult<JobApplication>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) Long jobId,
                                                   @RequestParam(required = false) Long userId,
                                                   @RequestParam(required = false) Integer status) {
        Page<JobApplication> p = new Page<>(page, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        if (jobId != null) {
            wrapper.eq(JobApplication::getJobId, jobId);
        }
        if (userId != null) {
            wrapper.eq(JobApplication::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }
        Page<JobApplication> result = jobApplicationService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobApplication> detail(@PathVariable Long id) {
        return Result.success(jobApplicationService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobApplication application) {
        jobApplicationService.save(application);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobApplication application) {
        application.setId(id);
        jobApplicationService.updateById(application);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobApplicationService.removeById(id);
        return Result.success();
    }
}
