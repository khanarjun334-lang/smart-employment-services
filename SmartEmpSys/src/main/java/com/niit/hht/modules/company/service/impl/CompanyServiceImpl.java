package com.niit.hht.modules.company.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.modules.company.dto.CompanyDTO;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.company.service.CompanyService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, Company> implements CompanyService {

    /**
     * 创建或更新企业信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateCompany(CompanyDTO dto, Long userId) {
        // 查找是否已存在企业信息
        Company existing = this.lambdaQuery()
                .eq(Company::getUserId, userId)
                .one();
        
        if (existing != null) {
            // 更新
            BeanUtils.copyProperties(dto, existing);
            existing.setId(existing.getId());
            existing.setUserId(userId);
            // 如果修改了信息，认证状态重置
            if (existing.getVerifyStatus() == 2) {
                existing.setVerifyStatus(0);
            }
            this.updateById(existing);
        } else {
            // 新建
            Company company = new Company();
            BeanUtils.copyProperties(dto, company);
            company.setUserId(userId);
            company.setVerifyStatus(0);  // 未认证
            this.save(company);
        }
    }

    /**
     * 获取企业信息
     */
    @Override
    public CompanyDTO getCompanyInfo(Long userId) {
        Company company = this.lambdaQuery()
                .eq(Company::getUserId, userId)
                .one();
        
        if (company == null) {
            return null;
        }
        
        CompanyDTO dto = new CompanyDTO();
        BeanUtils.copyProperties(company, dto);
        return dto;
    }

    /**
     * 提交认证
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitVerify(Long userId) {
        Company company = this.lambdaQuery()
                .eq(Company::getUserId, userId)
                .one();
        
        if (company == null) {
            throw new BusinessException("请先完善企业信息");
        }
        
        if (company.getVerifyStatus() == 1) {
            throw new BusinessException("认证审核中，请勿重复提交");
        }
        
        if (company.getVerifyStatus() == 2) {
            throw new BusinessException("已通过认证，无需重复提交");
        }
        
        // 验证必填字段
        if (company.getCompanyName() == null || company.getCompanyName().trim().isEmpty()) {
            throw new BusinessException("企业名称不能为空");
        }
        
        if (company.getLegalPerson() == null || company.getLegalPerson().trim().isEmpty()) {
            throw new BusinessException("法人代表不能为空");
        }
        
        if (company.getBusinessLicense() == null || company.getBusinessLicense().trim().isEmpty()) {
            throw new BusinessException("请上传营业执照");
        }
        
        // 更新为认证中
        company.setVerifyStatus(1);
        this.updateById(company);
    }

    /**
     * 审核企业认证（管理员）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyCompany(Long companyId, Integer status, String remark) {
        Company company = this.getById(companyId);
        if (company == null) {
            throw new BusinessException("企业不存在");
        }
        
        company.setVerifyStatus(status);
        company.setVerifyTime(LocalDateTime.now());
        this.updateById(company);
    }
    
    /**
     * 根据用户ID获取企业信息
     */
    @Override
    public Company getByUserId(Long userId) {
        return this.lambdaQuery()
                .eq(Company::getUserId, userId)
                .one();
    }
    
    /**
     * 批量修改企业状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        this.lambdaUpdate()
                .in(Company::getId, ids)
                .set(Company::getStatus, status)
                .set(Company::getUpdateTime, LocalDateTime.now())
                .update();
    }
}
