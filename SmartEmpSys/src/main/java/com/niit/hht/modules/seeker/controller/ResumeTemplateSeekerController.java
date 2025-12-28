package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.ResumeTemplate;
import com.niit.hht.modules.seeker.service.ResumeTemplateService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "求职者-简历模板")
@RestController
@RequestMapping("/api/seeker/resume-templates")
public class ResumeTemplateSeekerController {

    private final ResumeTemplateService resumeTemplateService;

    public ResumeTemplateSeekerController(ResumeTemplateService resumeTemplateService) {
        this.resumeTemplateService = resumeTemplateService;
    }

    /**
     * 获取所有启用的模板列表
     */
    @GetMapping
    public Result<List<ResumeTemplate>> list(@RequestParam(required = false) String category) {
        LambdaQueryWrapper<ResumeTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResumeTemplate::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ResumeTemplate::getCategory, category);
        }
        wrapper.orderByDesc(ResumeTemplate::getUseCount);
        List<ResumeTemplate> list = resumeTemplateService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/{id}")
    public Result<ResumeTemplate> detail(@PathVariable Long id) {
        ResumeTemplate template = resumeTemplateService.getById(id);
        if (template == null || template.getStatus() != 1) {
            return Result.failure("模板不存在或已禁用");
        }
        return Result.success(template);
    }

    /**
     * 使用模板（增加使用次数）
     */
    @PostMapping("/{id}/use")
    public Result<ResumeTemplate> useTemplate(@PathVariable Long id) {
        ResumeTemplate template = resumeTemplateService.getById(id);
        if (template == null || template.getStatus() != 1) {
            return Result.failure("模板不存在或已禁用");
        }
        // 增加使用次数
        template.setUseCount(template.getUseCount() == null ? 1 : template.getUseCount() + 1);
        resumeTemplateService.updateById(template);
        return Result.success(template);
    }
}
