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

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
                                                   @RequestParam(required = false) String templateName,
                                                   @RequestParam(required = false) String category,
                                                   @RequestParam(required = false) Integer status) {
        Page<ResumeTemplate> p = new Page<>(page, size);
        LambdaQueryWrapper<ResumeTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(templateName)) {
            wrapper.like(ResumeTemplate::getTemplateName, templateName);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(ResumeTemplate::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(ResumeTemplate::getStatus, status);
        }
        wrapper.orderByDesc(ResumeTemplate::getCreateTime);
        Page<ResumeTemplate> result = resumeTemplateService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ResumeTemplate> detail(@PathVariable Long id) {
        return Result.success(resumeTemplateService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ResumeTemplate template) {
        if (template.getUseCount() == null) {
            template.setUseCount(0);
        }
        if (template.getIsFree() == null) {
            template.setIsFree(1);
        }
        if (template.getStatus() == null) {
            template.setStatus(1);
        }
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

    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        resumeTemplateService.removeByIds(ids);
        return Result.success();
    }

    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestParam String ids, @RequestParam Integer status) {
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        List<ResumeTemplate> templates = idList.stream().map(id -> {
            ResumeTemplate t = new ResumeTemplate();
            t.setId(id);
            t.setStatus(status);
            return t;
        }).collect(Collectors.toList());
        resumeTemplateService.updateBatchById(templates);
        return Result.success();
    }
}
