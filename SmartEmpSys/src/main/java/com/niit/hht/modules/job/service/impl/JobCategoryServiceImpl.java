package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.job.entity.JobCategory;
import com.niit.hht.modules.job.mapper.JobCategoryMapper;
import com.niit.hht.modules.job.service.JobCategoryService;
import org.springframework.stereotype.Service;

@Service
public class JobCategoryServiceImpl extends ServiceImpl<JobCategoryMapper, JobCategory> implements JobCategoryService {
}
