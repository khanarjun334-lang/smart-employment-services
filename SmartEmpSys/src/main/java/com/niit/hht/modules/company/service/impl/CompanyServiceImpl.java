package com.niit.hht.modules.company.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.company.service.CompanyService;
import org.springframework.stereotype.Service;

@Service
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, Company> implements CompanyService {
}
