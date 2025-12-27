package com.niit.hht.modules.university.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.mapper.UniversityMapper;
import com.niit.hht.modules.university.service.UniversityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UniversityServiceImpl extends ServiceImpl<UniversityMapper, University> implements UniversityService {
    
    /**
     * 根据用户ID获取高校信息
     */
    @Override
    public University getByUserId(Long userId) {
        return this.lambdaQuery()
                .eq(University::getUserId, userId)
                .one();
    }
    
    /**
     * 批量修改高校状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        this.lambdaUpdate()
                .in(University::getId, ids)
                .set(University::getVerifyStatus, status)
                .update();
    }
}
