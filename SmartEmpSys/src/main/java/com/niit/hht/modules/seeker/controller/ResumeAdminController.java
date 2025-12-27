package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.seeker.entity.Resume;
import com.niit.hht.modules.seeker.service.ResumeService;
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

@Api(tags = "简历管理")
@RestController
@RequestMapping("/api/admin/resumes")
public class ResumeAdminController {

    private final ResumeService resumeService;

    public ResumeAdminController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping
    public Result<PageResult<Resume>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String resumeName,
                                           @RequestParam(required = false) Long userId) {
        Page<Resume> p = new Page<>(page, size);
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(resumeName)) {
            wrapper.like(Resume::getResumeName, resumeName);
        }
        if (userId != null) {
            wrapper.eq(Resume::getUserId, userId);
        }
        Page<Resume> result = resumeService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<Resume> detail(@PathVariable Long id) {
        Resume resume = resumeService.getById(id);
        return Result.success(resume);
    }

    @PostMapping
    public Result<Void> create(@RequestBody Resume resume) {
        resumeService.save(resume);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Resume resume) {
        resume.setId(id);
        resumeService.updateById(resume);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除简历")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的简历");
        }
        resumeService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改简历状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的简历");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        resumeService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出简历数据")
    @GetMapping("/export")
    public void exportResumes(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("简历名称(模糊查询)") @RequestParam(required = false) String resumeName,
            @ApiParam("用户ID") @RequestParam(required = false) Long userId,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(Resume::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(resumeName)) {
                wrapper.like(Resume::getResumeName, resumeName);
            }
            if (userId != null) {
                wrapper.eq(Resume::getUserId, userId);
            }
            if (status != null) {
                wrapper.eq(Resume::getStatus, status);
            }
        }
        wrapper.orderByDesc(Resume::getCreateTime);
        List<Resume> resumes = resumeService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("简历数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户ID", "简历名称", "模板ID", "默认简历", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (Resume resume : resumes) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(resume.getId() != null ? resume.getId() : 0);
            row.createCell(1).setCellValue(resume.getUserId() != null ? resume.getUserId() : 0);
            row.createCell(2).setCellValue(resume.getResumeName() != null ? resume.getResumeName() : "");
            row.createCell(3).setCellValue(resume.getTemplateId() != null ? resume.getTemplateId() : 0);
            row.createCell(4).setCellValue(resume.getIsDefault() != null && resume.getIsDefault() == 1 ? "是" : "否");
            row.createCell(5).setCellValue(resume.getStatus() != null && resume.getStatus() == 1 ? "公开" : "隐藏");
            row.createCell(6).setCellValue(resume.getCreateTime() != null ? resume.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("简历数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入简历数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importResumes(@RequestParam("file") MultipartFile file) {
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
                    Resume resume = new Resume();
                    
                    // 用户ID（必填）
                    Cell userIdCell = row.getCell(0);
                    if (userIdCell == null || getCellStringValue(userIdCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：用户ID不能为空");
                        failCount++;
                        continue;
                    }
                    resume.setUserId(Long.parseLong(getCellStringValue(userIdCell).trim()));

                    // 简历名称（必填）
                    Cell resumeNameCell = row.getCell(1);
                    if (resumeNameCell == null || getCellStringValue(resumeNameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：简历名称不能为空");
                        failCount++;
                        continue;
                    }
                    resume.setResumeName(getCellStringValue(resumeNameCell).trim());

                    // 模板ID
                    Cell templateIdCell = row.getCell(2);
                    if (templateIdCell != null && !getCellStringValue(templateIdCell).trim().isEmpty()) {
                        resume.setTemplateId(Long.parseLong(getCellStringValue(templateIdCell).trim()));
                    }

                    // 默认简历
                    Cell isDefaultCell = row.getCell(3);
                    if (isDefaultCell != null && !getCellStringValue(isDefaultCell).trim().isEmpty()) {
                        resume.setIsDefault(Integer.parseInt(getCellStringValue(isDefaultCell).trim()));
                    } else {
                        resume.setIsDefault(0);
                    }

                    // 状态
                    Cell statusCell = row.getCell(4);
                    if (statusCell != null && !getCellStringValue(statusCell).trim().isEmpty()) {
                        resume.setStatus(Integer.parseInt(getCellStringValue(statusCell).trim()));
                    } else {
                        resume.setStatus(1); // 默认公开
                    }

                    resume.setIsPublic(1);
                    resume.setViewCount(0);
                    resume.setDownloadCount(0);
                    resume.setCompleteness(0);
                    resume.setCreateTime(LocalDateTime.now());

                    resumeService.save(resume);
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
        Sheet sheet = workbook.createSheet("简历导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"用户ID(必填)", "简历名称(必填)", "模板ID", "默认简历(0-否,1-是)", "状态(0-隐藏,1-公开)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("1");
        exampleRow.createCell(1).setCellValue("我的简历");
        exampleRow.createCell(2).setCellValue("1");
        exampleRow.createCell(3).setCellValue("0");
        exampleRow.createCell(4).setCellValue("1");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("简历导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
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
