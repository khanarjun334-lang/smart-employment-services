package com.niit.hht.modules.seeker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("job_seeker")
public class JobSeeker {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String realName;

    private Integer gender;

    private LocalDate birthday;

    private String idCard;

    private String education;

    private String graduateSchool;

    private String major;

    private Integer graduateYear;

    private Integer workYears;

    private String currentCity;

    private String expectedCity;

    private Double expectedSalaryMin;

    private Double expectedSalaryMax;

    private String expectedIndustry;

    private String expectedPosition;

    private Integer jobStatus;

    private String selfIntroduction;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
