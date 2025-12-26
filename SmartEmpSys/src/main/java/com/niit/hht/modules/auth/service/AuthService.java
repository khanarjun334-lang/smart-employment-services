package com.niit.hht.modules.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.utils.JwtUtils;
import com.niit.hht.common.utils.PasswordUtils;
import com.niit.hht.modules.auth.dto.LoginRequest;
import com.niit.hht.modules.auth.dto.LoginResponse;
import com.niit.hht.modules.auth.dto.RegisterRequest;
import com.niit.hht.modules.auth.dto.CurrentUserDTO;
import com.niit.hht.modules.auth.dto.ResetPasswordRequest;
import com.niit.hht.modules.auth.dto.SendCodeRequest;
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
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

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
     * 验证码缓存（Mock实现，生产环境应使用Redis）
     * key: target(email/phone), value: code
     */
    private final Map<String, String> verificationCodeCache = new ConcurrentHashMap<>();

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

    /**
     * 获取当前用户信息
     */
    public CurrentUserDTO getCurrentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        CurrentUserDTO dto = new CurrentUserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setUserType(user.getUserType());
        dto.setAvatar(user.getAvatar());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRealName(user.getUsername()); // SysUser没有realName字段，使用username代替
        return dto;
    }

    /**
     * 刷新Token
     */
    public String refreshToken(String token) {
        if (!jwtUtils.validateToken(token)) {
            throw new RuntimeException("Token无效或已过期");
        }
        return jwtUtils.refreshToken(token);
    }

    /**
     * 发送验证码（Mock实现）
     */
    public void sendVerificationCode(SendCodeRequest request) {
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(1000000));
        
        // 存储验证码（Mock实现，实际应存入Redis并设置过期时间）
        verificationCodeCache.put(request.getTarget(), code);
        
        // Mock: 打印验证码到控制台（实际应发送邮件或短信）
        System.out.println("【智慧就业平台】验证码: " + code + " (发送到: " + request.getTarget() + ")");
    }

    /**
     * 重置密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordRequest request) {
        // 验证验证码
        String cachedCode = verificationCodeCache.get(request.getTarget());
        if (cachedCode == null || !cachedCode.equals(request.getCode())) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 查询用户（通过邮箱或手机号）
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);
        wrapper.and(w -> w.eq(SysUser::getEmail, request.getTarget())
                         .or()
                         .eq(SysUser::getPhone, request.getTarget()));
        SysUser user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 更新密码
        user.setPassword(PasswordUtils.encrypt(request.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 清除验证码
        verificationCodeCache.remove(request.getTarget());
    }
}
