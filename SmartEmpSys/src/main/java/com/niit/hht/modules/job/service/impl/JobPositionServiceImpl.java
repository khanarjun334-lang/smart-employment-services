package com.niit.hht.modules.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.job.dto.JobPositionDTO;
import com.niit.hht.modules.job.dto.JobSearchDTO;
import com.niit.hht.modules.job.entity.JobCategory;
import com.niit.hht.modules.job.entity.JobCollection;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.mapper.JobCategoryMapper;
import com.niit.hht.modules.job.mapper.JobCollectionMapper;
import com.niit.hht.modules.job.mapper.JobPositionMapper;
import com.niit.hht.modules.job.service.JobPositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobPositionServiceImpl extends ServiceImpl<JobPositionMapper, JobPosition> implements JobPositionService {

    private final CompanyMapper companyMapper;
    private final JobCategoryMapper jobCategoryMapper;
    private final JobCollectionMapper jobCollectionMapper;

    /**
     * 批量修改职位状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            JobPosition position = this.getById(id);
            if (position != null) {
                position.setStatus(status);
                this.updateById(position);
            }
        }
    }

    /**
     * 发布职位
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPosition(JobPositionDTO dto, Long userId) {
        // 1. 验证企业信息
        Company company = companyMapper.selectOne(
            new LambdaQueryWrapper<Company>()
                .eq(Company::getUserId, userId)
        );
        
        if (company == null) {
            throw new BusinessException("企业信息不存在，请先完善企业资料");
        }
        
        if (company.getVerifyStatus() != 2) {
            throw new BusinessException("企业未认证，请先完成企业认证");
        }
        
        // 2. 创建职位实体
        JobPosition position = new JobPosition();
        position.setCompanyId(company.getId());
        position.setPublisherId(userId);
        position.setTitle(dto.getPositionName());
        position.setCategoryId(dto.getCategoryId());
        position.setJobType(dto.getPositionType());
        position.setEducation(dto.getEducation());
        position.setExperience(dto.getWorkYears());
        
        // 解析薪资范围
        parseSalaryRange(dto.getSalaryRange(), position);
        
        position.setCity(dto.getCity());
        position.setAddress(dto.getWorkAddress());
        position.setRecruitNum(dto.getRecruiterCount());
        position.setDescription(dto.getJobDescription());
        position.setRequirement(dto.getJobRequirements());
        position.setWelfare(dto.getWelfare());
        
        // 初始化计数
        position.setViewCount(0);
        position.setApplyCount(0);
        position.setIsTop(0);
        position.setIsUrgent(0);
        
        // 已认证企业(verify_status=2)发布职位直接通过审核，否则待审核
        if (company.getVerifyStatus() == 2) {
            position.setStatus(1); // 已发布
        } else {
            position.setStatus(0); // 待审核
        }
        position.setPublishTime(LocalDateTime.now());
        
        // 设置过期时间（默认30天）
        if (dto.getExpireTime() != null) {
            position.setExpireTime(dto.getExpireTime());
        } else {
            position.setExpireTime(LocalDateTime.now().plusDays(30));
        }
        
        // 3. 保存职位
        this.save(position);
        
        return position.getId();
    }

    /**
     * 搜索职位（分页）
     */
    @Override
    public IPage<JobPositionDTO> searchPositions(JobSearchDTO searchDTO) {
        Page<JobPosition> page = new Page<>(searchDTO.getPage(), searchDTO.getSize());
        
        // 构建查询条件
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（职位名称或描述）
        if (StringUtils.hasText(searchDTO.getKeyword())) {
            wrapper.and(w -> w
                .like(JobPosition::getTitle, searchDTO.getKeyword())
                .or()
                .like(JobPosition::getDescription, searchDTO.getKeyword())
            );
        }
        
        // 职位分类（包含子分类）
        if (searchDTO.getCategoryId() != null) {
            // 获取该分类及其所有子分类的ID
            List<Long> categoryIds = new ArrayList<>();
            categoryIds.add(searchDTO.getCategoryId());
            collectChildCategoryIds(searchDTO.getCategoryId(), categoryIds);
            wrapper.in(JobPosition::getCategoryId, categoryIds);
        }
        
        // 职位类型
        if (searchDTO.getPositionType() != null) {
            wrapper.eq(JobPosition::getJobType, searchDTO.getPositionType());
        }
        
        // 城市
        if (StringUtils.hasText(searchDTO.getCity())) {
            wrapper.eq(JobPosition::getCity, searchDTO.getCity());
        }
        
        // 学历要求
        if (StringUtils.hasText(searchDTO.getEducation())) {
            wrapper.eq(JobPosition::getEducation, searchDTO.getEducation());
        }
        
        // 工作经验
        if (StringUtils.hasText(searchDTO.getWorkYears())) {
            wrapper.eq(JobPosition::getExperience, searchDTO.getWorkYears());
        }
        
        // 薪资范围筛选
        if (searchDTO.getSalaryMin() != null) {
            wrapper.ge(JobPosition::getSalaryMin, searchDTO.getSalaryMin());
        }
        if (searchDTO.getSalaryMax() != null) {
            wrapper.le(JobPosition::getSalaryMax, searchDTO.getSalaryMax());
        }
        
        // 企业ID（企业查看自己发布的职位）
        if (searchDTO.getCompanyId() != null) {
            wrapper.eq(JobPosition::getCompanyId, searchDTO.getCompanyId());
        }
        
        // 状态筛选（求职者只能看到已发布的）
        if (searchDTO.getStatus() != null) {
            wrapper.eq(JobPosition::getStatus, searchDTO.getStatus());
        } else {
            // 默认只查询已发布的职位
            if (searchDTO.getCompanyId() == null) {
                wrapper.eq(JobPosition::getStatus, 1);
            }
        }
        
        // 排序
        if ("viewCount".equals(searchDTO.getSortField())) {
            wrapper.orderBy(true, "desc".equals(searchDTO.getSortOrder()), JobPosition::getViewCount);
        } else if ("applyCount".equals(searchDTO.getSortField())) {
            wrapper.orderBy(true, "desc".equals(searchDTO.getSortOrder()), JobPosition::getApplyCount);
        } else {
            wrapper.orderBy(true, "desc".equals(searchDTO.getSortOrder()), JobPosition::getPublishTime);
        }
        
        // 执行分页查询
        IPage<JobPosition> positionPage = this.page(page, wrapper);
        
        // 转换为DTO并填充企业信息
        Page<JobPositionDTO> resultPage = new Page<>(positionPage.getCurrent(), positionPage.getSize(), positionPage.getTotal());
        List<JobPositionDTO> dtoList = positionPage.getRecords().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }

    /**
     * 获取职位详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobPositionDTO getPositionDetail(Long id, boolean incrementView) {
        JobPosition position = this.getById(id);
        if (position == null) {
            throw new BusinessException("职位不存在");
        }
        
        // 增加浏览次数
        if (incrementView) {
            position.setViewCount(position.getViewCount() + 1);
            this.updateById(position);
        }
        
        return convertToDTO(position);
    }

    /**
     * 更新职位信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePosition(Long id, JobPositionDTO dto, Long userId) {
        JobPosition position = this.getById(id);
        if (position == null) {
            throw new BusinessException("职位不存在");
        }
        
        // 验证是否是该企业发布的职位
        Company company = companyMapper.selectOne(
            new LambdaQueryWrapper<Company>()
                .eq(Company::getUserId, userId)
        );
        
        if (company == null || !company.getId().equals(position.getCompanyId())) {
            throw new BusinessException("无权限修改该职位");
        }
        
        // 更新字段
        position.setTitle(dto.getPositionName());
        position.setCategoryId(dto.getCategoryId());
        position.setJobType(dto.getPositionType());
        position.setEducation(dto.getEducation());
        position.setExperience(dto.getWorkYears());
        
        // 解析薪资范围
        parseSalaryRange(dto.getSalaryRange(), position);
        
        position.setCity(dto.getCity());
        position.setAddress(dto.getWorkAddress());
        position.setRecruitNum(dto.getRecruiterCount());
        position.setDescription(dto.getJobDescription());
        position.setRequirement(dto.getJobRequirements());
        position.setWelfare(dto.getWelfare());
        
        // 已认证企业(verify_status=2)修改职位不需要重新审核，否则变为待审核
        if (position.getStatus() == 1 && company.getVerifyStatus() != 2) {
            position.setStatus(0);
        }
        
        this.updateById(position);
    }

    /**
     * 更改职位状态（上架/下架）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePositionStatus(Long id, Integer status, Long userId) {
        JobPosition position = this.getById(id);
        if (position == null) {
            throw new BusinessException("职位不存在");
        }
        
        // 验证权限
        Company company = companyMapper.selectOne(
            new LambdaQueryWrapper<Company>()
                .eq(Company::getUserId, userId)
        );
        
        if (company == null || !company.getId().equals(position.getCompanyId())) {
            throw new BusinessException("无权限操作该职位");
        }
        
        // 只能在已发布和已下架之间切换
        if (status != 1 && status != 2) {
            throw new BusinessException("状态参数错误");
        }
        
        position.setStatus(status);
        this.updateById(position);
    }

    /**
     * 增加职位投递次数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementApplyCount(Long positionId) {
        JobPosition position = this.getById(positionId);
        if (position != null) {
            position.setApplyCount(position.getApplyCount() + 1);
            this.updateById(position);
        }
    }

    /**
     * 获取用户收藏的职位列表
     */
    @Override
    public IPage<JobPositionDTO> getCollectedPositions(Long userId, Integer page, Integer size) {
        // 1. 查询用户收藏的职位ID列表
        Page<JobCollection> collectionPage = new Page<>(page, size);
        LambdaQueryWrapper<JobCollection> collectionWrapper = new LambdaQueryWrapper<>();
        collectionWrapper.eq(JobCollection::getUserId, userId)
                .orderByDesc(JobCollection::getCreateTime);
        
        IPage<JobCollection> collections = jobCollectionMapper.selectPage(collectionPage, collectionWrapper);
        
        // 2. 转换为职位DTO列表
        Page<JobPositionDTO> resultPage = new Page<>(collections.getCurrent(), collections.getSize(), collections.getTotal());
        
        List<JobPositionDTO> dtoList = collections.getRecords().stream()
                .map(collection -> {
                    JobPosition position = this.getById(collection.getJobId());
                    if (position != null) {
                        JobPositionDTO dto = convertToDTO(position);
                        dto.setCollectTime(collection.getCreateTime());
                        return dto;
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
        
        resultPage.setRecords(dtoList);
        return resultPage;
    }

    /**
     * 根据用户ID获取企业ID
     */
    @Override
    public Long getCompanyIdByUserId(Long userId) {
        Company company = companyMapper.selectOne(
            new LambdaQueryWrapper<Company>()
                .eq(Company::getUserId, userId)
        );
        return company != null ? company.getId() : null;
    }

    /**
     * 统计指定分类及其子分类下的职位数量
     */
    @Override
    public int countByCategoryId(Long categoryId) {
        // 获取该分类及其所有子分类的ID
        List<Long> categoryIds = new ArrayList<>();
        categoryIds.add(categoryId);
        
        // 递归获取所有子分类ID
        collectChildCategoryIds(categoryId, categoryIds);
        
        // 统计这些分类下已发布的职位数量
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(JobPosition::getCategoryId, categoryIds);
        wrapper.eq(JobPosition::getStatus, 1); // 只统计已发布的职位
        
        return (int) this.count(wrapper);
    }
    
    /**
     * 递归收集子分类ID
     */
    private void collectChildCategoryIds(Long parentId, List<Long> categoryIds) {
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobCategory::getParentId, parentId);
        wrapper.eq(JobCategory::getStatus, 1);
        
        List<JobCategory> children = jobCategoryMapper.selectList(wrapper);
        for (JobCategory child : children) {
            categoryIds.add(child.getId());
            collectChildCategoryIds(child.getId(), categoryIds);
        }
    }

    /**
     * 解析薪资范围字符串
     * 支持格式: "8000-12000", "8k-12k", "8K-12K", "面议"
     */
    private void parseSalaryRange(String salaryRange, JobPosition position) {
        if (!StringUtils.hasText(salaryRange)) {
            position.setSalaryMin(null);
            position.setSalaryMax(null);
            position.setSalaryUnit("月");
            return;
        }
        
        try {
            // 格式示例: "8000-12000", "8k-12k", "20K-40K" 或 "面议"
            if (salaryRange.contains("-")) {
                String[] parts = salaryRange.split("-");
                position.setSalaryMin(parseSalaryValue(parts[0].trim()));
                position.setSalaryMax(parseSalaryValue(parts[1].trim()));
                position.setSalaryUnit("月");
            } else {
                position.setSalaryMin(null);
                position.setSalaryMax(null);
                position.setSalaryUnit("面议");
            }
        } catch (Exception e) {
            position.setSalaryMin(null);
            position.setSalaryMax(null);
            position.setSalaryUnit("面议");
        }
    }
    
    /**
     * 解析单个薪资值，支持 k/K 后缀
     * 例如: "20k" -> 20000, "20K" -> 20000, "20000" -> 20000
     */
    private java.math.BigDecimal parseSalaryValue(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        value = value.trim().toLowerCase();
        
        // 处理 k 后缀 (表示千)
        if (value.endsWith("k")) {
            String numPart = value.substring(0, value.length() - 1).trim();
            double num = Double.parseDouble(numPart);
            return new java.math.BigDecimal(num * 1000).setScale(0, java.math.RoundingMode.HALF_UP);
        }
        
        // 纯数字
        return new java.math.BigDecimal(value);
    }
    
    /**
     * 将薪资数值格式化为k格式
     * 例如: 25000 -> "25k", 8000 -> "8k", 500 -> "500"
     */
    private String formatSalaryToK(java.math.BigDecimal salary) {
        if (salary == null) {
            return "0";
        }
        long value = salary.longValue();
        if (value >= 1000) {
            long k = value / 1000;
            return k + "k";
        }
        return String.valueOf(value);
    }

    /**
     * 转换实体为DTO
     */
    private JobPositionDTO convertToDTO(JobPosition position) {
        JobPositionDTO dto = new JobPositionDTO();
        dto.setId(position.getId());
        dto.setCompanyId(position.getCompanyId());
        dto.setPositionName(position.getTitle());
        dto.setCategoryId(position.getCategoryId());
        dto.setPositionType(position.getJobType());
        dto.setEducation(position.getEducation());
        dto.setWorkYears(position.getExperience());
        
        // 构建薪资范围字符串（格式化为k）
        if (position.getSalaryMin() != null && position.getSalaryMax() != null) {
            String minStr = formatSalaryToK(position.getSalaryMin());
            String maxStr = formatSalaryToK(position.getSalaryMax());
            dto.setSalaryRange(minStr + "-" + maxStr);
        } else {
            dto.setSalaryRange("面议");
        }
        
        dto.setCity(position.getCity());
        dto.setWorkAddress(position.getAddress());
        dto.setRecruiterCount(position.getRecruitNum());
        dto.setJobDescription(position.getDescription());
        dto.setJobRequirements(position.getRequirement());
        dto.setWelfare(position.getWelfare());
        dto.setStatus(position.getStatus());
        dto.setViewCount(position.getViewCount());
        dto.setApplicationCount(position.getApplyCount());
        dto.setPublishTime(position.getPublishTime());
        dto.setExpireTime(position.getExpireTime());
        dto.setCreateTime(position.getCreateTime());
        dto.setUpdateTime(position.getUpdateTime());
        
        // 填充企业信息
        Company company = companyMapper.selectById(position.getCompanyId());
        if (company != null) {
            dto.setCompanyName(company.getCompanyName());
            dto.setCompanyLogo(company.getCompanyLogo());
            dto.setPublisherId(company.getUserId());  // 设置发布者ID（企业用户ID）
        }
        
        // 填充分类信息
        if (position.getCategoryId() != null) {
            JobCategory category = jobCategoryMapper.selectById(position.getCategoryId());
            if (category != null) {
                dto.setCategoryName(category.getName());
            }
        }
        
        return dto;
    }
}
