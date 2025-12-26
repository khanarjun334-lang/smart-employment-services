package com.niit.hht.modules.statistics.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.modules.statistics.dto.AdminStatisticsDTO;
import com.niit.hht.modules.statistics.service.StatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员统计控制器
 */
@Api(tags = "管理员-统计管理")
@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    @ApiOperation("获取平台统计概览")
    @GetMapping("/overview")
    public Result<AdminStatisticsDTO> getOverview() {
        AdminStatisticsDTO statistics = statisticsService.getAdminStatistics();
        return Result.success(statistics);
    }
}
