package com.niit.hht.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.system.entity.SysPermission;
import com.niit.hht.modules.system.mapper.SysPermissionMapper;
import com.niit.hht.modules.system.service.SysPermissionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Override
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        LambdaUpdateWrapper<SysPermission> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(SysPermission::getId, ids)
                .set(SysPermission::getStatus, status);
        this.update(updateWrapper);
    }
}
