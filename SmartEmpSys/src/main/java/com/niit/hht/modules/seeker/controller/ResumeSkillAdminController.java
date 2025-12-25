package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.ResumeSkill;
import com.niit.hht.modules.seeker.service.ResumeSkillService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "简历技能管理")
@RestController
@RequestMapping("/api/admin/resume-skills")
public class ResumeSkillAdminController {

    private final ResumeSkillService resumeSkillService;

    public ResumeSkillAdminController(ResumeSkillService resumeSkillService) {
        this.resumeSkillService = resumeSkillService;
    }

    @GetMapping
    public Result<PageResult<ResumeSkill>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long resumeId) {
        Page<ResumeSkill> p = new Page<>(page, size);
        LambdaQueryWrapper<ResumeSkill> wrapper = new LambdaQueryWrapper<>();
        if (resumeId != null) {
            wrapper.eq(ResumeSkill::getResumeId, resumeId);
        }
        Page<ResumeSkill> result = resumeSkillService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ResumeSkill> detail(@PathVariable Long id) {
        return Result.success(resumeSkillService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ResumeSkill skill) {
        resumeSkillService.save(skill);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ResumeSkill skill) {
        skill.setId(id);
        resumeSkillService.updateById(skill);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeSkillService.removeById(id);
        return Result.success();
    }
}
