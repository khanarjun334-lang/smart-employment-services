package com.niit.hht.modules.company.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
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

@Api(tags = "企业管理")
@RestController
@RequestMapping("/api/admin/companies")
public class CompanyAdminController {

    private final CompanyService companyService;

    public CompanyAdminController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @ApiOperation("分页查询企业列表")
    @GetMapping
    public Result<PageResult<Company>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") long page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") long size,
            @ApiParam("企业名称(模糊查询)") @RequestParam(required = false) String companyName,
            @ApiParam("城市") @RequestParam(required = false) String city,
            @ApiParam("认证状态") @RequestParam(required = false) Integer verifyStatus) {
        Page<Company> p = new Page<>(page, size);
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(companyName)) {
            wrapper.like(Company::getCompanyName, companyName);
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(Company::getCity, city);
        }
        if (verifyStatus != null) {
            wrapper.eq(Company::getVerifyStatus, verifyStatus);
        }
        wrapper.orderByDesc(Company::getCreateTime);
        Page<Company> result = companyService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @ApiOperation("获取企业详情")
    @GetMapping("/{id}")
    public Result<Company> detail(@ApiParam("企业ID") @PathVariable Long id) {
        Company company = companyService.getById(id);
        return Result.success(company);
    }

    @ApiOperation("新增企业")
    @PostMapping
    public Result<Void> create(@RequestBody Company company) {
        companyService.save(company);
        return Result.success();
    }

    @ApiOperation("修改企业")
    @PutMapping("/{id}")
    public Result<Void> update(@ApiParam("企业ID") @PathVariable Long id, @RequestBody Company company) {
        company.setId(id);
        companyService.updateById(company);
        return Result.success();
    }

    @ApiOperation("删除企业")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("企业ID") @PathVariable Long id) {
        companyService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除企业")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的企业");
        }
        companyService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改企业状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的企业");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        companyService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出企业数据")
    @GetMapping("/export")
    public void exportCompanies(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("企业名称(模糊查询)") @RequestParam(required = false) String companyName,
            @ApiParam("城市") @RequestParam(required = false) String city,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(Company::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(companyName)) {
                wrapper.like(Company::getCompanyName, companyName);
            }
            if (StringUtils.hasText(city)) {
                wrapper.eq(Company::getCity, city);
            }
            if (status != null) {
                wrapper.eq(Company::getStatus, status);
            }
        }
        wrapper.orderByDesc(Company::getCreateTime);
        List<Company> companies = companyService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("企业数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "企业名称", "所属行业", "企业规模", "联系人", "联系电话", "联系邮箱", "城市", "地址", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (Company company : companies) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(company.getId() != null ? company.getId() : 0);
            row.createCell(1).setCellValue(company.getCompanyName() != null ? company.getCompanyName() : "");
            row.createCell(2).setCellValue(company.getIndustry() != null ? company.getIndustry() : "");
            row.createCell(3).setCellValue(company.getCompanySize() != null ? company.getCompanySize() : "");
            row.createCell(4).setCellValue(company.getContactPerson() != null ? company.getContactPerson() : "");
            row.createCell(5).setCellValue(company.getContactPhone() != null ? company.getContactPhone() : "");
            row.createCell(6).setCellValue(company.getContactEmail() != null ? company.getContactEmail() : "");
            row.createCell(7).setCellValue(company.getCity() != null ? company.getCity() : "");
            row.createCell(8).setCellValue(company.getAddress() != null ? company.getAddress() : "");
            row.createCell(9).setCellValue(company.getStatus() != null && company.getStatus() == 1 ? "已认证" : "未认证");
            row.createCell(10).setCellValue(company.getCreateTime() != null ? company.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("企业数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入企业数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importCompanies(@RequestParam("file") MultipartFile file) {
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

            Map<String, Integer> columnMap = new java.util.HashMap<>();
            List<String> ignoredColumns = new ArrayList<>();
            for (int j = 0; j < headerRow.getLastCellNum(); j++) {
                Cell cell = headerRow.getCell(j);
                if (cell != null) {
                    String columnName = getCellStringValue(cell).trim()
                            .replace("(必填)", "").replace("（必填）", "").trim();
                    // 检测并记录需要忽略的列
                    if ("ID".equalsIgnoreCase(columnName) || "id".equals(columnName) || 
                        "状态".equals(columnName) || "创建时间".equals(columnName) || "更新时间".equals(columnName)) {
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
            if (!columnMap.containsKey("企业名称")) {
                return Result.failure("文件格式错误：缺少'企业名称'列");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    Company company = new Company();
                    
                    // 企业名称（必填）
                    Integer nameIdx = columnMap.get("企业名称");
                    Cell companyNameCell = nameIdx != null ? row.getCell(nameIdx) : null;
                    if (companyNameCell == null || getCellStringValue(companyNameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：企业名称不能为空");
                        failCount++;
                        continue;
                    }
                    company.setCompanyName(getCellStringValue(companyNameCell).trim());

                    // 检查企业名称是否已存在
                    LambdaQueryWrapper<Company> checkWrapper = new LambdaQueryWrapper<>();
                    checkWrapper.eq(Company::getCompanyName, company.getCompanyName());
                    if (companyService.count(checkWrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：企业名称'" + company.getCompanyName() + "'已存在");
                        failCount++;
                        continue;
                    }

                    // 所属行业
                    Integer industryIdx = columnMap.get("所属行业");
                    if (industryIdx != null) {
                        Cell industryCell = row.getCell(industryIdx);
                        if (industryCell != null) {
                            company.setIndustry(getCellStringValue(industryCell).trim());
                        }
                    }

                    // 企业规模
                    Integer sizeIdx = columnMap.get("企业规模");
                    if (sizeIdx != null) {
                        Cell companySizeCell = row.getCell(sizeIdx);
                        if (companySizeCell != null) {
                            company.setCompanySize(getCellStringValue(companySizeCell).trim());
                        }
                    }

                    // 联系人
                    Integer contactPersonIdx = columnMap.get("联系人");
                    if (contactPersonIdx != null) {
                        Cell contactPersonCell = row.getCell(contactPersonIdx);
                        if (contactPersonCell != null) {
                            company.setContactPerson(getCellStringValue(contactPersonCell).trim());
                        }
                    }

                    // 联系电话
                    Integer contactPhoneIdx = columnMap.get("联系电话");
                    if (contactPhoneIdx != null) {
                        Cell contactPhoneCell = row.getCell(contactPhoneIdx);
                        if (contactPhoneCell != null) {
                            company.setContactPhone(getCellStringValue(contactPhoneCell).trim());
                        }
                    }

                    // 联系邮箱
                    Integer contactEmailIdx = columnMap.get("联系邮箱");
                    if (contactEmailIdx != null) {
                        Cell contactEmailCell = row.getCell(contactEmailIdx);
                        if (contactEmailCell != null) {
                            company.setContactEmail(getCellStringValue(contactEmailCell).trim());
                        }
                    }

                    // 城市
                    Integer cityIdx = columnMap.get("城市");
                    if (cityIdx != null) {
                        Cell cityCell = row.getCell(cityIdx);
                        if (cityCell != null) {
                            company.setCity(getCellStringValue(cityCell).trim());
                        }
                    }

                    // 地址
                    Integer addressIdx = columnMap.get("地址");
                    if (addressIdx != null) {
                        Cell addressCell = row.getCell(addressIdx);
                        if (addressCell != null) {
                            company.setAddress(getCellStringValue(addressCell).trim());
                        }
                    }

                    // 状态默认为未认证
                    company.setStatus(0);
                    company.setCreateTime(LocalDateTime.now());

                    companyService.save(company);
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
        Sheet sheet = workbook.createSheet("企业导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"企业名称(必填)", "所属行业", "企业规模", "联系人", "联系电话", "联系邮箱", "城市", "地址"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("示例科技有限公司");
        exampleRow.createCell(1).setCellValue("互联网/IT");
        exampleRow.createCell(2).setCellValue("100-499人");
        exampleRow.createCell(3).setCellValue("张三");
        exampleRow.createCell(4).setCellValue("13800138000");
        exampleRow.createCell(5).setCellValue("hr@example.com");
        exampleRow.createCell(6).setCellValue("北京");
        exampleRow.createCell(7).setCellValue("北京市朝阳区xxx路xxx号");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("企业导入模板.xlsx", "UTF-8");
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
