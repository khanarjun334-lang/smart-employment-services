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
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import com.niit.hht.modules.seeker.service.ResumeService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysUserService;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.service.UniversityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "高校端-求职监控")
@RestController
@RequestMapping("/api/university/monitor")
public class UniversityMonitorController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private UniversityService universityService;

    @Autowired
    private JobSeekerService jobSeekerService;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private JobApplicationService jobApplicationService;

    @Autowired
    private JobPositionService jobPositionService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private JwtUtils jwtUtils;

    private Long getCurrentUniversityId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Long userId = jwtUtils.getUserIdFromToken(token);
            University university = universityService.getByUserId(userId);
            return university != null ? university.getId() : null;
        }
        return null;
    }

    // 获取本校所有学生ID
    private List<Long> getStudentIds(Long universityId) {
        List<SysUser> students = sysUserService.list(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUniversityId, universityId)
                        .eq(SysUser::getUserType, 1)
                        .eq(SysUser::getDeleted, 0)
                        .select(SysUser::getId));
        return students.stream().map(SysUser::getId).collect(Collectors.toList());
    }

    @ApiOperation("获取简历列表")
    @GetMapping("/resumes")
    public Result<PageResult<Map<String, Object>>> getResumeList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer completenessMin) {

        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        List<Long> studentIds = getStudentIds(universityId);
        if (studentIds.isEmpty()) {
            return Result.success(new PageResult<>());
        }

        // 查询简历
        Page<Resume> p = new Page<>(page, size);
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Resume::getUserId, studentIds)
               .eq(Resume::getStatus, 1);

        if (completenessMin != null) {
            wrapper.ge(Resume::getCompleteness, completenessMin);
        }

        wrapper.orderByDesc(Resume::getUpdateTime);
        Page<Resume> result = resumeService.page(p, wrapper);

        // 转换并关联学生信息
        List<Map<String, Object>> records = result.getRecords().stream().map(resume -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", resume.getId());
            map.put("resumeName", resume.getResumeName());
            map.put("realName", resume.getRealName());
            map.put("phone", resume.getPhone());
            map.put("email", resume.getEmail());
            map.put("expectedPosition", resume.getExpectedPosition());
            map.put("expectedCity", resume.getExpectedCity());
            map.put("completeness", resume.getCompleteness());
            map.put("viewCount", resume.getViewCount());
            map.put("updateTime", resume.getUpdateTime());

            // 获取学生信息
            SysUser user = sysUserService.getById(resume.getUserId());
            if (user != null) {
                map.put("studentNo", user.getStudentNo());
                map.put("major", user.getMajor());
                map.put("grade", user.getGrade());
                map.put("className", user.getClassName());
            }

            return map;
        }).collect(Collectors.toList());

        // 关键词过滤
        if (StringUtils.hasText(keyword)) {
            records = records.stream()
                    .filter(m -> {
                        String name = (String) m.get("realName");
                        String studentNo = (String) m.get("studentNo");
                        return (name != null && name.contains(keyword)) ||
                               (studentNo != null && studentNo.contains(keyword));
                    })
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

    @ApiOperation("获取投递记录")
    @GetMapping("/applications")
    public Result<PageResult<Map<String, Object>>> getApplicationList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        List<Long> studentIds = getStudentIds(universityId);
        if (studentIds.isEmpty()) {
            return Result.success(new PageResult<>());
        }

        // 查询投递记录
        Page<JobApplication> p = new Page<>(page, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(JobApplication::getUserId, studentIds);

        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }

        wrapper.orderByDesc(JobApplication::getApplyTime);
        Page<JobApplication> result = jobApplicationService.page(p, wrapper);

        // 转换并关联信息
        List<Map<String, Object>> records = result.getRecords().stream().map(app -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("status", app.getStatus());
            map.put("applyTime", app.getApplyTime());
            map.put("viewTime", app.getViewTime());
            map.put("feedback", app.getFeedback());

            // 学生信息
            SysUser user = sysUserService.getById(app.getUserId());
            if (user != null) {
                map.put("studentName", user.getUsername());
                map.put("studentNo", user.getStudentNo());
                map.put("major", user.getMajor());
                
                JobSeeker seeker = jobSeekerService.getByUserId(user.getId());
                if (seeker != null) {
                    map.put("realName", seeker.getRealName());
                }
            }

            // 职位信息
            JobPosition job = jobPositionService.getById(app.getJobId());
            if (job != null) {
                map.put("jobTitle", job.getTitle());
                map.put("jobCity", job.getCity());
                map.put("salaryMin", job.getSalaryMin());
                map.put("salaryMax", job.getSalaryMax());
            }

            // 企业信息
            Company company = companyService.getById(app.getCompanyId());
            if (company != null) {
                map.put("companyName", company.getCompanyName());
                map.put("companyLogo", company.getCompanyLogo());
                map.put("industry", company.getIndustry());
            }

            return map;
        }).collect(Collectors.toList());

        PageResult<Map<String, Object>> pageResult = new PageResult<>();
        pageResult.setRecords(records);
        pageResult.setTotal(result.getTotal());
        pageResult.setPages(result.getPages());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setSize(result.getSize());

        return Result.success(pageResult);
    }

    @ApiOperation("获取面试邀约")
    @GetMapping("/interviews")
    public Result<PageResult<Map<String, Object>>> getInterviewList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer interviewStatus) {

        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        List<Long> studentIds = getStudentIds(universityId);
        if (studentIds.isEmpty()) {
            return Result.success(new PageResult<>());
        }

        // 查询有面试邀约的记录
        Page<JobApplication> p = new Page<>(page, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(JobApplication::getUserId, studentIds)
               .ge(JobApplication::getInterviewStatus, 1); // 有面试

        if (interviewStatus != null) {
            wrapper.eq(JobApplication::getInterviewStatus, interviewStatus);
        }

        wrapper.orderByDesc(JobApplication::getInterviewTime);
        Page<JobApplication> result = jobApplicationService.page(p, wrapper);

        // 转换
        List<Map<String, Object>> records = result.getRecords().stream().map(app -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("interviewStatus", app.getInterviewStatus());
            map.put("interviewTime", app.getInterviewTime());
            map.put("interviewAddress", app.getInterviewAddress());
            map.put("interviewRemark", app.getInterviewRemark());

            // 学生信息
            SysUser user = sysUserService.getById(app.getUserId());
            if (user != null) {
                map.put("studentNo", user.getStudentNo());
                map.put("major", user.getMajor());
                
                JobSeeker seeker = jobSeekerService.getByUserId(user.getId());
                if (seeker != null) {
                    map.put("realName", seeker.getRealName());
                }
            }

            // 职位信息
            JobPosition job = jobPositionService.getById(app.getJobId());
            if (job != null) {
                map.put("jobTitle", job.getTitle());
            }

            // 企业信息
            Company company = companyService.getById(app.getCompanyId());
            if (company != null) {
                map.put("companyName", company.getCompanyName());
                map.put("companyLogo", company.getCompanyLogo());
            }

            return map;
        }).collect(Collectors.toList());

        PageResult<Map<String, Object>> pageResult = new PageResult<>();
        pageResult.setRecords(records);
        pageResult.setTotal(result.getTotal());
        pageResult.setPages(result.getPages());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setSize(result.getSize());

        return Result.success(pageResult);
    }

    @ApiOperation("获取就业统计")
    @GetMapping("/employment")
    public Result<Map<String, Object>> getEmploymentStats(HttpServletRequest request) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        List<Long> studentIds = getStudentIds(universityId);
        Map<String, Object> stats = new HashMap<>();

        if (studentIds.isEmpty()) {
            stats.put("totalStudents", 0);
            stats.put("employedCount", 0);
            stats.put("employmentRate", 0);
            stats.put("industryDistribution", new ArrayList<>());
            stats.put("cityDistribution", new ArrayList<>());
            return Result.success(stats);
        }

        // 学生总数
        stats.put("totalStudents", studentIds.size());

        // 已录用人数
        List<JobApplication> employed = jobApplicationService.list(
                new LambdaQueryWrapper<JobApplication>()
                        .in(JobApplication::getUserId, studentIds)
                        .eq(JobApplication::getStatus, 5)); // 已录用

        Set<Long> employedUserIds = employed.stream()
                .map(JobApplication::getUserId)
                .collect(Collectors.toSet());
        stats.put("employedCount", employedUserIds.size());

        // 就业率
        double rate = studentIds.size() > 0 
                ? (double) employedUserIds.size() / studentIds.size() * 100 : 0;
        stats.put("employmentRate", Math.round(rate * 10) / 10.0);

        // 行业分布（基于录用的公司）
        Map<String, Long> industryCount = new HashMap<>();
        for (JobApplication app : employed) {
            Company company = companyService.getById(app.getCompanyId());
            if (company != null && company.getIndustry() != null) {
                industryCount.merge(company.getIndustry(), 1L, Long::sum);
            }
        }
        List<Map<String, Object>> industryList = industryCount.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")))
                .limit(10)
                .collect(Collectors.toList());
        stats.put("industryDistribution", industryList);

        // 城市分布（基于录用的职位）
        Map<String, Long> cityCount = new HashMap<>();
        for (JobApplication app : employed) {
            JobPosition job = jobPositionService.getById(app.getJobId());
            if (job != null && job.getCity() != null) {
                cityCount.merge(job.getCity(), 1L, Long::sum);
            }
        }
        List<Map<String, Object>> cityList = cityCount.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")))
                .limit(10)
                .collect(Collectors.toList());
        stats.put("cityDistribution", cityList);

        return Result.success(stats);
    }
}
