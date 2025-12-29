package com.niit.hht.common.service;

import com.niit.hht.common.config.BatchOperationConfig;
import com.niit.hht.common.service.dto.BatchResult;
import com.niit.hht.common.service.dto.ProgressInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * 批量导出服务
 * 支持异步导出大数据量，流式写入避免内存溢出
 * 
 * Requirements: 7.1, 7.2, 7.3, 7.4
 */
@Slf4j
@Service
public class BatchExportService {

    private static final String OPERATION_TYPE_EXPORT = "EXPORT";
    private static final int STREAMING_WINDOW_SIZE = 100; // SXSSFWorkbook窗口大小

    private final BatchOperationConfig config;
    private final ProgressTracker progressTracker;
    private final Executor batchOperationExecutor;

    @Autowired
    public BatchExportService(
            BatchOperationConfig config,
            ProgressTracker progressTracker,
            @Qualifier("batchOperationExecutor") Executor batchOperationExecutor) {
        this.config = config;
        this.progressTracker = progressTracker;
        this.batchOperationExecutor = batchOperationExecutor;
        log.info("BatchExportService initialized with asyncThreshold={}, retentionDays={}", 
                config.getAsyncExportThreshold(), config.getExportFileRetentionDays());
    }

    @PostConstruct
    public void init() {
        // 确保导出目录存在
        ensureExportDirectoryExists();
    }


    /**
     * 导出数据到Excel（自动判断同步/异步）
     * 数据量超过阈值时使用异步导出
     * 
     * @param fileName 文件名（不含扩展名）
     * @param headers 表头列表
     * @param dataSupplier 数据提供器
     * @param totalCount 总数据量
     * @return 任务ID（异步）或下载URL（同步）
     */
    public String exportToExcel(String fileName, List<String> headers,
                                Supplier<List<List<Object>>> dataSupplier, int totalCount) {
        if (totalCount > config.getAsyncExportThreshold()) {
            // 异步导出
            return exportToExcelAsync(fileName, headers, dataSupplier, totalCount);
        } else {
            // 同步导出
            return exportToExcelSync(fileName, headers, dataSupplier, totalCount);
        }
    }

    /**
     * 异步导出数据到Excel
     * 
     * @param fileName 文件名（不含扩展名）
     * @param headers 表头列表
     * @param dataSupplier 数据提供器
     * @param totalCount 总数据量
     * @return 任务ID
     */
    public String exportToExcelAsync(String fileName, List<String> headers,
                                     Supplier<List<List<Object>>> dataSupplier, int totalCount) {
        // 创建任务
        String taskId = progressTracker.createTask(OPERATION_TYPE_EXPORT, totalCount);
        String actualFileName = generateFileName(fileName);
        
        // 更新进度信息中的文件名
        ProgressInfo progress = progressTracker.getProgress(taskId);
        if (progress != null) {
            progress.setFileName(actualFileName);
        }
        
        log.info("Starting async export, taskId: {}, fileName: {}, totalCount: {}", 
                taskId, actualFileName, totalCount);
        
        // 异步执行导出
        batchOperationExecutor.execute(() -> {
            try {
                progressTracker.startTask(taskId);
                String filePath = executeExport(taskId, actualFileName, headers, dataSupplier, totalCount);
                
                // 完成任务
                BatchResult<String> result = new BatchResult<>();
                result.setTaskId(taskId);
                result.setSuccessCount(totalCount);
                result.setTotalCount(totalCount);
                result.setSuccess(true);
                
                // 更新下载链接
                ProgressInfo finalProgress = progressTracker.getProgress(taskId);
                if (finalProgress != null) {
                    finalProgress.setDownloadUrl("/api/batch/export/download/" + taskId);
                    finalProgress.setFileName(actualFileName);
                }
                
                progressTracker.completeTask(taskId, result);
                log.info("Async export completed, taskId: {}, filePath: {}", taskId, filePath);
            } catch (Exception e) {
                log.error("Async export failed, taskId: {}", taskId, e);
                progressTracker.failTask(taskId, "导出失败: " + e.getMessage());
            }
        });
        
        return taskId;
    }


