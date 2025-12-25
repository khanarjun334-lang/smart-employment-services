package com.niit.hht.modules.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("job_position")
public class JobPosition {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long companyId;

    private Long publisherId;

    private String title;

    private Long categoryId;

    private Integer jobType;

    private String education;

    private String experience;

    private BigDecimal salaryMin;

    private BigDecimal salaryMax;

    private String salaryUnit;

    private String city;

    private String district;

    private String address;

    private Integer recruitNum;

    private String description;

    private String requirement;

    private String welfare;

    private String keywords;

    private Integer viewCount;

    private Integer applyCount;

    private Integer isTop;

    private Integer isUrgent;

    private Integer status;

    private String auditRemark;

    private LocalDateTime publishTime;

    private LocalDateTime expireTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
