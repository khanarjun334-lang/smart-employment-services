package com.niit.hht.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.system.entity.SysPermission;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {
    
    /**
     * 批量修改权限状态
     * @param ids 权限ID列表
     * @param status 状态值
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
