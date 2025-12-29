package com.niit.hht.common.service;

import com.niit.hht.common.exception.BatchImportException;
import com.niit.hht.common.exception.BatchImportException.FailedRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 错误报告服务
 * 用于生成批量导入的错误报告
 */
@Slf4j
@Service
public class ErrorReportService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 生成错误报告（Excel格式）
     */
    public byte[] generateErrorReport(BatchImportException exception) {
        try (Workbook workbook = new XSSFWorkbook()) {
            createSummarySheet(workbook, exception);
            if (exception.hasFailures()) {
                createDetailSheet(workbook, exception.getFailedRecords());
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成错误报告失败", e);
            throw new RuntimeException("生成错误报告失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 生成错误报告（文本格式）
     */
    public String generateTextReport(BatchImportException exception) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("        批量导入错误报告\n");
        sb.append("========================================\n\n");
        
        sb.append("【摘要信息】\n");
        sb.append(String.format("  操作ID: %s\n", exception.getOperationId()));
        sb.append(String.format("  生成时间: %s\n", LocalDateTime.now().format(DATE_FORMATTER)));
        sb.append(String.format("  总记录数: %d\n", exception.getTotalRecords()));
        sb.append(String.format("  成功数量: %d\n", exception.getSuccessCount()));
        sb.append(String.format("  失败数量: %d\n", exception.getFailureCount()));
        sb.append(String.format("  成功率: %.2f%%\n", exception.getSuccessRate()));
        sb.append(String.format("  错误信息: %s\n\n", exception.getMessage()));
        
        if (exception.hasFailures()) {
            sb.append("【详细错误】\n");
            sb.append(String.format("%-8s %-20s %-15s %s\n", "行号", "字段", "错误类型", "错误信息"));
            sb.append("------------------------------------------------------------------------\n");
            for (FailedRecord record : exception.getFailedRecords()) {
                sb.append(String.format("%-8d %-20s %-15s %s\n",
                    record.getRowNumber(),
                    record.getFieldName() != null ? record.getFieldName() : "-",
                    record.getErrorType().name(),
                    record.getErrorMessage()));
            }
        }
        sb.append("\n========================================\n");
        return sb.toString();
    }

    /**
     * 生成简要错误摘要
     */
    public String generateBriefSummary(BatchImportException exception) {
        return String.format("导入完成 - 总数: %d, 成功: %d, 失败: %d, 成功率: %.2f%%",
            exception.getTotalRecords(), exception.getSuccessCount(),
            exception.getFailureCount(), exception.getSuccessRate());
    }
    
    private void createSummarySheet(Workbook workbook, BatchImportException exception) {
        Sheet sheet = workbook.createSheet("摘要");
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        
        CellStyle labelStyle = workbook.createCellStyle();
        Font labelFont = workbook.createFont();
        labelFont.setBold(true);
        labelStyle.setFont(labelFont);
        
        int rowNum = 0;
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("批量导入错误报告");
        titleCell.setCellStyle(titleStyle);
        rowNum++;
        
        createLabelValueRow(sheet, rowNum++, "操作ID", exception.getOperationId(), labelStyle);
        createLabelValueRow(sheet, rowNum++, "生成时间", LocalDateTime.now().format(DATE_FORMATTER), labelStyle);
        createLabelValueRow(sheet, rowNum++, "总记录数", String.valueOf(exception.getTotalRecords()), labelStyle);
        createLabelValueRow(sheet, rowNum++, "成功数量", String.valueOf(exception.getSuccessCount()), labelStyle);
        createLabelValueRow(sheet, rowNum++, "失败数量", String.valueOf(exception.getFailureCount()), labelStyle);
        createLabelValueRow(sheet, rowNum++, "成功率", String.format("%.2f%%", exception.getSuccessRate()), labelStyle);
        createLabelValueRow(sheet, rowNum++, "错误信息", exception.getMessage(), labelStyle);
        
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }
    
    private void createDetailSheet(Workbook workbook, List<FailedRecord> failedRecords) {
        Sheet sheet = workbook.createSheet("详细错误");
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        int rowNum = 0;
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"行号", "字段", "错误类型", "错误信息"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        for (FailedRecord record : failedRecords) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(record.getRowNumber());
            row.createCell(1).setCellValue(record.getFieldName() != null ? record.getFieldName() : "-");
            row.createCell(2).setCellValue(record.getErrorType().name());
            row.createCell(3).setCellValue(record.getErrorMessage());
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private void createLabelValueRow(Sheet sheet, int rowNum, String label, String value, CellStyle labelStyle) {
        Row row = sheet.createRow(rowNum);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(labelStyle);
        row.createCell(1).setCellValue(value != null ? value : "-");
    }
}
