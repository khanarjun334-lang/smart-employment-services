package com.niit.hht.modules.university.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("university_company_coop")
public class UniversityCompanyCoop {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long universityId;

    private Long companyId;

    private String coopType;

    private String coopContent;

    private LocalDate startDate;

    private LocalDate endDate;

    private String contactPerson;

    private String contactPhone;

    private String agreementFile;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
