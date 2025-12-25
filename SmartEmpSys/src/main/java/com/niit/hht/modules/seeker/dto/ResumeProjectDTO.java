package com.niit.hht.modules.seeker.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 项目经历DTO
 */
@Data
public class ResumeProjectDTO {

    private Long id;

    private Long resumeId;

    private String projectName;

    private String role;

    private LocalDate startDate;

    private LocalDate endDate;

    private String description;

    private String achievement;

    private Integer sortOrder;
}
