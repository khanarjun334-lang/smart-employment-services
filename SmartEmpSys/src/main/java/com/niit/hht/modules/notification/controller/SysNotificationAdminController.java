package com.niit.hht.modules.notification.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.notification.entity.SysNotification;
import com.niit.hht.modules.notification.service.SysNotificationService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "系统通知管理")
@RestController
@RequestMapping("/api/admin/notifications")
public class SysNotificationAdminController {

    private final SysNotificationService sysNotificationService;

    public SysNotificationAdminController(SysNotificationService sysNotificationService) {
        this.sysNotificationService = sysNotificationService;
    }

    @GetMapping
    public Result<PageResult<SysNotification>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) Long userId,
                                                    @RequestParam(required = false) Integer type) {
        Page<SysNotification> p = new Page<>(page, size);
        LambdaQueryWrapper<SysNotification> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SysNotification::getUserId, userId);
        }
        if (type != null) {
            wrapper.eq(SysNotification::getType, type);
        }
        Page<SysNotification> result = sysNotificationService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<SysNotification> detail(@PathVariable Long id) {
        return Result.success(sysNotificationService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody SysNotification notification) {
        sysNotificationService.save(notification);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysNotification notification) {
        notification.setId(id);
        sysNotificationService.updateById(notification);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysNotificationService.removeById(id);
        return Result.success();
    }
}
