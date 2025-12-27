package com.niit.hht.modules.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.job.entity.JobCategory;

import java.util.List;

public interface JobCategoryService extends IService<JobCategory> {
    
    /**
     * 批量修改分类状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
