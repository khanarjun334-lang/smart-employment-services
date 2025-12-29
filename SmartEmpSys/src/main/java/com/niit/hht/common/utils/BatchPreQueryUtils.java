package com.niit.hht.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.modules.system.entity.SysRole;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysRoleService;
import com.niit.hht.modules.system.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 批量预查询工具类
 * 用于批量导入时预先查询已存在的数据，避免逐条查询
 * 
 * Requirements: 6.1, 6.2
 */
@Slf4j
@Component
public class BatchPreQueryUtils {

    /** 每批查询数量 */
    private static final int QUERY_BATCH_SIZE = 1000;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 角色ID缓存
     * key: 角色编码
     * value: 角色ID
     */
    private final Map<String, Long> roleIdCache = new ConcurrentHashMap<>();

    /**
     * 批量查询已存在的用户名
     * @param usernames 用户名列表
     * @return 已存在的用户名集合
     */
    public Set<String> queryExistingUsernames(List<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> existingUsernames = Collections.synchronizedSet(new HashSet<>());
        long startTime = System.currentTimeMillis();

        // 分批查询
        for (int i = 0; i < usernames.size(); i += QUERY_BATCH_SIZE) {
            List<String> batch = usernames.subList(i, Math.min(i + QUERY_BATCH_SIZE, usernames.size()));
            List<SysUser> existingUsers = sysUserService.list(
                    new LambdaQueryWrapper<SysUser>().in(SysUser::getUsername, batch));
            existingUsers.forEach(u -> existingUsernames.add(u.getUsername()));
        }

        log.debug("查询已存在用户名完成，查询数量: {}, 已存在数量: {}, 耗时: {}ms",
                usernames.size(), existingUsernames.size(), System.currentTimeMillis() - startTime);
        return existingUsernames;
    }

    /**
     * 批量查询已存在的学号（指定高校）
     * @param studentNos 学号列表
     * @param universityId 高校ID
     * @return 已存在的学号集合
     */
    public Set<String> queryExistingStudentNos(List<String> studentNos, Long universityId) {
        if (studentNos == null || studentNos.isEmpty() || universityId == null) {
            return Collections.emptySet();
        }

        Set<String> existingStudentNos = Collections.synchronizedSet(new HashSet<>());
        long startTime = System.currentTimeMillis();

        // 分批查询
        for (int i = 0; i < studentNos.size(); i += QUERY_BATCH_SIZE) {
            List<String> batch = studentNos.subList(i, Math.min(i + QUERY_BATCH_SIZE, studentNos.size()));
            List<SysUser> existingUsers = sysUserService.list(
                    new LambdaQueryWrapper<SysUser>()
                            .in(SysUser::getStudentNo, batch)
                            .eq(SysUser::getUniversityId, universityId));
            existingUsers.forEach(u -> existingStudentNos.add(u.getStudentNo()));
        }

        log.debug("查询已存在学号完成，查询数量: {}, 已存在数量: {}, 耗时: {}ms",
                studentNos.size(), existingStudentNos.size(), System.currentTimeMillis() - startTime);
        return existingStudentNos;
    }

    /**
     * 批量查询已存在的用户名和学号
     * @param usernames 用户名列表
     * @param studentNos 学号列表
     * @param universityId 高校ID
     * @return 预查询结果
     */
    public PreQueryResult queryExistingUsernamesAndStudentNos(
            List<String> usernames, List<String> studentNos, Long universityId) {
        
        PreQueryResult result = new PreQueryResult();
        long startTime = System.currentTimeMillis();

        // 并行查询用户名和学号
        result.setExistingUsernames(queryExistingUsernames(usernames));
        result.setExistingStudentNos(queryExistingStudentNos(studentNos, universityId));

        log.info("预查询完成，用户名已存在: {}, 学号已存在: {}, 总耗时: {}ms",
                result.getExistingUsernames().size(), 
                result.getExistingStudentNos().size(),
                System.currentTimeMillis() - startTime);
        
        return result;
    }

    /**
     * 获取角色ID（带缓存）
     * @param roleCode 角色编码
     * @return 角色ID，不存在返回null
     */
    public Long getRoleId(String roleCode) {
        if (roleCode == null || roleCode.isEmpty()) {
            return null;
        }

        return roleIdCache.computeIfAbsent(roleCode, code -> {
            SysRole role = sysRoleService.getOne(
                    new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, code));
            if (role != null) {
                log.debug("缓存角色ID: {} -> {}", code, role.getId());
                return role.getId();
            }
            return null;
        });
    }

    /**
     * 获取求职者角色ID（带缓存）
     * @return 求职者角色ID
     */
    public Long getSeekerRoleId() {
        return getRoleId("SEEKER");
    }

    /**
     * 获取高校管理员角色ID（带缓存）
     * @return 高校管理员角色ID
     */
    public Long getUniversityAdminRoleId() {
        return getRoleId("UNIVERSITY_ADMIN");
    }

    /**
     * 获取企业管理员角色ID（带缓存）
     * @return 企业管理员角色ID
     */
    public Long getCompanyAdminRoleId() {
        return getRoleId("COMPANY_ADMIN");
    }

    /**
     * 预热角色缓存
     * 提前加载常用角色ID，避免批量操作时的首次查询延迟
     */
    public void warmUpRoleCache() {
        long startTime = System.currentTimeMillis();
        
        // 加载所有角色
        List<SysRole> allRoles = sysRoleService.list();
        for (SysRole role : allRoles) {
            roleIdCache.put(role.getRoleCode(), role.getId());
        }
        
        log.info("角色缓存预热完成，缓存数量: {}, 耗时: {}ms", 
                roleIdCache.size(), System.currentTimeMillis() - startTime);
    }

    /**
     * 清除角色缓存
     */
    public void clearRoleCache() {
        roleIdCache.clear();
        log.debug("角色缓存已清除");
    }

    /**
     * 获取角色缓存大小
     * @return 缓存大小
     */
    public int getRoleCacheSize() {
        return roleIdCache.size();
    }

    /**
     * 预查询结果
     */
    public static class PreQueryResult {
        private Set<String> existingUsernames = new HashSet<>();
        private Set<String> existingStudentNos = new HashSet<>();

        public Set<String> getExistingUsernames() {
            return existingUsernames;
        }

        public void setExistingUsernames(Set<String> existingUsernames) {
            this.existingUsernames = existingUsernames;
        }

        public Set<String> getExistingStudentNos() {
            return existingStudentNos;
        }

        public void setExistingStudentNos(Set<String> existingStudentNos) {
            this.existingStudentNos = existingStudentNos;
        }

        /**
         * 检查用户名是否已存在
         * @param username 用户名
         * @return 是否已存在
         */
        public boolean isUsernameExists(String username) {
            return existingUsernames.contains(username);
        }

        /**
         * 检查学号是否已存在
         * @param studentNo 学号
         * @return 是否已存在
         */
        public boolean isStudentNoExists(String studentNo) {
            return existingStudentNos.contains(studentNo);
        }

        /**
         * 标记用户名为已使用（用于批量导入时的重复检测）
         * @param username 用户名
         * @return 如果之前不存在返回true，已存在返回false
         */
        public boolean markUsernameUsed(String username) {
            return existingUsernames.add(username);
        }

        /**
         * 标记学号为已使用（用于批量导入时的重复检测）
         * @param studentNo 学号
         * @return 如果之前不存在返回true，已存在返回false
         */
        public boolean markStudentNoUsed(String studentNo) {
            return existingStudentNos.add(studentNo);
        }
    }
}
