package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobApplication;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.service.JobApplicationService;
import com.niit.hht.modules.job.service.JobPositionService;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.service.JobSeekerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "职位投递管理")
@RestController
@RequestMapping("/api/admin/job-applications")
public class JobApplicationAdminController {

    private final JobApplicationService jobApplicationService;
    private final JobPositionService jobPositionService;
    private final JobSeekerService jobSeekerService;

    public JobApplicationAdminController(JobApplicationService jobApplicationService,
                                         JobPositionService jobPositionService,
                                         JobSeekerService jobSeekerService) {
        this.jobApplicationService = jobApplicationService;
        this.jobPositionService = jobPositionService;
        this.jobSeekerService = jobSeekerService;
    }

    @GetMapping
    public Result<PageResult<JobApplication>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) Long jobId,
                                                   @RequestParam(required = false) Long userId,
                                                   @RequestParam(required = false) Integer status) {
        Page<JobApplication> p = new Page<>(page, size);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        if (jobId != null) {
            wrapper.eq(JobApplication::getJobId, jobId);
        }
        if (userId != null) {
            wrapper.eq(JobApplication::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(JobApplication::getStatus, status);
        }
        Page<JobApplication> result = jobApplicationService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobApplication> detail(@PathVariable Long id) {
        return Result.success(jobApplicationService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobApplication application) {
        jobApplicationService.save(application);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobApplication application) {
        application.setId(id);
        jobApplicationService.updateById(application);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobApplicationService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除投递记录")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的投递记录");
        }
        jobApplicationService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改投递状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的投递记录");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        jobApplicationService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出投递记录数据")
    @GetMapping("/export")
    public void exportApplications(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("职位ID") @RequestParam(required = false) Long jobId,
            @ApiParam("用户ID") @RequestParam(required = false) Long userId,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        
        // 如果传入了ids，则只导出选中的数据
        if (StringUtils.hasText(ids)) {
            List<Long> idList = new ArrayList<>();
            for (String idStr : ids.split(",")) {
                try {
                    idList.add(Long.parseLong(idStr.trim()));
                } catch (NumberFormatException e) {
                    // 忽略无效的ID
                }
            }
            if (!idList.isEmpty()) {
                wrapper.in(JobApplication::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (jobId != null) {
                wrapper.eq(JobApplication::getJobId, jobId);
            }
            if (userId != null) {
                wrapper.eq(JobApplication::getUserId, userId);
            }
            if (status != null) {
                wrapper.eq(JobApplication::getStatus, status);
            }
        }
        wrapper.orderByDesc(JobApplication::getApplyTime);
        List<JobApplication> applications = jobApplicationService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("投递记录数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "职位ID", "用户ID", "简历ID", "状态", "投递时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (JobApplication application : applications) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(application.getId() != null ? application.getId() : 0);
            row.createCell(1).setCellValue(application.getJobId() != null ? application.getJobId() : 0);
            row.createCell(2).setCellValue(application.getUserId() != null ? application.getUserId() : 0);
            row.createCell(3).setCellValue(application.getResumeId() != null ? application.getResumeId() : 0);
            row.createCell(4).setCellValue(getStatusText(application.getStatus()));
            row.createCell(5).setCellValue(application.getApplyTime() != null ? application.getApplyTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("投递记录数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入投递记录数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importApplications(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.failure("请选择要导入的文件");
        }
        try {
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            int successCount = 0;
            int failCount = 0;
            List<String> errors = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    JobApplication application = new JobApplication();
                    
                    // 职位ID（必填）
                    Cell jobIdCell = row.getCell(0);
                    if (jobIdCell == null || getCellStringValue(jobIdCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：职位ID不能为空");
                        failCount++;
                        continue;
                    }
                    Long jobId = Long.parseLong(getCellStringValue(jobIdCell).trim());
                    
                    // 验证职位是否存在
                    JobPosition position = jobPositionService.getById(jobId);
                    if (position == null) {
                        errors.add("第" + (i + 1) + "行：职位ID不存在");
                        failCount++;
                        continue;
                    }
                    application.setJobId(jobId);
                    application.setCompanyId(position.getCompanyId());

                    // 用户ID（必填）
                    Cell userIdCell = row.getCell(1);
                    if (userIdCell == null || getCellStringValue(userIdCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：用户ID不能为空");
                        failCount++;
                        continue;
                    }
                    Long userId = Long.parseLong(getCellStringValue(userIdCell).trim());
                    
                    // 验证求职者是否存在
                    JobSeeker seeker = jobSeekerService.lambdaQuery().eq(JobSeeker::getUserId, userId).one();
                    if (seeker == null) {
                        errors.add("第" + (i + 1) + "行：用户ID对应的求职者不存在");
                        failCount++;
                        continue;
                    }
                    application.setUserId(userId);

                    // 简历ID
                    Cell resumeIdCell = row.getCell(2);
                    if (resumeIdCell != null && !getCellStringValue(resumeIdCell).trim().isEmpty()) {
                        application.setResumeId(Long.parseLong(getCellStringValue(resumeIdCell).trim()));
                    }

                    // 状态
                    Cell statusCell = row.getCell(3);
                    if (statusCell != null && !getCellStringValue(statusCell).trim().isEmpty()) {
                        application.setStatus(Integer.parseInt(getCellStringValue(statusCell).trim()));
                    } else {
                        application.setStatus(1); // 默认已投递
                    }

                    application.setApplyTime(LocalDateTime.now());
                    application.setCreateTime(LocalDateTime.now());

                    jobApplicationService.save(application);
                    successCount++;
                } catch (NumberFormatException e) {
                    errors.add("第" + (i + 1) + "行：ID格式错误");
                    failCount++;
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：" + e.getMessage());
                    failCount++;
                }
            }
            workbook.close();

            Map<String, Object> result = new HashMap<>();
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("errors", errors);
            return Result.success(result);
        } catch (Exception e) {
            return Result.failure("导入失败：" + e.getMessage());
        }
    }

    @ApiOperation("下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("投递记录导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"职位ID(必填)", "用户ID(必填)", "简历ID", "状态(1-已投递,2-已查看,3-邀请面试,4-已录用,5-已拒绝)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 8000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("1");
        exampleRow.createCell(1).setCellValue("1");
        exampleRow.createCell(2).setCellValue("1");
        exampleRow.createCell(3).setCellValue("1");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("投递记录导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "已投递";
            case 2: return "已查看";
            case 3: return "邀请面试";
            case 4: return "已录用";
            case 5: return "已拒绝";
            default: return "未知";
        }
    }

    /**
     * 获取单元格字符串值
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
}
