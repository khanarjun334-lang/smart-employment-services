package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.job.dto.JobApplicationDTO;
import com.niit.hht.modules.job.service.JobApplicationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 企业端简历管理控制器
 */
@Api(tags = "企业-简历管理")
@RestController
@RequestMapping("/api/company/applications")
@RequiredArgsConstructor
public class JobApplicationCompanyController {

    private final JobApplicationService jobApplicationService;
    private final CompanyMapper companyMapper;

    /**
     * 获取收到的投递列表
     */
    @ApiOperation("获取收到的投递列表")
    @GetMapping
    public Result<IPage<JobApplicationDTO>> getReceivedApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Long userId = getCurrentUserId();
        
        // 获取企业ID
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>()
                        .eq(Company::getUserId, userId)
        );
        
        if (company == null) {
            return Result.failure("企业信息不存在");
        }
        
        IPage<JobApplicationDTO> result = jobApplicationService.getCompanyApplications(company.getId(), page, size, status);
        return Result.success(result);
    }

    /**
     * 更新投递状态
     */
    @ApiOperation("更新投递状态")
    @PutMapping("/{id}/status")
    public Result<String> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String feedback) {
        Long userId = getCurrentUserId();
        jobApplicationService.updateApplicationStatus(id, status, feedback, userId);
        return Result.success("状态更新成功");
    }

    /**
     * 邀请面试
     */
    @ApiOperation("邀请面试")
    @PostMapping("/{id}/interview")
    public Result<String> inviteInterview(
            @PathVariable Long id,
            @RequestBody JobApplicationDTO dto) {
        Long userId = getCurrentUserId();
        jobApplicationService.inviteInterview(id, dto, userId);
        return Result.success("面试邀请已发送");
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
