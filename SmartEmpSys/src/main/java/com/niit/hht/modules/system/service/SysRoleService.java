package com.niit.hht.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.system.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    
    /**
     * 批量更新角色状态
     * @param ids 角色ID列表
     * @param status 状态值
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
