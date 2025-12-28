package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.job.dto.JobApplicationDTO;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.seeker.dto.ResumeDTO;
import com.niit.hht.modules.seeker.service.ResumeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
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
    private final ResumeService resumeService;

    /**
     * 获取收到的投递列表
     */
    @ApiOperation("获取收到的投递列表")
    @GetMapping
    public Result<IPage<JobApplicationDTO>> getReceivedApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Long userId = SecurityUtils.getCurrentUserId();
        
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
        Long userId = SecurityUtils.getCurrentUserId();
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
        Long userId = SecurityUtils.getCurrentUserId();
        jobApplicationService.inviteInterview(id, dto, userId);
        return Result.success("面试邀请已发送");
    }
    
    /**
     * 查看投递的简历详情
     */
    @ApiOperation("查看投递的简历详情")
    @GetMapping("/{id}/resume")
    public Result<ResumeDTO> viewApplicationResume(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 获取企业ID
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>()
                        .eq(Company::getUserId, userId)
        );
        
        if (company == null) {
            return Result.failure("企业信息不存在");
        }
        
        // 获取投递记录
        JobApplication application = jobApplicationService.getById(id);
        if (application == null) {
            return Result.failure("投递记录不存在");
        }
        
        // 验证该投递是否属于当前企业
        if (!application.getCompanyId().equals(company.getId())) {
            return Result.failure("无权限查看该简历");
        }
        
        // 获取简历详情
        ResumeDTO resumeDTO = resumeService.getResumeDetailForCompany(application.getResumeId());
        return Result.success(resumeDTO);
    }
    
    /**
     * 完成面试
     */
    @ApiOperation("完成面试")
    @PutMapping("/{id}/interview/complete")
    public Result<String> completeInterview(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobApplicationService.completeInterview(id, userId);
        return Result.success("面试已标记为完成");
    }
    
    /**
     * 取消面试
     */
    @ApiOperation("取消面试")
    @PutMapping("/{id}/interview/cancel")
    public Result<String> cancelInterview(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobApplicationService.cancelInterview(id, userId, reason);
        return Result.success("面试已取消");
    }
}
