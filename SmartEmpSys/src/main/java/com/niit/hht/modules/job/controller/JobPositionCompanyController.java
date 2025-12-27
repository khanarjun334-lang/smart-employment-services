package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.job.dto.JobPositionDTO;
import com.niit.hht.modules.job.dto.JobSearchDTO;
import com.niit.hht.modules.job.service.JobPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 企业端职位管理控制器
 */
@Api(tags = "企业-职位管理")
@RestController
@RequestMapping("/api/company/positions")
@RequiredArgsConstructor
public class JobPositionCompanyController {

    private final JobPositionService jobPositionService;

    /**
     * 发布职位
     */
    @ApiOperation("发布职位")
    @PostMapping
    public Result<Long> publishPosition(@Valid @RequestBody JobPositionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long positionId = jobPositionService.publishPosition(dto, userId);
        return Result.success(positionId);
    }

    /**
     * 获取企业发布的职位列表
     */
    @ApiOperation("获取企业发布的职位列表")
    @GetMapping
    public Result<IPage<JobPositionDTO>> getCompanyPositions(JobSearchDTO searchDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 通过userId获取companyId
        Long companyId = jobPositionService.getCompanyIdByUserId(userId);
        if (companyId == null) {
            return Result.success(new Page<>());
        }
        
        // 设置companyId，只查询当前企业的职位
        searchDTO.setCompanyId(companyId);
        
        IPage<JobPositionDTO> page = jobPositionService.searchPositions(searchDTO);
        return Result.success(page);
    }

    /**
     * 获取职位详情
     */
    @ApiOperation("获取职位详情")
    @GetMapping("/{id}")
    public Result<JobPositionDTO> getPositionDetail(@PathVariable Long id) {
        JobPositionDTO dto = jobPositionService.getPositionDetail(id, false);
        return Result.success(dto);
    }

    /**
     * 更新职位信息
     */
    @ApiOperation("更新职位信息")
    @PutMapping("/{id}")
    public Result<String> updatePosition(@PathVariable Long id, 
                                        @Valid @RequestBody JobPositionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobPositionService.updatePosition(id, dto, userId);
        return Result.success("职位更新成功");
    }

    /**
     * 上架/下架职位
     */
    @ApiOperation("上架/下架职位")
    @PutMapping("/{id}/status")
    public Result<String> changePositionStatus(@PathVariable Long id, 
                                               @RequestParam Integer status) {
        Long userId = SecurityUtils.getCurrentUserId();
        jobPositionService.changePositionStatus(id, status, userId);
        String message = status == 1 ? "职位已上架" : "职位已下架";
        return Result.success(message);
    }

    /**
     * 删除职位
     */
    @ApiOperation("删除职位")
    @DeleteMapping("/{id}")
    public Result<String> deletePosition(@PathVariable Long id) {
        // 这里应该做权限验证，确保只能删除自己发布的职位
        jobPositionService.removeById(id);
        return Result.success("职位已删除");
    }
}
