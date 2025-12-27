package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.job.entity.JobCategory;
import com.niit.hht.modules.job.mapper.JobCategoryMapper;
import com.niit.hht.modules.job.service.JobCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobCategoryServiceImpl extends ServiceImpl<JobCategoryMapper, JobCategory> implements JobCategoryService {

    /**
     * 批量修改分类状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            JobCategory category = this.getById(id);
            if (category != null) {
                category.setStatus(status);
                this.updateById(category);
            }
        }
    }
}
