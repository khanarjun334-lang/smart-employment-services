package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.modules.seeker.dto.ResumeWorkExpDTO;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.entity.ResumeWorkExp;
import com.niit.hht.modules.seeker.mapper.ResumeMapper;
import com.niit.hht.modules.seeker.mapper.ResumeWorkExpMapper;
import com.niit.hht.modules.seeker.service.ResumeService;
import com.niit.hht.modules.seeker.service.ResumeWorkExpService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeWorkExpServiceImpl extends ServiceImpl<ResumeWorkExpMapper, ResumeWorkExp> implements ResumeWorkExpService {

    private final ResumeMapper resumeMapper;
    private final ResumeService resumeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(Long resumeId, List<ResumeWorkExpDTO> dtoList, Long userId) {
        // 验证简历归属
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作该简历");
        }
        
        // 删除旧数据
        this.remove(new LambdaQueryWrapper<ResumeWorkExp>().eq(ResumeWorkExp::getResumeId, resumeId));
        
        // 保存新数据
        if (dtoList != null && !dtoList.isEmpty()) {
            for (int i = 0; i < dtoList.size(); i++) {
                ResumeWorkExpDTO dto = dtoList.get(i);
                ResumeWorkExp entity = new ResumeWorkExp();
                BeanUtils.copyProperties(dto, entity);
                entity.setResumeId(resumeId);
                entity.setSortOrder(i);
                this.save(entity);
            }
        }
        
        // 更新简历完整度
        resumeService.calculateCompleteness(resumeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addWorkExp(ResumeWorkExpDTO dto, Long userId) {
        Resume resume = resumeMapper.selectById(dto.getResumeId());
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作该简历");
        }
        
        ResumeWorkExp entity = new ResumeWorkExp();
        BeanUtils.copyProperties(dto, entity);
        this.save(entity);
        
        // 更新简历完整度
        resumeService.calculateCompleteness(dto.getResumeId());
        
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWorkExp(Long id, ResumeWorkExpDTO dto, Long userId) {
        ResumeWorkExp entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("工作经历不存在");
        }
        
        Resume resume = resumeMapper.selectById(entity.getResumeId());
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作");
        }
        
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        this.updateById(entity);
        
        resumeService.calculateCompleteness(entity.getResumeId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWorkExp(Long id, Long userId) {
        ResumeWorkExp entity = this.getById(id);
        if (entity == null) {
            throw new BusinessException("工作经历不存在");
        }
        
        Resume resume = resumeMapper.selectById(entity.getResumeId());
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作");
        }
        
        this.removeById(id);
        resumeService.calculateCompleteness(entity.getResumeId());
    }
}
