package com.niit.hht.modules.statistics.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.mapper.JobApplicationMapper;
import com.niit.hht.modules.job.mapper.JobPositionMapper;
import com.niit.hht.modules.statistics.dto.CompanyStatisticsDTO;
import com.niit.hht.modules.statistics.service.StatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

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
    private final JobApplicationMapper jobApplicationMapper;
    private final JobPositionMapper jobPositionMapper;

    @ApiOperation("获取企业统计概览")
    @GetMapping("/overview")
    public Result<CompanyStatisticsDTO> getOverview() {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = companyService.getByUserId(userId);
        if (company == null) {
            return Result.failure("企业信息不存在");
        }
        CompanyStatisticsDTO statistics = statisticsService.getCompanyStatistics(company.getId());
        return Result.success(statistics);
    }

    @ApiOperation("获取投递趋势数据")
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrend(@RequestParam(defaultValue = "7") int days) {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = companyService.getByUserId(userId);
        if (company == null) {
            return Result.failure("企业信息不存在");
        }

        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d");
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
            
            Long count = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getCompanyId, company.getId())
                    .ge(JobApplication::getCreateTime, dayStart)
                    .le(JobApplication::getCreateTime, dayEnd)
            );
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.format(formatter));
            item.put("count", count);
            result.add(item);
        }
        
        return Result.success(result);
    }

    @ApiOperation("获取职位统计数据")
    @GetMapping("/positions")
    public Result<List<Map<String, Object>>> getPositionStats() {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = companyService.getByUserId(userId);
        if (company == null) {
            return Result.failure("企业信息不存在");
        }

        // 获取企业的所有职位
        List<JobPosition> positions = jobPositionMapper.selectList(
            new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, company.getId())
                .orderByDesc(JobPosition::getViewCount)
                .last("LIMIT 5")
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (JobPosition position : positions) {
            Map<String, Object> item = new HashMap<>();
            item.put("positionId", position.getId());
            item.put("title", position.getTitle());
            item.put("viewCount", position.getViewCount() != null ? position.getViewCount() : 0);
            item.put("applyCount", position.getApplyCount() != null ? position.getApplyCount() : 0);
            result.add(item);
        }
        
        return Result.success(result);
    }

    @ApiOperation("获取简历状态分布")
    @GetMapping("/status-distribution")
    public Result<List<Map<String, Object>>> getStatusDistribution() {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = companyService.getByUserId(userId);
        if (company == null) {
            return Result.failure("企业信息不存在");
        }

        // 状态映射: 1-待处理, 2-已查看, 3-已邀约, 4-不合适, 5-已录用
        Map<Integer, String> statusNames = new LinkedHashMap<>();
        statusNames.put(1, "待处理");
        statusNames.put(2, "已查看");
        statusNames.put(3, "已邀约");
        statusNames.put(4, "不合适");
        statusNames.put(5, "已录用");

        List<Map<String, Object>> result = new ArrayList<>();
        long total = 0;
        
        // 统计各状态数量
        Map<Integer, Long> statusCounts = new HashMap<>();
        for (Integer status : statusNames.keySet()) {
            Long count = jobApplicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                    .eq(JobApplication::getCompanyId, company.getId())
                    .eq(JobApplication::getStatus, status)
            );
            statusCounts.put(status, count);
            total += count;
        }
        
        // 构建结果
        for (Map.Entry<Integer, String> entry : statusNames.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", entry.getKey());
            item.put("statusName", entry.getValue());
            Long count = statusCounts.get(entry.getKey());
            item.put("count", count);
            item.put("percentage", total > 0 ? Math.round((double) count / total * 100) : 0);
            result.add(item);
        }
        
        return Result.success(result);
    }
}
