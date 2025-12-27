package com.niit.hht.modules.seeker.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 求职者个人资料DTO
 */
@Data
public class JobSeekerDTO {

    private Long id;

    private Long userId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别：0-女 1-男
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private LocalDate birthday;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机号（来自sys_user表）
     */
    private String phone;

    /**
     * 邮箱（来自sys_user表）
     */
    private String email;

    /**
     * 学历
     */
    private String education;

    /**
     * 毕业院校
     */
    private String graduateSchool;

    /**
     * 专业
     */
    private String major;

    /**
     * 毕业年份
     */
    private Integer graduateYear;

    /**
     * 工作年限
     */
    private String workYears;

    /**
     * 当前所在城市
     */
    private String currentCity;

    /**
     * 期望工作城市
     */
    private String expectedCity;

    /**
     * 期望薪资下限
     */
    private Double expectedSalaryMin;

    /**
     * 期望薪资上限
     */
    private Double expectedSalaryMax;

    /**
     * 期望行业
     */
    private String expectedIndustry;

    /**
     * 期望职位
     */
    private String expectedPosition;

    /**
     * 求职状态：1-在职看机会 2-离职找工作 3-暂不考虑
     */
    private Integer jobStatus;

    /**
     * 自我介绍
     */
    private String selfIntroduction;
}
