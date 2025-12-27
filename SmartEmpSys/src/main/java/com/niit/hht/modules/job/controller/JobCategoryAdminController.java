package com.niit.hht.modules.job.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.job.entity.JobCategory;
import com.niit.hht.modules.job.service.JobCategoryService;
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

@Api(tags = "职位分类管理")
@RestController
@RequestMapping("/api/admin/job-categories")
public class JobCategoryAdminController {

    private final JobCategoryService jobCategoryService;

    public JobCategoryAdminController(JobCategoryService jobCategoryService) {
        this.jobCategoryService = jobCategoryService;
    }

    @GetMapping
    public Result<PageResult<JobCategory>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long parentId,
                                                @RequestParam(required = false) String name,
                                                @RequestParam(required = false) Integer status) {
        Page<JobCategory> p = new Page<>(page, size);
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        if (parentId != null) {
            wrapper.eq(JobCategory::getParentId, parentId);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(JobCategory::getName, name);
        }
        if (status != null) {
            wrapper.eq(JobCategory::getStatus, status);
        }
        wrapper.orderByAsc(JobCategory::getSortOrder);
        Page<JobCategory> result = jobCategoryService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<JobCategory> detail(@PathVariable Long id) {
        return Result.success(jobCategoryService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody JobCategory category) {
        jobCategoryService.save(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JobCategory category) {
        category.setId(id);
        jobCategoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jobCategoryService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除分类")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的分类");
        }
        jobCategoryService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改分类状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的分类");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        jobCategoryService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出分类数据")
    @GetMapping("/export")
    public void exportCategories(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("分类名称(模糊查询)") @RequestParam(required = false) String name,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<JobCategory> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(JobCategory::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(name)) {
                wrapper.like(JobCategory::getName, name);
            }
            if (status != null) {
                wrapper.eq(JobCategory::getStatus, status);
            }
        }
        wrapper.orderByAsc(JobCategory::getSortOrder);
        List<JobCategory> categories = jobCategoryService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("分类数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "分类名称", "父级ID", "排序", "状态"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        int rowNum = 1;
        for (JobCategory category : categories) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(category.getId() != null ? category.getId() : 0);
            row.createCell(1).setCellValue(category.getName() != null ? category.getName() : "");
            row.createCell(2).setCellValue(category.getParentId() != null ? category.getParentId() : 0);
            row.createCell(3).setCellValue(category.getSortOrder() != null ? category.getSortOrder() : 0);
            row.createCell(4).setCellValue(category.getStatus() != null && category.getStatus() == 1 ? "启用" : "禁用");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("分类数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入分类数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importCategories(@RequestParam("file") MultipartFile file) {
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
                    JobCategory category = new JobCategory();
                    // 分类名称（必填）
                    Cell nameCell = row.getCell(0);
                    if (nameCell == null || getCellStringValue(nameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：分类名称不能为空");
                        failCount++;
                        continue;
                    }
                    category.setName(getCellStringValue(nameCell).trim());

                    // 检查分类名称是否已存在
                    LambdaQueryWrapper<JobCategory> checkWrapper = new LambdaQueryWrapper<>();
                    checkWrapper.eq(JobCategory::getName, category.getName());
                    if (jobCategoryService.count(checkWrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：分类名称已存在");
                        failCount++;
                        continue;
                    }

                    // 父级ID
                    Cell parentIdCell = row.getCell(1);
                    if (parentIdCell != null) {
                        try {
                            if (parentIdCell.getCellType() == CellType.NUMERIC) {
                                category.setParentId((long) parentIdCell.getNumericCellValue());
                            } else {
                                String val = getCellStringValue(parentIdCell).trim();
                                if (!val.isEmpty()) {
                                    category.setParentId(Long.parseLong(val));
                                }
                            }
                        } catch (Exception e) {
                            category.setParentId(0L);
                        }
                    } else {
                        category.setParentId(0L);
                    }

                    // 排序
                    Cell sortCell = row.getCell(2);
                    if (sortCell != null) {
                        try {
                            if (sortCell.getCellType() == CellType.NUMERIC) {
                                category.setSortOrder((int) sortCell.getNumericCellValue());
                            } else {
                                String val = getCellStringValue(sortCell).trim();
                                if (!val.isEmpty()) {
                                    category.setSortOrder(Integer.parseInt(val));
                                }
                            }
                        } catch (Exception e) {
                            category.setSortOrder(0);
                        }
                    } else {
                        category.setSortOrder(0);
                    }

                    // 状态
                    category.setStatus(1); // 默认启用

                    jobCategoryService.save(category);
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
        Sheet sheet = workbook.createSheet("分类导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"分类名称(必填)", "父级ID(0表示一级分类)", "排序"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000);
        }

        // 添加示例数据
        Row exampleRow1 = sheet.createRow(1);
        exampleRow1.createCell(0).setCellValue("技术开发");
        exampleRow1.createCell(1).setCellValue("0");
        exampleRow1.createCell(2).setCellValue("1");

        Row exampleRow2 = sheet.createRow(2);
        exampleRow2.createCell(0).setCellValue("Java开发");
        exampleRow2.createCell(1).setCellValue("1");
        exampleRow2.createCell(2).setCellValue("1");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("分类导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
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
