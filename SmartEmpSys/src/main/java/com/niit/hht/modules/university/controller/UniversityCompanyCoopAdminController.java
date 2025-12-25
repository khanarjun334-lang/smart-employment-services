package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.university.entity.UniversityCompanyCoop;
import com.niit.hht.modules.university.service.UniversityCompanyCoopService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "校企合作管理")
@RestController
@RequestMapping("/api/admin/university-coops")
public class UniversityCompanyCoopAdminController {

    private final UniversityCompanyCoopService coopService;

    public UniversityCompanyCoopAdminController(UniversityCompanyCoopService coopService) {
        this.coopService = coopService;
    }

    @GetMapping
    public Result<PageResult<UniversityCompanyCoop>> page(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long size,
                                                          @RequestParam(required = false) Long universityId,
                                                          @RequestParam(required = false) Long companyId) {
        Page<UniversityCompanyCoop> p = new Page<>(page, size);
        LambdaQueryWrapper<UniversityCompanyCoop> wrapper = new LambdaQueryWrapper<>();
        if (universityId != null) {
            wrapper.eq(UniversityCompanyCoop::getUniversityId, universityId);
        }
        if (companyId != null) {
            wrapper.eq(UniversityCompanyCoop::getCompanyId, companyId);
        }
        Page<UniversityCompanyCoop> result = coopService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<UniversityCompanyCoop> detail(@PathVariable Long id) {
        return Result.success(coopService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody UniversityCompanyCoop coop) {
        coopService.save(coop);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UniversityCompanyCoop coop) {
        coop.setId(id);
        coopService.updateById(coop);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        coopService.removeById(id);
        return Result.success();
    }
}
