package com.niit.hht.modules.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 企业认证审核控制器（管理员端）
 */
@RestController
@RequestMapping("/api/admin/company/verify")
public class CompanyVerifyController {

    @Autowired
    private CompanyService companyService;

    /**
     * 获取企业认证列表
     */
    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) Integer verifyStatus) {
        
        Page<Company> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(companyName)) {
            wrapper.like(Company::getCompanyName, companyName);
        }
        if (verifyStatus != null) {
            wrapper.eq(Company::getVerifyStatus, verifyStatus);
        }
        
        wrapper.orderByDesc(Company::getCreateTime);
        
        Page<Company> result = companyService.page(pageParam, wrapper);
        return Result.success(result);
    }

    /**
     * 审核企业认证
     */
    @PostMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long companyId = Long.valueOf(params.get("companyId").toString());
        Integer verifyStatus = Integer.valueOf(params.get("verifyStatus").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        
        Company company = companyService.getById(companyId);
        if (company == null) {
            return Result.failure("企业不存在");
        }
        
        // 只有待审核状态才能审核
        if (company.getVerifyStatus() != 1) {
            return Result.failure("该企业不在待审核状态");
        }
        
        company.setVerifyStatus(verifyStatus);
        // 可以保存审核意见到备注字段
        
        boolean success = companyService.updateById(company);
        if (success) {
            return Result.success("审核成功");
        }
        return Result.failure("审核失败");
    }
}
