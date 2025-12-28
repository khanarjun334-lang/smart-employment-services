package com.niit.hht.modules.company.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 求职者端企业浏览控制器
 */
@Slf4j
@Api(tags = "求职者-企业浏览")
@RestController
@RequestMapping("/api/seeker/companies")
@RequiredArgsConstructor
public class CompanySeekerController {

    private final CompanyService companyService;

    /**
     * 分页查询企业列表（只显示已认证的企业）
     */
    @ApiOperation("分页查询企业列表")
    @GetMapping
    public Result<PageResult<Company>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") long page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") long size,
            @ApiParam("企业名称(模糊查询)") @RequestParam(required = false) String companyName,
            @ApiParam("行业") @RequestParam(required = false) String industry,
            @ApiParam("公司规模") @RequestParam(required = false) String scale,
            @ApiParam("城市") @RequestParam(required = false) String city) {
        
        log.info("查询企业列表: page={}, size={}, companyName={}, industry={}, scale={}, city={}", 
                page, size, companyName, industry, scale, city);
        
        Page<Company> p = new Page<>(page, size);
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        
        // 只显示已认证的企业 (verify_status = 2 表示已认证)
        wrapper.eq(Company::getVerifyStatus, 2);
        
        if (StringUtils.hasText(companyName)) {
            wrapper.like(Company::getCompanyName, companyName);
        }
        if (StringUtils.hasText(industry)) {
            // 行业支持模糊匹配
            wrapper.like(Company::getIndustry, industry);
        }
        if (StringUtils.hasText(scale)) {
            wrapper.eq(Company::getScale, scale);
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(Company::getCity, city);
        }
        
        wrapper.orderByDesc(Company::getCreateTime);
        Page<Company> result = companyService.page(p, wrapper);
        
        log.info("查询结果: total={}", result.getTotal());
        
        return Result.success(PageResult.from(result));
    }

    /**
     * 获取企业详情
     */
    @ApiOperation("获取企业详情")
    @GetMapping("/{id}")
    public Result<Company> detail(@ApiParam("企业ID") @PathVariable Long id) {
        log.info("查询企业详情: id={}", id);
        Company company = companyService.getById(id);
        if (company == null) {
            return Result.failure("企业不存在");
        }
        return Result.success(company);
    }
}
