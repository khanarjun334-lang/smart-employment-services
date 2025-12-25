package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.mapper.JobPositionMapper;
import com.niit.hht.modules.job.service.JobPositionService;
import org.springframework.stereotype.Service;

@Service
public class JobPositionServiceImpl extends ServiceImpl<JobPositionMapper, JobPosition> implements JobPositionService {
}
