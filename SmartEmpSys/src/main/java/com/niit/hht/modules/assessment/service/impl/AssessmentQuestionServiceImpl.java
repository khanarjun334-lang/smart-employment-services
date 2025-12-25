package com.niit.hht.modules.assessment.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.assessment.entity.AssessmentQuestion;
import com.niit.hht.modules.assessment.mapper.AssessmentQuestionMapper;
import com.niit.hht.modules.assessment.service.AssessmentQuestionService;
import org.springframework.stereotype.Service;

@Service
public class AssessmentQuestionServiceImpl extends ServiceImpl<AssessmentQuestionMapper, AssessmentQuestion> implements AssessmentQuestionService {
}
