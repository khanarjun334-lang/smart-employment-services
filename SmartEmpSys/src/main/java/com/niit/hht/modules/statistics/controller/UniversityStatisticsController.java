package com.niit.hht.modules.statistics.controller;

import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.statistics.dto.UniversityStatisticsDTO;
import com.niit.hht.modules.statistics.service.StatisticsService;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.service.UniversityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 高校统计控制器
 */
@Api(tags = "高校端-统计管理")
@RestController
@RequestMapping("/api/university/statistics")
@RequiredArgsConstructor
public class UniversityStatisticsController {

    private final StatisticsService statisticsService;
    private final UniversityService universityService;

    @ApiOperation("获取高校统计概览")
    @GetMapping("/overview")
    public Result<UniversityStatisticsDTO> getOverview() {
        Long userId = SecurityUtils.getCurrentUserId();
        // 根据userId获取高校ID
        University university = universityService.getByUserId(userId);
        if (university == null) {
            return Result.failure("高校信息不存在");
        }
        UniversityStatisticsDTO statistics = statisticsService.getUniversityStatistics(university.getId());
        return Result.success(statistics);
    }
}
