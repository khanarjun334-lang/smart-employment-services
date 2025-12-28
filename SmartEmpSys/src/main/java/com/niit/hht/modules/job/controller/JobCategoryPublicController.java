package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobCategory;
import com.niit.hht.modules.job.service.JobCategoryService;
import com.niit.hht.modules.job.service.JobPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公开的职位分类接口（无需登录）
 */
@Api(tags = "职位分类-公开接口")
@RestController
@RequestMapping("/api/public/job-categories")
@RequiredArgsConstructor
public class JobCategoryPublicController {

    private final JobCategoryService jobCategoryService;
    private final JobPositionService jobPositionService;

    /**
     * 获取所有启用的职位分类（树形结构）
     */
    @ApiOperation("获取职位分类树")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getCategoryTree() {
        // 查询所有启用的分类
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobCategory::getStatus, 1);
        wrapper.orderByAsc(JobCategory::getSortOrder);
        List<JobCategory> allCategories = jobCategoryService.list(wrapper);
        
        // 构建树形结构
        List<Map<String, Object>> tree = buildTree(allCategories, 0L);
        return Result.success(tree);
    }
    
    /**
     * 获取所有启用的职位分类（平铺列表）
     */
    @ApiOperation("获取职位分类列表")
    @GetMapping("/list")
    public Result<List<JobCategory>> getCategoryList() {
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobCategory::getStatus, 1);
        wrapper.orderByAsc(JobCategory::getSortOrder);
        List<JobCategory> categories = jobCategoryService.list(wrapper);
        return Result.success(categories);
    }
    
    /**
     * 获取一级分类
     */
    @ApiOperation("获取一级分类")
    @GetMapping("/top")
    public Result<List<JobCategory>> getTopCategories() {
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobCategory::getStatus, 1);
        wrapper.eq(JobCategory::getParentId, 0);
        wrapper.orderByAsc(JobCategory::getSortOrder);
        List<JobCategory> categories = jobCategoryService.list(wrapper);
        return Result.success(categories);
    }
    
    /**
     * 获取子分类
     */
    @ApiOperation("获取子分类")
    @GetMapping("/{parentId}/children")
    public Result<List<JobCategory>> getChildCategories(@PathVariable Long parentId) {
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobCategory::getStatus, 1);
        wrapper.eq(JobCategory::getParentId, parentId);
        wrapper.orderByAsc(JobCategory::getSortOrder);
        List<JobCategory> categories = jobCategoryService.list(wrapper);
        return Result.success(categories);
    }
    
    /**
     * 获取分类及职位数量统计（用于首页展示）
     */
    @ApiOperation("获取分类及职位数量统计")
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getCategoryStats() {
        // 获取一级分类
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobCategory::getStatus, 1);
        wrapper.eq(JobCategory::getParentId, 0);
        wrapper.orderByAsc(JobCategory::getSortOrder);
        List<JobCategory> topCategories = jobCategoryService.list(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (JobCategory category : topCategories) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", category.getId());
            item.put("name", category.getName());
            
            // 统计该分类及其子分类下的职位数量
            int count = jobPositionService.countByCategoryId(category.getId());
            item.put("count", count);
            
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    /**
     * 构建树形结构
     */
    private List<Map<String, Object>> buildTree(List<JobCategory> categories, Long parentId) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (JobCategory category : categories) {
            if (category.getParentId().equals(parentId)) {
                Map<String, Object> node = new HashMap<>();
                node.put("id", category.getId());
                node.put("name", category.getName());
                node.put("parentId", category.getParentId());
                node.put("sortOrder", category.getSortOrder());
                
                // 递归获取子节点
                List<Map<String, Object>> children = buildTree(categories, category.getId());
                if (!children.isEmpty()) {
                    node.put("children", children);
                }
                
                result.add(node);
            }
        }
        
        return result;
    }
}
