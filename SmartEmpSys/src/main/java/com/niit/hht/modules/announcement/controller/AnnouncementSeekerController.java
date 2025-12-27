package com.niit.hht.modules.announcement.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.announcement.entity.Announcement;
import com.niit.hht.modules.announcement.service.AnnouncementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Api(tags = "求职者-公告资讯")
@RestController
@RequestMapping("/api/seeker/announcements")
public class AnnouncementSeekerController {

    private final AnnouncementService announcementService;

    public AnnouncementSeekerController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @ApiOperation("获取公告列表")
    @GetMapping
    public Result<PageResult<Announcement>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String keyword) {
        
        Page<Announcement> p = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已发布的公告 (status = 1)
        wrapper.eq(Announcement::getStatus, 1);
        
        // 按类型筛选
        if (type != null) {
            wrapper.eq(Announcement::getType, type);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(Announcement::getTitle, keyword)
                .or()
                .like(Announcement::getContent, keyword)
            );
        }
        
        // 置顶优先，然后按发布时间倒序
        wrapper.orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getPublishTime);
        
        Page<Announcement> result = announcementService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @ApiOperation("获取公告详情")
    @GetMapping("/{id}")
    public Result<Announcement> detail(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        if (announcement == null || announcement.getStatus() != 1) {
            return Result.failure("公告不存在或已下架");
        }
        
        // 增加浏览次数
        announcement.setViewCount(announcement.getViewCount() == null ? 1 : announcement.getViewCount() + 1);
        announcementService.updateById(announcement);
        
        return Result.success(announcement);
    }
}
