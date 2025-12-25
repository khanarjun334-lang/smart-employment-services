package com.niit.hht.modules.assessment.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.assessment.entity.AssessmentQuestionnaire;
import com.niit.hht.modules.assessment.mapper.AssessmentQuestionnaireMapper;
import com.niit.hht.modules.assessment.service.AssessmentQuestionnaireService;
import org.springframework.stereotype.Service;

@Service
public class AssessmentQuestionnaireServiceImpl extends ServiceImpl<AssessmentQuestionnaireMapper, AssessmentQuestionnaire> implements AssessmentQuestionnaireService {
}
