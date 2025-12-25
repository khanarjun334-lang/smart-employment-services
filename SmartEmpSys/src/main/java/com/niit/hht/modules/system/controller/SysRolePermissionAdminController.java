package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysRolePermission;
import com.niit.hht.modules.system.service.SysRolePermissionService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "角色权限关系管理")
@RestController
@RequestMapping("/api/admin/role-permissions")
public class SysRolePermissionAdminController {

    private final SysRolePermissionService sysRolePermissionService;

    public SysRolePermissionAdminController(SysRolePermissionService sysRolePermissionService) {
        this.sysRolePermissionService = sysRolePermissionService;
    }

    @GetMapping
    public Result<PageResult<SysRolePermission>> page(@RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long size,
                                                      @RequestParam(required = false) Long roleId,
                                                      @RequestParam(required = false) Long permissionId) {
        Page<SysRolePermission> p = new Page<>(page, size);
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        if (roleId != null) {
            wrapper.eq(SysRolePermission::getRoleId, roleId);
        }
        if (permissionId != null) {
            wrapper.eq(SysRolePermission::getPermissionId, permissionId);
        }
        Page<SysRolePermission> result = sysRolePermissionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<SysRolePermission> detail(@PathVariable Long id) {
        return Result.success(sysRolePermissionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody SysRolePermission rolePermission) {
        sysRolePermissionService.save(rolePermission);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysRolePermission rolePermission) {
        rolePermission.setId(id);
        sysRolePermissionService.updateById(rolePermission);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysRolePermissionService.removeById(id);
        return Result.success();
    }
}
