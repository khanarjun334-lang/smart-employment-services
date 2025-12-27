package com.niit.hht.modules.university.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.university.entity.University;

import java.util.List;

public interface UniversityService extends IService<University> {
    
    /**
     * 根据用户ID获取高校信息
     */
    University getByUserId(Long userId);
    
    /**
     * 批量修改高校状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
