package com.niit.hht.modules.seeker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resume")
public class Resume {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String resumeName;

    private Long templateId;

    private Integer isDefault;

    private Integer isPublic;

    private Integer viewCount;

    private Integer downloadCount;

    private Integer completeness;

    private Integer status;

    // 个人信息字段
    private String avatar;  // 头像
    private String realName;  // 姓名
    private String email;  // 邮箱
    private String phone;  // 电话
    private String expectedPosition;  // 期望职位
    private String expectedSalary;  // 期望薪资
    private String expectedCity;  // 期望城市
    private String address;  // 现居地址
    private Integer hideAvatar;  // 是否隐藏头像
    private String summary;  // 自我评价

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
