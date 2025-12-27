package com.niit.hht.modules.company.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.entity.ResumeEducation;
import com.niit.hht.modules.seeker.entity.ResumeSkill;
import com.niit.hht.modules.seeker.entity.ResumeWorkExp;
import com.niit.hht.modules.seeker.service.ResumeEducationService;
import com.niit.hht.modules.seeker.service.ResumeService;
import com.niit.hht.modules.seeker.service.ResumeSkillService;
import com.niit.hht.modules.seeker.service.ResumeWorkExpService;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 企业端-人才市场接口
 */
@RestController
@RequestMapping("/api/company/talents")
@RequiredArgsConstructor
public class TalentCompanyController {

    private final JobSeekerService jobSeekerService;
    private final SysUserService sysUserService;
    private final ResumeService resumeService;
    private final ResumeWorkExpService resumeWorkExpService;
    private final ResumeEducationService resumeEducationService;
    private final ResumeSkillService resumeSkillService;

    /**
     * 获取人才列表
     */
    @GetMapping
    public Result<?> getTalentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String education,
            @RequestParam(required = false) String workYears,
            @RequestParam(required = false) Integer jobStatus) {

        LambdaQueryWrapper<JobSeeker> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（姓名、期望职位）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(JobSeeker::getRealName, keyword)
                    .or()
                    .like(JobSeeker::getExpectedPosition, keyword)
            );
        }

        // 学历筛选
        if (StringUtils.hasText(education)) {
            wrapper.eq(JobSeeker::getEducation, education);
        }

        // 工作年限筛选
        if (StringUtils.hasText(workYears)) {
            wrapper.eq(JobSeeker::getWorkYears, workYears);
        }

        // 求职状态筛选
        if (jobStatus != null) {
            wrapper.eq(JobSeeker::getJobStatus, jobStatus);
        }

        wrapper.orderByDesc(JobSeeker::getUpdateTime);

        Page<JobSeeker> pageResult = jobSeekerService.page(new Page<>(page, size), wrapper);

        // 获取用户头像信息
        List<Long> userIds = pageResult.getRecords().stream()
                .map(JobSeeker::getUserId)
                .collect(Collectors.toList());

        Map<Long, String> avatarMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserService.listByIds(userIds);
            avatarMap = users.stream()
                    .collect(Collectors.toMap(SysUser::getId, u -> u.getAvatar() != null ? u.getAvatar() : ""));
        }

        // 组装返回数据
        Map<Long, String> finalAvatarMap = avatarMap;
        List<Map<String, Object>> records = pageResult.getRecords().stream().map(seeker -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", seeker.getId());
            item.put("userId", seeker.getUserId());
            item.put("realName", seeker.getRealName());
            item.put("gender", seeker.getGender());
            item.put("education", seeker.getEducation());
            item.put("graduateSchool", seeker.getGraduateSchool());
            item.put("major", seeker.getMajor());
            item.put("workYears", seeker.getWorkYears());
            item.put("currentCity", seeker.getCurrentCity());
            item.put("expectedCity", seeker.getExpectedCity());
            item.put("expectedPosition", seeker.getExpectedPosition());
            item.put("expectedSalaryMin", seeker.getExpectedSalaryMin());
            item.put("expectedSalaryMax", seeker.getExpectedSalaryMax());
            item.put("jobStatus", seeker.getJobStatus());
            item.put("selfIntroduction", seeker.getSelfIntroduction());
            item.put("avatar", finalAvatarMap.getOrDefault(seeker.getUserId(), ""));
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", pageResult.getTotal());
        result.put("pages", pageResult.getPages());
        result.put("current", pageResult.getCurrent());

        return Result.success(result);
    }

    /**
     * 获取用户简历详情
     */
    @GetMapping("/{userId}/resume")
    public Result<?> getUserResume(@PathVariable Long userId) {
        // 获取用户的默认公开简历
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resume::getUserId, userId)
                .eq(Resume::getIsPublic, 1)
                .eq(Resume::getStatus, 1)
                .orderByDesc(Resume::getIsDefault)
                .last("LIMIT 1");

        Resume resume = resumeService.getOne(wrapper);
        if (resume == null) {
            return Result.failure("该用户暂无公开简历");
        }

        // 获取用户头像
        SysUser user = sysUserService.getById(userId);
        String avatar = user != null ? user.getAvatar() : null;

        // 获取工作经历
        List<ResumeWorkExp> workExperiences = resumeWorkExpService.list(
                new LambdaQueryWrapper<ResumeWorkExp>()
                        .eq(ResumeWorkExp::getResumeId, resume.getId())
                        .orderByDesc(ResumeWorkExp::getStartDate)
        );

        // 获取教育经历
        List<ResumeEducation> educations = resumeEducationService.list(
                new LambdaQueryWrapper<ResumeEducation>()
                        .eq(ResumeEducation::getResumeId, resume.getId())
                        .orderByDesc(ResumeEducation::getStartDate)
        );

        // 获取技能
        List<ResumeSkill> skills = resumeSkillService.list(
                new LambdaQueryWrapper<ResumeSkill>()
                        .eq(ResumeSkill::getResumeId, resume.getId())
        );

        // 组装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("id", resume.getId());
        result.put("realName", resume.getRealName());
        result.put("phone", resume.getPhone());
        result.put("email", resume.getEmail());
        result.put("avatar", avatar != null ? avatar : resume.getAvatar());
        result.put("expectedPosition", resume.getExpectedPosition());
        result.put("expectedSalary", resume.getExpectedSalary());
        result.put("expectedCity", resume.getExpectedCity());
        result.put("summary", resume.getSummary());
        result.put("workExperiences", workExperiences);
        result.put("educations", educations);
        result.put("skills", skills);

        // 增加简历浏览次数
        resume.setViewCount(resume.getViewCount() + 1);
        resumeService.updateById(resume);

        return Result.success(result);
    }
}
