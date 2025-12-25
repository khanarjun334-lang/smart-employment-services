package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.seeker.entity.ResumeTemplate;
import com.niit.hht.modules.seeker.mapper.ResumeTemplateMapper;
import com.niit.hht.modules.seeker.service.ResumeTemplateService;
import org.springframework.stereotype.Service;

@Service
public class ResumeTemplateServiceImpl extends ServiceImpl<ResumeTemplateMapper, ResumeTemplate> implements ResumeTemplateService {
}
