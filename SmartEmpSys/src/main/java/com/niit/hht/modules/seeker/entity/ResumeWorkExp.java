package com.niit.hht.modules.seeker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("resume_work_exp")
public class ResumeWorkExp {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resumeId;

    private String companyName;

    private String position;

    private String department;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer isCurrent;

    private String description;

    private Integer sortOrder;
}
