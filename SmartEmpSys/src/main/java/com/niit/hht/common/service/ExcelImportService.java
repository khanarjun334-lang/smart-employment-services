package com.niit.hht.common.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Excel导入服务
 * 结合BatchImportService提供完整的Excel批量导入能力
 */
@Slf4j
@Service
public class ExcelImportService {

    @Autowired
    private BatchImportService batchImportService;

    /**
     * 从Excel文件导入数据
     *
     * @param file        Excel文件
     * @param rowMapper   行数据转换器（Row -> DTO）
     * @param validator   数据校验器
     * @param batchSaver  批量保存函数
     * @param <T>         数据类型
     * @return 导入结果
     */
    public <T> Map<String, Object> importFromExcel(
            MultipartFile file,
            Function<Row, T> rowMapper,
            Function<T, String> validator,
            Consumer<List<T>> batchSaver) {
        
        try {
            // 1. 解析Excel
            List<T> dataList = parseExcel(file, rowMapper);
            
            if (dataList.isEmpty()) {
                return createErrorResult("Excel文件中没有有效数据");
            }
            
            // 2. 使用BatchImportService批量导入
            BatchImportService.ImportResult<T> result = batchImportService.batchImport(
                    dataList, validator, batchSaver);
            
            return result.toMap();
            
        } catch (Exception e) {
            log.error("Excel导入失败", e);
            return createErrorResult("导入失败: " + e.getMessage());
        }
    }

    /**
     * 解析Excel文件
     */
    private <T> List<T> parseExcel(MultipartFile file, Function<Row, T> rowMapper) throws Exception {
        List<T> dataList = new ArrayList<>();
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 从第2行开始（跳过表头）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) {
                    continue;
                }
                
                try {
                    T data = rowMapper.apply(row);
                    if (data != null) {
                        dataList.add(data);
                    }
                } catch (Exception e) {
                    log.warn("解析第{}行失败: {}", i + 1, e.getMessage());
                }
            }
        }
        
        return dataList;
    }

    /**
     * 判断是否为空行
     */
    private boolean isEmptyRow(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellStringValue(cell);
                if (value != null && !value.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 获取单元格字符串值
     */
    public static String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                // 处理数字，避免科学计数法
                double num = cell.getNumericCellValue();
                if (num == Math.floor(num)) {
                    return String.valueOf((long) num);
                }
                return String.valueOf(num);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }

    /**
     * 获取单元格整数值
     */
    public static Integer getCellIntValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return (int) cell.getNumericCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                String value = cell.getStringCellValue().trim();
                if (!value.isEmpty()) {
                    return Integer.parseInt(value);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * 获取单元格Long值
     */
    public static Long getCellLongValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return (long) cell.getNumericCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                String value = cell.getStringCellValue().trim();
                if (!value.isEmpty()) {
                    return Long.parseLong(value);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Map<String, Object> createErrorResult(String message) {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("successCount", 0);
        result.put("failCount", 0);
        result.put("message", message);
        result.put("failReasons", new ArrayList<>());
        return result;
    }
}
