package com.niit.hht.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.service.SysUserService;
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
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/admin/users")
public class SysUserController {

    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @ApiOperation(value = "分页查询用户列表", notes = "支持多条件查询")
    @GetMapping
    public Result<PageResult<SysUser>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") long page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") long size,
            @ApiParam("用户名(模糊查询)") @RequestParam(required = false) String username,
            @ApiParam("邮箱(模糊查询)") @RequestParam(required = false) String email,
            @ApiParam("手机号(模糊查询)") @RequestParam(required = false) String phone,
            @ApiParam("用户类型") @RequestParam(required = false) Integer userType,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(email)) {
            wrapper.like(SysUser::getEmail, email);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(SysUser::getPhone, phone);
        }
        if (userType != null) {
            wrapper.eq(SysUser::getUserType, userType);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = sysUserService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @ApiOperation("获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> detail(@ApiParam("用户ID") @PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return Result.success(user);
    }

    @ApiOperation("新增用户")
    @PostMapping
    public Result<Void> create(@RequestBody SysUser user) {
        sysUserService.save(user);
        return Result.success();
    }

    @ApiOperation("修改用户")
    @PutMapping("/{id}")
    public Result<Void> update(@ApiParam("用户ID") @PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        sysUserService.updateById(user);
        return Result.success();
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("用户ID") @PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.success();
    }

    @ApiOperation("批量删除用户")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要删除的用户");
        }
        sysUserService.removeByIds(ids);
        return Result.success();
    }

    @ApiOperation("批量修改用户状态")
    @PutMapping("/batch/status")
    public Result<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) params.get("ids");
        Integer status = (Integer) params.get("status");
        if (ids == null || ids.isEmpty()) {
            return Result.failure("请选择要修改的用户");
        }
        if (status == null) {
            return Result.failure("请指定状态");
        }
        List<Long> longIds = new ArrayList<>();
        for (Integer id : ids) {
            longIds.add(id.longValue());
        }
        sysUserService.batchUpdateStatus(longIds, status);
        return Result.success();
    }

    @ApiOperation("导出用户数据")
    @GetMapping("/export")
    public void exportUsers(
            @ApiParam("用户名(模糊查询)") @RequestParam(required = false) String username,
            @ApiParam("用户类型") @RequestParam(required = false) Integer userType,
            @ApiParam("状态") @RequestParam(required = false) Integer status,
            HttpServletResponse response) throws IOException {
        // 查询数据
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (userType != null) {
            wrapper.eq(SysUser::getUserType, userType);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        List<SysUser> users = sysUserService.list(wrapper);

        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("用户数据");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "邮箱", "手机号", "用户类型", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        // 填充数据
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (SysUser user : users) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(user.getId() != null ? user.getId() : 0);
            row.createCell(1).setCellValue(user.getUsername() != null ? user.getUsername() : "");
            row.createCell(2).setCellValue(user.getEmail() != null ? user.getEmail() : "");
            row.createCell(3).setCellValue(user.getPhone() != null ? user.getPhone() : "");
            row.createCell(4).setCellValue(getUserTypeText(user.getUserType()));
            row.createCell(5).setCellValue(user.getStatus() != null && user.getStatus() == 1 ? "启用" : "禁用");
            row.createCell(6).setCellValue(user.getCreateTime() != null ? user.getCreateTime().format(formatter) : "");
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("用户数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @ApiOperation("导入用户数据")
    @PostMapping("/import")
    public Result<Map<String, Object>> importUsers(@RequestParam("file") MultipartFile file) {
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
                    SysUser user = new SysUser();
                    // 用户名（必填）
                    Cell usernameCell = row.getCell(0);
                    if (usernameCell == null || usernameCell.getStringCellValue().trim().isEmpty()) {
                        errors.add("第" + (i + 1) + "行：用户名不能为空");
                        failCount++;
                        continue;
                    }
                    user.setUsername(usernameCell.getStringCellValue().trim());

                    // 检查用户名是否已存在
                    LambdaQueryWrapper<SysUser> checkWrapper = new LambdaQueryWrapper<>();
                    checkWrapper.eq(SysUser::getUsername, user.getUsername());
                    if (sysUserService.count(checkWrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：用户名已存在");
                        failCount++;
                        continue;
                    }

                    // 密码（必填）
                    Cell passwordCell = row.getCell(1);
                    if (passwordCell == null || passwordCell.getStringCellValue().trim().isEmpty()) {
                        user.setPassword("123456"); // 默认密码
                    } else {
                        user.setPassword(passwordCell.getStringCellValue().trim());
                    }

                    // 邮箱
                    Cell emailCell = row.getCell(2);
                    if (emailCell != null) {
                        user.setEmail(emailCell.getStringCellValue().trim());
                    }

                    // 手机号
                    Cell phoneCell = row.getCell(3);
                    if (phoneCell != null) {
                        if (phoneCell.getCellType() == CellType.NUMERIC) {
                            user.setPhone(String.valueOf((long) phoneCell.getNumericCellValue()));
                        } else {
                            user.setPhone(phoneCell.getStringCellValue().trim());
                        }
                    }

                    // 用户类型
                    Cell userTypeCell = row.getCell(4);
                    if (userTypeCell != null) {
                        String typeText = userTypeCell.getStringCellValue().trim();
                        user.setUserType(parseUserType(typeText));
                    } else {
                        user.setUserType(1); // 默认求职者
                    }

                    // 状态
                    user.setStatus(1); // 默认启用

                    sysUserService.save(user);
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
        Sheet sheet = workbook.createSheet("用户导入模板");

        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"用户名(必填)", "密码(默认123456)", "邮箱", "手机号", "用户类型(求职者/企业/高校/管理员)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 6000);
        }

        // 添加示例数据
        Row exampleRow = sheet.createRow(1);
        exampleRow.createCell(0).setCellValue("zhangsan");
        exampleRow.createCell(1).setCellValue("123456");
        exampleRow.createCell(2).setCellValue("zhangsan@example.com");
        exampleRow.createCell(3).setCellValue("13800138000");
        exampleRow.createCell(4).setCellValue("求职者");

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("用户导入模板.xlsx", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private String getUserTypeText(Integer userType) {
        if (userType == null) return "未知";
        switch (userType) {
            case 1: return "求职者";
            case 2: return "企业";
            case 3: return "高校";
            case 4: return "管理员";
            default: return "未知";
        }
    }

    private Integer parseUserType(String text) {
        if (text == null || text.isEmpty()) return 1;
        switch (text) {
            case "求职者": return 1;
            case "企业": return 2;
            case "高校": return 3;
            case "管理员": return 4;
            default: return 1;
        }
    }
}
