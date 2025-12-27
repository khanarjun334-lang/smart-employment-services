package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.university.entity.StudentEmployment;
import com.niit.hht.modules.university.service.StudentEmploymentService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "学生就业统计管理")
@RestController
@RequestMapping("/api/admin/student-employments")
public class StudentEmploymentAdminController {

    private final StudentEmploymentService studentEmploymentService;

    public StudentEmploymentAdminController(StudentEmploymentService studentEmploymentService) {
        this.studentEmploymentService = studentEmploymentService;
    }

    @GetMapping
    public Result<PageResult<StudentEmployment>> page(@RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long size,
                                                      @RequestParam(required = false) Long universityId,
                                                      @RequestParam(required = false) String major) {
        Page<StudentEmployment> p = new Page<>(page, size);
        LambdaQueryWrapper<StudentEmployment> wrapper = new LambdaQueryWrapper<>();
        if (universityId != null) {
            wrapper.eq(StudentEmployment::getUniversityId, universityId);
        }
        if (major != null && !major.isEmpty()) {
            wrapper.like(StudentEmployment::getMajor, major);
        }
        Page<StudentEmployment> result = studentEmploymentService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<StudentEmployment> detail(@PathVariable Long id) {
        return Result.success(studentEmploymentService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody StudentEmployment employment) {
        studentEmploymentService.save(employment);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody StudentEmployment employment) {
        employment.setId(id);
        studentEmploymentService.updateById(employment);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentEmploymentService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除就业记录")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的就业记录");
        }
        studentEmploymentService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改就业状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的就业记录");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        studentEmploymentService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出就业统计数据")
    @GetMapping("/export")
    public void exportEmployments(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("高校ID") @RequestParam(required = false) Long universityId,
            @ApiParam("专业") @RequestParam(required = false) String major,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<StudentEmployment> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(StudentEmployment::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (universityId != null) {
                wrapper.eq(StudentEmployment::getUniversityId, universityId);
            }
            if (major != null && !major.isEmpty()) {
                wrapper.like(StudentEmployment::getMajor, major);
            }
            if (status != null) {
                wrapper.eq(StudentEmployment::getStatus, status);
            }
        }
        wrapper.orderByDesc(StudentEmployment::getCreateTime);
        List<StudentEmployment> employments = studentEmploymentService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("就业统计数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "学生姓名", "学号", "专业", "年级", "类型", "企业名称", "职位", "薪资", "城市", "行业", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (StudentEmployment employment : employments) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(employment.getId() != null ? employment.getId() : 0);
            row.createCell(1).setCellValue(employment.getStudentName() != null ? employment.getStudentName() : "");
            row.createCell(2).setCellValue(employment.getStudentNo() != null ? employment.getStudentNo() : "");
            row.createCell(3).setCellValue(employment.getMajor() != null ? employment.getMajor() : "");
            row.createCell(4).setCellValue(employment.getGrade() != null ? employment.getGrade() : "");
            row.createCell(5).setCellValue(getTypeText(employment.getType()));
            row.createCell(6).setCellValue(employment.getCompanyName() != null ? employment.getCompanyName() : "");
            row.createCell(7).setCellValue(employment.getPosition() != null ? employment.getPosition() : "");
            row.createCell(8).setCellValue(employment.getSalary() != null ? employment.getSalary().toString() : "");
            row.createCell(9).setCellValue(employment.getCity() != null ? employment.getCity() : "");
            row.createCell(10).setCellValue(employment.getIndustry() != null ? employment.getIndustry() : "");
            row.createCell(11).setCellValue(getStatusText(employment.getStatus()));
            row.createCell(12).setCellValue(employment.getCreateTime() != null ? employment.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("就业统计数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入就业统计数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importEmployments(@RequestParam("file") MultipartFile file) {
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
                    StudentEmployment employment = new StudentEmployment();
                    
                    // 学生姓名（必填）
                    Cell studentNameCell = row.getCell(0);
                    if (studentNameCell == null || getCellStringValue(studentNameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：学生姓名不能为空");
                        failCount++;
                        continue;
                    }
                    employment.setStudentName(getCellStringValue(studentNameCell).trim());

                    // 学号（必填）
                    Cell studentNoCell = row.getCell(1);
                    if (studentNoCell == null || getCellStringValue(studentNoCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：学号不能为空");
                        failCount++;
                        continue;
                    }
                    employment.setStudentNo(getCellStringValue(studentNoCell).trim());

                    // 专业
                    Cell majorCell = row.getCell(2);
                    if (majorCell != null) {
                        employment.setMajor(getCellStringValue(majorCell).trim());
                    }

                    // 年级
                    Cell gradeCell = row.getCell(3);
                    if (gradeCell != null) {
                        employment.setGrade(getCellStringValue(gradeCell).trim());
                    }

                    // 类型
                    Cell typeCell = row.getCell(4);
                    if (typeCell != null && !getCellStringValue(typeCell).trim().isEmpty()) {
                        employment.setType(Integer.parseInt(getCellStringValue(typeCell).trim()));
                    } else {
                        employment.setType(1); // 默认已就业
                    }

                    // 企业名称
                    Cell companyNameCell = row.getCell(5);
                    if (companyNameCell != null) {
                        employment.setCompanyName(getCellStringValue(companyNameCell).trim());
                    }

                    // 职位
                    Cell positionCell = row.getCell(6);
                    if (positionCell != null) {
                        employment.setPosition(getCellStringValue(positionCell).trim());
                    }

                    // 薪资
                    Cell salaryCell = row.getCell(7);
                    if (salaryCell != null && !getCellStringValue(salaryCell).trim().isEmpty()) {
                        employment.setSalary(new BigDecimal(getCellStringValue(salaryCell).trim()));
                    }

                    // 城市
                    Cell cityCell = row.getCell(8);
                    if (cityCell != null) {
                        employment.setCity(getCellStringValue(cityCell).trim());
                    }

                    // 行业
                    Cell industryCell = row.getCell(9);
                    if (industryCell != null) {
                        employment.setIndustry(getCellStringValue(industryCell).trim());
                    }

                    // 状态
                    Cell statusCell = row.getCell(10);
                    if (statusCell != null && !getCellStringValue(statusCell).trim().isEmpty()) {
                        employment.setStatus(Integer.parseInt(getCellStringValue(statusCell).trim()));
                    } else {
                        employment.setStatus(1); // 默认已就业
                    }

                    employment.setCreateTime(LocalDateTime.now());

                    studentEmploymentService.save(employment);
                    successCount++;
                } catch (NumberFormatException e) {
                    errors.add("第" + (i + 1) + "行：数据格式错误");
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
        Sheet sheet = workbook.createSheet("就业统计导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"学生姓名(必填)", "学号(必填)", "专业", "年级", "类型(1-已就业,2-未就业,3-升学,4-出国)", "企业名称", "职位", "薪资", "城市", "行业", "状态(1-已就业,2-未就业,3-升学,4-出国)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("张三");
        exampleRow.createCell(1).setCellValue("2021001");
        exampleRow.createCell(2).setCellValue("计算机科学与技术");
        exampleRow.createCell(3).setCellValue("2021级");
        exampleRow.createCell(4).setCellValue("1");
        exampleRow.createCell(5).setCellValue("阿里巴巴");
        exampleRow.createCell(6).setCellValue("软件工程师");
        exampleRow.createCell(7).setCellValue("15000");
        exampleRow.createCell(8).setCellValue("杭州");
        exampleRow.createCell(9).setCellValue("互联网");
        exampleRow.createCell(10).setCellValue("1");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("就业统计导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 获取类型文本
     */
    private String getTypeText(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "已就业";
            case 2: return "未就业";
            case 3: return "升学";
            case 4: return "出国";
            default: return "未知";
        }
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "已就业";
            case 2: return "未就业";
            case 3: return "升学";
            case 4: return "出国";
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
