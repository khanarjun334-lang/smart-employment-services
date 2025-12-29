package com.niit.hht.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 批量操作配置
 * 支持通过配置文件动态调整参数
 */
@Configuration
@ConfigurationProperties(prefix = "batch.operation")
public class BatchOperationConfig {

    /** 核心线程数倍数（相对于CPU核心数） */
    private int corePoolSizeMultiplier = 2;

    /** 最大线程数倍数（相对于CPU核心数） */
    private int maxPoolSizeMultiplier = 4;

    /** 队列容量 */
    private int queueCapacity = 500;

    /** 默认批次大小 */
    private int defaultBatchSize = 1000;

    /** 单次最大导入数量 */
    private int maxImportSize = 50000;

    /** 失败阈值（百分比） */
    private int failureThreshold = 50;

    /** BCrypt强度 */
    private int bcryptStrength = 4;

    /** 线程池线程名前缀 */
    private String threadNamePrefix = "batch-op-";

    /** 线程池保活时间（秒） */
    private int keepAliveSeconds = 60;

    /** 异步导出阈值（超过此数量使用异步导出） */
    private int asyncExportThreshold = 5000;

    /** 导出文件保留天数 */
    private int exportFileRetentionDays = 7;

    /** 导出文件临时存储路径 */
    private String exportTempPath = "./exports/";

    /**
     * 创建批量操作专用线程池
     */
    @Bean("batchOperationExecutor")
    public Executor batchOperationExecutor() {
        int cpuCores = Runtime.getRuntime().availableProcessors();
        
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(cpuCores * corePoolSizeMultiplier);
        executor.setMaxPoolSize(cpuCores * maxPoolSizeMultiplier);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix(threadNamePrefix);
        // 当队列满时，由调用线程执行任务
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        
        return executor;
    }

    // Getters and Setters

    public int getCorePoolSizeMultiplier() {
        return corePoolSizeMultiplier;
    }

    public void setCorePoolSizeMultiplier(int corePoolSizeMultiplier) {
        this.corePoolSizeMultiplier = corePoolSizeMultiplier;
    }

    public int getMaxPoolSizeMultiplier() {
        return maxPoolSizeMultiplier;
    }

    public void setMaxPoolSizeMultiplier(int maxPoolSizeMultiplier) {
        this.maxPoolSizeMultiplier = maxPoolSizeMultiplier;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    public int getDefaultBatchSize() {
        return defaultBatchSize;
    }

    public void setDefaultBatchSize(int defaultBatchSize) {
        this.defaultBatchSize = defaultBatchSize;
    }

    public int getMaxImportSize() {
        return maxImportSize;
    }

    public void setMaxImportSize(int maxImportSize) {
        this.maxImportSize = maxImportSize;
    }

    public int getFailureThreshold() {
        return failureThreshold;
    }

    public void setFailureThreshold(int failureThreshold) {
        this.failureThreshold = failureThreshold;
    }

    public int getBcryptStrength() {
        return bcryptStrength;
    }

    public void setBcryptStrength(int bcryptStrength) {
        this.bcryptStrength = bcryptStrength;
    }

    public String getThreadNamePrefix() {
        return threadNamePrefix;
    }

    public void setThreadNamePrefix(String threadNamePrefix) {
        this.threadNamePrefix = threadNamePrefix;
    }

    public int getKeepAliveSeconds() {
        return keepAliveSeconds;
    }

    public void setKeepAliveSeconds(int keepAliveSeconds) {
        this.keepAliveSeconds = keepAliveSeconds;
    }

    public int getAsyncExportThreshold() {
        return asyncExportThreshold;
    }

    public void setAsyncExportThreshold(int asyncExportThreshold) {
        this.asyncExportThreshold = asyncExportThreshold;
    }

    public int getExportFileRetentionDays() {
        return exportFileRetentionDays;
    }

    public void setExportFileRetentionDays(int exportFileRetentionDays) {
        this.exportFileRetentionDays = exportFileRetentionDays;
    }

    public String getExportTempPath() {
        return exportTempPath;
    }

    public void setExportTempPath(String exportTempPath) {
        this.exportTempPath = exportTempPath;
    }
}
