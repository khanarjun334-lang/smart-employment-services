package com.niit.hht.modules.statistics.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import com.niit.hht.modules.statistics.dto.CompanyStatisticsDTO;
import com.niit.hht.modules.statistics.service.StatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 企业统计控制器
 */
@Api(tags = "企业端-统计管理")
@RestController
@RequestMapping("/api/company/statistics")
@RequiredArgsConstructor
public class CompanyStatisticsController {

    private final StatisticsService statisticsService;
    private final CompanyService companyService;

    @ApiOperation("获取企业统计概览")
    @GetMapping("/overview")
    public Result<CompanyStatisticsDTO> getOverview() {
        Long userId = SecurityUtils.getCurrentUserId();
        // 根据userId获取企业ID
        Company company = companyService.getByUserId(userId);
        if (company == null) {
            return Result.failure("企业信息不存在");
        }
        CompanyStatisticsDTO statistics = statisticsService.getCompanyStatistics(company.getId());
        return Result.success(statistics);
    }
}
