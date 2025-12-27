package com.niit.hht.modules.university.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.university.entity.University;
import com.niit.hht.modules.university.service.UniversityService;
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

@Api(tags = "高校管理")
@RestController
@RequestMapping("/api/admin/universities")
public class UniversityAdminController {

    private final UniversityService universityService;

    public UniversityAdminController(UniversityService universityService) {
        this.universityService = universityService;
    }

    @GetMapping
    public Result<PageResult<University>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String universityName,
                                               @RequestParam(required = false) String province) {
        Page<University> p = new Page<>(page, size);
        LambdaQueryWrapper<University> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(universityName)) {
            wrapper.like(University::getUniversityName, universityName);
        }
        if (StringUtils.hasText(province)) {
            wrapper.eq(University::getProvince, province);
        }
        Page<University> result = universityService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<University> detail(@PathVariable Long id) {
        University university = universityService.getById(id);
        return Result.success(university);
    }

    @PostMapping
    public Result<Void> create(@RequestBody University university) {
        universityService.save(university);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody University university) {
        university.setId(id);
        universityService.updateById(university);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        universityService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除高校")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的高校");
        }
        universityService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改高校状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的高校");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        universityService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出高校数据")
    @GetMapping("/export")
    public void exportUniversities(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("高校名称(模糊查询)") @RequestParam(required = false) String universityName,
            @ApiParam("省份") @RequestParam(required = false) String province,
            @ApiParam("认证状态") @RequestParam(required = false) Integer verifyStatus,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<University> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(University::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(universityName)) {
                wrapper.like(University::getUniversityName, universityName);
            }
            if (StringUtils.hasText(province)) {
                wrapper.eq(University::getProvince, province);
            }
            if (verifyStatus != null) {
                wrapper.eq(University::getVerifyStatus, verifyStatus);
            }
        }
        wrapper.orderByDesc(University::getCreateTime);
        List<University> universities = universityService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("高校数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "高校名称", "高校代码", "高校类型", "省份", "城市", "地址", "官网", "联系人", "联系电话", "简介", "认证状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (University university : universities) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(university.getId() != null ? university.getId() : 0);
            row.createCell(1).setCellValue(university.getUniversityName() != null ? university.getUniversityName() : "");
            row.createCell(2).setCellValue(university.getUniversityCode() != null ? university.getUniversityCode() : "");
            row.createCell(3).setCellValue(university.getUniversityType() != null ? university.getUniversityType() : "");
            row.createCell(4).setCellValue(university.getProvince() != null ? university.getProvince() : "");
            row.createCell(5).setCellValue(university.getCity() != null ? university.getCity() : "");
            row.createCell(6).setCellValue(university.getAddress() != null ? university.getAddress() : "");
            row.createCell(7).setCellValue(university.getWebsite() != null ? university.getWebsite() : "");
            row.createCell(8).setCellValue(university.getContactPerson() != null ? university.getContactPerson() : "");
            row.createCell(9).setCellValue(university.getContactPhone() != null ? university.getContactPhone() : "");
            row.createCell(10).setCellValue(university.getDescription() != null ? university.getDescription() : "");
            row.createCell(11).setCellValue(university.getVerifyStatus() != null && university.getVerifyStatus() == 1 ? "已认证" : "未认证");
            row.createCell(12).setCellValue(university.getCreateTime() != null ? university.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("高校数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入高校数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importUniversities(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.failure("请选择要导入的文件");
        }
        try {
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            int successCount = 0;
            int failCount = 0;
            List<String> errors = new ArrayList<>();
            List<String> warnings = new ArrayList<>();

            // 读取表头，建立列名到索引的映射
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return Result.failure("文件格式错误：缺少表头行");
            }

            Map<String, Integer> columnMap = new HashMap<>();
            List<String> ignoredColumns = new ArrayList<>();
            for (int j = 0; j < headerRow.getLastCellNum(); j++) {
                Cell cell = headerRow.getCell(j);
                if (cell != null) {
                    String columnName = getCellStringValue(cell).trim()
                            .replace("(必填)", "").replace("（必填）", "").trim();
                    // 检测并记录需要忽略的列
                    if ("ID".equalsIgnoreCase(columnName) || "id".equals(columnName) || 
                        "认证状态".equals(columnName) || "创建时间".equals(columnName) || "更新时间".equals(columnName)) {
                        ignoredColumns.add(columnName);
                    }
                    columnMap.put(columnName, j);
                }
            }

            // 如果有忽略的列，添加警告信息
            if (!ignoredColumns.isEmpty()) {
                warnings.add("已自动忽略以下列（这些列在导入时不需要）：" + String.join(", ", ignoredColumns));
            }

            // 验证必填列是否存在
            if (!columnMap.containsKey("高校名称")) {
                return Result.failure("文件格式错误：缺少'高校名称'列");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    University university = new University();
                    
                    // 高校名称（必填）
                    Integer nameIdx = columnMap.get("高校名称");
                    Cell universityNameCell = nameIdx != null ? row.getCell(nameIdx) : null;
                    if (universityNameCell == null || getCellStringValue(universityNameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：高校名称不能为空");
                        failCount++;
                        continue;
                    }
                    university.setUniversityName(getCellStringValue(universityNameCell).trim());

                    // 检查高校名称是否已存在
                    LambdaQueryWrapper<University> checkWrapper = new LambdaQueryWrapper<>();
                    checkWrapper.eq(University::getUniversityName, university.getUniversityName());
                    if (universityService.count(checkWrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：高校名称'" + university.getUniversityName() + "'已存在");
                        failCount++;
                        continue;
                    }

                    // 高校代码
                    Integer codeIdx = columnMap.get("高校代码");
                    if (codeIdx != null) {
                        Cell universityCodeCell = row.getCell(codeIdx);
                        if (universityCodeCell != null) {
                            university.setUniversityCode(getCellStringValue(universityCodeCell).trim());
                        }
                    }

                    // 高校类型
                    Integer typeIdx = columnMap.get("高校类型");
                    if (typeIdx != null) {
                        Cell universityTypeCell = row.getCell(typeIdx);
                        if (universityTypeCell != null) {
                            university.setUniversityType(getCellStringValue(universityTypeCell).trim());
                        }
                    }

                    // 省份
                    Integer provinceIdx = columnMap.get("省份");
                    if (provinceIdx != null) {
                        Cell provinceCell = row.getCell(provinceIdx);
                        if (provinceCell != null) {
                            university.setProvince(getCellStringValue(provinceCell).trim());
                        }
                    }

                    // 城市
                    Integer cityIdx = columnMap.get("城市");
                    if (cityIdx != null) {
                        Cell cityCell = row.getCell(cityIdx);
                        if (cityCell != null) {
                            university.setCity(getCellStringValue(cityCell).trim());
                        }
                    }

                    // 地址
                    Integer addressIdx = columnMap.get("地址");
                    if (addressIdx != null) {
                        Cell addressCell = row.getCell(addressIdx);
                        if (addressCell != null) {
                            university.setAddress(getCellStringValue(addressCell).trim());
                        }
                    }

                    // 官网
                    Integer websiteIdx = columnMap.get("官网");
                    if (websiteIdx != null) {
                        Cell websiteCell = row.getCell(websiteIdx);
                        if (websiteCell != null) {
                            university.setWebsite(getCellStringValue(websiteCell).trim());
                        }
                    }

                    // 联系人
                    Integer contactPersonIdx = columnMap.get("联系人");
                    if (contactPersonIdx != null) {
                        Cell contactPersonCell = row.getCell(contactPersonIdx);
                        if (contactPersonCell != null) {
                            university.setContactPerson(getCellStringValue(contactPersonCell).trim());
                        }
                    }

                    // 联系电话
                    Integer contactPhoneIdx = columnMap.get("联系电话");
                    if (contactPhoneIdx != null) {
                        Cell contactPhoneCell = row.getCell(contactPhoneIdx);
                        if (contactPhoneCell != null) {
                            university.setContactPhone(getCellStringValue(contactPhoneCell).trim());
                        }
                    }

                    // 简介
                    Integer descIdx = columnMap.get("简介");
                    if (descIdx != null) {
                        Cell descriptionCell = row.getCell(descIdx);
                        if (descriptionCell != null) {
                            university.setDescription(getCellStringValue(descriptionCell).trim());
                        }
                    }

                    // 状态默认为未认证
                    university.setVerifyStatus(0);
                    university.setCreateTime(LocalDateTime.now());

                    universityService.save(university);
                    successCount++;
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
            result.put("warnings", warnings);
            return Result.success(result);
        } catch (Exception e) {
            return Result.failure("导入失败：" + e.getMessage());
        }
    }

    @ApiOperation("下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("高校导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"高校名称(必填)", "高校代码", "高校类型", "省份", "城市", "地址", "官网", "联系人", "联系电话", "简介"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("示例大学");
        exampleRow.createCell(1).setCellValue("10001");
        exampleRow.createCell(2).setCellValue("综合类");
        exampleRow.createCell(3).setCellValue("北京");
        exampleRow.createCell(4).setCellValue("北京");
        exampleRow.createCell(5).setCellValue("北京市海淀区xxx路xxx号");
        exampleRow.createCell(6).setCellValue("https://www.example.edu.cn");
        exampleRow.createCell(7).setCellValue("张老师");
        exampleRow.createCell(8).setCellValue("010-12345678");
        exampleRow.createCell(9).setCellValue("这是一所示例大学");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("高校导入模板.xlsx", "UTF-8");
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
