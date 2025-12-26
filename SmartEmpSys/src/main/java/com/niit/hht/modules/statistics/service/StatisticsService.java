package com.niit.hht.modules.statistics.service;

import com.niit.hht.modules.statistics.dto.AdminStatisticsDTO;
import com.niit.hht.modules.statistics.dto.CompanyStatisticsDTO;
import com.niit.hht.modules.statistics.dto.UniversityStatisticsDTO;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取管理员统计数据
     */
    AdminStatisticsDTO getAdminStatistics();

    /**
     * 获取企业统计数据
     * @param companyId 企业ID
     */
    CompanyStatisticsDTO getCompanyStatistics(Long companyId);

    /**
     * 获取高校统计数据
     * @param universityId 高校ID
     */
    UniversityStatisticsDTO getUniversityStatistics(Long universityId);
}
