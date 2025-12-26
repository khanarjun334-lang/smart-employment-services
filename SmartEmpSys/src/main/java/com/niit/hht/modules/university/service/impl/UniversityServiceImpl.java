package com.niit.hht.modules.university.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.mapper.UniversityMapper;
import com.niit.hht.modules.university.service.UniversityService;
import org.springframework.stereotype.Service;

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
}
