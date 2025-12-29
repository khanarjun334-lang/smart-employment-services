package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.JwtUtils;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.job.service.JobPositionService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysUserService;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.entity.UniversityCompanyCoop;
import com.niit.hht.modules.university.service.UniversityCompanyCoopService;
import com.niit.hht.modules.university.service.UniversityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "高校端-高校管理")
@RestController
@RequestMapping("/api/university")
public class UniversityController {

    @Autowired
    private UniversityService universityService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private UniversityCompanyCoopService coopService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private JobApplicationService jobApplicationService;

    @Autowired
    private JobPositionService jobPositionService;

    @Autowired
    private JwtUtils jwtUtils;

    // 获取当前高校ID（如果不存在则自动创建）
    private synchronized Long getCurrentUniversityId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Long userId = jwtUtils.getUserIdFromToken(token);
            University university = universityService.getByUserId(userId);
            
            // 如果高校信息不存在，自动创建
            if (university == null) {
                // 双重检查，防止并发创建
                synchronized (UniversityController.class) {
                    university = universityService.getByUserId(userId);
                    if (university == null) {
                        university = new University();
                        university.setUserId(userId);
                        university.setUniversityName("");
                        university.setVerifyStatus(0);
                        university.setCreateTime(LocalDateTime.now());
                        university.setUpdateTime(LocalDateTime.now());
                        universityService.save(university);
                    }
                }
            }
            
