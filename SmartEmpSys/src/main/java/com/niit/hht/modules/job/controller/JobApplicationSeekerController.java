package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.dto.JobApplicationDTO;
import com.niit.hht.modules.job.service.JobApplicationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
        Long userId = getCurrentUserId();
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
        Long userId = getCurrentUserId();
        IPage<JobApplicationDTO> result = jobApplicationService.getSeekerApplications(userId, page, size, status);
        return Result.success(result);
    }

    /**
     * 获取投递详情
     */
    @ApiOperation("获取投递详情")
    @GetMapping("/{id}")
    public Result<JobApplicationDTO> getApplicationDetail(@PathVariable Long id) {
        // TODO: 实现获取投递详情，需要在Service中添加getApplicationDetail方法
        return Result.failure("功能待实现");
    }

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("未登录");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User) {
            return 1L;
        }
        throw new RuntimeException("无法获取用户信息");
    }
}
