package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.university.entity.StudentEmployment;
import com.niit.hht.modules.university.service.StudentEmploymentService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "学生就业统计管理")
@RestController
@RequestMapping("/api/admin/student-employments")
public class StudentEmploymentAdminController {

    private final StudentEmploymentService studentEmploymentService;

    public StudentEmploymentAdminController(StudentEmploymentService studentEmploymentService) {
        this.studentEmploymentService = studentEmploymentService;
    }

    @GetMapping
    public Result<PageResult<StudentEmployment>> page(@RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long size,
                                                      @RequestParam(required = false) Long universityId,
                                                      @RequestParam(required = false) String major) {
        Page<StudentEmployment> p = new Page<>(page, size);
        LambdaQueryWrapper<StudentEmployment> wrapper = new LambdaQueryWrapper<>();
        if (universityId != null) {
            wrapper.eq(StudentEmployment::getUniversityId, universityId);
        }
        if (major != null && !major.isEmpty()) {
            wrapper.like(StudentEmployment::getMajor, major);
        }
        Page<StudentEmployment> result = studentEmploymentService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<StudentEmployment> detail(@PathVariable Long id) {
        return Result.success(studentEmploymentService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody StudentEmployment employment) {
        studentEmploymentService.save(employment);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody StudentEmployment employment) {
        employment.setId(id);
        studentEmploymentService.updateById(employment);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentEmploymentService.removeById(id);
        return Result.success();
    }
}
