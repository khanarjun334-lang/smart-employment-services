package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysUserRole;
import com.niit.hht.modules.system.service.SysUserRoleService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "用户角色关系管理")
@RestController
@RequestMapping("/api/admin/user-roles")
public class SysUserRoleAdminController {

    private final SysUserRoleService sysUserRoleService;

    public SysUserRoleAdminController(SysUserRoleService sysUserRoleService) {
        this.sysUserRoleService = sysUserRoleService;
    }

    @GetMapping
    public Result<PageResult<SysUserRole>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long userId,
                                                @RequestParam(required = false) Long roleId) {
        Page<SysUserRole> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SysUserRole::getUserId, userId);
        }
        if (roleId != null) {
            wrapper.eq(SysUserRole::getRoleId, roleId);
        }
        Page<SysUserRole> result = sysUserRoleService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<SysUserRole> detail(@PathVariable Long id) {
        return Result.success(sysUserRoleService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody SysUserRole userRole) {
        sysUserRoleService.save(userRole);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysUserRole userRole) {
        userRole.setId(id);
        sysUserRoleService.updateById(userRole);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserRoleService.removeById(id);
        return Result.success();
    }
}
