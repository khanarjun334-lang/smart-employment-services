package com.niit.hht.modules.auth.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 刷新Token请求DTO
 */
@Data
public class RefreshTokenRequest {

    /**
     * 当前Token
     */
    @NotBlank(message = "Token不能为空")
    private String token;
}
