package com.niit.hht.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String email;

    private String phone;

    private String avatar;

    /** 1-求职者,2-企业,3-高校,4-管理员 */
    private Integer userType;

    /** 所属高校ID（学生账号绑定） */
    private Long universityId;

    /** 学号 */
    private String studentNo;

    /** 专业 */
    private String major;

    /** 年级/届（如：2024届） */
    private String grade;

    /** 班级 */
    private String className;

    /** 0-禁用,1-正常,2-待审核 */
    private Integer status;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 0-未删除,1-已删除 */
    private Integer deleted;
}
