package com.niit.hht.modules.seeker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.seeker.entity.JobSeeker;

import java.util.List;

public interface JobSeekerService extends IService<JobSeeker> {
    
    /**
     * 批量更新求职者状态
     * @param ids 求职者ID列表
     * @param jobStatus 求职状态值 (1:在职 2:离职 3:应届)
     */
    void batchUpdateJobStatus(List<Long> ids, Integer jobStatus);
    
    /**
     * 根据用户ID获取求职者信息
     */
    JobSeeker getByUserId(Long userId);
}
