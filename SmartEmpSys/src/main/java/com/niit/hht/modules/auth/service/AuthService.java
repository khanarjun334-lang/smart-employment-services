package com.niit.hht.modules.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.utils.JwtUtils;
import com.niit.hht.common.utils.PasswordUtils;
import com.niit.hht.modules.auth.dto.LoginRequest;
import com.niit.hht.modules.auth.dto.LoginResponse;
import com.niit.hht.modules.auth.dto.RegisterRequest;
import com.niit.hht.modules.system.entity.SysRole;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.entity.SysUserRole;
import com.niit.hht.modules.system.mapper.SysRoleMapper;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import com.niit.hht.modules.system.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务
 */
@Service
public class AuthService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, request.getUsername());
        wrapper.eq(SysUser::getDeleted, 0);
        SysUser user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 验证密码
        if (!PasswordUtils.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成 Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        return new LoginResponse(token, user.getId(), user.getUsername(), user.getUserType());
    }

    /**
     * 用户注册
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 检查用户名是否存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, request.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 根据注册码确定用户类型
        Integer userType = getUserTypeByRegisterCode(request.getRegisterCode());

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtils.encrypt(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUserType(userType);
        user.setStatus(1);  // 默认正常状态
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);

        userMapper.insert(user);

        // 自动分配角色
        assignDefaultRole(user.getId(), user.getUserType());
    }

    /**
     * 根据注册码确定用户类型
     */
    private Integer getUserTypeByRegisterCode(String registerCode) {
        if (registerCode == null || registerCode.isEmpty()) {
            return 1;  // 默认为求职者
        }

        // 注册码规则：
        // SEEKER-XXX  -> 求职者
        // COMPANY-XXX -> 企业
        // UNIV-XXX    -> 高校
        // ADMIN-XXX   -> 管理员
        if (registerCode.startsWith("SEEKER-")) {
            return 1;
        } else if (registerCode.startsWith("COMPANY-")) {
            return 2;
        } else if (registerCode.startsWith("UNIV-")) {
            return 3;
        } else if (registerCode.startsWith("ADMIN-")) {
            return 4;
        } else {
            return 1;  // 默认为求职者
        }
    }

    /**
     * 根据用户类型自动分配默认角色
     */
    private void assignDefaultRole(Long userId, Integer userType) {
        String roleCode = null;
        
        switch (userType) {
            case 1:
                roleCode = "SEEKER";  // 求职者
                break;
            case 2:
                roleCode = "COMPANY";  // 企业
                break;
            case 3:
                roleCode = "UNIVERSITY";  // 高校
                break;
            case 4:
                roleCode = "ADMIN";  // 管理员
                break;
        }

        if (roleCode != null) {
            // 查询角色
            LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRole::getRoleCode, roleCode);
            SysRole role = roleMapper.selectOne(wrapper);

            if (role != null) {
                // 创建用户角色关联
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(role.getId());
                userRoleMapper.insert(userRole);
            }
        }
    }
}
