package com.niit.hht.modules.statistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.mapper.JobApplicationMapper;
import com.niit.hht.modules.job.mapper.JobPositionMapper;
import com.niit.hht.modules.seeker.mapper.JobSeekerMapper;
import com.niit.hht.modules.seeker.mapper.ResumeMapper;
import com.niit.hht.modules.statistics.dto.AdminStatisticsDTO;
import com.niit.hht.modules.statistics.dto.CompanyStatisticsDTO;
import com.niit.hht.modules.statistics.dto.UniversityStatisticsDTO;
import com.niit.hht.modules.statistics.service.StatisticsService;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import com.niit.hht.modules.university.mapper.StudentEmploymentMapper;
import com.niit.hht.modules.university.mapper.UniversityCompanyCoopMapper;
import com.niit.hht.modules.university.mapper.UniversityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 统计服务实现类
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final SysUserMapper sysUserMapper;
    private final JobSeekerMapper jobSeekerMapper;
    private final CompanyMapper companyMapper;
    private final UniversityMapper universityMapper;
    private final JobPositionMapper jobPositionMapper;
    private final JobApplicationMapper jobApplicationMapper;
    private final ResumeMapper resumeMapper;
    private final StudentEmploymentMapper studentEmploymentMapper;
    private final UniversityCompanyCoopMapper universityCompanyCoopMapper;

    @Override
    public AdminStatisticsDTO getAdminStatistics() {
        AdminStatisticsDTO dto = new AdminStatisticsDTO();
        
        // 总用户数
        dto.setTotalUsers(sysUserMapper.selectCount(null));
        
        // 求职者数量 (userType=1)
        dto.setTotalSeekers(sysUserMapper.selectCount(
            new LambdaQueryWrapper<com.niit.hht.modules.system.entity.SysUser>()
                .eq(com.niit.hht.modules.system.entity.SysUser::getUserType, 1)
        ));
        
        // 企业数量
        dto.setTotalCompanies(companyMapper.selectCount(null));
        
        // 高校数量
        dto.setTotalUniversities(universityMapper.selectCount(null));
        
        // 职位总数
        dto.setTotalJobs(jobPositionMapper.selectCount(null));
        
        // 招聘中职位数 (status=1)
        dto.setActiveJobs(jobPositionMapper.selectCount(
            new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getStatus, 1)
        ));
        
        // 投递总数
        dto.setTotalApplications(jobApplicationMapper.selectCount(null));

        // 今日投递数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        dto.setTodayApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .ge(JobApplication::getCreateTime, todayStart)
        ));
        
        // 今日新增用户
        dto.setTodayNewUsers(sysUserMapper.selectCount(
            new LambdaQueryWrapper<com.niit.hht.modules.system.entity.SysUser>()
                .ge(com.niit.hht.modules.system.entity.SysUser::getCreateTime, todayStart)
        ));
        
        // 简历总数
        dto.setTotalResumes(resumeMapper.selectCount(null));
        
        return dto;
    }

    @Override
    public CompanyStatisticsDTO getCompanyStatistics(Long companyId) {
        CompanyStatisticsDTO dto = new CompanyStatisticsDTO();
        
        // 发布职位总数
        dto.setTotalJobs(jobPositionMapper.selectCount(
            new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId)
        ));
        
        // 招聘中职位数 (status=1)
        dto.setActiveJobs(jobPositionMapper.selectCount(
            new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId)
                .eq(JobPosition::getStatus, 1)
        ));
        
        // 已关闭职位数 (status=0 or status=2)
        dto.setClosedJobs(jobPositionMapper.selectCount(
            new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId)
                .ne(JobPosition::getStatus, 1)
        ));
        
        // 收到投递总数
        dto.setTotalApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
        ));
        
        // 待处理投递数 (status=0)
        dto.setPendingApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
                .eq(JobApplication::getStatus, 0)
        ));
        
        // 已通过投递数 (status=2 or status=3)
        dto.setPassedApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
                .in(JobApplication::getStatus, 2, 3)
        ));
        
        // 已拒绝投递数 (status=4)
        dto.setRejectedApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
                .eq(JobApplication::getStatus, 4)
        ));
        
        // 今日新增投递
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        dto.setTodayApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
                .ge(JobApplication::getCreateTime, todayStart)
        ));
        
        // 本周新增投递
        LocalDateTime weekStart = LocalDateTime.of(LocalDate.now().minusDays(7), LocalTime.MIN);
        dto.setWeekApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
                .ge(JobApplication::getCreateTime, weekStart)
        ));
        
        // 本月新增投递
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        dto.setMonthApplications(jobApplicationMapper.selectCount(
            new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getCompanyId, companyId)
                .ge(JobApplication::getCreateTime, monthStart)
        ));
        
        return dto;
    }

    @Override
    public UniversityStatisticsDTO getUniversityStatistics(Long universityId) {
        UniversityStatisticsDTO dto = new UniversityStatisticsDTO();
        
        // 学生总数 - 通过student_employment表统计
        dto.setTotalStudents(studentEmploymentMapper.selectCount(
            new LambdaQueryWrapper<com.niit.hht.modules.university.entity.StudentEmployment>()
                .eq(com.niit.hht.modules.university.entity.StudentEmployment::getUniversityId, universityId)
        ));
        
        // 已就业学生数 (status=1)
        Long employedCount = studentEmploymentMapper.selectCount(
            new LambdaQueryWrapper<com.niit.hht.modules.university.entity.StudentEmployment>()
                .eq(com.niit.hht.modules.university.entity.StudentEmployment::getUniversityId, universityId)
                .eq(com.niit.hht.modules.university.entity.StudentEmployment::getStatus, 1)
        );
        dto.setEmployedStudents(employedCount);
        
        // 就业率
        Long totalStudents = dto.getTotalStudents();
        if (totalStudents != null && totalStudents > 0) {
            dto.setEmploymentRate((double) employedCount / totalStudents * 100);
        } else {
            dto.setEmploymentRate(0.0);
        }
        
        // 合作企业数
        dto.setCooperatingCompanies(universityCompanyCoopMapper.selectCount(
            new LambdaQueryWrapper<com.niit.hht.modules.university.entity.UniversityCompanyCoop>()
                .eq(com.niit.hht.modules.university.entity.UniversityCompanyCoop::getUniversityId, universityId)
        ));
        
        // 学生投递总数和通过面试数需要关联查询，这里简化处理
        dto.setTotalApplications(0L);
        dto.setPassedApplications(0L);
        
        // 本月新增就业
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        dto.setMonthEmployments(studentEmploymentMapper.selectCount(
            new LambdaQueryWrapper<com.niit.hht.modules.university.entity.StudentEmployment>()
                .eq(com.niit.hht.modules.university.entity.StudentEmployment::getUniversityId, universityId)
                .eq(com.niit.hht.modules.university.entity.StudentEmployment::getStatus, 1)
                .ge(com.niit.hht.modules.university.entity.StudentEmployment::getCreateTime, monthStart)
        ));
        
        // 平均薪资 - 简化处理，返回0
        dto.setAverageSalary(0.0);
        
        return dto;
    }
}
