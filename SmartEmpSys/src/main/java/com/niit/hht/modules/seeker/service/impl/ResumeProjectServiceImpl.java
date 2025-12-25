package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.seeker.entity.ResumeProject;
import com.niit.hht.modules.seeker.mapper.ResumeProjectMapper;
import com.niit.hht.modules.seeker.service.ResumeProjectService;
import org.springframework.stereotype.Service;

@Service
public class ResumeProjectServiceImpl extends ServiceImpl<ResumeProjectMapper, ResumeProject> implements ResumeProjectService {
}
