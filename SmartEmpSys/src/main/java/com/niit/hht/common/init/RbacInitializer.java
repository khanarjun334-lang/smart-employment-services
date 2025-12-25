package com.niit.hht.common.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.utils.PasswordUtils;
import com.niit.hht.modules.system.entity.*;
import com.niit.hht.modules.system.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * RBAC权限数据初始化器
 * 在应用启动时自动初始化角色、权限和管理员账号
 */
@Slf4j
@Component
public class RbacInitializer implements ApplicationRunner {

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPermissionMapper permissionMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysRolePermissionMapper rolePermissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) throws Exception {
        log.info("========== 开始初始化RBAC权限数据 ==========");
        
        try {
            // 1. 初始化角色
            initRoles();
            
            // 2. 初始化权限
            initPermissions();
            
            // 3. 分配角色权限
            assignRolePermissions();
            
            // 4. 创建管理员账号
            initAdminUser();
            
            log.info("========== RBAC权限数据初始化完成 ==========");
        } catch (Exception e) {
            log.error("RBAC权限数据初始化失败", e);
            throw e;
        }
    }

    /**
     * 初始化角色
     */
    private void initRoles() {
        log.info("初始化角色...");
        
        String[][] roles = {
            {"管理员", "ADMIN", "系统管理员，拥有所有权限"},
            {"求职者", "SEEKER", "求职者角色"},
            {"企业", "COMPANY", "企业角色"},
            {"高校", "UNIVERSITY", "高校角色"}
        };

        for (String[] roleData : roles) {
            LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRole::getRoleCode, roleData[1]);
            SysRole existing = roleMapper.selectOne(wrapper);

            if (existing == null) {
                SysRole role = new SysRole();
                role.setRoleName(roleData[0]);
                role.setRoleCode(roleData[1]);
                role.setDescription(roleData[2]);
                role.setStatus(1);
                role.setCreateTime(LocalDateTime.now());
                roleMapper.insert(role);
                log.info("创建角色: {}", roleData[0]);
            }
        }
    }

    /**
     * 初始化权限（简化版，仅创建核心权限）
     */
    private void initPermissions() {
        log.info("初始化权限...");
        
        // 检查是否已经初始化
        Long count = permissionMapper.selectCount(null);
        if (count > 0) {
            log.info("权限数据已存在，跳过初始化");
            return;
        }

        // 创建一级菜单
        List<Long> parentIds = new ArrayList<>();
        String[][] menus = {
            {"系统管理", "system", "/system", "1"},
            {"求职者管理", "seeker", "/seeker", "2"},
            {"企业管理", "company", "/company", "3"},
            {"职位管理", "job", "/job", "4"},
            {"高校管理", "university", "/university", "5"}
        };

        for (String[] menu : menus) {
            SysPermission permission = new SysPermission();
            permission.setParentId(0L);
            permission.setName(menu[0]);
            permission.setCode(menu[1]);
            permission.setType(1);  // 菜单类型
            permission.setPath(menu[2]);
            permission.setIcon(menu[1]);
            permission.setSortOrder(Integer.parseInt(menu[3]));
            permission.setStatus(1);
            permissionMapper.insert(permission);
            parentIds.add(permission.getId());
            log.info("创建菜单: {}", menu[0]);
        }
    }

    /**
     * 为角色分配权限
     */
    private void assignRolePermissions() {
        log.info("为角色分配权限...");
        
        // 为管理员分配所有权限
        LambdaQueryWrapper<SysRole> adminWrapper = new LambdaQueryWrapper<>();
        adminWrapper.eq(SysRole::getRoleCode, "ADMIN");
        SysRole adminRole = roleMapper.selectOne(adminWrapper);
        
        if (adminRole != null) {
            List<SysPermission> allPermissions = permissionMapper.selectList(null);
            for (SysPermission permission : allPermissions) {
                LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(SysRolePermission::getRoleId, adminRole.getId());
                wrapper.eq(SysRolePermission::getPermissionId, permission.getId());
                
                if (rolePermissionMapper.selectCount(wrapper) == 0) {
                    SysRolePermission rp = new SysRolePermission();
                    rp.setRoleId(adminRole.getId());
                    rp.setPermissionId(permission.getId());
                    rolePermissionMapper.insert(rp);
                }
            }
            log.info("为管理员角色分配所有权限");
        }
    }

    /**
     * 创建默认管理员账号
     */
    private void initAdminUser() {
        log.info("创建默认管理员账号...");
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, "admin");
        SysUser existing = userMapper.selectOne(wrapper);

        if (existing == null) {
            // 创建管理员用户
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(PasswordUtils.encrypt("admin123"));
            admin.setEmail("admin@example.com");
            admin.setPhone("13800138000");
            admin.setUserType(4);  // 管理员
            admin.setStatus(1);
            admin.setCreateTime(LocalDateTime.now());
            admin.setUpdateTime(LocalDateTime.now());
            admin.setDeleted(0);
            userMapper.insert(admin);

            // 分配管理员角色
            LambdaQueryWrapper<SysRole> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.eq(SysRole::getRoleCode, "ADMIN");
            SysRole adminRole = roleMapper.selectOne(roleWrapper);

            if (adminRole != null) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(admin.getId());
                userRole.setRoleId(adminRole.getId());
                userRoleMapper.insert(userRole);
            }

            log.info("创建默认管理员账号: admin/admin123");
        } else {
            log.info("管理员账号已存在，跳过创建");
        }
    }
}
