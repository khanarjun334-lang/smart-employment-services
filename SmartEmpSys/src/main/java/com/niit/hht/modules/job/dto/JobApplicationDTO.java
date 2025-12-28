package com.niit.hht.modules.job.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 简历投递DTO
 */
@Data
public class JobApplicationDTO {

    private Long id;

    @NotNull(message = "职位ID不能为空")
    private Long jobId;

    private Long userId;

    @NotNull(message = "简历ID不能为空")
    private Long resumeId;

    private Long companyId;

    private Integer status;  // 1-已投递,2-已查看,3-邀请面试,4-不合适,5-已录用

    private LocalDateTime applyTime;

    private LocalDateTime viewTime;

    private String feedback;  // 企业反馈

    private LocalDateTime interviewTime;

    private String interviewAddress;

    private String interviewRemark;

    /**
     * 面试状态: 0-无面试, 1-待确认, 2-已接受, 3-已拒绝, 4-已完成, 5-已取消
     */
    private Integer interviewStatus;

    // 扩展字段（用于列表展示）
    private String jobTitle;  // 职位名称
    private String companyName;  // 企业名称
    private String companyLogo;  // 企业Logo
    private String resumeName;  // 简历名称
    private String seekerName;  // 求职者姓名
    private Long companyUserId;  // 企业用户ID（用于聊天）
}
