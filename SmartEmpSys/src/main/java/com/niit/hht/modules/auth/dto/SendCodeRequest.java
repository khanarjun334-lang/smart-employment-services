package com.niit.hht.modules.auth.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 发送验证码请求DTO
 */
@Data
public class SendCodeRequest {

    /**
     * 目标：邮箱或手机号
     */
    @NotBlank(message = "目标不能为空")
    private String target;

    /**
     * 类型：email-邮箱 phone-手机
     */
    @NotBlank(message = "类型不能为空")
    private String type;
}
