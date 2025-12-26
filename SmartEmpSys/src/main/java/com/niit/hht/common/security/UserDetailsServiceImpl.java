package com.niit.hht.common.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.modules.system.entity.SysPermission;
import com.niit.hht.modules.system.entity.SysRole;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.mapper.SysPermissionMapper;
import com.niit.hht.modules.system.mapper.SysRoleMapper;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security UserDetailsService 实现
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        wrapper.eq(SysUser::getDeleted, 0);
        SysUser sysUser = userMapper.selectOne(wrapper);

        if (sysUser == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 检查用户状态
        if (sysUser.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被禁用");
        }

        // 获取用户角色和权限
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // 查询用户角色
        List<SysRole> roles = roleMapper.selectRolesByUserId(sysUser.getId());
        for (SysRole role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleCode()));
        }
        
        // 查询用户权限
        List<SysPermission> permissions = permissionMapper.selectPermissionsByUserId(sysUser.getId());
        for (SysPermission permission : permissions) {
            if (permission.getCode() != null && !permission.getCode().isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(permission.getCode()));
            }
        }

        // 返回自定义的CustomUserDetails，包含userId和userType
        return new CustomUserDetails(
                sysUser.getId(),
                sysUser.getUsername(),
                sysUser.getPassword(),
                sysUser.getUserType(),
                sysUser.getStatus() == 1,
                authorities
        );
    }
}
