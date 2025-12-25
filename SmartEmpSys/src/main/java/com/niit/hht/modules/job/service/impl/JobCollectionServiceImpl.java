package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.job.entity.JobCollection;
import com.niit.hht.modules.job.mapper.JobCollectionMapper;
import com.niit.hht.modules.job.service.JobCollectionService;
import org.springframework.stereotype.Service;

@Service
public class JobCollectionServiceImpl extends ServiceImpl<JobCollectionMapper, JobCollection> implements JobCollectionService {
}
