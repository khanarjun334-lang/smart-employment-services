package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysRole;
import com.niit.hht.modules.system.service.SysRoleService;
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

@Api(tags = "角色管理")
@RestController
@RequestMapping("/api/admin/roles")
public class SysRoleAdminController {

    private final SysRoleService sysRoleService;

    public SysRoleAdminController(SysRoleService sysRoleService) {
        this.sysRoleService = sysRoleService;
    }

    @ApiOperation(value = "分页查询角色列表", notes = "支持多条件查询")
    @GetMapping
    public Result<PageResult<SysRole>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") long page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") long size,
            @ApiParam("角色名称(模糊查询)") @RequestParam(required = false) String roleName,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<SysRole> p = new Page<>(page, size);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }
        wrapper.orderByDesc(SysRole::getCreateTime);
        Page<SysRole> result = sysRoleService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @ApiOperation("获取角色详情")
    @GetMapping("/{id}")
    public Result<SysRole> detail(@ApiParam("角色ID") @PathVariable Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    @ApiOperation("新增角色")
    @PostMapping
    public Result<Void> create(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    @ApiOperation("修改角色")
    @PutMapping("/{id}")
    public Result<Void> update(@ApiParam("角色ID") @PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.updateById(role);
        return Result.success();
    }

    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("角色ID") @PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除角色")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的角色");
        }
        sysRoleService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改角色状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的角色");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        sysRoleService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出角色数据")
    @GetMapping("/export")
    public void exportRoles(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("角色名称(模糊查询)") @RequestParam(required = false) String roleName,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(SysRole::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(roleName)) {
                wrapper.like(SysRole::getRoleName, roleName);
            }
            if (status != null) {
                wrapper.eq(SysRole::getStatus, status);
            }
        }
        wrapper.orderByDesc(SysRole::getCreateTime);
        List<SysRole> roles = sysRoleService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("角色数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "角色名称", "角色编码", "描述", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        int rowNum = 1;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (SysRole role : roles) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(role.getId() != null ? role.getId() : 0);
            row.createCell(1).setCellValue(role.getRoleName() != null ? role.getRoleName() : "");
            row.createCell(2).setCellValue(role.getRoleCode() != null ? role.getRoleCode() : "");
            row.createCell(3).setCellValue(role.getDescription() != null ? role.getDescription() : "");
            row.createCell(4).setCellValue(role.getStatus() != null && role.getStatus() == 1 ? "启用" : "禁用");
            row.createCell(5).setCellValue(role.getCreateTime() != null ? role.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("角色数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入角色数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importRoles(@RequestParam("file") MultipartFile file) {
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
                            .replace("(必填)", "").replace("（必填）", "")
                            .replace("(启用/禁用)", "").replace("（启用/禁用）", "").trim();
                    // 检测并记录需要忽略的列
                    if ("ID".equalsIgnoreCase(columnName) || "id".equals(columnName) || 
                        "创建时间".equals(columnName) || "更新时间".equals(columnName)) {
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
            if (!columnMap.containsKey("角色名称")) {
                return Result.failure("文件格式错误：缺少'角色名称'列");
            }
            if (!columnMap.containsKey("角色编码")) {
                return Result.failure("文件格式错误：缺少'角色编码'列");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    SysRole role = new SysRole();
                    
                    // 角色名称（必填）
                    Integer nameIdx = columnMap.get("角色名称");
                    Cell roleNameCell = nameIdx != null ? row.getCell(nameIdx) : null;
                    if (roleNameCell == null || getCellStringValue(roleNameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：角色名称不能为空");
                        failCount++;
                        continue;
                    }
                    role.setRoleName(getCellStringValue(roleNameCell).trim());

                    // 角色编码（必填）
                    Integer codeIdx = columnMap.get("角色编码");
                    Cell roleCodeCell = codeIdx != null ? row.getCell(codeIdx) : null;
                    if (roleCodeCell == null || getCellStringValue(roleCodeCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：角色编码不能为空");
                        failCount++;
                        continue;
                    }
                    role.setRoleCode(getCellStringValue(roleCodeCell).trim());

                    // 检查角色编码是否已存在
                    LambdaQueryWrapper<SysRole> checkWrapper = new LambdaQueryWrapper<>();
                    checkWrapper.eq(SysRole::getRoleCode, role.getRoleCode());
                    if (sysRoleService.count(checkWrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：角色编码'" + role.getRoleCode() + "'已存在");
                        failCount++;
                        continue;
                    }

                    // 描述
                    Integer descIdx = columnMap.get("描述");
                    if (descIdx != null) {
                        Cell descCell = row.getCell(descIdx);
                        if (descCell != null) {
                            role.setDescription(getCellStringValue(descCell).trim());
                        }
                    }

                    // 状态
                    Integer statusIdx = columnMap.get("状态");
                    if (statusIdx != null) {
                        Cell statusCell = row.getCell(statusIdx);
                        if (statusCell != null) {
                            String statusText = getCellStringValue(statusCell).trim();
                            role.setStatus("启用".equals(statusText) ? 1 : 0);
                        } else {
                            role.setStatus(1);
                        }
                    } else {
                        role.setStatus(1);
                    }

                    sysRoleService.save(role);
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
        Sheet sheet = workbook.createSheet("角色导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"角色名称(必填)", "角色编码(必填)", "描述", "状态(启用/禁用)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("管理员");
        exampleRow.createCell(1).setCellValue("admin");
        exampleRow.createCell(2).setCellValue("系统管理员角色");
        exampleRow.createCell(3).setCellValue("启用");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("角色导入模板.xlsx", "UTF-8");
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
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return cell.getStringCellValue();
    }
}
