package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.mapper.JobApplicationMapper;
import com.niit.hht.modules.job.service.JobApplicationService;
import org.springframework.stereotype.Service;

@Service
public class JobApplicationServiceImpl extends ServiceImpl<JobApplicationMapper, JobApplication> implements JobApplicationService {
}
