package com.niit.hht.modules.company.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 企业信息DTO
 */
@Data
public class CompanyDTO {

    private Long id;

    private Long userId;

    @NotBlank(message = "企业名称不能为空")
    private String companyName;

    private String companyLogo;

    private String companyType;  // 企业类型:国企/私企/外企/合资

    private String industry;  // 所属行业

    private String scale;  // 企业规模

    private String registeredCapital;  // 注册资本

    private LocalDate establishDate;  // 成立日期

    private String legalPerson;  // 法人代表

    private String businessLicense;  // 营业执照

    private String address;  // 企业地址

    private String city;  // 所在城市

    private String website;  // 企业官网

    private String description;  // 企业简介

    private String welfare;  // 企业福利

    private Integer verifyStatus;  // 认证状态:0-未认证,1-认证中,2-已认证,3-认证失败

    private LocalDateTime verifyTime;  // 认证时间

    private String contactPerson;  // 联系人

    private String contactPhone;  // 联系电话

    private String contactEmail;  // 联系邮箱

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
