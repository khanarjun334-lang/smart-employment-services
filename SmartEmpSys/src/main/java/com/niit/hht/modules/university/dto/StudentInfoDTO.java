package com.niit.hht.modules.university.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学生信息DTO（包含求职数据）
 */
@Data
public class StudentInfoDTO {
    
    // 基本信息
    private Long id;
    private String username;
    private String phone;
    private String email;
    private String avatar;
    private String studentNo;
    private String major;
    private String grade;
    private String className;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime lastLoginTime;
    
    // 求职者信息
    private String realName;
    private Integer gender;
    private String education;
    private String currentCity;
    private Integer jobStatus; // 1-在职看机会,2-离职,3-应届生
    
    // 简历信息
    private Long resumeId;
    private Integer resumeCompleteness; // 简历完整度
    
    // 求职统计
    private Integer applicationCount; // 投递数
    private Integer interviewCount;   // 面试邀约数
    private Integer employedStatus;   // 就业状态：0-未就业,1-已就业
}
