package com.niit.hht.modules.seeker.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 教育经历DTO
 */
@Data
public class ResumeEducationDTO {

    private Long id;

    private Long resumeId;

    private String schoolName;

    private String major;

    private String degree;

    private LocalDate startDate;

    private LocalDate endDate;

    private String description;

    private Integer sortOrder;
}
