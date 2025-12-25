package com.niit.hht.modules.announcement.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.announcement.entity.AnnouncementSubscription;
import com.niit.hht.modules.announcement.service.AnnouncementSubscriptionService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "资讯订阅管理")
@RestController
@RequestMapping("/api/admin/announcement-subscriptions")
public class AnnouncementSubscriptionAdminController {

    private final AnnouncementSubscriptionService subscriptionService;

    public AnnouncementSubscriptionAdminController(AnnouncementSubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public Result<PageResult<AnnouncementSubscription>> page(@RequestParam(defaultValue = "1") long page,
                                                             @RequestParam(defaultValue = "10") long size,
                                                             @RequestParam(required = false) Long userId,
                                                             @RequestParam(required = false) Integer status) {
        Page<AnnouncementSubscription> p = new Page<>(page, size);
        LambdaQueryWrapper<AnnouncementSubscription> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(AnnouncementSubscription::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(AnnouncementSubscription::getStatus, status);
        }
        Page<AnnouncementSubscription> result = subscriptionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<AnnouncementSubscription> detail(@PathVariable Long id) {
        return Result.success(subscriptionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody AnnouncementSubscription subscription) {
        subscriptionService.save(subscription);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody AnnouncementSubscription subscription) {
        subscription.setId(id);
        subscriptionService.updateById(subscription);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        subscriptionService.removeById(id);
        return Result.success();
    }
}
