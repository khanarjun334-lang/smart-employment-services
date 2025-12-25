package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "求职者管理")
@RestController
@RequestMapping("/api/admin/job-seekers")
public class JobSeekerAdminController {

    private final JobSeekerService jobSeekerService;

    public JobSeekerAdminController(JobSeekerService jobSeekerService) {
        this.jobSeekerService = jobSeekerService;
    }

    @GetMapping
    public Result<PageResult<JobSeeker>> page(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String realName) {
        Page<JobSeeker> p = new Page<>(page, size);
        LambdaQueryWrapper<JobSeeker> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(realName)) {
            wrapper.like(JobSeeker::getRealName, realName);
        }
        Page<JobSeeker> result = jobSeekerService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobSeeker> detail(@PathVariable Long id) {
        JobSeeker seeker = jobSeekerService.getById(id);
        return Result.success(seeker);
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobSeeker seeker) {
        jobSeekerService.save(seeker);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobSeeker seeker) {
        seeker.setId(id);
        jobSeekerService.updateById(seeker);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobSeekerService.removeById(id);
        return Result.success();
    }
}
