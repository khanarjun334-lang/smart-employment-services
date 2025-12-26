package com.niit.hht.modules.university.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.university.entity.University;

public interface UniversityService extends IService<University> {
    
    /**
     * 根据用户ID获取高校信息
     */
    University getByUserId(Long userId);
}
