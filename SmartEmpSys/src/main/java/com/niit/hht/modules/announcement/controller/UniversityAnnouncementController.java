package com.niit.hht.modules.announcement.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.announcement.entity.Announcement;
import com.niit.hht.modules.announcement.service.AnnouncementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 高校端资讯管理控制器
 */
@Api(tags = "高校端-资讯管理")
@RestController
@RequestMapping("/api/university/announcements")
@RequiredArgsConstructor
public class UniversityAnnouncementController {

    private final AnnouncementService announcementService;

    /**
     * 获取高校发布的资讯列表（只能看到自己发布的）
     */
    @ApiOperation("获取资讯列表")
    @GetMapping
    public Result<PageResult<Announcement>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        Page<Announcement> p = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询当前高校发布的资讯
        wrapper.eq(Announcement::getPublisherId, userId);
        wrapper.eq(Announcement::getPublisherType, 2); // 2-高校
        
        if (StringUtils.hasText(title)) {
            wrapper.like(Announcement::getTitle, title);
        }
        if (type != null) {
            wrapper.eq(Announcement::getType, type);
        }
        if (status != null) {
            wrapper.eq(Announcement::getStatus, status);
        }
        
        wrapper.orderByDesc(Announcement::getCreateTime);
        
        Page<Announcement> result = announcementService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    /**
     * 获取资讯详情
     */
    @ApiOperation("获取资讯详情")
    @GetMapping("/{id}")
    public Result<Announcement> detail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Announcement announcement = announcementService.getById(id);
        if (announcement == null) {
            return Result.failure("资讯不存在");
        }
        
        // 验证是否是自己发布的
        if (!userId.equals(announcement.getPublisherId())) {
            return Result.failure("无权查看此资讯");
        }
        
        return Result.success(announcement);
    }

    /**
     * 创建资讯
     */
    @ApiOperation("创建资讯")
    @PostMapping
    public Result<Void> create(@RequestBody Announcement announcement) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        announcement.setPublisherId(userId);
        announcement.setPublisherType(2); // 2-高校
        announcement.setViewCount(0);
        announcement.setIsTop(0);
        announcement.setCreateTime(LocalDateTime.now());
        
        // 如果状态是已发布，设置发布时间
        if (announcement.getStatus() != null && announcement.getStatus() == 1) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        
        announcementService.save(announcement);
        return Result.success();
    }

    /**
     * 更新资讯
     */
    @ApiOperation("更新资讯")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Announcement announcement) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 验证是否是自己发布的
        Announcement existing = announcementService.getById(id);
        if (existing == null) {
            return Result.failure("资讯不存在");
        }
        if (!userId.equals(existing.getPublisherId())) {
            return Result.failure("无权修改此资讯");
        }
        
        announcement.setId(id);
        announcement.setUpdateTime(LocalDateTime.now());
        
        // 如果从草稿变为已发布，设置发布时间
        if (existing.getStatus() == 0 && announcement.getStatus() != null && announcement.getStatus() == 1) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        
        announcementService.updateById(announcement);
        return Result.success();
    }

    /**
     * 更新资讯状态（发布/下架）
     */
    @ApiOperation("更新资讯状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Announcement statusData) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 验证是否是自己发布的
        Announcement existing = announcementService.getById(id);
        if (existing == null) {
            return Result.failure("资讯不存在");
        }
        if (!userId.equals(existing.getPublisherId())) {
            return Result.failure("无权修改此资讯");
        }
        
        Announcement update = new Announcement();
        update.setId(id);
        update.setStatus(statusData.getStatus());
        update.setUpdateTime(LocalDateTime.now());
        
        // 如果是发布操作，设置发布时间
        if (statusData.getStatus() == 1 && existing.getPublishTime() == null) {
            update.setPublishTime(LocalDateTime.now());
        }
        
        announcementService.updateById(update);
        return Result.success();
    }

    /**
     * 删除资讯
     */
    @ApiOperation("删除资讯")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 验证是否是自己发布的
        Announcement existing = announcementService.getById(id);
        if (existing == null) {
            return Result.failure("资讯不存在");
        }
        if (!userId.equals(existing.getPublisherId())) {
            return Result.failure("无权删除此资讯");
        }
        
        announcementService.removeById(id);
        return Result.success();
    }
}
