package com.niit.hht.modules.company.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.company.dto.CompanyDTO;
import com.niit.hht.modules.company.entity.Company;

import java.util.List;

public interface CompanyService extends IService<Company> {
    
    /**
     * 创建或更新企业信息
     */
    void saveOrUpdateCompany(CompanyDTO dto, Long userId);
    
    /**
     * 获取企业信息
     */
    CompanyDTO getCompanyInfo(Long userId);
    
    /**
     * 提交认证
     */
    void submitVerify(Long userId);
    
    /**
     * 审核企业认证（管理员）
     */
    void verifyCompany(Long companyId, Integer status, String remark);
    
    /**
     * 根据用户ID获取企业信息
     */
    Company getByUserId(Long userId);
    
    /**
     * 批量修改企业状态
     * @param ids 企业ID列表
     * @param status 状态值（0:未认证 1:已认证）
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
