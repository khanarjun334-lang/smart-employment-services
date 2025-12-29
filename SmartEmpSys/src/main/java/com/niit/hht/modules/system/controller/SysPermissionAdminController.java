package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.service.ExcelImportService;
import com.niit.hht.modules.system.entity.SysPermission;
import com.niit.hht.modules.system.service.SysPermissionService;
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

@Api(tags = "权限管理")
@RestController
@RequestMapping("/api/admin/permissions")
public class SysPermissionAdminController {

    private final SysPermissionService sysPermissionService;
    
    @Autowired
    private ExcelImportService excelImportService;

    public SysPermissionAdminController(SysPermissionService sysPermissionService) {
        this.sysPermissionService = sysPermissionService;
    }

    @ApiOperation(value = "分页查询权限列表", notes = "支持多条件查询")
    @GetMapping
    public Result<PageResult<SysPermission>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") long page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") long size,
            @ApiParam("权限名称(模糊查询)") @RequestParam(required = false) String permissionName,
            @ApiParam("权限标识(模糊查询)") @RequestParam(required = false) String permissionKey,
            @ApiParam("权限类型") @RequestParam(required = false) Integer permissionType,
            @ApiParam("父级ID") @RequestParam(required = false) Long parentId,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<SysPermission> p = new Page<>(page, size);
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(permissionName)) {
            wrapper.like(SysPermission::getName, permissionName);
        }
        if (StringUtils.hasText(permissionKey)) {
            wrapper.like(SysPermission::getCode, permissionKey);
        }
        if (permissionType != null) {
            wrapper.eq(SysPermission::getType, permissionType);
        }
        if (parentId != null) {
            wrapper.eq(SysPermission::getParentId, parentId);
        }
        if (status != null) {
            wrapper.eq(SysPermission::getStatus, status);
        }
        wrapper.orderByAsc(SysPermission::getSortOrder);
        Page<SysPermission> result = sysPermissionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @ApiOperation("获取权限详情")
    @GetMapping("/{id}")
    public Result<SysPermission> detail(@ApiParam("权限ID") @PathVariable Long id) {
        return Result.success(sysPermissionService.getById(id));
    }

    @ApiOperation("新增权限")
    @PostMapping
    public Result<Void> create(@RequestBody SysPermission permission) {
        sysPermissionService.save(permission);
        return Result.success();
    }

    @ApiOperation("修改权限")
    @PutMapping("/{id}")
    public Result<Void> update(@ApiParam("权限ID") @PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        sysPermissionService.updateById(permission);
        return Result.success();
    }

    @ApiOperation("删除权限")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("权限ID") @PathVariable Long id) {
        sysPermissionService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除权限")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的权限");
        }
        sysPermissionService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改权限状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的权限");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        sysPermissionService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出权限数据")
    @GetMapping("/export")
    public void exportPermissions(
            @ApiParam("选中的ID列表，逗号分隔") @RequestParam(required = false) String ids,
            @ApiParam("权限名称(模糊查询)") @RequestParam(required = false) String permissionName,
            @ApiParam("权限类型") @RequestParam(required = false) Integer permissionType,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        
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
                wrapper.in(SysPermission::getId, idList);
            }
        } else {
            // 未选中时，根据搜索条件导出
            if (StringUtils.hasText(permissionName)) {
                wrapper.like(SysPermission::getName, permissionName);
            }
            if (permissionType != null) {
                wrapper.eq(SysPermission::getType, permissionType);
            }
            if (status != null) {
                wrapper.eq(SysPermission::getStatus, status);
            }
        }
        wrapper.orderByAsc(SysPermission::getSortOrder);
        List<SysPermission> permissions = sysPermissionService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("权限数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头（包含所有字段，与页面显示一致）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "权限名称", "权限标识", "权限类型", "父级ID", "路由路径", "图标", "排序", "状态"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 填充数据（包含所有字段）
        int rowNum = 1;
        for (SysPermission permission : permissions) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(permission.getId() != null ? permission.getId() : 0);
            row.createCell(1).setCellValue(permission.getName() != null ? permission.getName() : "");
            row.createCell(2).setCellValue(permission.getCode() != null ? permission.getCode() : "");
            row.createCell(3).setCellValue(getPermissionTypeText(permission.getType()));
            row.createCell(4).setCellValue(permission.getParentId() != null ? permission.getParentId() : 0);
            row.createCell(5).setCellValue(permission.getPath() != null ? permission.getPath() : "");
            row.createCell(6).setCellValue(permission.getIcon() != null ? permission.getIcon() : "");
            row.createCell(7).setCellValue(permission.getSortOrder() != null ? permission.getSortOrder() : 0);
            row.createCell(8).setCellValue(permission.getStatus() != null && permission.getStatus() == 1 ? "启用" : "禁用");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("权限数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入权限数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importPermissions(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.failure("请选择要导入的文件");
        }
        
        // 预先查询已存在的权限编码
        Set<String> existingCodes = Collections.synchronizedSet(new HashSet<>());
        List<SysPermission> allPermissions = sysPermissionService.list();
        allPermissions.forEach(p -> existingCodes.add(p.getCode()));
        
        Map<String, Object> result = excelImportService.importFromExcel(
                file,
                // 行数据转换器
                row -> {
                    SysPermission permission = new SysPermission();
                    permission.setName(ExcelImportService.getCellStringValue(row.getCell(0)));
                    permission.setCode(ExcelImportService.getCellStringValue(row.getCell(1)));
                    String typeText = ExcelImportService.getCellStringValue(row.getCell(2));
                    permission.setType(parsePermissionType(typeText));
                    Long parentId = ExcelImportService.getCellLongValue(row.getCell(3));
                    permission.setParentId(parentId != null ? parentId : 0L);
                    permission.setPath(ExcelImportService.getCellStringValue(row.getCell(4)));
                    permission.setIcon(ExcelImportService.getCellStringValue(row.getCell(5)));
                    Integer sortOrder = ExcelImportService.getCellIntValue(row.getCell(6));
                    permission.setSortOrder(sortOrder != null ? sortOrder : 0);
                    permission.setStatus(1);
                    return permission;
                },
                // 校验器
                permission -> {
                    if (!StringUtils.hasText(permission.getName())) {
                        return "权限名称不能为空";
                    }
                    if (!StringUtils.hasText(permission.getCode())) {
                        return permission.getName() + ": 权限标识不能为空";
                    }
                    if (!existingCodes.add(permission.getCode())) {
                        return permission.getCode() + ": 权限标识已存在";
                    }
                    return null;
                },
                // 批量保存
                batch -> sysPermissionService.saveBatch(batch, 500)
        );
        
        return Result.success(result);
    }

    @ApiOperation("下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("权限导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"权限名称(必填)", "权限标识(必填)", "权限类型(菜单/按钮)", "父级ID(默认0)", "路由路径", "图标", "排序(默认0)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("用户管理");
        exampleRow.createCell(1).setCellValue("system:user:list");
        exampleRow.createCell(2).setCellValue("菜单");
        exampleRow.createCell(3).setCellValue("0");
        exampleRow.createCell(4).setCellValue("/system/user");
        exampleRow.createCell(5).setCellValue("User");
        exampleRow.createCell(6).setCellValue("1");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("权限导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private String getPermissionTypeText(Integer type) {
        if (type == null) return "未知";
        switch (type) {
            case 1: return "菜单";
            case 2: return "按钮";
            default: return "未知";
        }
    }

    private Integer parsePermissionType(String text) {
        if (text == null || text.isEmpty()) return 1;
        switch (text) {
            case "菜单": return 1;
            case "按钮": return 2;
            default: return 1;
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
