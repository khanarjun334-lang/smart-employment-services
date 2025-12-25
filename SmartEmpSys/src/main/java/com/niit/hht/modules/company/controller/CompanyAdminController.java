package com.niit.hht.modules.company.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "企业管理")
@RestController
@RequestMapping("/api/admin/companies")
public class CompanyAdminController {

    private final CompanyService companyService;

    public CompanyAdminController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public Result<PageResult<Company>> page(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String companyName,
                                            @RequestParam(required = false) String city) {
        Page<Company> p = new Page<>(page, size);
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(companyName)) {
            wrapper.like(Company::getCompanyName, companyName);
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(Company::getCity, city);
        }
        Page<Company> result = companyService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<Company> detail(@PathVariable Long id) {
        Company company = companyService.getById(id);
        return Result.success(company);
    }

    @PostMapping
    public Result<Void> create(@RequestBody Company company) {
        companyService.save(company);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Company company) {
        company.setId(id);
        companyService.updateById(company);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        companyService.removeById(id);
        return Result.success();
    }
}
