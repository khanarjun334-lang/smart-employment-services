package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.job.dto.JobApplicationDTO;
import com.niit.hht.modules.job.service.JobApplicationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 求职者端简历投递控制器
 */
@Api(tags = "求职者-简历投递")
@RestController
@RequestMapping("/api/seeker/applications")
@RequiredArgsConstructor
public class JobApplicationSeekerController {

    private final JobApplicationService jobApplicationService;

    /**
     * 投递简历
     */
    @ApiOperation("投递简历")
    @PostMapping
    public Result<Long> applyJob(@Valid @RequestBody JobApplicationDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long applicationId = jobApplicationService.applyJob(dto, userId);
        return Result.success(applicationId);
    }

    /**
     * 获取我的投递记录
     */
    @ApiOperation("获取我的投递记录")
    @GetMapping
    public Result<IPage<JobApplicationDTO>> getMyApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<JobApplicationDTO> result = jobApplicationService.getSeekerApplications(userId, page, size, status);
        return Result.success(result);
    }

    /**
     * 获取投递详情
     */
    @ApiOperation("获取投递详情")
    @GetMapping("/{id}")
    public Result<JobApplicationDTO> getApplicationDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        JobApplicationDTO dto = jobApplicationService.getApplicationDetail(id, userId);
        return Result.success(dto);
    }
    
    /**
     * 获取面试邀约列表
     */
    @ApiOperation("获取面试邀约列表")
    @GetMapping("/interviews")
    public Result<IPage<JobApplicationDTO>> getMyInterviews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<JobApplicationDTO> result = jobApplicationService.getSeekerInterviews(userId, page, size, status);
        return Result.success(result);
    }
    
    /**
     * 接受面试邀请
     */
    @ApiOperation("接受面试邀请")
    @PutMapping("/interviews/{id}/accept")
    public Result<String> acceptInterview(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobApplicationService.acceptInterview(id, userId);
        return Result.success("已接受面试邀请");
    }
    
    /**
     * 拒绝面试邀请
     */
    @ApiOperation("拒绝面试邀请")
    @PutMapping("/interviews/{id}/reject")
    public Result<String> rejectInterview(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobApplicationService.rejectInterview(id, userId);
        return Result.success("已拒绝面试邀请");
    }
    
    /**
     * 取消面试（求职者端）
     */
    @ApiOperation("取消面试")
    @PutMapping("/interviews/{id}/cancel")
    public Result<String> cancelInterview(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobApplicationService.seekerCancelInterview(id, userId, reason);
        return Result.success("面试已取消");
    }
}
