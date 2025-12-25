package com.niit.hht.modules.assessment.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.assessment.entity.AssessmentResult;
import com.niit.hht.modules.assessment.mapper.AssessmentResultMapper;
import com.niit.hht.modules.assessment.service.AssessmentResultService;
import org.springframework.stereotype.Service;

@Service
public class AssessmentResultServiceImpl extends ServiceImpl<AssessmentResultMapper, AssessmentResult> implements AssessmentResultService {
}
