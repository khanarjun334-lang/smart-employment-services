package com.niit.hht.common.utils;

import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.common.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类
 * 用于获取当前登录用户信息
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户ID
     * @return 用户ID
     * @throws BusinessException 未登录时抛出异常
     */
    public static Long getCurrentUserId() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        return userDetails.getUserId();
    }

    /**
     * 获取当前登录用户名
     * @return 用户名
     * @throws BusinessException 未登录时抛出异常
     */
    public static String getCurrentUsername() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        return userDetails.getUsername();
    }

    /**
     * 获取当前登录用户类型
     * @return 用户类型：1-求职者 2-企业 3-高校 4-管理员
     * @throws BusinessException 未登录时抛出异常
     */
    public static Integer getCurrentUserType() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        return userDetails.getUserType();
    }

    /**
     * 判断当前用户是否已登录
     * @return true-已登录 false-未登录
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        if (!authentication.isAuthenticated()) {
            return false;
        }
        Object principal = authentication.getPrincipal();
        return principal instanceof CustomUserDetails;
    }

    /**
     * 获取当前登录用户详情
     * @return CustomUserDetails
     * @throws BusinessException 未登录时抛出异常
     */
    public static CustomUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("未登录");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return (CustomUserDetails) principal;
        }
        throw new BusinessException("未登录");
    }
}
