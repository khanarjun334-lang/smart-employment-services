package com.niit.hht.modules.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.service.UniversityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 高校认证审核控制器（管理员端）
 */
@Api(tags = "管理员-高校认证审核")
@RestController
@RequestMapping("/api/admin/university/verify")
public class UniversityVerifyController {

    @Autowired
    private UniversityService universityService;

    @ApiOperation("获取高校认证列表")
    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String universityName,
            @RequestParam(required = false) Integer verifyStatus) {
        
        Page<University> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<University> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(universityName)) {
            wrapper.like(University::getUniversityName, universityName);
        }
        if (verifyStatus != null) {
            wrapper.eq(University::getVerifyStatus, verifyStatus);
        }
        
        wrapper.orderByDesc(University::getCreateTime);
        
        Page<University> result = universityService.page(pageParam, wrapper);
        return Result.success(result);
    }

    @ApiOperation("获取高校详情")
    @GetMapping("/{id}")
    public Result<University> getDetail(@PathVariable Long id) {
        University university = universityService.getById(id);
        if (university == null) {
            return Result.failure("高校不存在");
        }
        return Result.success(university);
    }

    @ApiOperation("审核高校认证")
    @PostMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long universityId = Long.valueOf(params.get("universityId").toString());
        Integer verifyStatus = Integer.valueOf(params.get("verifyStatus").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        
        University university = universityService.getById(universityId);
        if (university == null) {
            return Result.failure("高校不存在");
        }
        
        // 只有待审核状态才能审核
        if (university.getVerifyStatus() != 1) {
            return Result.failure("该高校不在待审核状态");
        }
        
        university.setVerifyStatus(verifyStatus);
        university.setVerifyRemark(remark);
        university.setVerifyTime(LocalDateTime.now());
        university.setUpdateTime(LocalDateTime.now());
        
        boolean success = universityService.updateById(university);
        if (success) {
            return Result.success("审核成功");
        }
        return Result.failure("审核失败");
    }
}
