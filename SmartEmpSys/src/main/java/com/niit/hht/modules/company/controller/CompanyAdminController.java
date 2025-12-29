package com.niit.hht.modules.company.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.service.BatchOperationService;
import com.niit.hht.common.service.ExcelImportService;
import com.niit.hht.common.service.dto.BatchResult;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.service.CompanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "企业管理")
@RestController
@RequestMapping("/api/admin/companies")
public class CompanyAdminController {

    private final CompanyService companyService;
    
    @Autowired
    private ExcelImportService excelImportService;

    @Autowired
    private BatchOperationService batchOperationService;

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
    public Result<Map<String, Object>> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的企业");
        }
        
        // 使用BatchOperationService进行批量软删除
        // Requirements: 9.1, 9.3, 9.4
        BatchResult<Long> result = batchOperationService.batchDelete(
                "company",
                ids,
                true, // 软删除
                // 关联检查器：检查职位关联
                companyIds -> batchOperationService.checkRelations("job_position", "company_id", companyIds)
        );
        
        return Result.success(result.toMap());
    }

    @ApiOperation("批量修改企业状态")
    @PutMapping("/batch/status")
    public Result<Map<String, Object>> batchUpdateStatus(@RequestBody Map<String, Object> params) {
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
        
        // 使用BatchOperationService进行批量更新
        // Requirements: 8.1, 8.3, 8.4
        Map<String, Object> updateFields = new HashMap<>();
        updateFields.put("status", status);
        updateFields.put("update_time", LocalDateTime.now());
        
        BatchResult<Long> result = batchOperationService.batchUpdate(
                "company",
                longIds,
                updateFields
        );
        
        return Result.success(result.toMap());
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
        
        // 预先查询已存在的企业名称
        Set<String> existingNames = Collections.synchronizedSet(new HashSet<>());
        List<Company> allCompanies = companyService.list();
        allCompanies.forEach(c -> existingNames.add(c.getCompanyName()));
        
        Map<String, Object> result = excelImportService.importFromExcel(
                file,
                // 行数据转换器
                row -> {
                    Company company = new Company();
                    company.setCompanyName(ExcelImportService.getCellStringValue(row.getCell(0)));
                    company.setIndustry(ExcelImportService.getCellStringValue(row.getCell(1)));
                    company.setCompanySize(ExcelImportService.getCellStringValue(row.getCell(2)));
                    company.setContactPerson(ExcelImportService.getCellStringValue(row.getCell(3)));
                    company.setContactPhone(ExcelImportService.getCellStringValue(row.getCell(4)));
                    company.setContactEmail(ExcelImportService.getCellStringValue(row.getCell(5)));
                    company.setCity(ExcelImportService.getCellStringValue(row.getCell(6)));
                    company.setAddress(ExcelImportService.getCellStringValue(row.getCell(7)));
                    company.setStatus(0);
                    company.setCreateTime(LocalDateTime.now());
                    return company;
                },
                // 校验器
                company -> {
                    if (!StringUtils.hasText(company.getCompanyName())) {
                        return "企业名称不能为空";
                    }
                    if (!existingNames.add(company.getCompanyName())) {
                        return company.getCompanyName() + ": 企业名称已存在";
                    }
                    return null;
                },
                // 批量保存
                batch -> companyService.saveBatch(batch, 500)
        );
        
        return Result.success(result);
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
