package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.service.UniversityService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "高校管理")
@RestController
@RequestMapping("/api/admin/universities")
public class UniversityAdminController {

    private final UniversityService universityService;

    public UniversityAdminController(UniversityService universityService) {
        this.universityService = universityService;
    }

    @GetMapping
    public Result<PageResult<University>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String universityName,
                                               @RequestParam(required = false) String province) {
        Page<University> p = new Page<>(page, size);
        LambdaQueryWrapper<University> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(universityName)) {
            wrapper.like(University::getUniversityName, universityName);
        }
        if (StringUtils.hasText(province)) {
            wrapper.eq(University::getProvince, province);
        }
        Page<University> result = universityService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<University> detail(@PathVariable Long id) {
        University university = universityService.getById(id);
        return Result.success(university);
    }

    @PostMapping
    public Result<Void> create(@RequestBody University university) {
        universityService.save(university);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody University university) {
        university.setId(id);
        universityService.updateById(university);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        universityService.removeById(id);
        return Result.success();
    }
}
