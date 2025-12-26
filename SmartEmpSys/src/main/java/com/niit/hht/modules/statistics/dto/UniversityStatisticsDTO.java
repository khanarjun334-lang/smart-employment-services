package com.niit.hht.modules.statistics.dto;

import lombok.Data;

/**
 * 高校统计数据DTO
 */
@Data
public class UniversityStatisticsDTO {

    /**
     * 学生总数
     */
    private Long totalStudents;

    /**
     * 已就业学生数
     */
    private Long employedStudents;

    /**
     * 就业率
     */
    private Double employmentRate;

    /**
     * 合作企业数
     */
    private Long cooperatingCompanies;

    /**
     * 学生投递总数
     */
    private Long totalApplications;

    /**
     * 学生通过面试数
     */
    private Long passedApplications;

    /**
     * 本月新增就业
     */
    private Long monthEmployments;

    /**
     * 平均薪资
     */
    private Double averageSalary;
}
