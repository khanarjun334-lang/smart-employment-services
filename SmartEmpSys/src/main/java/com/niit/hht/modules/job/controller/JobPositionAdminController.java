package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.service.JobPositionService;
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
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Api(tags = "职位管理")
@RestController
@RequestMapping("/api/admin/job-positions")
public class JobPositionAdminController {

    private final JobPositionService jobPositionService;

    public JobPositionAdminController(JobPositionService jobPositionService) {
        this.jobPositionService = jobPositionService;
    }

    @GetMapping
    public Result<PageResult<JobPosition>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String title,
                                                @RequestParam(required = false) String city,
                                                @RequestParam(required = false) Integer status) {
        Page<JobPosition> p = new Page<>(page, size);
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(title)) {
            wrapper.like(JobPosition::getTitle, title);
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(JobPosition::getCity, city);
        }
        if (status != null) {
            wrapper.eq(JobPosition::getStatus, status);
        }
        wrapper.orderByDesc(JobPosition::getCreateTime);
        Page<JobPosition> result = jobPositionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobPosition> detail(@PathVariable Long id) {
        return Result.success(jobPositionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobPosition jobPosition) {
        jobPositionService.save(jobPosition);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobPosition jobPosition) {
        jobPosition.setId(id);
        jobPositionService.updateById(jobPosition);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobPositionService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除职位")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的职位");
        }
        jobPositionService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改职位状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的职位");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        jobPositionService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出职位数据")
    @GetMapping("/export")
    public void exportPositions(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("职位名称(模糊查询)") @RequestParam(required = false) String title,
            @ApiParam("城市") @RequestParam(required = false) String city,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(JobPosition::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(title)) {
                wrapper.like(JobPosition::getTitle, title);
            }
            if (StringUtils.hasText(city)) {
                wrapper.eq(JobPosition::getCity, city);
            }
            if (status != null) {
                wrapper.eq(JobPosition::getStatus, status);
            }
        }
        wrapper.orderByDesc(JobPosition::getCreateTime);
        List<JobPosition> positions = jobPositionService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("职位数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "职位名称", "职位类型", "学历要求", "工作经验", "最低薪资", "最高薪资", "城市", "工作地址", "招聘人数", "状态", "发布时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (JobPosition position : positions) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(position.getId() != null ? position.getId() : 0);
            row.createCell(1).setCellValue(position.getTitle() != null ? position.getTitle() : "");
            row.createCell(2).setCellValue(getJobTypeText(position.getJobType()));
            row.createCell(3).setCellValue(position.getEducation() != null ? position.getEducation() : "");
            row.createCell(4).setCellValue(position.getExperience() != null ? position.getExperience() : "");
            row.createCell(5).setCellValue(position.getSalaryMin() != null ? position.getSalaryMin().doubleValue() : 0);
            row.createCell(6).setCellValue(position.getSalaryMax() != null ? position.getSalaryMax().doubleValue() : 0);
            row.createCell(7).setCellValue(position.getCity() != null ? position.getCity() : "");
            row.createCell(8).setCellValue(position.getAddress() != null ? position.getAddress() : "");
            row.createCell(9).setCellValue(position.getRecruitNum() != null ? position.getRecruitNum() : 0);
            row.createCell(10).setCellValue(getStatusText(position.getStatus()));
            row.createCell(11).setCellValue(position.getPublishTime() != null ? position.getPublishTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("职位数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入职位数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importPositions(@RequestParam("file") MultipartFile file) {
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
                    JobPosition position = new JobPosition();
                    // 职位名称（必填）
                    Cell titleCell = row.getCell(0);
                    if (titleCell == null || getCellStringValue(titleCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：职位名称不能为空");
                        failCount++;
                        continue;
                    }
                    position.setTitle(getCellStringValue(titleCell).trim());

                    // 职位类型
                    Cell jobTypeCell = row.getCell(1);
                    if (jobTypeCell != null) {
                        position.setJobType(parseJobType(getCellStringValue(jobTypeCell).trim()));
                    } else {
                        position.setJobType(1); // 默认全职
                    }

                    // 学历要求
                    Cell educationCell = row.getCell(2);
                    if (educationCell != null) {
                        position.setEducation(getCellStringValue(educationCell).trim());
                    }

                    // 工作经验
                    Cell experienceCell = row.getCell(3);
                    if (experienceCell != null) {
                        position.setExperience(getCellStringValue(experienceCell).trim());
                    }

                    // 最低薪资
                    Cell salaryMinCell = row.getCell(4);
                    if (salaryMinCell != null) {
                        try {
                            if (salaryMinCell.getCellType() == CellType.NUMERIC) {
                                position.setSalaryMin(BigDecimal.valueOf(salaryMinCell.getNumericCellValue()));
                            } else {
                                String val = getCellStringValue(salaryMinCell).trim();
                                if (!val.isEmpty()) {
                                    position.setSalaryMin(new BigDecimal(val));
                                }
                            }
                        } catch (Exception e) {
                            // 忽略解析错误
                        }
                    }

                    // 最高薪资
                    Cell salaryMaxCell = row.getCell(5);
                    if (salaryMaxCell != null) {
                        try {
                            if (salaryMaxCell.getCellType() == CellType.NUMERIC) {
                                position.setSalaryMax(BigDecimal.valueOf(salaryMaxCell.getNumericCellValue()));
                            } else {
                                String val = getCellStringValue(salaryMaxCell).trim();
                                if (!val.isEmpty()) {
                                    position.setSalaryMax(new BigDecimal(val));
                                }
                            }
                        } catch (Exception e) {
                            // 忽略解析错误
                        }
                    }

                    // 城市
                    Cell cityCell = row.getCell(6);
                    if (cityCell != null) {
                        position.setCity(getCellStringValue(cityCell).trim());
                    }

                    // 工作地址
                    Cell addressCell = row.getCell(7);
                    if (addressCell != null) {
                        position.setAddress(getCellStringValue(addressCell).trim());
                    }

                    // 招聘人数
                    Cell recruitNumCell = row.getCell(8);
                    if (recruitNumCell != null) {
                        try {
                            if (recruitNumCell.getCellType() == CellType.NUMERIC) {
                                position.setRecruitNum((int) recruitNumCell.getNumericCellValue());
                            } else {
                                String val = getCellStringValue(recruitNumCell).trim();
                                if (!val.isEmpty()) {
                                    position.setRecruitNum(Integer.parseInt(val));
                                }
                            }
                        } catch (Exception e) {
                            position.setRecruitNum(1);
                        }
                    } else {
                        position.setRecruitNum(1);
                    }

                    // 初始化默认值
                    position.setStatus(1); // 默认招聘中
                    position.setViewCount(0);
                    position.setApplyCount(0);
                    position.setIsTop(0);
                    position.setIsUrgent(0);
                    position.setPublishTime(LocalDateTime.now());
                    position.setExpireTime(LocalDateTime.now().plusDays(30));

                    jobPositionService.save(position);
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
        Sheet sheet = workbook.createSheet("职位导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"职位名称(必填)", "职位类型(全职/兼职/实习)", "学历要求", "工作经验", "最低薪资", "最高薪资", "城市", "工作地址", "招聘人数"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("Java开发工程师");
        exampleRow.createCell(1).setCellValue("全职");
        exampleRow.createCell(2).setCellValue("本科");
        exampleRow.createCell(3).setCellValue("3-5年");
        exampleRow.createCell(4).setCellValue("15000");
        exampleRow.createCell(5).setCellValue("25000");
        exampleRow.createCell(6).setCellValue("北京");
        exampleRow.createCell(7).setCellValue("北京市朝阳区xxx大厦");
        exampleRow.createCell(8).setCellValue("5");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("职位导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private String getJobTypeText(Integer jobType) {
        if (jobType == null) return "未知";
        switch (jobType) {
            case 1: return "全职";
            case 2: return "兼职";
            case 3: return "实习";
            default: return "未知";
        }
    }

    private Integer parseJobType(String text) {
        if (text == null || text.isEmpty()) return 1;
        switch (text) {
            case "全职": return 1;
            case "兼职": return 2;
            case "实习": return 3;
            default: return 1;
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "招聘中";
            case 2: return "已暂停";
            case 3: return "已结束";
            default: return "未知";
        }
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
}
