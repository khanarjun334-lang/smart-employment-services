package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.mapper.ResumeMapper;
import com.niit.hht.modules.seeker.service.ResumeService;
import org.springframework.stereotype.Service;

@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {
}
