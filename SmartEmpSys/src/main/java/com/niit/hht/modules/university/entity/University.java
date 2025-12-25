package com.niit.hht.modules.university.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("university")
public class University {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String universityName;

    private String universityCode;

    private String universityType;

    private String province;

    private String city;

    private String address;

    private String website;

    private String contactPerson;

    private String contactPhone;

    private String description;

    private Integer verifyStatus;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
