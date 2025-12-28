package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.modules.chat.entity.ChatSession;
import com.niit.hht.modules.chat.service.ChatMessageService;
import com.niit.hht.modules.chat.service.ChatSessionService;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.job.dto.JobApplicationDTO;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.mapper.JobApplicationMapper;
import com.niit.hht.modules.job.mapper.JobPositionMapper;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.job.service.JobPositionService;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.mapper.JobSeekerMapper;
import com.niit.hht.modules.seeker.mapper.ResumeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplicationServiceImpl extends ServiceImpl<JobApplicationMapper, JobApplication> implements JobApplicationService {

    private final JobPositionMapper jobPositionMapper;
    private final ResumeMapper resumeMapper;
    private final CompanyMapper companyMapper;
    private final JobSeekerMapper jobSeekerMapper;
    private final JobPositionService jobPositionService;
    private final ChatMessageService chatMessageService;
    private final ChatSessionService chatSessionService;

    /**
     * 投递简历
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyJob(JobApplicationDTO dto, Long userId) {
        // 1. 验证职位是否存在且可投递
        JobPosition position = jobPositionMapper.selectById(dto.getJobId());
        if (position == null) {
            throw new BusinessException("职位不存在");
        }
        
        if (position.getStatus() != 1) {
            throw new BusinessException("该职位不可投递");
        }
        
        // 2. 验证简历是否存在且属于当前用户
        Resume resume = resumeMapper.selectById(dto.getResumeId());
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权使用该简历");
        }
        
        // 3. 检查是否已经投递过
        JobApplication existing = this.lambdaQuery()
                .eq(JobApplication::getJobId, dto.getJobId())
                .eq(JobApplication::getUserId, userId)
                .one();
        
        if (existing != null) {
            throw new BusinessException("已经投递过该职位");
        }
        
        // 4. 创建投递记录
        JobApplication application = new JobApplication();
        application.setJobId(dto.getJobId());
        application.setUserId(userId);
        application.setResumeId(dto.getResumeId());
        application.setCompanyId(position.getCompanyId());
        application.setStatus(1);  // 已投递
        application.setApplyTime(LocalDateTime.now());
        
        this.save(application);
        
        // 5. 增加职位投递次数
        jobPositionService.incrementApplyCount(dto.getJobId());
        
        return application.getId();
    }

    /**
     * 获取求职者投递记录
     */
    @Override
    public IPage<JobApplicationDTO> getSeekerApplications(Long userId, Integer page, Integer size, Integer status) {
        Page<JobApplication> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getUserId, userId);
        
        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }
        
        wrapper.orderByDesc(JobApplication::getApplyTime);
        
        IPage<JobApplication> applicationPage = this.page(pageParam, wrapper);
        
        // 转换为DTO
        Page<JobApplicationDTO> resultPage = new Page<>(applicationPage.getCurrent(), applicationPage.getSize(), applicationPage.getTotal());
        List<JobApplicationDTO> dtoList = applicationPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }

    /**
     * 获取企业收到的投递
     */
    @Override
    public IPage<JobApplicationDTO> getCompanyApplications(Long companyId, Integer page, Integer size, Integer status) {
        Page<JobApplication> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getCompanyId, companyId);
        
        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }
        
        wrapper.orderByDesc(JobApplication::getApplyTime);
        
        IPage<JobApplication> applicationPage = this.page(pageParam, wrapper);
        
        // 转换为DTO
        Page<JobApplicationDTO> resultPage = new Page<>(applicationPage.getCurrent(), applicationPage.getSize(), applicationPage.getTotal());
        List<JobApplicationDTO> dtoList = applicationPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }

    /**
     * 更新投递状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplicationStatus(Long id, Integer status, String feedback, Long userId) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限（只有企业可以更新状态）
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>()
                        .eq(Company::getUserId, userId)
        );
        
        if (company == null || !company.getId().equals(application.getCompanyId())) {
            throw new BusinessException("无权限操作");
        }
        
        application.setStatus(status);
        application.setFeedback(feedback);
        
        // 如果是第一次查看，设置查看时间
        if (status == 2 && application.getViewTime() == null) {
            application.setViewTime(LocalDateTime.now());
        }
        
        this.updateById(application);
    }

    /**
     * 邀请面试
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteInterview(Long id, JobApplicationDTO dto, Long userId) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>()
                        .eq(Company::getUserId, userId)
        );
        
        if (company == null || !company.getId().equals(application.getCompanyId())) {
            throw new BusinessException("无权限操作");
        }
        
        // 更新面试信息
        application.setStatus(3);  // 邀请面试
        application.setInterviewTime(dto.getInterviewTime());
        application.setInterviewAddress(dto.getInterviewAddress());
        application.setInterviewRemark(dto.getInterviewRemark());
        application.setInterviewStatus(1);  // 待确认
        
        this.updateById(application);
    }

    /**
     * 转换实体为DTO
     */
    private JobApplicationDTO convertToDTO(JobApplication application) {
        JobApplicationDTO dto = new JobApplicationDTO();
        dto.setId(application.getId());
        dto.setJobId(application.getJobId());
        dto.setUserId(application.getUserId());
        dto.setResumeId(application.getResumeId());
        dto.setCompanyId(application.getCompanyId());
        dto.setStatus(application.getStatus());
        dto.setApplyTime(application.getApplyTime());
        dto.setViewTime(application.getViewTime());
        dto.setFeedback(application.getFeedback());
        dto.setInterviewTime(application.getInterviewTime());
        dto.setInterviewAddress(application.getInterviewAddress());
        dto.setInterviewRemark(application.getInterviewRemark());
        dto.setInterviewStatus(application.getInterviewStatus());
        
        // 填充职位信息
        JobPosition position = jobPositionMapper.selectById(application.getJobId());
        if (position != null) {
            dto.setJobTitle(position.getTitle());
        }
        
        // 填充企业信息
        Company company = companyMapper.selectById(application.getCompanyId());
        if (company != null) {
            dto.setCompanyName(company.getCompanyName());
            dto.setCompanyLogo(company.getCompanyLogo());
            dto.setCompanyUserId(company.getUserId());
        }
        
        // 填充简历信息
        Resume resume = resumeMapper.selectById(application.getResumeId());
        if (resume != null) {
            dto.setResumeName(resume.getResumeName());
        }
        
        // 填充求职者信息
        JobSeeker seeker = jobSeekerMapper.selectOne(
                new LambdaQueryWrapper<JobSeeker>()
                        .eq(JobSeeker::getUserId, application.getUserId())
        );
        if (seeker != null) {
            dto.setSeekerName(seeker.getRealName());
        }
        
        return dto;
    }

    /**
     * 获取投递详情
     */
    @Override
    public JobApplicationDTO getApplicationDetail(Long id, Long userId) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限：只能查看自己的投递记录
        if (!application.getUserId().equals(userId)) {
            throw new BusinessException("无权限查看");
        }
        
        return convertToDTO(application);
    }
    
    /**
     * 批量修改投递状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        this.lambdaUpdate()
                .in(JobApplication::getId, ids)
                .set(JobApplication::getStatus, status)
                .update();
    }
    
    /**
     * 获取求职者的面试邀约列表
     */
    @Override
    public IPage<JobApplicationDTO> getSeekerInterviews(Long userId, Integer page, Integer size, Integer interviewStatus) {
        Page<JobApplication> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobApplication::getUserId, userId);
        wrapper.eq(JobApplication::getStatus, 3);  // 只查询已邀请面试的记录
        wrapper.isNotNull(JobApplication::getInterviewTime);  // 必须有面试时间
        
        if (interviewStatus != null) {
            wrapper.eq(JobApplication::getInterviewStatus, interviewStatus);
        }
        
        wrapper.orderByDesc(JobApplication::getInterviewTime);
        
        IPage<JobApplication> applicationPage = this.page(pageParam, wrapper);
        
        // 转换为DTO
        Page<JobApplicationDTO> resultPage = new Page<>(applicationPage.getCurrent(), applicationPage.getSize(), applicationPage.getTotal());
        List<JobApplicationDTO> dtoList = applicationPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }
    
    /**
     * 求职者接受面试邀请
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptInterview(Long id, Long userId) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限：只能操作自己的投递记录
        if (!application.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作");
        }
        
        // 验证状态：只有待确认的面试邀请才能接受
        if (application.getInterviewStatus() == null || application.getInterviewStatus() != 1) {
            throw new BusinessException("该面试邀请状态不允许接受");
        }
        
        application.setInterviewStatus(2);  // 已接受
        this.updateById(application);
    }
    
    /**
     * 求职者拒绝面试邀请
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectInterview(Long id, Long userId) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限：只能操作自己的投递记录
        if (!application.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作");
        }
        
        // 验证状态：只有待确认的面试邀请才能拒绝
        if (application.getInterviewStatus() == null || application.getInterviewStatus() != 1) {
            throw new BusinessException("该面试邀请状态不允许拒绝");
        }
        
        application.setInterviewStatus(3);  // 已拒绝
        this.updateById(application);
    }
    
    /**
     * 企业完成面试
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeInterview(Long id, Long userId) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限：只有企业可以操作
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>()
                        .eq(Company::getUserId, userId)
        );
        
        if (company == null || !company.getId().equals(application.getCompanyId())) {
            throw new BusinessException("无权限操作");
        }
        
        // 验证状态：只有已接受的面试才能标记为完成
        if (application.getInterviewStatus() == null || application.getInterviewStatus() != 2) {
            throw new BusinessException("只有已接受的面试才能标记为完成");
        }
        
        application.setInterviewStatus(4);  // 已完成
        this.updateById(application);
    }
    
    /**
     * 企业取消面试
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInterview(Long id, Long userId, String reason) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限：只有企业可以操作
        Company company = companyMapper.selectOne(
                new LambdaQueryWrapper<Company>()
                        .eq(Company::getUserId, userId)
        );
        
        if (company == null || !company.getId().equals(application.getCompanyId())) {
            throw new BusinessException("无权限操作");
        }
        
        // 验证状态：待确认或已接受的面试才能取消
        if (application.getInterviewStatus() == null || 
            (application.getInterviewStatus() != 1 && application.getInterviewStatus() != 2)) {
            throw new BusinessException("该面试状态不允许取消");
        }
        
        application.setInterviewStatus(5);  // 已取消
        this.updateById(application);
        
        // 获取职位信息
        JobPosition position = jobPositionMapper.selectById(application.getJobId());
        String jobTitle = position != null ? position.getTitle() : "未知职位";
        
        // 发送聊天消息通知求职者
        String message = String.format("【面试取消通知】\n职位：%s\n企业已取消面试邀请。\n取消原因：%s", 
                jobTitle, reason != null ? reason : "未说明");
        sendInterviewNotification(userId, application.getUserId(), application.getJobId(), message);
    }
    
    /**
     * 求职者取消面试
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void seekerCancelInterview(Long id, Long userId, String reason) {
        JobApplication application = this.getById(id);
        if (application == null) {
            throw new BusinessException("投递记录不存在");
        }
        
        // 验证权限：只能操作自己的投递记录
        if (!application.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作");
        }
        
        // 验证状态：待确认或已接受的面试才能取消
        if (application.getInterviewStatus() == null || 
            (application.getInterviewStatus() != 1 && application.getInterviewStatus() != 2)) {
            throw new BusinessException("该面试状态不允许取消");
        }
        
        application.setInterviewStatus(5);  // 已取消
        this.updateById(application);
        
        // 获取企业用户ID
        Company company = companyMapper.selectById(application.getCompanyId());
        if (company == null) {
            return;
        }
        
        // 获取职位信息
        JobPosition position = jobPositionMapper.selectById(application.getJobId());
        String jobTitle = position != null ? position.getTitle() : "未知职位";
        
        // 获取求职者姓名
        JobSeeker seeker = jobSeekerMapper.selectOne(
                new LambdaQueryWrapper<JobSeeker>()
                        .eq(JobSeeker::getUserId, userId)
        );
        String seekerName = seeker != null ? seeker.getRealName() : "求职者";
        
        // 发送聊天消息通知企业
        String message = String.format("【面试取消通知】\n职位：%s\n求职者 %s 已取消面试。\n取消原因：%s", 
                jobTitle, seekerName, reason != null ? reason : "未说明");
        sendInterviewNotification(userId, company.getUserId(), application.getJobId(), message);
    }
    
    /**
     * 发送面试相关通知消息
     */
    private void sendInterviewNotification(Long senderId, Long receiverId, Long jobId, String message) {
        try {
            // 查找或创建会话
            ChatSession session = chatSessionService.lambdaQuery()
                    .and(w -> w
                            .eq(ChatSession::getUserIdA, Math.min(senderId, receiverId))
                            .eq(ChatSession::getUserIdB, Math.max(senderId, receiverId))
                    )
                    .one();
            
            if (session == null) {
                // 创建新会话
                session = new ChatSession();
                session.setUserIdA(Math.min(senderId, receiverId));
                session.setUserIdB(Math.max(senderId, receiverId));
                session.setJobId(jobId);
                session.setSessionType(1);
                session.setStatus(1);
                session.setUnreadCountA(0);
                session.setUnreadCountB(0);
                chatSessionService.save(session);
            }
            
            // 发送消息
            chatMessageService.sendMessage(session.getId(), senderId, receiverId, message, 1, null);
        } catch (Exception e) {
            // 消息发送失败不影响主流程
            e.printStackTrace();
        }
    }
}
