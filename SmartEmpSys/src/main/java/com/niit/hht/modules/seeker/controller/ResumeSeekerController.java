package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.dto.ResumeDTO;
import com.niit.hht.modules.seeker.service.ResumeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 求职者端简历管理控制器
 */
@Api(tags = "求职者-简历管理")
@RestController
@RequestMapping("/api/seeker/resumes")
@RequiredArgsConstructor
public class ResumeSeekerController {

    private final ResumeService resumeService;

    /**
     * 创建简历
     */
    @ApiOperation("创建简历")
    @PostMapping
    public Result<Long> createResume(@Valid @RequestBody ResumeDTO dto) {
        Long userId = getCurrentUserId();
        Long resumeId = resumeService.createResume(dto, userId);
        return Result.success(resumeId);
    }

    /**
     * 获取我的简历列表
     */
    @ApiOperation("获取我的简历列表")
    @GetMapping
    public Result<IPage<ResumeDTO>> getMyResumes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = getCurrentUserId();
        IPage<ResumeDTO> result = resumeService.getResumeList(userId, page, size);
        return Result.success(result);
    }

    /**
     * 获取简历详情
     */
    @ApiOperation("获取简历详情")
    @GetMapping("/{id}")
    public Result<ResumeDTO> getResumeDetail(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        ResumeDTO dto = resumeService.getResumeDetail(id, userId);
        return Result.success(dto);
    }

    /**
     * 更新简历基本信息
     */
    @ApiOperation("更新简历基本信息")
    @PutMapping("/{id}")
    public Result<String> updateResume(@PathVariable Long id, 
                                      @Valid @RequestBody ResumeDTO dto) {
        Long userId = getCurrentUserId();
        resumeService.updateResume(id, dto, userId);
        return Result.success("简历更新成功");
    }

    /**
     * 删除简历
     */
    @ApiOperation("删除简历")
    @DeleteMapping("/{id}")
    public Result<String> deleteResume(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        resumeService.deleteResume(id, userId);
        return Result.success("简历删除成功");
    }

    /**
     * 设置默认简历
     */
    @ApiOperation("设置默认简历")
    @PutMapping("/{id}/default")
    public Result<String> setDefaultResume(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        resumeService.setDefaultResume(id, userId);
        return Result.success("设置成功");
    }

    /**
     * 计算简历完整度
     */
    @ApiOperation("计算简历完整度")
    @GetMapping("/{id}/completeness")
    public Result<Integer> calculateCompleteness(@PathVariable Long id) {
        int completeness = resumeService.calculateCompleteness(id);
        return Result.success(completeness);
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
