package com.niit.hht.modules.university.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("student_employment")
public class StudentEmployment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long universityId;

    private Long studentId;

    private String studentName;

    private String studentNo;

    private String major;

    private String grade;

    private Integer type;

    private String companyName;

    private String position;

    private BigDecimal salary;

    private String city;

    private String industry;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
