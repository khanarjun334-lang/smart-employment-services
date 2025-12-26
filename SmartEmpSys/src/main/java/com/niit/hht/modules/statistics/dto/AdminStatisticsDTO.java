package com.niit.hht.modules.statistics.dto;

import lombok.Data;

/**
 * 管理员统计数据DTO
 */
@Data
public class AdminStatisticsDTO {

    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 求职者数量
     */
    private Long totalSeekers;

    /**
     * 企业数量
     */
    private Long totalCompanies;

    /**
     * 高校数量
     */
    private Long totalUniversities;

    /**
     * 职位总数
     */
    private Long totalJobs;

    /**
     * 招聘中职位数
     */
    private Long activeJobs;

    /**
     * 投递总数
     */
    private Long totalApplications;

    /**
     * 今日投递数
     */
    private Long todayApplications;

    /**
     * 今日新增用户
     */
    private Long todayNewUsers;

    /**
     * 简历总数
     */
    private Long totalResumes;
}
