package com.niit.hht.modules.job.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.job.dto.JobApplicationDTO;
import com.niit.hht.modules.job.entity.JobApplication;

import java.util.List;

public interface JobApplicationService extends IService<JobApplication> {
    
    /**
     * 投递简历
     */
    Long applyJob(JobApplicationDTO dto, Long userId);
    
    /**
     * 获取求职者投递记录
     */
    IPage<JobApplicationDTO> getSeekerApplications(Long userId, Integer page, Integer size, Integer status);
    
    /**
     * 获取企业收到的投递
     */
    IPage<JobApplicationDTO> getCompanyApplications(Long companyId, Integer page, Integer size, Integer status);
    
    /**
     * 更新投递状态
     */
    void updateApplicationStatus(Long id, Integer status, String feedback, Long userId);
    
    /**
     * 邀请面试
     */
    void inviteInterview(Long id, JobApplicationDTO dto, Long userId);

    /**
     * 获取投递详情
     */
    JobApplicationDTO getApplicationDetail(Long id, Long userId);
    
    /**
     * 批量修改投递状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
    
    /**
     * 获取求职者的面试邀约列表
     */
    IPage<JobApplicationDTO> getSeekerInterviews(Long userId, Integer page, Integer size, Integer interviewStatus);
    
    /**
     * 求职者接受面试邀请
     */
    void acceptInterview(Long id, Long userId);
    
    /**
     * 求职者拒绝面试邀请
     */
    void rejectInterview(Long id, Long userId);
    
    /**
     * 企业完成面试
     */
    void completeInterview(Long id, Long userId);
    
    /**
     * 企业取消面试
     */
    void cancelInterview(Long id, Long userId, String reason);
    
    /**
     * 求职者取消面试
     */
    void seekerCancelInterview(Long id, Long userId, String reason);
}
