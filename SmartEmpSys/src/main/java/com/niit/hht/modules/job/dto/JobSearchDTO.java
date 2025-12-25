package com.niit.hht.modules.job.dto;

import lombok.Data;

/**
 * 职位搜索条件DTO
 */
@Data
public class JobSearchDTO {

    private Integer page = 1;
    private Integer size = 10;

    private String keyword;  // 关键词（职位名称、描述）
    
    private Long categoryId;  // 职位分类
    
    private Integer positionType;  // 职位类型
    
    private String city;  // 工作城市
    
    private String education;  // 学历要求
    
    private String workYears;  // 工作经验
    
    private Integer salaryMin;  // 最低薪资
    
    private Integer salaryMax;  // 最高薪资
    
    private Long companyId;  // 企业ID（企业查看自己发布的职位）
    
    private Integer status;  // 状态筛选
    
    private String sortField = "createTime";  // 排序字段
    
    private String sortOrder = "desc";  // 排序方式
}