    /**
     * 同步导出数据到Excel
     * 
     * @param fileName 文件名（不含扩展名）
     * @param headers 表头列表
     * @param dataSupplier 数据提供器
     * @param totalCount 总数据量
     * @return 下载URL
     */
    public String exportToExcelSync(String fileName, List<String> headers,
                                    Supplier<List<List<Object>>> dataSupplier, int totalCount) {
        String taskId = UUID.randomUUID().toString();
        String actualFileName = generateFileName(fileName);
        
        log.info("Starting sync export, taskId: {}, fileName: {}, totalCount: {}", 
                taskId, actualFileName, totalCount);
        
        try {
            executeExport(taskId, actualFileName, headers, dataSupplier, totalCount);
            log.info("Sync export completed, taskId: {}", taskId);
            return "/api/batch/export/download/file/" + actualFileName;
        } catch (Exception e) {
            log.error("Sync export failed, taskId: {}", taskId, e);
            throw new RuntimeException("导出失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行导出操作（使用流式写入）
     */
    private String executeExport(String taskId, String fileName, List<String> headers,
                                 Supplier<List<List<Object>>> dataSupplier, int totalCount) throws IOException {
        String filePath = getExportFilePath(fileName);
        
        // 使用SXSSFWorkbook进行流式写入，避免内存溢出
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(STREAMING_WINDOW_SIZE)) {
            Sheet sheet = workbook.createSheet("数据");
            
            // 创建表头样式
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // 写入表头
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            
            // 获取数据并写入
            List<List<Object>> data = dataSupplier.get();
            int rowNum = 1;
            int processedCount = 0;
            
            for (List<Object> rowData : data) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < rowData.size(); i++) {
                    Cell cell = row.createCell(i);
                    setCellValue(cell, rowData.get(i));
                }
                
                processedCount++;
                
                // 每处理1000条更新一次进度
                if (processedCount % 1000 == 0) {
                    progressTracker.updateProgress(taskId, processedCount, processedCount, 0);
                }
            }
            
            // 最终进度更新
            progressTracker.updateProgress(taskId, processedCount, processedCount, 0);
            
            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
            
            // 清理临时文件
            workbook.dispose();
        }
        
        return filePath;
    }


    /**
     * 分批导出数据到Excel（适用于超大数据量）
     * 
     * @param fileName 文件名（不含扩展名）
     * @param headers 表头列表
     * @param batchDataSupplier 分批数据提供器，参数为(offset, limit)，返回数据列表
     * @param totalCount 总数据量
     * @param batchSize 每批数据量
     * @return 任务ID
     */
    public String exportToExcelInBatches(String fileName, List<String> headers,
                                         BatchDataSupplier batchDataSupplier,
                                         int totalCount, int batchSize) {
        // 创建任务
        String taskId = progressTracker.createTask(OPERATION_TYPE_EXPORT, totalCount);
        String actualFileName = generateFileName(fileName);
        
        log.info("Starting batch export, taskId: {}, fileName: {}, totalCount: {}, batchSize: {}", 
                taskId, actualFileName, totalCount, batchSize);
        
        // 异步执行导出
        batchOperationExecutor.execute(() -> {
            try {
                progressTracker.startTask(taskId);
                executeBatchExport(taskId, actualFileName, headers, batchDataSupplier, totalCount, batchSize);
                
                // 完成任务
                BatchResult<String> result = new BatchResult<>();
                result.setTaskId(taskId);
                result.setSuccessCount(totalCount);
                result.setTotalCount(totalCount);
                result.setSuccess(true);
                
                // 更新下载链接
                ProgressInfo finalProgress = progressTracker.getProgress(taskId);
                if (finalProgress != null) {
                    finalProgress.setDownloadUrl("/api/batch/export/download/" + taskId);
                    finalProgress.setFileName(actualFileName);
                }
                
                progressTracker.completeTask(taskId, result);
                log.info("Batch export completed, taskId: {}", taskId);
            } catch (Exception e) {
                log.error("Batch export failed, taskId: {}", taskId, e);
                progressTracker.failTask(taskId, "导出失败: " + e.getMessage());
            }
        });
        
        return taskId;
    }

