package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.service.BatchImportService;
import com.niit.hht.common.service.BatchOperationService;
import com.niit.hht.common.service.ProgressTracker;
import com.niit.hht.common.service.dto.BatchResult;
import com.niit.hht.common.service.dto.ProgressInfo;
import com.niit.hht.common.utils.BatchPreQueryUtils;
import com.niit.hht.common.utils.JwtUtils;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import com.niit.hht.modules.seeker.service.ResumeService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.entity.SysUserRole;
import com.niit.hht.modules.system.entity.SysRole;
import com.niit.hht.modules.system.service.SysUserService;
import com.niit.hht.modules.system.service.SysUserRoleService;
import com.niit.hht.modules.system.service.SysRoleService;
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
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysRoleService sysRoleService;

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

    @Autowired
    private BatchImportService batchImportService;

    @Autowired
    private BatchPreQueryUtils batchPreQueryUtils;

    @Autowired
    private BatchOperationService batchOperationService;

    @Autowired
    private ProgressTracker progressTracker;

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

        // 分配求职者角色
        SysRole seekerRole = sysRoleService.getOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "SEEKER"));
        if (seekerRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(seekerRole.getId());
            sysUserRoleService.save(userRole);
        }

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

        if (students == null || students.isEmpty()) {
            return Result.failure("导入数据为空");
        }
        if (students.size() > BatchImportService.MAX_IMPORT_SIZE) {
            return Result.failure("单次导入不能超过" + BatchImportService.MAX_IMPORT_SIZE + "条");
        }

        // 预热角色缓存
        batchPreQueryUtils.warmUpRoleCache();

        // 使用优化的预查询工具批量查询已存在的用户名和学号
        List<String> allUsernames = students.stream()
                .map(StudentImportDTO::getUsername)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
        List<String> allStudentNos = students.stream()
                .map(StudentImportDTO::getStudentNo)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());

        BatchPreQueryUtils.PreQueryResult preQueryResult = 
                batchPreQueryUtils.queryExistingUsernamesAndStudentNos(
                        allUsernames, allStudentNos, university.getId());

        // 获取求职者角色ID（使用缓存）
        Long seekerRoleId = batchPreQueryUtils.getSeekerRoleId();

        // 使用带密码加密优化和进度追踪的批量导入
        BatchImportService.ImportResult<StudentImportDTO> result = 
                batchImportService.batchImportWithPasswordOptimization(
                        "学生批量导入",
                        students,
                        // 校验器
                        dto -> {
                            if (!StringUtils.hasText(dto.getUsername())) return "用户名不能为空";
                            if (!StringUtils.hasText(dto.getPassword())) return dto.getUsername() + ": 密码不能为空";
                            if (!StringUtils.hasText(dto.getStudentNo())) return dto.getUsername() + ": 学号不能为空";
                            if (!StringUtils.hasText(dto.getRealName())) return dto.getUsername() + ": 姓名不能为空";
                            
                            // 检查重复（同时标记已使用）
                            if (!preQueryResult.markUsernameUsed(dto.getUsername())) {
                                return dto.getUsername() + ": 用户名已被占用";
                            }
                            if (!preQueryResult.markStudentNoUsed(dto.getStudentNo())) {
                                return dto.getStudentNo() + ": 学号已存在";
                            }
                            return null;
                        },
                        // 密码提取器
                        StudentImportDTO::getPassword,
                        // 密码设置器（设置加密后的密码）
                        StudentImportDTO::setEncodedPassword,
                        // 批量保存
                        batch -> saveBatchStudentsOptimized(batch, university, seekerRoleId)
                );

        return Result.success(result.toMap());
    }

    /**
     * 批量保存学生数据（优化版本）
     * 使用预加密的密码和缓存的角色ID
     */
    private void saveBatchStudentsOptimized(List<StudentImportDTO> batch, University university, Long seekerRoleId) {
        List<SysUser> usersToSave = new ArrayList<>();
        Map<String, StudentImportDTO> userDtoMap = new HashMap<>();

        for (StudentImportDTO dto : batch) {
            SysUser user = new SysUser();
            user.setUsername(dto.getUsername());
            // 使用预加密的密码
            user.setPassword(dto.getEncodedPassword() != null ? dto.getEncodedPassword() : 
                    batchImportService.encodePasswordWithCache(dto.getPassword()));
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
            usersToSave.add(user);
            userDtoMap.put(dto.getUsername(), dto);
        }

        // 批量保存用户
        sysUserService.saveBatch(usersToSave, 500);

        // 批量创建求职者信息和角色关联
        List<JobSeeker> seekersToSave = new ArrayList<>();
        List<SysUserRole> userRolesToSave = new ArrayList<>();
        
        for (SysUser user : usersToSave) {
            StudentImportDTO dto = userDtoMap.get(user.getUsername());
            if (dto != null) {
                // 创建求职者信息
                JobSeeker seeker = new JobSeeker();
                seeker.setUserId(user.getId());
                seeker.setRealName(dto.getRealName());
                seeker.setMajor(dto.getMajor());
                seeker.setGraduateSchool(university.getUniversityName());
                seeker.setJobStatus(3);
                seeker.setCreateTime(LocalDateTime.now());
                seeker.setUpdateTime(LocalDateTime.now());
                seekersToSave.add(seeker);
                
                // 分配求职者角色（使用缓存的角色ID）
                if (seekerRoleId != null) {
                    SysUserRole userRole = new SysUserRole();
                    userRole.setUserId(user.getId());
                    userRole.setRoleId(seekerRoleId);
                    userRolesToSave.add(userRole);
                }
            }
        }
        
        if (!seekersToSave.isEmpty()) {
            jobSeekerService.saveBatch(seekersToSave, 500);
        }
        if (!userRolesToSave.isEmpty()) {
            sysUserRoleService.saveBatch(userRolesToSave, 500);
        }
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

    /**
     * 批量删除学生（软删除）
     * 使用BatchOperationService进行优化的批量删除
     * 支持关联数据检查
     * 
     * Requirements: 9.1, 9.3, 9.4
     */
    @ApiOperation("批量删除学生")
    @DeleteMapping("/batch")
    public Result<Map<String, Object>> batchDeleteStudents(
            HttpServletRequest request,
            @RequestBody List<Long> ids) {
        
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的学生");
        }

        // 验证所有ID都属于当前高校
        List<Long> validIds = filterStudentIdsByUniversity(ids, universityId);
        if (validIds.isEmpty()) {
            return Result.failure("所选学生不存在或无权操作");
        }

        // 使用BatchOperationService进行批量软删除，带关联检查
        BatchResult<Long> result = batchOperationService.batchDelete(
                "sys_user",
                validIds,
                true, // 软删除
                // 关联检查器：检查是否有投递记录
                studentIds -> checkStudentRelations(studentIds)
        );

        return Result.success(result.toMap());
    }

    /**
     * 批量修改学生状态
     * 使用BatchOperationService进行优化的批量更新
     * 支持ID有效性验证
     * 
     * Requirements: 8.1, 8.3, 8.4
     */
    @ApiOperation("批量修改学生状态")
    @PutMapping("/batch/status")
    public Result<Map<String, Object>> batchUpdateStudentStatus(
            HttpServletRequest request,
            @RequestBody Map<String, Object> params) {
        
        Long universityId = getCurrentUniversityId(request);
        if (universityId == null) {
            return Result.failure("高校信息不存在");
        }

        @SuppressWarnings("unchecked")
        List<Integer> idInts = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");

        if (idInts == null || idInts.isEmpty()) {
            return Result.failure("请选择要修改的学生");
        }
        if (status == null || (status != 0 && status != 1)) {
            return Result.failure("请指定有效的状态（0=禁用，1=启用）");
        }

        // 转换ID类型
        List<Long> ids = idInts.stream()
                .map(Integer::longValue)
                .collect(Collectors.toList());

        // 验证所有ID都属于当前高校
        List<Long> validIds = filterStudentIdsByUniversity(ids, universityId);
        if (validIds.isEmpty()) {
            return Result.failure("所选学生不存在或无权操作");
        }

        // 构建更新字段
        Map<String, Object> updateFields = new HashMap<>();
        updateFields.put("status", status);
        updateFields.put("update_time", LocalDateTime.now());

        // 使用BatchOperationService进行批量更新
        BatchResult<Long> result = batchOperationService.batchUpdate(
                "sys_user",
                validIds,
                updateFields
        );

        return Result.success(result.toMap());
    }

    /**
     * 获取导入进度
     * 根据任务ID查询批量导入的进度信息
     * 
     * Requirements: 5.2
     */
    @ApiOperation("获取导入进度")
    @GetMapping("/import/progress/{taskId}")
    public Result<ProgressInfo> getImportProgress(@PathVariable String taskId) {
        ProgressInfo progress = progressTracker.getProgress(taskId);
        if (progress == null) {
            return Result.failure("任务不存在或已过期");
        }
        return Result.success(progress);
    }

    /**
     * 过滤属于指定高校的学生ID
     * 用于验证操作权限
     */
    private List<Long> filterStudentIdsByUniversity(List<Long> ids, Long universityId) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysUser::getId, ids)
               .eq(SysUser::getUniversityId, universityId)
               .eq(SysUser::getUserType, 1) // 求职者
               .eq(SysUser::getDeleted, 0);

        return sysUserService.list(wrapper).stream()
                .map(SysUser::getId)
                .collect(Collectors.toList());
    }

    /**
     * 检查学生关联数据
     * 返回存在关联的学生ID及其关联信息
     * 
     * Requirements: 9.3, 9.4
     */
    private Map<Long, String> checkStudentRelations(List<Long> studentIds) {
        Map<Long, String> relations = new HashMap<>();
        
        // 检查投递记录
        for (Long studentId : studentIds) {
            long appCount = jobApplicationService.count(
                    new LambdaQueryWrapper<JobApplication>()
                            .eq(JobApplication::getUserId, studentId));
            if (appCount > 0) {
                relations.put(studentId, "存在" + appCount + "条投递记录");
            }
        }
        
        return relations;
    }
}
