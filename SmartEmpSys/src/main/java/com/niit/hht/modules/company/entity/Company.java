package com.niit.hht.modules.company.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("company")
public class Company {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String companyName;

    private String companyLogo;

    private String companyType;

    private String industry;

    private String scale;

    private String registeredCapital;

    private LocalDate establishDate;

    private String legalPerson;

    private String businessLicense;

    private String address;

    private String city;

    private String website;

    private String description;

    private String welfare;

    private Integer verifyStatus;

    private LocalDateTime verifyTime;

    /**
     * 状态：0-未认证 1-已认证
     */
    private Integer status;

    private String contactPerson;

    private String contactPhone;

    private String contactEmail;

    private String companySize;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
    
    /**
     * 在招职位数量（非数据库字段）
     */
    @TableField(exist = false)
    private Long jobCount;
}
