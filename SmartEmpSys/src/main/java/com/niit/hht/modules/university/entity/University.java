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

    /** 学校Logo */
    private String logo;

    /** 办学许可证/资质证明 */
    private String licenseCert;

    /** 认证状态: 0-未认证,1-认证中,2-已认证,3-认证失败 */
    private Integer verifyStatus;

    /** 认证时间 */
    private LocalDateTime verifyTime;

    /** 审核备注 */
    private String verifyRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
