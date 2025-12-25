package com.niit.hht.modules.seeker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.seeker.dto.ResumeWorkExpDTO;
import com.niit.hht.modules.seeker.entity.ResumeWorkExp;

import java.util.List;

public interface ResumeWorkExpService extends IService<ResumeWorkExp> {
    
    /**
     * 批量保存工作经历
     */
    void batchSave(Long resumeId, List<ResumeWorkExpDTO> dtoList, Long userId);
    
    /**
     * 添加工作经历
     */
    Long addWorkExp(ResumeWorkExpDTO dto, Long userId);
    
    /**
     * 更新工作经历
     */
    void updateWorkExp(Long id, ResumeWorkExpDTO dto, Long userId);
    
    /**
     * 删除工作经历
     */
    void deleteWorkExp(Long id, Long userId);
}
