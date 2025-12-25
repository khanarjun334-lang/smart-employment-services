package com.niit.hht.modules.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import com.niit.hht.modules.system.service.SysUserService;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}