    /**
     * 执行分批导出
     */
    private void executeBatchExport(String taskId, String fileName, List<String> headers,
                                    BatchDataSupplier batchDataSupplier,
                                    int totalCount, int batchSize) throws IOException {
        String filePath = getExportFilePath(fileName);
        
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(STREAMING_WINDOW_SIZE)) {
            Sheet sheet = workbook.createSheet("数据");
            
            // 创建表头样式
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // 写入表头
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            
            int rowNum = 1;
            int processedCount = 0;
            int offset = 0;
            
            // 分批获取数据并写入
            while (offset < totalCount) {
                List<List<Object>> batchData = batchDataSupplier.getData(offset, batchSize);
                if (batchData == null || batchData.isEmpty()) {
                    break;
                }
                
                for (List<Object> rowData : batchData) {
                    Row row = sheet.createRow(rowNum++);
                    for (int i = 0; i < rowData.size(); i++) {
                        Cell cell = row.createCell(i);
                        setCellValue(cell, rowData.get(i));
                    }
                    processedCount++;
                }
                
                // 更新进度
                progressTracker.updateProgress(taskId, processedCount, processedCount, 0);
                
                offset += batchSize;
            }
            
            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
            
            workbook.dispose();
        }
    }


    /**
     * 获取导出文件下载链接
     * 
     * @param taskId 任务ID
     * @return 下载链接，如果任务未完成或不存在则返回null
     */
    public String getDownloadUrl(String taskId) {
        ProgressInfo progress = progressTracker.getProgress(taskId);
        if (progress == null) {
            return null;
        }
        
        if (!ProgressInfo.STATUS_COMPLETED.equals(progress.getStatus())) {
            return null;
        }
        
        return progress.getDownloadUrl();
    }

    /**
     * 获取导出文件路径（通过任务ID）
     * 
     * @param taskId 任务ID
     * @return 文件路径，如果任务未完成或不存在则返回null
     */
    public String getExportFilePathByTaskId(String taskId) {
        ProgressInfo progress = progressTracker.getProgress(taskId);
        if (progress == null || progress.getFileName() == null) {
            return null;
        }
        
        return Paths.get(config.getExportTempPath(), progress.getFileName()).toString();
    }

    /**
     * 获取导出文件
     * 
     * @param taskId 任务ID
     * @return 文件对象，如果不存在则返回null
     */
    public File getExportFile(String taskId) {
        String filePath = getExportFilePathByTaskId(taskId);
        if (filePath == null) {
            return null;
        }
        
        File file = new File(filePath);
        return file.exists() ? file : null;
    }

    /**
     * 根据文件名获取导出文件
     * 
     * @param fileName 文件名
     * @return 文件对象，如果不存在则返回null
     */
    public File getExportFileByName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        
        // 安全检查：防止路径遍历攻击
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            log.warn("Invalid file name detected: {}", fileName);
            return null;
        }
        
        File file = new File(config.getExportTempPath(), fileName);
        return file.exists() ? file : null;
    }

    /**
     * 清理过期的导出文件
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredFiles() {
        log.info("Starting cleanup of expired export files");
        
        File exportDir = new File(config.getExportTempPath());
        if (!exportDir.exists() || !exportDir.isDirectory()) {
            return;
        }
        
        File[] files = exportDir.listFiles();
        if (files == null) {
            return;
        }
        
        LocalDateTime threshold = LocalDateTime.now().minus(config.getExportFileRetentionDays(), ChronoUnit.DAYS);
        int deletedCount = 0;
        
        for (File file : files) {
            try {
                LocalDateTime lastModified = LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(file.lastModified()),
                        java.time.ZoneId.systemDefault());
                
                if (lastModified.isBefore(threshold)) {
                    if (file.delete()) {
                        deletedCount++;
                        log.debug("Deleted expired export file: {}", file.getName());
                    }
                }
            } catch (Exception e) {
                log.error("Failed to delete file: {}", file.getName(), e);
            }
        }
        
        log.info("Cleanup completed, deleted {} expired files", deletedCount);
    }


    /**
     * 手动清理过期文件
     * 
     * @return 删除的文件数量
     */
    public int cleanupExpiredFilesManually() {
        File exportDir = new File(config.getExportTempPath());
        if (!exportDir.exists() || !exportDir.isDirectory()) {
            return 0;
        }
        
        File[] files = exportDir.listFiles();
        if (files == null) {
            return 0;
        }
        
        LocalDateTime threshold = LocalDateTime.now().minus(config.getExportFileRetentionDays(), ChronoUnit.DAYS);
        int deletedCount = 0;
        
        for (File file : files) {
            try {
                LocalDateTime lastModified = LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(file.lastModified()),
                        java.time.ZoneId.systemDefault());
                
                if (lastModified.isBefore(threshold)) {
                    if (file.delete()) {
                        deletedCount++;
                    }
                }
            } catch (Exception e) {
                log.error("Failed to delete file: {}", file.getName(), e);
            }
        }
        
        return deletedCount;
    }

    /**
     * 确保导出目录存在
     */
    private void ensureExportDirectoryExists() {
        Path exportPath = Paths.get(config.getExportTempPath());
        if (!Files.exists(exportPath)) {
            try {
                Files.createDirectories(exportPath);
                log.info("Created export directory: {}", exportPath);
            } catch (IOException e) {
                log.error("Failed to create export directory: {}", exportPath, e);
            }
        }
    }

    /**
     * 生成文件名
     */
    private String generateFileName(String baseName) {
        String timestamp = java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                .format(LocalDateTime.now());
        return baseName + "_" + timestamp + ".xlsx";
    }

    /**
     * 获取导出文件完整路径
     */
    private String getExportFilePath(String fileName) {
        return Paths.get(config.getExportTempPath(), fileName).toString();
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    /**
     * 设置单元格值
     */
    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else if (value instanceof java.util.Date) {
            cell.setCellValue((java.util.Date) value);
        } else if (value instanceof LocalDateTime) {
            cell.setCellValue(value.toString());
        } else {
            cell.setCellValue(value.toString());
        }
    }

    /**
     * 判断是否应该使用异步导出
     * 
     * @param totalCount 总数据量
     * @return 是否使用异步导出
     */
    public boolean shouldUseAsyncExport(int totalCount) {
        return totalCount > config.getAsyncExportThreshold();
    }

    /**
     * 获取异步导出阈值
     */
    public int getAsyncExportThreshold() {
        return config.getAsyncExportThreshold();
    }

    /**
     * 分批数据提供器接口
     */
    @FunctionalInterface
    public interface BatchDataSupplier {
        /**
         * 获取一批数据
         * 
         * @param offset 偏移量
         * @param limit 限制数量
         * @return 数据列表
         */
        List<List<Object>> getData(int offset, int limit);
    }
}
