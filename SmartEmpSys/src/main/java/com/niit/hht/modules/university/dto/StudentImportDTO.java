package com.niit.hht.modules.university.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * 学生导入DTO
 */
@Data
public class StudentImportDTO {
    
    /** 用户名（登录账号） */
    private String username;
    
    /** 密码 */
    private String password;
    
    /** 加密后的密码（内部使用，不序列化） */
    @JsonIgnore
    private String encodedPassword;
    
    /** 学号 */
    private String studentNo;
    
    /** 姓名 */
    private String realName;
    
    /** 专业 */
    private String major;
    
    /** 年级/届 */
    private String grade;
    
    /** 班级 */
    private String className;
    
    /** 手机号 */
    private String phone;
    
    /** 邮箱（可选） */
    private String email;
}
