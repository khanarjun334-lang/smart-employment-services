package com.niit.hht.modules.company.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.modules.company.dto.CompanyDTO;
import com.niit.hht.modules.company.service.CompanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 企业端企业信息管理控制器
 */
@Api(tags = "企业-企业信息管理")
@RestController
@RequestMapping("/api/company/profile")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /**
     * 获取企业信息
     */
    @ApiOperation("获取企业信息")
    @GetMapping
    public Result<CompanyDTO> getCompanyInfo() {
        Long userId = getCurrentUserId();
        CompanyDTO dto = companyService.getCompanyInfo(userId);
        return Result.success(dto);
    }

    /**
     * 保存或更新企业信息
     */
    @ApiOperation("保存或更新企业信息")
    @PostMapping
    public Result<String> saveOrUpdateCompany(@Valid @RequestBody CompanyDTO dto) {
        Long userId = getCurrentUserId();
        companyService.saveOrUpdateCompany(dto, userId);
        return Result.success("保存成功");
    }

    /**
     * 提交认证
     */
    @ApiOperation("提交认证")
    @PostMapping("/verify")
    public Result<String> submitVerify() {
        Long userId = getCurrentUserId();
        companyService.submitVerify(userId);
        return Result.success("认证提交成功，等待审核");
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
