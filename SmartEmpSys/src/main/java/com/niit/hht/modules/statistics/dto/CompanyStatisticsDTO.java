package com.niit.hht.modules.statistics.dto;

import lombok.Data;

/**
 * 企业统计数据DTO
 */
@Data
public class CompanyStatisticsDTO {

    /**
     * 发布职位总数
     */
    private Long totalJobs;

    /**
     * 招聘中职位数
     */
    private Long activeJobs;

    /**
     * 已关闭职位数
     */
    private Long closedJobs;

    /**
     * 收到投递总数
     */
    private Long totalApplications;

    /**
     * 待处理投递数
     */
    private Long pendingApplications;

    /**
     * 已通过投递数
     */
    private Long passedApplications;

    /**
     * 已拒绝投递数
     */
    private Long rejectedApplications;

    /**
     * 今日新增投递
     */
    private Long todayApplications;

    /**
     * 本周新增投递
     */
    private Long weekApplications;

    /**
     * 本月新增投递
     */
    private Long monthApplications;
}
