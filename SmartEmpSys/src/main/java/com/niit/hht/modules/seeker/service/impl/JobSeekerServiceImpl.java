package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.mapper.JobSeekerMapper;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import org.springframework.stereotype.Service;

@Service
public class JobSeekerServiceImpl extends ServiceImpl<JobSeekerMapper, JobSeeker> implements JobSeekerService {
}
