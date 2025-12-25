package com.niit.hht.modules.seeker.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 工作经历DTO
 */
@Data
public class ResumeWorkExpDTO {

    private Long id;

    private Long resumeId;

    private String companyName;

    private String position;

    private String department;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer isCurrent;  // 是否在职

    private String description;

    private Integer sortOrder;
}
