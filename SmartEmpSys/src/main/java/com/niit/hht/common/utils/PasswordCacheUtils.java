package com.niit.hht.common.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 密码加密缓存工具类
 * 用于批量导入时复用相同密码的加密结果，避免重复加密
 */
@Component
public class PasswordCacheUtils {

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 密码加密缓存
     * key: 原始密码
     * value: 加密后的密码
     */
    private final Map<String, String> passwordCache = new ConcurrentHashMap<>();

    /**
     * 默认密码
     */
    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 获取加密后的密码（带缓存）
     * 如果缓存中存在，直接返回缓存的加密结果
     * 如果缓存中不存在，加密后存入缓存并返回
     *
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public String encodeWithCache(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            rawPassword = DEFAULT_PASSWORD;
        }
        
        return passwordCache.computeIfAbsent(rawPassword, passwordEncoder::encode);
    }

    /**
     * 获取默认密码的加密结果（带缓存）
     *
     * @return 加密后的默认密码
     */
    public String getEncodedDefaultPassword() {
        return encodeWithCache(DEFAULT_PASSWORD);
    }

    /**
     * 清除密码缓存
     * 建议在批量操作完成后调用，释放内存
     */
    public void clearCache() {
        passwordCache.clear();
    }

    /**
     * 获取当前缓存大小
     *
     * @return 缓存中的密码数量
     */
    public int getCacheSize() {
        return passwordCache.size();
    }

    /**
     * 预热缓存
     * 提前加密常用密码，避免批量操作时的首次加密延迟
     *
     * @param passwords 需要预热的密码列表
     */
    public void warmUpCache(String... passwords) {
        for (String password : passwords) {
            encodeWithCache(password);
        }
    }

    /**
     * 直接加密密码（不使用缓存）
     * 用于需要每次生成不同加密结果的场景
     *
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public String encodeWithoutCache(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            rawPassword = DEFAULT_PASSWORD;
        }
        return passwordEncoder.encode(rawPassword);
    }
}
