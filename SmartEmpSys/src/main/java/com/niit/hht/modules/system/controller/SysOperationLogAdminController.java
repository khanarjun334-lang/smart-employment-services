package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysOperationLog;
import com.niit.hht.modules.system.service.SysOperationLogService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "操作日志管理")
@RestController
@RequestMapping("/api/admin/operation-logs")
public class SysOperationLogAdminController {

    private final SysOperationLogService sysOperationLogService;

    public SysOperationLogAdminController(SysOperationLogService sysOperationLogService) {
        this.sysOperationLogService = sysOperationLogService;
    }

    @GetMapping
    public Result<PageResult<SysOperationLog>> page(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) Long userId,
                                                    @RequestParam(required = false) String module) {
        Page<SysOperationLog> p = new Page<>(page, size);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SysOperationLog::getUserId, userId);
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq(SysOperationLog::getModule, module);
        }
        wrapper.orderByDesc(SysOperationLog::getCreateTime);
        Page<SysOperationLog> result = sysOperationLogService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<SysOperationLog> detail(@PathVariable Long id) {
        return Result.success(sysOperationLogService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysOperationLogService.removeById(id);
        return Result.success();
    }
}
