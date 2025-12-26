package com.niit.hht.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.system.entity.SysUser;

import java.util.List;

public interface SysUserService extends IService<SysUser> {
    
    /**
     * 批量更新用户状态
     * @param ids 用户ID列表
     * @param status 状态值
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
