package com.niit.hht.modules.seeker.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.seeker.dto.ResumeDTO;
import com.niit.hht.modules.seeker.entity.Resume;

import java.util.List;

public interface ResumeService extends IService<Resume> {
    
    /**
     * 批量更新简历状态
     * @param ids 简历ID列表
     * @param status 状态值 (0:隐藏 1:公开)
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
    
    /**
     * 创建简历
     */
    Long createResume(ResumeDTO dto, Long userId);
    
    /**
     * 更新简历基本信息
     */
    void updateResume(Long id, ResumeDTO dto, Long userId);
    
    /**
     * 获取简历列表（分页）
     */
    IPage<ResumeDTO> getResumeList(Long userId, Integer page, Integer size);
    
    /**
     * 获取简历详情（包含所有附属信息）
     */
    ResumeDTO getResumeDetail(Long id, Long userId);
    
    /**
     * 删除简历
     */
    void deleteResume(Long id, Long userId);
    
    /**
     * 设置默认简历
     */
    void setDefaultResume(Long id, Long userId);
    
    /**
     * 计算简历完整度
     */
    int calculateCompleteness(Long resumeId);
    
    /**
     * 增加简历查看次数
     */
    void incrementViewCount(Long resumeId);
    
    /**
     * 获取简历详情（企业端查看，不验证用户ID）
     */
    ResumeDTO getResumeDetailForCompany(Long resumeId);
    
    /**
     * 获取用户的默认简历
     */
    Resume getDefaultByUserId(Long userId);
}
