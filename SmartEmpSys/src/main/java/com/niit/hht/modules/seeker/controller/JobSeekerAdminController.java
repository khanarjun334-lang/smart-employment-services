package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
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
import java.util.List;
import java.util.Map;

@Api(tags = "求职者管理")
@RestController
@RequestMapping("/api/admin/job-seekers")
public class JobSeekerAdminController {

    private final JobSeekerService jobSeekerService;

    public JobSeekerAdminController(JobSeekerService jobSeekerService) {
        this.jobSeekerService = jobSeekerService;
    }

    @ApiOperation("分页查询求职者列表")
    @GetMapping
    public Result<PageResult<JobSeeker>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") long page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") long size,
            @ApiParam("姓名(模糊查询)") @RequestParam(required = false) String realName,
            @ApiParam("求职状态") @RequestParam(required = false) Integer jobStatus) {
        Page<JobSeeker> p = new Page<>(page, size);
        LambdaQueryWrapper<JobSeeker> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(realName)) {
            wrapper.like(JobSeeker::getRealName, realName);
        }
        if (jobStatus != null) {
            wrapper.eq(JobSeeker::getJobStatus, jobStatus);
        }
        wrapper.orderByDesc(JobSeeker::getCreateTime);
        Page<JobSeeker> result = jobSeekerService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @ApiOperation("获取求职者详情")
    @GetMapping("/{id}")
    public Result<JobSeeker> detail(@ApiParam("求职者ID") @PathVariable Long id) {
        JobSeeker seeker = jobSeekerService.getById(id);
        return Result.success(seeker);
    }

    @ApiOperation("新增求职者")
    @PostMapping
    public Result<Void> create(@RequestBody JobSeeker seeker) {
        jobSeekerService.save(seeker);
        return Result.success();
    }

    @ApiOperation("修改求职者")
    @PutMapping("/{id}")
    public Result<Void> update(@ApiParam("求职者ID") @PathVariable Long id, @RequestBody JobSeeker seeker) {
        seeker.setId(id);
        jobSeekerService.updateById(seeker);
        return Result.success();
    }

    @ApiOperation("删除求职者")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("求职者ID") @PathVariable Long id) {
        jobSeekerService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除求职者")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的求职者");
        }
        jobSeekerService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改求职者状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer jobStatus = (Integer) params.get("jobStatus");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的求职者");
        }
        if (jobStatus == null) {
            return Result.failure("请指定求职状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        jobSeekerService.batchUpdateJobStatus(longIds, jobStatus);
        return Result.success();
    }

    @ApiOperation("导出求职者数据")
    @GetMapping("/export")
    public void exportSeekers(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("姓名(模糊查询)") @RequestParam(required = false) String realName,
            @ApiParam("求职状态") @RequestParam(required = false) Integer jobStatus,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<JobSeeker> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(JobSeeker::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(realName)) {
                wrapper.like(JobSeeker::getRealName, realName);
            }
            if (jobStatus != null) {
                wrapper.eq(JobSeeker::getJobStatus, jobStatus);
            }
        }
        wrapper.orderByDesc(JobSeeker::getCreateTime);
        List<JobSeeker> seekers = jobSeekerService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("求职者数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "姓名", "性别", "学历", "专业", "所在城市", "求职状态", "期望职位", "期望城市", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (JobSeeker seeker : seekers) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(seeker.getId() != null ? seeker.getId() : 0);
            row.createCell(1).setCellValue(seeker.getRealName() != null ? seeker.getRealName() : "");
            row.createCell(2).setCellValue(getGenderText(seeker.getGender()));
            row.createCell(3).setCellValue(seeker.getEducation() != null ? seeker.getEducation() : "");
            row.createCell(4).setCellValue(seeker.getMajor() != null ? seeker.getMajor() : "");
            row.createCell(5).setCellValue(seeker.getCurrentCity() != null ? seeker.getCurrentCity() : "");
            row.createCell(6).setCellValue(getJobStatusText(seeker.getJobStatus()));
            row.createCell(7).setCellValue(seeker.getExpectedPosition() != null ? seeker.getExpectedPosition() : "");
            row.createCell(8).setCellValue(seeker.getExpectedCity() != null ? seeker.getExpectedCity() : "");
            row.createCell(9).setCellValue(seeker.getCreateTime() != null ? seeker.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("求职者数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入求职者数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importSeekers(@RequestParam("file") MultipartFile file) {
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
                    JobSeeker seeker = new JobSeeker();
                    // 姓名（必填）
                    Cell realNameCell = row.getCell(0);
                    if (realNameCell == null || getCellStringValue(realNameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：姓名不能为空");
                        failCount++;
                        continue;
                    }
                    seeker.setRealName(getCellStringValue(realNameCell).trim());

                    // 性别
                    Cell genderCell = row.getCell(1);
                    if (genderCell != null) {
                        seeker.setGender(parseGender(getCellStringValue(genderCell).trim()));
                    }

                    // 学历
                    Cell educationCell = row.getCell(2);
                    if (educationCell != null) {
                        seeker.setEducation(getCellStringValue(educationCell).trim());
                    }

                    // 专业
                    Cell majorCell = row.getCell(3);
                    if (majorCell != null) {
                        seeker.setMajor(getCellStringValue(majorCell).trim());
                    }

                    // 手机号
                    Cell phoneCell = row.getCell(4);
                    if (phoneCell != null) {
                        seeker.setCurrentCity(getCellStringValue(phoneCell).trim());
                    }

                    // 求职状态
                    Cell jobStatusCell = row.getCell(5);
                    if (jobStatusCell != null) {
                        seeker.setJobStatus(parseJobStatus(getCellStringValue(jobStatusCell).trim()));
                    } else {
                        seeker.setJobStatus(2); // 默认离职
                    }

                    // 期望职位
                    Cell expectedPositionCell = row.getCell(6);
                    if (expectedPositionCell != null) {
                        seeker.setExpectedPosition(getCellStringValue(expectedPositionCell).trim());
                    }

                    // 期望城市
                    Cell expectedCityCell = row.getCell(7);
                    if (expectedCityCell != null) {
                        seeker.setExpectedCity(getCellStringValue(expectedCityCell).trim());
                    }

                    jobSeekerService.save(seeker);
                    successCount++;
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：" + e.getMessage());
                    failCount++;
                }
            }
            workbook.close();

            Map<String, Object> result = new java.util.HashMap<>();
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
        Sheet sheet = workbook.createSheet("求职者导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"姓名(必填)", "性别(男/女)", "学历", "专业", "所在城市", "求职状态(在职/离职/应届)", "期望职位", "期望城市"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("张三");
        exampleRow.createCell(1).setCellValue("男");
        exampleRow.createCell(2).setCellValue("本科");
        exampleRow.createCell(3).setCellValue("计算机科学");
        exampleRow.createCell(4).setCellValue("北京");
        exampleRow.createCell(5).setCellValue("离职");
        exampleRow.createCell(6).setCellValue("Java开发工程师");
        exampleRow.createCell(7).setCellValue("上海");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("求职者导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return cell.getStringCellValue();
    }

    private String getGenderText(Integer gender) {
        if (gender == null) return "未知";
        switch (gender) {
            case 1: return "男";
            case 2: return "女";
            default: return "未知";
        }
    }

    private Integer parseGender(String text) {
        if (text == null || text.isEmpty()) return null;
        switch (text) {
            case "男": return 1;
            case "女": return 2;
            default: return null;
        }
    }

    private String getJobStatusText(Integer jobStatus) {
        if (jobStatus == null) return "未知";
        switch (jobStatus) {
            case 1: return "在职";
            case 2: return "离职";
            case 3: return "应届";
            default: return "未知";
        }
    }

    private Integer parseJobStatus(String text) {
        if (text == null || text.isEmpty()) return 2;
        switch (text) {
            case "在职": return 1;
            case "离职": return 2;
            case "应届": return 3;
            default: return 2;
        }
    }
}
