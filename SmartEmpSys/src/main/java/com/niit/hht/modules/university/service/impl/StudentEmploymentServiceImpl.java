package com.niit.hht.modules.university.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.university.entity.StudentEmployment;
import com.niit.hht.modules.university.mapper.StudentEmploymentMapper;
import com.niit.hht.modules.university.service.StudentEmploymentService;
import org.springframework.stereotype.Service;

@Service
public class StudentEmploymentServiceImpl extends ServiceImpl<StudentEmploymentMapper, StudentEmployment> implements StudentEmploymentService {
}
