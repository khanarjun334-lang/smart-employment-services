package com.niit.hht.modules.job.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 职位信息DTO
 */
@Data
public class JobPositionDTO {

    private Long id;

    private Long companyId;

    @NotBlank(message = "职位名称不能为空")
    private String positionName;

    private Long categoryId;

    @NotNull(message = "职位类型不能为空")
    private Integer positionType;  // 1-全职,2-兼职,3-实习

    private String education;  // 学历要求

    private String workYears;  // 工作经验要求

    private String salaryRange;  // 薪资范围

    private String city;  // 工作城市

    private String workAddress;  // 工作地址

    private Integer recruiterCount;  // 招聘人数

    @NotBlank(message = "职位描述不能为空")
    private String jobDescription;  // 职位描述

    private String jobRequirements;  // 任职要求

    private String welfare;  // 福利待遇

    private Integer status;  // 状态:0-待审核,1-招聘中,2-已暂停,3-已结束

    private Integer viewCount;  // 浏览次数

    private Integer applicationCount;  // 投递次数

    private LocalDateTime publishTime;  // 发布时间

    private LocalDateTime expireTime;  // 过期时间

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // 扩展字段（用于列表展示）
    private String companyName;  // 企业名称
    private String companyLogo;  // 企业Logo
    private String categoryName;  // 职位分类名称
    private LocalDateTime collectTime;  // 收藏时间（用于收藏列表）
    private Long publisherId;  // 发布者ID（用于聊天功能）
}
