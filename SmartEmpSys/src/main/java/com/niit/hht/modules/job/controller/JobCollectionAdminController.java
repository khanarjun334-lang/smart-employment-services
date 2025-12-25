package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobCollection;
import com.niit.hht.modules.job.service.JobCollectionService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "职位收藏管理")
@RestController
@RequestMapping("/api/admin/job-collections")
public class JobCollectionAdminController {

    private final JobCollectionService jobCollectionService;

    public JobCollectionAdminController(JobCollectionService jobCollectionService) {
        this.jobCollectionService = jobCollectionService;
    }

    @GetMapping
    public Result<PageResult<JobCollection>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Long userId,
                                                  @RequestParam(required = false) Long jobId) {
        Page<JobCollection> p = new Page<>(page, size);
        LambdaQueryWrapper<JobCollection> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(JobCollection::getUserId, userId);
        }
        if (jobId != null) {
            wrapper.eq(JobCollection::getJobId, jobId);
        }
        Page<JobCollection> result = jobCollectionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobCollection> detail(@PathVariable Long id) {
        return Result.success(jobCollectionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobCollection collection) {
        jobCollectionService.save(collection);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobCollection collection) {
        collection.setId(id);
        jobCollectionService.updateById(collection);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobCollectionService.removeById(id);
        return Result.success();
    }
}
