package com.niit.hht.modules.university.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.university.entity.StudentEmployment;

import java.util.List;

public interface StudentEmploymentService extends IService<StudentEmployment> {
    
    /**
     * 批量更新就业状态
     * @param ids 就业记录ID列表
     * @param status 状态值 (1:已就业 2:未就业 3:升学 4:出国)
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
