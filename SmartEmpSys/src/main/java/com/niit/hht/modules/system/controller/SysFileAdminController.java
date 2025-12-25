package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysFile;
import com.niit.hht.modules.system.service.SysFileService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "文件管理")
@RestController
@RequestMapping("/api/admin/files")
public class SysFileAdminController {

    private final SysFileService sysFileService;

    public SysFileAdminController(SysFileService sysFileService) {
        this.sysFileService = sysFileService;
    }

    @GetMapping
    public Result<PageResult<SysFile>> page(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) Long uploaderId,
                                            @RequestParam(required = false) String module) {
        Page<SysFile> p = new Page<>(page, size);
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        if (uploaderId != null) {
            wrapper.eq(SysFile::getUploaderId, uploaderId);
        }
        if (module != null && !module.isEmpty()) {
            wrapper.eq(SysFile::getModule, module);
        }
        wrapper.orderByDesc(SysFile::getCreateTime);
        Page<SysFile> result = sysFileService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<SysFile> detail(@PathVariable Long id) {
        return Result.success(sysFileService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysFileService.removeById(id);
        return Result.success();
    }
}
