package com.niit.hht.modules.seeker.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.seeker.dto.JobSeekerDTO;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import com.niit.hht.modules.seeker.service.ResumeService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 求职者端个人资料管理控制器
 */
@Api(tags = "求职者-个人资料")
@RestController
@RequestMapping("/api/seeker")
@RequiredArgsConstructor
public class JobSeekerSeekerController {

    private final JobSeekerService jobSeekerService;
    private final SysUserService sysUserService;
    private final ResumeService resumeService;
    private final JobApplicationService jobApplicationService;

    /**
     * 获取求职者统计数据
     */
    @ApiOperation("获取求职者统计数据")
    @GetMapping("/stats/{userId}")
    public Result<Map<String, Object>> getStats(@PathVariable Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 简历数量
        long resumeCount = resumeService.lambdaQuery()
                .eq(com.niit.hht.modules.seeker.entity.Resume::getUserId, userId)
                .count();
        stats.put("resumeCount", resumeCount);
        
        // 投递记录数量
        long applicationCount = jobApplicationService.lambdaQuery()
                .eq(JobApplication::getUserId, userId)
                .count();
        stats.put("applicationCount", applicationCount);
        
        // 面试邀请数量 (status = 3 表示面试邀请)
        long interviewCount = jobApplicationService.lambdaQuery()
                .eq(JobApplication::getUserId, userId)
                .eq(JobApplication::getStatus, 3)
                .count();
        stats.put("interviewCount", interviewCount);
        
        return Result.success(stats);
    }

    /**
     * 获取个人资料
     */
    @ApiOperation("获取个人资料")
    @GetMapping("/profile")
    public Result<JobSeekerDTO> getProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        JobSeekerDTO dto = new JobSeekerDTO();
        
        // 从sys_user表获取注册时的手机号和邮箱
        SysUser sysUser = sysUserService.getById(userId);
        if (sysUser != null) {
            dto.setPhone(sysUser.getPhone());
            dto.setEmail(sysUser.getEmail());
        }
        
        // 获取求职者详细资料
        JobSeeker jobSeeker = jobSeekerService.lambdaQuery()
                .eq(JobSeeker::getUserId, userId)
                .one();
        
        if (jobSeeker != null) {
            BeanUtils.copyProperties(jobSeeker, dto);
            // 如果求职者表没有手机号和邮箱，使用sys_user表的
            if (dto.getPhone() == null && sysUser != null) {
                dto.setPhone(sysUser.getPhone());
            }
            if (dto.getEmail() == null && sysUser != null) {
                dto.setEmail(sysUser.getEmail());
            }
        }
        
        dto.setUserId(userId);
        return Result.success(dto);
    }

    /**
     * 创建个人资料
     */
    @ApiOperation("创建个人资料")
    @PostMapping("/profile")
    public Result<Long> createProfile(@Valid @RequestBody JobSeekerDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 检查是否已存在
        JobSeeker existing = jobSeekerService.lambdaQuery()
                .eq(JobSeeker::getUserId, userId)
                .one();
        
        if (existing != null) {
            return Result.failure("个人资料已存在，请使用更新接口");
        }
        
        JobSeeker jobSeeker = new JobSeeker();
        BeanUtils.copyProperties(dto, jobSeeker);
        jobSeeker.setUserId(userId);
        jobSeeker.setCreateTime(LocalDateTime.now());
        jobSeeker.setUpdateTime(LocalDateTime.now());
        
        jobSeekerService.save(jobSeeker);
        
        // 同步更新sys_user表的手机号和邮箱
        updateSysUserContact(userId, dto.getPhone(), dto.getEmail());
        
        return Result.success(jobSeeker.getId());
    }

    /**
     * 更新个人资料
     */
    @ApiOperation("更新个人资料")
    @PutMapping("/profile")
    public Result<String> updateProfile(@Valid @RequestBody JobSeekerDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        JobSeeker jobSeeker = jobSeekerService.lambdaQuery()
                .eq(JobSeeker::getUserId, userId)
                .one();
        
        if (jobSeeker == null) {
            // 如果不存在则创建
            jobSeeker = new JobSeeker();
            BeanUtils.copyProperties(dto, jobSeeker);
            jobSeeker.setUserId(userId);
            jobSeeker.setCreateTime(LocalDateTime.now());
            jobSeeker.setUpdateTime(LocalDateTime.now());
            jobSeekerService.save(jobSeeker);
        } else {
            // 保留原有ID和userId
            Long id = jobSeeker.getId();
            BeanUtils.copyProperties(dto, jobSeeker);
            jobSeeker.setId(id);
            jobSeeker.setUserId(userId);
            jobSeeker.setUpdateTime(LocalDateTime.now());
            jobSeekerService.updateById(jobSeeker);
        }
        
        // 同步更新sys_user表的手机号和邮箱
        updateSysUserContact(userId, dto.getPhone(), dto.getEmail());
        
        return Result.success("更新成功");
    }
    
    /**
     * 同步更新sys_user表的联系方式
     */
    private void updateSysUserContact(Long userId, String phone, String email) {
        SysUser sysUser = sysUserService.getById(userId);
        if (sysUser != null) {
            boolean needUpdate = false;
            if (phone != null && !phone.equals(sysUser.getPhone())) {
                sysUser.setPhone(phone);
                needUpdate = true;
            }
            if (email != null && !email.equals(sysUser.getEmail())) {
                sysUser.setEmail(email);
                needUpdate = true;
            }
            if (needUpdate) {
                sysUserService.updateById(sysUser);
            }
        }
    }
}
