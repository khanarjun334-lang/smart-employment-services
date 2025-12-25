package com.niit.hht.modules.system.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.FileUploadUtils;
import com.niit.hht.common.utils.JwtUtils;
import com.niit.hht.common.utils.PasswordUtils;
import com.niit.hht.modules.system.dto.UpdatePasswordRequest;
import com.niit.hht.modules.system.dto.UpdateUserInfoRequest;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * 用户个人信息管理
 */
@Api(tags = "用户个人信息")
@RestController
@RequestMapping("/api/user")
public class UserInfoController {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private FileUploadUtils fileUploadUtils;

    /**
     * 获取当前用户信息
     */
    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<SysUser> getUserInfo(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        SysUser user = userMapper.selectById(userId);
        if (user != null) {
            // 清空密码
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @ApiOperation("更新用户信息")
    @PutMapping("/info")
    public Result<String> updateUserInfo(HttpServletRequest request, 
                                         @Valid @RequestBody UpdateUserInfoRequest updateRequest) {
        Long userId = getCurrentUserId(request);
        SysUser user = userMapper.selectById(userId);
        
        if (user == null) {
            return Result.failure("用户不存在");
        }

        // 更新用户信息
        if (updateRequest.getEmail() != null) {
            user.setEmail(updateRequest.getEmail());
        }
        if (updateRequest.getPhone() != null) {
            user.setPhone(updateRequest.getPhone());
        }
        if (updateRequest.getAvatar() != null) {
            user.setAvatar(updateRequest.getAvatar());
        }
        user.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(user);
        return Result.success("更新成功");
    }

    /**
     * 修改密码
     */
    @ApiOperation("修改密码")
    @PutMapping("/password")
    public Result<String> updatePassword(HttpServletRequest request, 
                                         @Valid @RequestBody UpdatePasswordRequest updateRequest) {
        Long userId = getCurrentUserId(request);
        SysUser user = userMapper.selectById(userId);
        
        if (user == null) {
            return Result.failure("用户不存在");
        }

        // 验证旧密码
        if (!PasswordUtils.matches(updateRequest.getOldPassword(), user.getPassword())) {
            return Result.failure("旧密码错误");
        }

        // 更新密码
        user.setPassword(PasswordUtils.encrypt(updateRequest.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);

        return Result.success("密码修改成功");
    }

    /**
     * 上传头像
     */
    @ApiOperation("上传头像")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(HttpServletRequest request, 
                                       @RequestParam("file") MultipartFile file) {
        try {
            Long userId = getCurrentUserId(request);
            SysUser user = userMapper.selectById(userId);
            
            if (user == null) {
                return Result.failure("用户不存在");
            }

            // 删除旧头像
            if (user.getAvatar() != null) {
                fileUploadUtils.delete(user.getAvatar());
            }

            // 上传新头像
            String avatarUrl = fileUploadUtils.upload(file);
            user.setAvatar(avatarUrl);
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);

            return Result.success(avatarUrl);
        } catch (Exception e) {
            return Result.failure("上传失败：" + e.getMessage());
        }
    }

    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtils.getUserIdFromToken(token);
        }
        throw new RuntimeException("未登录");
    }
}