            return university.getId();
        }
        return null;
    }

    @ApiOperation("获取高校信息")
    @GetMapping("/profile")
    public Result<University> getProfile(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.failure("未登录");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        University university = universityService.getByUserId(userId);
        
        // 如果高校信息不存在，自动创建一条空记录
        if (university == null) {
            // 双重检查，防止并发创建
            synchronized (UniversityController.class) {
                university = universityService.getByUserId(userId);
                if (university == null) {
                    university = new University();
                    university.setUserId(userId);
                    university.setUniversityName("");
                    university.setVerifyStatus(0);
                    university.setCreateTime(LocalDateTime.now());
                    university.setUpdateTime(LocalDateTime.now());
                    universityService.save(university);
                }
            }
        }
        
        return Result.success(university);
    }

    @ApiOperation("更新高校信息")
    @PutMapping("/profile")
    public Result<Void> updateProfile(HttpServletRequest request, @RequestBody University university) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.failure("未登录");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        University existing = universityService.getByUserId(userId);
        if (existing == null) {
            return Result.failure("高校信息不存在");
        }
        university.setId(existing.getId());
        university.setUserId(userId);
        university.setUpdateTime(LocalDateTime.now());
        universityService.updateById(university);
        return Result.success();
    }

    // ==================== 数据看板 ====================

    @ApiOperation("获取数据看板统计")
    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> getDashboardStats(HttpServletRequest request) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        Map<String, Object> stats = new HashMap<>();

        // 学生总数（绑定到该高校的求职者）
        long totalStudents = sysUserService.count(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUniversityId, universityId)
                .eq(SysUser::getUserType, 1)
                .eq(SysUser::getDeleted, 0)
        );
        stats.put("totalStudents", totalStudents);

        // 获取所有学生ID
        List<SysUser> students = sysUserService.list(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUniversityId, universityId)
                .eq(SysUser::getUserType, 1)
                .eq(SysUser::getDeleted, 0)
                .select(SysUser::getId)
        );
        List<Long> studentIds = students.stream().map(SysUser::getId).collect(Collectors.toList());

        if (studentIds.isEmpty()) {
            stats.put("employedCount", 0);
            stats.put("applicationCount", 0);
            stats.put("interviewCount", 0);
            stats.put("employmentRate", 0);
            stats.put("coopCompanyCount", 0);
            return Result.success(stats);
        }

        // 已录用人数
        List<JobApplication> employed = jobApplicationService.list(
            new LambdaQueryWrapper<JobApplication>()
                .in(JobApplication::getUserId, studentIds)
                .eq(JobApplication::getStatus, 5)
        );
        Set<Long> employedUserIds = employed.stream()
            .map(JobApplication::getUserId)
            .collect(Collectors.toSet());
        stats.put("employedCount", employedUserIds.size());

        // 投递总数
        long applicationCount = jobApplicationService.count(
            new LambdaQueryWrapper<JobApplication>()
                .in(JobApplication::getUserId, studentIds)
        );
        stats.put("applicationCount", applicationCount);

        // 面试邀约数
        long interviewCount = jobApplicationService.count(
            new LambdaQueryWrapper<JobApplication>()
                .in(JobApplication::getUserId, studentIds)
                .ge(JobApplication::getInterviewStatus, 1)
        );
        stats.put("interviewCount", interviewCount);

        // 就业率
        double employmentRate = totalStudents > 0 
            ? (double) employedUserIds.size() / totalStudents * 100 : 0;
        stats.put("employmentRate", Math.round(employmentRate * 10) / 10.0);

        // 合作企业数
        long coopCount = coopService.count(
            new LambdaQueryWrapper<UniversityCompanyCoop>()
                .eq(UniversityCompanyCoop::getUniversityId, universityId)
        );
        stats.put("coopCompanyCount", coopCount);

        return Result.success(stats);
    }

    @ApiOperation("获取行业分布统计")
    @GetMapping("/dashboard/industry-stats")
    public Result<List<Map<String, Object>>> getIndustryStats(HttpServletRequest request) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        // 获取所有学生ID
        List<SysUser> students = sysUserService.list(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUniversityId, universityId)
                .eq(SysUser::getUserType, 1)
                .eq(SysUser::getDeleted, 0)
                .select(SysUser::getId)
        );
        List<Long> studentIds = students.stream().map(SysUser::getId).collect(Collectors.toList());

        if (studentIds.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 获取已录用的记录
        List<JobApplication> employed = jobApplicationService.list(
            new LambdaQueryWrapper<JobApplication>()
                .in(JobApplication::getUserId, studentIds)
                .eq(JobApplication::getStatus, 5)
        );

        // 统计行业分布
        Map<String, Long> industryCount = new HashMap<>();
        for (JobApplication app : employed) {
            Company company = companyService.getById(app.getCompanyId());
            if (company != null && company.getIndustry() != null) {
                industryCount.merge(company.getIndustry(), 1L, Long::sum);
            }
        }

        List<Map<String, Object>> result = industryCount.entrySet().stream()
            .map(e -> {
                Map<String, Object> map = new HashMap<>();
                map.put("name", e.getKey());
                map.put("value", e.getValue());
                return map;
            })
            .sorted((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")))
            .limit(10)
            .collect(Collectors.toList());

        return Result.success(result);
    }

    @ApiOperation("获取城市分布统计")
    @GetMapping("/dashboard/city-stats")
    public Result<List<Map<String, Object>>> getCityStats(HttpServletRequest request) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        // 获取所有学生ID
        List<SysUser> students = sysUserService.list(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUniversityId, universityId)
                .eq(SysUser::getUserType, 1)
                .eq(SysUser::getDeleted, 0)
                .select(SysUser::getId)
        );
        List<Long> studentIds = students.stream().map(SysUser::getId).collect(Collectors.toList());

        if (studentIds.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 获取已录用的记录
        List<JobApplication> employed = jobApplicationService.list(
            new LambdaQueryWrapper<JobApplication>()
                .in(JobApplication::getUserId, studentIds)
                .eq(JobApplication::getStatus, 5)
        );

        // 统计城市分布
        Map<String, Long> cityCount = new HashMap<>();
        for (JobApplication app : employed) {
            JobPosition job = jobPositionService.getById(app.getJobId());
            if (job != null && job.getCity() != null) {
                cityCount.merge(job.getCity(), 1L, Long::sum);
            }
        }

        List<Map<String, Object>> result = cityCount.entrySet().stream()
            .map(e -> {
                Map<String, Object> map = new HashMap<>();
                map.put("name", e.getKey());
                map.put("value", e.getValue());
                return map;
            })
            .sorted((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")))
            .limit(10)
            .collect(Collectors.toList());

        return Result.success(result);
    }

    // ==================== 校企合作管理 ====================

    @ApiOperation("获取校企合作列表")
    @GetMapping("/cooperation")
    public Result<PageResult<Map<String, Object>>> getCooperationList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) Integer status) {

        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        Page<UniversityCompanyCoop> p = new Page<>(page, size);
        LambdaQueryWrapper<UniversityCompanyCoop> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UniversityCompanyCoop::getUniversityId, universityId);

        if (status != null) {
            wrapper.eq(UniversityCompanyCoop::getStatus, status);
        }

        wrapper.orderByDesc(UniversityCompanyCoop::getCreateTime);
        Page<UniversityCompanyCoop> result = coopService.page(p, wrapper);

        // 关联企业信息
        List<Map<String, Object>> records = result.getRecords().stream().map(coop -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", coop.getId());
            map.put("companyId", coop.getCompanyId());
            map.put("coopType", coop.getCoopType());
            map.put("coopContent", coop.getCoopContent());
            map.put("startDate", coop.getStartDate());
            map.put("endDate", coop.getEndDate());
            map.put("contactPerson", coop.getContactPerson());
            map.put("contactPhone", coop.getContactPhone());
            map.put("status", coop.getStatus());
            map.put("createTime", coop.getCreateTime());

            // 获取企业信息
            Company company = companyService.getById(coop.getCompanyId());
            if (company != null) {
                map.put("companyName", company.getCompanyName());
                map.put("companyLogo", company.getCompanyLogo());
                map.put("industry", company.getIndustry());
            }
            return map;
        }).collect(Collectors.toList());

        // 按企业名称过滤
        if (StringUtils.hasText(companyName)) {
            records = records.stream()
                .filter(m -> m.get("companyName") != null && 
                    m.get("companyName").toString().contains(companyName))
                .collect(Collectors.toList());
        }

        PageResult<Map<String, Object>> pageResult = new PageResult<>();
        pageResult.setRecords(records);
        pageResult.setTotal(result.getTotal());
        pageResult.setPages(result.getPages());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setSize(result.getSize());

        return Result.success(pageResult);
    }

    @ApiOperation("新增校企合作")
    @PostMapping("/cooperation")
    public Result<Void> addCooperation(HttpServletRequest request, @RequestBody UniversityCompanyCoop coop) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        coop.setUniversityId(universityId);
        coop.setCreateTime(LocalDateTime.now());
        coop.setUpdateTime(LocalDateTime.now());
        coopService.save(coop);
        return Result.success();
    }

    @ApiOperation("更新校企合作")
    @PutMapping("/cooperation/{id}")
    public Result<Void> updateCooperation(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody UniversityCompanyCoop coop) {

        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        UniversityCompanyCoop existing = coopService.getById(id);
        if (existing == null || !existing.getUniversityId().equals(universityId)) {
            return Result.failure("记录不存在");
        }

        coop.setId(id);
        coop.setUniversityId(universityId);
        coop.setUpdateTime(LocalDateTime.now());
        coopService.updateById(coop);
        return Result.success();
    }

    @ApiOperation("删除校企合作")
    @DeleteMapping("/cooperation/{id}")
    public Result<Void> deleteCooperation(HttpServletRequest request, @PathVariable Long id) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        UniversityCompanyCoop existing = coopService.getById(id);
        if (existing == null || !existing.getUniversityId().equals(universityId)) {
            return Result.failure("记录不存在");
        }

        coopService.removeById(id);
        return Result.success();
    }

    @ApiOperation("搜索企业（用于添加合作）")
    @GetMapping("/companies/search")
    public Result<List<Company>> searchCompanies(@RequestParam String keyword) {
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Company::getCompanyName, keyword)
               .eq(Company::getVerifyStatus, 2) // 只搜索已认证企业
               .last("LIMIT 10");
        List<Company> list = companyService.list(wrapper);
        return Result.success(list);
    }

    @ApiOperation("提交认证申请")
    @PostMapping("/submit-verify")
    public Result<Void> submitVerify(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.failure("未登录");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        University university = universityService.getByUserId(userId);
        
        if (university == null) {
            return Result.failure("高校信息不存在");
        }
        
        // 检查当前状态
        if (university.getVerifyStatus() == 1) {
            return Result.failure("认证申请已提交，请等待审核");
        }
        if (university.getVerifyStatus() == 2) {
            return Result.failure("已通过认证，无需重复提交");
        }
        
        // 检查必填信息
        if (!StringUtils.hasText(university.getUniversityName())) {
            return Result.failure("请填写学校名称");
        }
        if (!StringUtils.hasText(university.getUniversityCode())) {
            return Result.failure("请填写学校代码");
        }
        if (!StringUtils.hasText(university.getContactPerson())) {
            return Result.failure("请填写联系人");
        }
        if (!StringUtils.hasText(university.getContactPhone())) {
            return Result.failure("请填写联系电话");
        }
        if (!StringUtils.hasText(university.getLicenseCert())) {
            return Result.failure("请上传办学许可证");
        }
        
        // 更新状态为认证中
        university.setVerifyStatus(1);
        university.setUpdateTime(LocalDateTime.now());
        universityService.updateById(university);
        
        return Result.success();
    }
}
