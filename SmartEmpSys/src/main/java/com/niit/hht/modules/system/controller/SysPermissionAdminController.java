package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysPermission;
import com.niit.hht.modules.system.service.SysPermissionService;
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

@Api(tags = "权限管理")
@RestController
@RequestMapping("/api/admin/permissions")
public class SysPermissionAdminController {

    private final SysPermissionService sysPermissionService;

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
                            .replace("(菜单/按钮)", "").replace("（菜单/按钮）", "")
                            .replace("(默认0)", "").replace("（默认0）", "").trim();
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
            if (!columnMap.containsKey("权限名称")) {
                return Result.failure("文件格式错误：缺少'权限名称'列");
            }
            if (!columnMap.containsKey("权限标识")) {
                return Result.failure("文件格式错误：缺少'权限标识'列");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    SysPermission permission = new SysPermission();
                    
                    // 权限名称（必填）
                    Integer nameIdx = columnMap.get("权限名称");
                    Cell nameCell = nameIdx != null ? row.getCell(nameIdx) : null;
                    if (nameCell == null || getCellStringValue(nameCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：权限名称不能为空");
                        failCount++;
                        continue;
                    }
                    permission.setName(getCellStringValue(nameCell).trim());

                    // 权限标识（必填）
                    Integer codeIdx = columnMap.get("权限标识");
                    Cell codeCell = codeIdx != null ? row.getCell(codeIdx) : null;
                    if (codeCell == null || getCellStringValue(codeCell).trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：权限标识不能为空");
                        failCount++;
                        continue;
                    }
                    permission.setCode(getCellStringValue(codeCell).trim());

                    // 检查权限标识是否已存在
                    LambdaQueryWrapper<SysPermission> checkWrapper = new LambdaQueryWrapper<>();
                    checkWrapper.eq(SysPermission::getCode, permission.getCode());
                    if (sysPermissionService.count(checkWrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：权限标识'" + permission.getCode() + "'已存在");
                        failCount++;
                        continue;
                    }

                    // 权限类型
                    Integer typeIdx = columnMap.get("权限类型");
                    if (typeIdx != null) {
                        Cell typeCell = row.getCell(typeIdx);
                        if (typeCell != null) {
                            String typeText = getCellStringValue(typeCell).trim();
                            permission.setType(parsePermissionType(typeText));
                        } else {
                            permission.setType(1);
                        }
                    } else {
                        permission.setType(1);
                    }

                    // 父级ID
                    Integer parentIdIdx = columnMap.get("父级ID");
                    if (parentIdIdx != null) {
                        Cell parentIdCell = row.getCell(parentIdIdx);
                        if (parentIdCell != null) {
                            if (parentIdCell.getCellType() == CellType.NUMERIC) {
                                permission.setParentId((long) parentIdCell.getNumericCellValue());
                            } else {
                                String parentIdStr = getCellStringValue(parentIdCell).trim();
                                if (!parentIdStr.isEmpty()) {
                                    permission.setParentId(Long.parseLong(parentIdStr));
                                } else {
                                    permission.setParentId(0L);
                                }
                            }
                        } else {
                            permission.setParentId(0L);
                        }
                    } else {
                        permission.setParentId(0L);
                    }

                    // 路由路径
                    Integer pathIdx = columnMap.get("路由路径");
                    if (pathIdx != null) {
                        Cell pathCell = row.getCell(pathIdx);
                        if (pathCell != null) {
                            permission.setPath(getCellStringValue(pathCell).trim());
                        }
                    }

                    // 图标
                    Integer iconIdx = columnMap.get("图标");
                    if (iconIdx != null) {
                        Cell iconCell = row.getCell(iconIdx);
                        if (iconCell != null) {
                            permission.setIcon(getCellStringValue(iconCell).trim());
                        }
                    }

                    // 排序
                    Integer sortIdx = columnMap.get("排序");
                    if (sortIdx != null) {
                        Cell sortOrderCell = row.getCell(sortIdx);
                        if (sortOrderCell != null) {
                            if (sortOrderCell.getCellType() == CellType.NUMERIC) {
                                permission.setSortOrder((int) sortOrderCell.getNumericCellValue());
                            } else {
                                String sortOrderStr = getCellStringValue(sortOrderCell).trim();
                                if (!sortOrderStr.isEmpty()) {
                                    permission.setSortOrder(Integer.parseInt(sortOrderStr));
                                } else {
                                    permission.setSortOrder(0);
                                }
                            }
                        } else {
                            permission.setSortOrder(0);
                        }
                    } else {
                        permission.setSortOrder(0);
                    }

                    // 状态默认启用
                    permission.setStatus(1);

                    sysPermissionService.save(permission);
                    successCount++;
                } catch (NumberFormatException e) {
                    errors.add("第" + (i + 1) + "行：数据格式错误，请检查数字类型的列");
                    failCount++;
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
