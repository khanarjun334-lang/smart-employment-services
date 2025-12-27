package com.niit.hht.modules.university.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.university.entity.StudentEmployment;
import com.niit.hht.modules.university.mapper.StudentEmploymentMapper;
import com.niit.hht.modules.university.service.StudentEmploymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentEmploymentServiceImpl extends ServiceImpl<StudentEmploymentMapper, StudentEmployment> implements StudentEmploymentService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        this.lambdaUpdate()
                .in(StudentEmployment::getId, ids)
                .set(StudentEmployment::getStatus, status)
                .update();
    }
}
