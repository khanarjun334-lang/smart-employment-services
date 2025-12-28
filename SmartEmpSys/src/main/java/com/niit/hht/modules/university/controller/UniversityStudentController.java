package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.JwtUtils;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import com.niit.hht.modules.seeker.service.ResumeService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysUserService;
import com.niit.hht.modules.university.dto.StudentImportDTO;
import com.niit.hht.modules.university.dto.StudentInfoDTO;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.service.UniversityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "高校端-学生管理")
@RestController
@RequestMapping("/api/university/students")
public class UniversityStudentController {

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
    private PasswordEncoder passwordEncoder;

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

    private University getCurrentUniversity(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Long userId = jwtUtils.getUserIdFromToken(token);
            return universityService.getByUserId(userId);
        }
        return null;
    }

    @ApiOperation("获取学生列表")
    @GetMapping
    public Result<PageResult<StudentInfoDTO>> getStudentList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String grade) {

        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        // 查询绑定到该高校的学生
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUniversityId, universityId)
               .eq(SysUser::getUserType, 1) // 求职者
               .eq(SysUser::getDeleted, 0);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getStudentNo, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (StringUtils.hasText(major)) {
            wrapper.like(SysUser::getMajor, major);
        }
        if (StringUtils.hasText(grade)) {
            wrapper.eq(SysUser::getGrade, grade);
        }

        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = sysUserService.page(p, wrapper);

        // 转换为DTO并填充额外信息
        List<StudentInfoDTO> records = result.getRecords().stream()
                .map(this::convertToStudentInfo)
                .collect(Collectors.toList());

        PageResult<StudentInfoDTO> pageResult = new PageResult<>();
        pageResult.setRecords(records);
        pageResult.setTotal(result.getTotal());
        pageResult.setPages(result.getPages());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setSize(result.getSize());

        return Result.success(pageResult);
    }

    private StudentInfoDTO convertToStudentInfo(SysUser user) {
        StudentInfoDTO dto = new StudentInfoDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setAvatar(user.getAvatar());
        dto.setStudentNo(user.getStudentNo());
        dto.setMajor(user.getMajor());
        dto.setGrade(user.getGrade());
        dto.setClassName(user.getClassName());
        dto.setStatus(user.getStatus());
        dto.setCreateTime(user.getCreateTime());
        dto.setLastLoginTime(user.getLastLoginTime());

        // 获取求职者信息
        JobSeeker seeker = jobSeekerService.getByUserId(user.getId());
        if (seeker != null) {
            dto.setRealName(seeker.getRealName());
            dto.setGender(seeker.getGender());
            dto.setEducation(seeker.getEducation());
            dto.setCurrentCity(seeker.getCurrentCity());
            dto.setJobStatus(seeker.getJobStatus());
        }

        // 获取简历信息
        Resume resume = resumeService.getDefaultByUserId(user.getId());
        if (resume != null) {
            dto.setResumeId(resume.getId());
            dto.setResumeCompleteness(resume.getCompleteness());
        }

        // 统计投递和面试数
        long appCount = jobApplicationService.count(
                new LambdaQueryWrapper<JobApplication>().eq(JobApplication::getUserId, user.getId()));
        long interviewCount = jobApplicationService.count(
                new LambdaQueryWrapper<JobApplication>()
                        .eq(JobApplication::getUserId, user.getId())
                        .ge(JobApplication::getInterviewStatus, 1));
        dto.setApplicationCount((int) appCount);
        dto.setInterviewCount((int) interviewCount);

        // 就业状态（简化：有录用记录则为已就业）
        long employedCount = jobApplicationService.count(
                new LambdaQueryWrapper<JobApplication>()
                        .eq(JobApplication::getUserId, user.getId())
                        .eq(JobApplication::getStatus, 5)); // 5=已录用
        dto.setEmployedStatus(employedCount > 0 ? 1 : 0);

        return dto;
    }

    @ApiOperation("单个添加学生")
    @PostMapping
    public Result<Void> addStudent(HttpServletRequest request, @RequestBody StudentImportDTO dto) {
        University university = getCurrentUniversity(request);
        if (university == null) {
            return Result.failure("高校信息不存在");
        }
        if (university.getVerifyStatus() != 2) {
            return Result.failure("高校未认证，无法添加学生");
        }

        // 检查必填字段
        if (!StringUtils.hasText(dto.getUsername())) {
            return Result.failure("用户名不能为空");
        }
        if (!StringUtils.hasText(dto.getPassword())) {
            return Result.failure("密码不能为空");
        }
        if (!StringUtils.hasText(dto.getStudentNo())) {
            return Result.failure("学号不能为空");
        }
        if (!StringUtils.hasText(dto.getRealName())) {
            return Result.failure("姓名不能为空");
        }

        // 检查用户名是否已存在
        SysUser existingUsername = sysUserService.getOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (existingUsername != null) {
            return Result.failure("用户名已被占用");
        }

        // 检查学号是否已存在
        SysUser existing = sysUserService.getOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStudentNo, dto.getStudentNo())
                        .eq(SysUser::getUniversityId, university.getId()));
        if (existing != null) {
            return Result.failure("学号已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setUserType(1); // 求职者
        user.setUniversityId(university.getId());
        user.setStudentNo(dto.getStudentNo());
        user.setMajor(dto.getMajor());
        user.setGrade(dto.getGrade());
        user.setClassName(dto.getClassName());
        user.setStatus(1);
        user.setDeleted(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserService.save(user);

        // 创建求职者信息
        JobSeeker seeker = new JobSeeker();
        seeker.setUserId(user.getId());
        seeker.setRealName(dto.getRealName());
        seeker.setMajor(dto.getMajor());
        seeker.setGraduateSchool(university.getUniversityName());
        seeker.setJobStatus(3); // 应届生
        seeker.setCreateTime(LocalDateTime.now());
        seeker.setUpdateTime(LocalDateTime.now());
        jobSeekerService.save(seeker);

        return Result.success();
    }

    @ApiOperation("批量导入学生")
    @PostMapping("/import")
    public Result<Map<String, Object>> importStudents(
            HttpServletRequest request,
            @RequestBody List<StudentImportDTO> students) {

        University university = getCurrentUniversity(request);
        if (university == null) {
            return Result.failure("高校信息不存在");
        }
        if (university.getVerifyStatus() != 2) {
            return Result.failure("高校未认证，无法导入学生");
        }

        int successCount = 0;
        int failCount = 0;
        List<String> failReasons = new ArrayList<>();

        for (StudentImportDTO dto : students) {
            try {
                // 检查必填字段
                if (!StringUtils.hasText(dto.getUsername())) {
                    failCount++;
                    failReasons.add("用户名不能为空");
                    continue;
                }
                if (!StringUtils.hasText(dto.getPassword())) {
                    failCount++;
                    failReasons.add(dto.getUsername() + ": 密码不能为空");
                    continue;
                }
                if (!StringUtils.hasText(dto.getStudentNo())) {
                    failCount++;
                    failReasons.add(dto.getUsername() + ": 学号不能为空");
                    continue;
                }
                if (!StringUtils.hasText(dto.getRealName())) {
                    failCount++;
                    failReasons.add(dto.getUsername() + ": 姓名不能为空");
                    continue;
                }

                // 检查用户名是否已存在
                SysUser existingUsername = sysUserService.getOne(
                        new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
                if (existingUsername != null) {
                    failCount++;
                    failReasons.add(dto.getUsername() + ": 用户名已被占用");
                    continue;
                }

                // 检查学号是否已存在
                SysUser existing = sysUserService.getOne(
                        new LambdaQueryWrapper<SysUser>()
                                .eq(SysUser::getStudentNo, dto.getStudentNo())
                                .eq(SysUser::getUniversityId, university.getId()));
                if (existing != null) {
                    failCount++;
                    failReasons.add(dto.getStudentNo() + ": 学号已存在");
                    continue;
                }

                // 创建用户
                SysUser user = new SysUser();
                user.setUsername(dto.getUsername());
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
                user.setPhone(dto.getPhone());
                user.setEmail(dto.getEmail());
                user.setUserType(1);
                user.setUniversityId(university.getId());
                user.setStudentNo(dto.getStudentNo());
                user.setMajor(dto.getMajor());
                user.setGrade(dto.getGrade());
                user.setClassName(dto.getClassName());
                user.setStatus(1);
                user.setDeleted(0);
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                sysUserService.save(user);

                // 创建求职者信息
                JobSeeker seeker = new JobSeeker();
                seeker.setUserId(user.getId());
                seeker.setRealName(dto.getRealName());
                seeker.setMajor(dto.getMajor());
                seeker.setGraduateSchool(university.getUniversityName());
                seeker.setJobStatus(3);
                seeker.setCreateTime(LocalDateTime.now());
                seeker.setUpdateTime(LocalDateTime.now());
                jobSeekerService.save(seeker);

                successCount++;
            } catch (Exception e) {
                failCount++;
                failReasons.add(dto.getUsername() + ": " + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("failReasons", failReasons.size() > 10 ? failReasons.subList(0, 10) : failReasons);

        return Result.success(result);
    }

    @ApiOperation("重置学生密码")
    @PutMapping("/{id}/reset-password")
    public Result<String> resetPassword(HttpServletRequest request, @PathVariable Long id) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        SysUser user = sysUserService.getById(id);
        if (user == null || !universityId.equals(user.getUniversityId())) {
            return Result.failure("学生不存在或无权操作");
        }

        // 重置密码为学号后6位
        String newPassword = user.getStudentNo().length() >= 6
                ? user.getStudentNo().substring(user.getStudentNo().length() - 6)
                : user.getStudentNo();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        sysUserService.updateById(user);

        return Result.success(newPassword);
    }

    @ApiOperation("删除学生")
    @DeleteMapping("/{id}")
    public Result<Void> deleteStudent(HttpServletRequest request, @PathVariable Long id) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        SysUser user = sysUserService.getById(id);
        if (user == null || !universityId.equals(user.getUniversityId())) {
            return Result.failure("学生不存在或无权操作");
        }

        // 逻辑删除
        user.setDeleted(1);
        user.setUpdateTime(LocalDateTime.now());
        sysUserService.updateById(user);

        return Result.success();
    }

    @ApiOperation("获取学生详情")
    @GetMapping("/{id}")
    public Result<StudentInfoDTO> getStudentDetail(HttpServletRequest request, @PathVariable Long id) {
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        SysUser user = sysUserService.getById(id);
        if (user == null || !universityId.equals(user.getUniversityId())) {
            return Result.failure("学生不存在或无权查看");
        }

        return Result.success(convertToStudentInfo(user));
    }
}
