package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.job.dto.JobPositionDTO;
import com.niit.hht.modules.job.dto.JobSearchDTO;
import com.niit.hht.modules.job.entity.JobCollection;
import com.niit.hht.modules.job.service.JobCollectionService;
import com.niit.hht.modules.job.service.JobPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 求职者端职位浏览控制器
 */
@Api(tags = "求职者-职位浏览")
@RestController
@RequestMapping("/api/seeker/jobs")
@RequiredArgsConstructor
public class JobPositionSeekerController {

    private final JobPositionService jobPositionService;
    private final JobCollectionService jobCollectionService;

    /**
     * 搜索职位列表
     */
    @ApiOperation("搜索职位列表")
    @GetMapping
    public Result<IPage<JobPositionDTO>> searchJobs(JobSearchDTO searchDTO) {
        // 求职者只能看到已发布的职位
        searchDTO.setStatus(1);
        IPage<JobPositionDTO> page = jobPositionService.searchPositions(searchDTO);
        return Result.success(page);
    }

    /**
     * 获取职位详情（增加浏览次数）
     */
    @ApiOperation("获取职位详情")
    @GetMapping("/{id}")
    public Result<JobPositionDTO> getJobDetail(@PathVariable Long id) {
        // 传入true表示增加浏览次数
        JobPositionDTO dto = jobPositionService.getPositionDetail(id, true);
        return Result.success(dto);
    }

    /**
     * 收藏职位
     */
    @ApiOperation("收藏职位")
    @PostMapping("/{id}/collect")
    public Result<String> collectJob(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 检查是否已收藏
        JobCollection existing = jobCollectionService.lambdaQuery()
                .eq(JobCollection::getUserId, userId)
                .eq(JobCollection::getJobId, id)
                .one();
        
        if (existing != null) {
            return Result.failure("已经收藏过该职位");
        }
        
        // 添加收藏
        JobCollection collection = new JobCollection();
        collection.setUserId(userId);
        collection.setJobId(id);
        collection.setCreateTime(LocalDateTime.now());
        jobCollectionService.save(collection);
        
        return Result.success("收藏成功");
    }

    /**
     * 取消收藏
     */
    @ApiOperation("取消收藏")
    @DeleteMapping("/{id}/collect")
    public Result<String> uncollectJob(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        jobCollectionService.lambdaUpdate()
                .eq(JobCollection::getUserId, userId)
                .eq(JobCollection::getJobId, id)
                .remove();
        
        return Result.success("取消收藏成功");
    }

    /**
     * 获取我的收藏列表
     */
    @ApiOperation("获取我的收藏列表")
    @GetMapping("/collections")
    public Result<IPage<JobPositionDTO>> getMyCollections(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<JobPositionDTO> result = jobPositionService.getCollectedPositions(userId, page, size);
        return Result.success(result);
    }

    /**
     * 检查职位是否已收藏
     */
    @ApiOperation("检查职位是否已收藏")
    @GetMapping("/{id}/collected")
    public Result<Boolean> checkCollected(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        boolean collected = jobCollectionService.lambdaQuery()
                .eq(JobCollection::getUserId, userId)
                .eq(JobCollection::getJobId, id)
                .exists();
        
        return Result.success(collected);
    }
}
