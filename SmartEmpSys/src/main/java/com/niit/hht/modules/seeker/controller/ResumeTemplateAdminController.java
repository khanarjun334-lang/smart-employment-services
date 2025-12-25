package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.ResumeTemplate;
import com.niit.hht.modules.seeker.service.ResumeTemplateService;
import io.swagger.annotations.Api;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "简历模板管理")
@RestController
@RequestMapping("/api/admin/resume-templates")
public class ResumeTemplateAdminController {

    private final ResumeTemplateService resumeTemplateService;

    public ResumeTemplateAdminController(ResumeTemplateService resumeTemplateService) {
        this.resumeTemplateService = resumeTemplateService;
    }

    @GetMapping
    public Result<PageResult<ResumeTemplate>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String templateName) {
        Page<ResumeTemplate> p = new Page<>(page, size);
        LambdaQueryWrapper<ResumeTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(templateName)) {
            wrapper.like(ResumeTemplate::getTemplateName, templateName);
        }
        Page<ResumeTemplate> result = resumeTemplateService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ResumeTemplate> detail(@PathVariable Long id) {
        return Result.success(resumeTemplateService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ResumeTemplate template) {
        resumeTemplateService.save(template);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ResumeTemplate template) {
        template.setId(id);
        resumeTemplateService.updateById(template);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeTemplateService.removeById(id);
        return Result.success();
    }
}
