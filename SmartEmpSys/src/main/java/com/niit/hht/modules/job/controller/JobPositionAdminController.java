package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.service.JobPositionService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "职位管理")
@RestController
@RequestMapping("/api/admin/job-positions")
public class JobPositionAdminController {

    private final JobPositionService jobPositionService;

    public JobPositionAdminController(JobPositionService jobPositionService) {
        this.jobPositionService = jobPositionService;
    }

    @GetMapping
    public Result<PageResult<JobPosition>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String title,
                                                @RequestParam(required = false) String city,
                                                @RequestParam(required = false) Integer status) {
        Page<JobPosition> p = new Page<>(page, size);
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(title)) {
            wrapper.like(JobPosition::getTitle, title);
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(JobPosition::getCity, city);
        }
        if (status != null) {
            wrapper.eq(JobPosition::getStatus, status);
        }
        Page<JobPosition> result = jobPositionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobPosition> detail(@PathVariable Long id) {
        return Result.success(jobPositionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobPosition jobPosition) {
        jobPositionService.save(jobPosition);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobPosition jobPosition) {
        jobPosition.setId(id);
        jobPositionService.updateById(jobPosition);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobPositionService.removeById(id);
        return Result.success();
    }
}
