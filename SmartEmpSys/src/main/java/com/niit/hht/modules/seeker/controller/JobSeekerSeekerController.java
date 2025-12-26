package com.niit.hht.modules.seeker.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.seeker.dto.JobSeekerDTO;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * 求职者端个人资料管理控制器
 */
@Api(tags = "求职者-个人资料")
@RestController
@RequestMapping("/api/seeker/profile")
@RequiredArgsConstructor
public class JobSeekerSeekerController {

    private final JobSeekerService jobSeekerService;

    /**
     * 获取个人资料
     */
    @ApiOperation("获取个人资料")
    @GetMapping
    public Result<JobSeekerDTO> getProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        JobSeeker jobSeeker = jobSeekerService.lambdaQuery()
                .eq(JobSeeker::getUserId, userId)
                .one();
        
        if (jobSeeker == null) {
            return Result.success(null);
        }
        
        JobSeekerDTO dto = new JobSeekerDTO();
        BeanUtils.copyProperties(jobSeeker, dto);
        return Result.success(dto);
    }

    /**
     * 创建个人资料
     */
    @ApiOperation("创建个人资料")
    @PostMapping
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
        return Result.success(jobSeeker.getId());
    }

    /**
     * 更新个人资料
     */
    @ApiOperation("更新个人资料")
    @PutMapping
    public Result<String> updateProfile(@Valid @RequestBody JobSeekerDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        JobSeeker jobSeeker = jobSeekerService.lambdaQuery()
                .eq(JobSeeker::getUserId, userId)
                .one();
        
        if (jobSeeker == null) {
            return Result.failure("个人资料不存在，请先创建");
        }
        
        // 保留原有ID和userId
        Long id = jobSeeker.getId();
        BeanUtils.copyProperties(dto, jobSeeker);
        jobSeeker.setId(id);
        jobSeeker.setUserId(userId);
        jobSeeker.setUpdateTime(LocalDateTime.now());
        
        jobSeekerService.updateById(jobSeeker);
        return Result.success("更新成功");
    }
}
