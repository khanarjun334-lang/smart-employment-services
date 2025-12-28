package com.niit.hht.modules.job.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.job.dto.JobPositionDTO;
import com.niit.hht.modules.job.dto.JobSearchDTO;
import com.niit.hht.modules.job.entity.JobPosition;

import java.util.List;

public interface JobPositionService extends IService<JobPosition> {
    
    /**
     * 批量修改职位状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
    
    /**
     * 发布职位
     */
    Long publishPosition(JobPositionDTO dto, Long userId);
    
    /**
     * 搜索职位（分页）
     */
    IPage<JobPositionDTO> searchPositions(JobSearchDTO searchDTO);
    
    /**
     * 获取职位详情
     */
    JobPositionDTO getPositionDetail(Long id, boolean incrementView);
    
    /**
     * 更新职位信息
     */
    void updatePosition(Long id, JobPositionDTO dto, Long userId);
    
    /**
     * 更改职位状态
     */
    void changePositionStatus(Long id, Integer status, Long userId);
    
    /**
     * 增加职位投递次数
     */
    void incrementApplyCount(Long positionId);

    /**
     * 获取用户收藏的职位列表
     */
    IPage<JobPositionDTO> getCollectedPositions(Long userId, Integer page, Integer size);

    /**
     * 根据用户ID获取企业ID
     */
    Long getCompanyIdByUserId(Long userId);

    /**
     * 统计指定分类及其子分类下的职位数量
     */
    int countByCategoryId(Long categoryId);
}
