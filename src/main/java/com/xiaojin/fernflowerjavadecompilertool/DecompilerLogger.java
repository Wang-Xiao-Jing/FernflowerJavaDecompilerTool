package com.xiaojin.fernflowerjavadecompilertool;

import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Fernflower反编译器日志记录器
 * 支持同时向UI控制台和文件输出日志
 */
public class DecompilerLogger extends IFernflowerLogger {
    
    private final TextArea consoleArea;
    private final File logFile;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public DecompilerLogger(TextArea consoleArea) {
        this.consoleArea = consoleArea;
        this.logFile = new File("decompiler_log.txt");
        initializeLogFile();
    }
    
    private void initializeLogFile() {
        try {
            if (!logFile.exists()) {
                logFile.createNewFile();
            }
            writeToFile("=== Fernflower反编译器日志开始 ===");
        } catch (IOException e) {
            System.err.println("无法初始化日志文件: " + e.getMessage());
        }
    }
    
    @Override
    public void writeMessage(String message, Severity severity) {
        String formattedMessage = formatMessage(message, severity, null);
        writeToConsole(formattedMessage);
        writeToFile(formattedMessage);
    }
    
    @Override
    public void writeMessage(String message, Severity severity, Throwable t) {
        String formattedMessage = formatMessage(message, severity, t);
        writeToConsole(formattedMessage);
        writeToFile(formattedMessage);
        
        // 如果有异常，也记录堆栈跟踪
        if (t != null) {
            writeToFile("堆栈跟踪:");
            for (StackTraceElement element : t.getStackTrace()) {
                writeToFile("  at " + element.toString());
            }
        }
    }
    
    private String formatMessage(String message, Severity severity, Throwable t) {
        String timestamp = LocalDateTime.now().format(timeFormatter);
        String level = getSeverityString(severity);
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(timestamp).append("] ");
        sb.append("[").append(level).append("] ");
        sb.append(message);
        
        if (t != null) {
            sb.append(" - ").append(t.getClass().getSimpleName());
            if (t.getMessage() != null) {
                sb.append(": ").append(t.getMessage());
            }
        }
        
        return sb.toString();
    }
    
    private String getSeverityString(Severity severity) {
        switch (severity) {
            case TRACE: return "TRACE";
            case INFO: return "INFO";
            case WARN: return "WARN";
            case ERROR: return "ERROR";
            default: return "UNKNOWN";
        }
    }
    
    private void writeToConsole(String message) {
        if (consoleArea != null) {
            Platform.runLater(() -> {
                consoleArea.appendText(message + "\n");
                // 自动滚动到底部
                consoleArea.positionCaret(consoleArea.getLength());
            });
        }
    }
    
    private void writeToFile(String message) {
        try (FileWriter writer = new FileWriter(logFile, true)) {
            writer.write(message + "\n");
            writer.flush();
        } catch (IOException e) {
            System.err.println("写入日志文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 清除日志文件内容
     */
    public void clearLogFile() {
        try {
            if (logFile.exists()) {
                new FileWriter(logFile, false).close(); // 清空文件
                writeToFile("=== 日志文件已清除 ===");
            }
        } catch (IOException e) {
            System.err.println("清除日志文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取日志文件路径
     * @return 日志文件的绝对路径
     */
    public String getLogFilePath() {
        return logFile.getAbsolutePath();
    }
    
    /**
     * 记录操作开始
     * @param operation 操作描述
     */
    public void logOperationStart(String operation) {
        writeMessage("开始操作: " + operation, Severity.INFO);
    }
    
    /**
     * 记录操作结束
     * @param operation 操作描述
     * @param success 是否成功
     */
    public void logOperationEnd(String operation, boolean success) {
        String status = success ? "成功" : "失败";
        writeMessage("操作结束: " + operation + " - " + status, 
                    success ? Severity.INFO : Severity.WARN);
    }
    
    // ==================== 静态方法 - 用于标准日志记录 ====================
    
    private static final Logger staticLogger = LoggerFactory.getLogger(DecompilerLogger.class);
    
    /**
     * 记录INFO级别日志
     */
    public static void info(String message) {
        staticLogger.info(message);
    }
    
    /**
     * 记录INFO级别日志（带参数）
     */
    public static void info(String format, Object... args) {
        staticLogger.info(format, args);
    }
    
    /**
     * 记录WARN级别日志
     */
    public static void warn(String message) {
        staticLogger.warn(message);
    }
    
    /**
     * 记录WARN级别日志（带参数）
     */
    public static void warn(String format, Object... args) {
        staticLogger.warn(format, args);
    }
    
    /**
     * 记录ERROR级别日志
     */
    public static void error(String message) {
        staticLogger.error(message);
    }
    
    /**
     * 记录ERROR级别日志（带异常）
     */
    public static void error(String message, Throwable throwable) {
        staticLogger.error(message, throwable);
    }
    
    /**
     * 记录ERROR级别日志（带参数）
     */
    public static void error(String format, Object... args) {
        staticLogger.error(format, args);
    }
    
    /**
     * 记录DEBUG级别日志
     */
    public static void debug(String message) {
        staticLogger.debug(message);
    }
    
    /**
     * 记录DEBUG级别日志（带参数）
     */
    public static void debug(String format, Object... args) {
        staticLogger.debug(format, args);
    }
    
    /**
     * 性能日志记录
     */
    public static void performance(String operation, long durationMs) {
        Logger perfLogger = LoggerFactory.getLogger("performance");
        perfLogger.info("{} took {} ms", operation, durationMs);
    }
    
    /**
     * 性能日志记录（带格式化字符串）
     */
    public static void performance(String format, Object... args) {
        Logger perfLogger = LoggerFactory.getLogger("performance");
        perfLogger.info(format, args);
    }
    
    /**
     * 获取SLF4J Logger实例
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }
    
    /**
     * 检查是否启用指定日志级别
     */
    public static boolean isDebugEnabled() {
        return staticLogger.isDebugEnabled();
    }
    
    public static boolean isInfoEnabled() {
        return staticLogger.isInfoEnabled();
    }
    
    public static boolean isWarnEnabled() {
        return staticLogger.isWarnEnabled();
    }
    
    public static boolean isErrorEnabled() {
        return staticLogger.isErrorEnabled();
    }
}