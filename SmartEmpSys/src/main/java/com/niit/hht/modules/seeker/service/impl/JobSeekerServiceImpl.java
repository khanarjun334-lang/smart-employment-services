package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.mapper.JobSeekerMapper;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobSeekerServiceImpl extends ServiceImpl<JobSeekerMapper, JobSeeker> implements JobSeekerService {

    @Override
    @Transactional
    public void batchUpdateJobStatus(List<Long> ids, Integer jobStatus) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        LambdaUpdateWrapper<JobSeeker> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(JobSeeker::getId, ids)
               .set(JobSeeker::getJobStatus, jobStatus);
        this.update(wrapper);
    }

    @Override
    public JobSeeker getByUserId(Long userId) {
        return this.getOne(
                new LambdaQueryWrapper<JobSeeker>()
                        .eq(JobSeeker::getUserId, userId)
        );
    }
}
