package com.xiaojin.fernflowerjavadecompilertool;

import org.jetbrains.java.decompiler.main.decompiler.ConsoleDecompiler;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.util.InterpreterUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的Fernflower反编译器包装类
 */
public class SimpleDecompiler {
    
    private static final Map<String, String> DEFAULT_OPTIONS = new ConcurrentHashMap<>();
    
    static {
        // 设置完整的Fernflower默认反编译选项
        DEFAULT_OPTIONS.put("rbr", "1");  // hide bridge methods - 隐藏桥接方法
        DEFAULT_OPTIONS.put("rsy", "0");  // hide synthetic class members - 隐藏synthetic类成员
        DEFAULT_OPTIONS.put("din", "1");  // decompile inner classes - 反编译内部类
        DEFAULT_OPTIONS.put("dc4", "1");  // collapse 1.4 class references - 折叠1.4类引用
        DEFAULT_OPTIONS.put("das", "1");  // decompile assertions - 反编译断言
        DEFAULT_OPTIONS.put("hes", "1");  // hide empty super invocation - 隐藏空的super()调用
        DEFAULT_OPTIONS.put("hdc", "1");  // hide empty default constructor - 隐藏空的默认构造函数
        DEFAULT_OPTIONS.put("dgs", "0");  // decompile generic signatures - 反编译泛型签名
        DEFAULT_OPTIONS.put("ner", "1");  // assume return not throwing exceptions - 假设返回不抛出异常
        DEFAULT_OPTIONS.put("den", "1");  // decompile enumerations - 反编译枚举
        DEFAULT_OPTIONS.put("rgn", "1");  // remove getClass() invocation - 移除getClass()调用
        DEFAULT_OPTIONS.put("lit", "0");  // output numeric literals "as-is" - 按原样输出数字字面量
        DEFAULT_OPTIONS.put("asc", "0");  // encode non-ASCII characters - 编码非ASCII字符
        DEFAULT_OPTIONS.put("bto", "1");  // interpret int 1 as boolean true - 将int 1解释为boolean true
        DEFAULT_OPTIONS.put("nns", "0");  // allow for not set synthetic attribute - 允许未设置的synthetic属性
        DEFAULT_OPTIONS.put("uto", "1");  // consider nameless types as Object - 将无名类型视为Object
        DEFAULT_OPTIONS.put("udv", "1");  // reconstruct variable names - 重构变量名
        DEFAULT_OPTIONS.put("ump", "1");  // reconstruct parameter names - 重构参数名
        DEFAULT_OPTIONS.put("rer", "1");  // remove empty exception ranges - 移除空异常范围
        DEFAULT_OPTIONS.put("fdi", "1");  // de-inline finally structures - 反内联finally结构
        DEFAULT_OPTIONS.put("mpm", "0");  // maximum processing time - 最大处理时间
        DEFAULT_OPTIONS.put("ren", "0");  // rename ambiguous classes - 重命名模糊类
        DEFAULT_OPTIONS.put("inn", "1");  // check @NotNull annotation - 检查@NotNull注解
        DEFAULT_OPTIONS.put("lac", "0");  // decompile lambda to anonymous - 将lambda反编译为匿名类
        DEFAULT_OPTIONS.put("nls", "0");  // new line character - 换行符
        DEFAULT_OPTIONS.put("ind", "   "); // indentation string - 缩进字符串
        DEFAULT_OPTIONS.put("crp", "0");  // use record patterns - 使用record模式
        DEFAULT_OPTIONS.put("cps", "0");  // use switch with patterns - 使用带模式的switch
        DEFAULT_OPTIONS.put("log", "INFO"); // logging level - 日志级别
        DEFAULT_OPTIONS.put("iec", "0");  // include entire classpath - 包含整个类路径
        DEFAULT_OPTIONS.put("isl", "1");  // inline simple lambda - 内联简单lambda
        DEFAULT_OPTIONS.put("ucrc", "1"); // hide unnecessary record constructor - 隐藏不必要的record构造函数
        DEFAULT_OPTIONS.put("cci", "1");  // check AutoCloseable - 检查AutoCloseable
        DEFAULT_OPTIONS.put("jvn", "0");  // overwrite local variable names - 覆盖局部变量名
        DEFAULT_OPTIONS.put("jpr", "0");  // include parameter names - 包含参数名
    }
    
    /**
     * 反编译单个文件
     * @param inputFile 输入的.class或.jar文件
     * @param outputDir 输出目录
     * @return 反编译结果信息
     */
    public static DecompileResult decompile(File inputFile, File outputDir) {
        return decompile(inputFile, outputDir, DEFAULT_OPTIONS);
    }
    
    /**
     * 反编译单个文件（带自定义选项）
     * @param inputFile 输入文件
     * @param outputDir 输出目录
     * @param options 反编译选项
     * @return 反编译结果信息
     */
    public static DecompileResult decompile(File inputFile, File outputDir, Map<String, String> options) {
        return decompile(inputFile, outputDir, options, null);
    }
    
    /**
     * 反编译单个文件（带自定义选项和日志记录器）
     * @param inputFile 输入文件
     * @param outputDir 输出目录
     * @param options 反编译选项
     * @param logger 日志记录器
     * @return 反编译结果信息
     */
    public static DecompileResult decompile(File inputFile, File outputDir, Map<String, String> options, IFernflowerLogger logger) {
        if (!inputFile.exists()) {
            return new DecompileResult(false, "输入文件不存在: " + inputFile.getAbsolutePath());
        }
        
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        // 使用提供的logger或创建默认logger
        IFernflowerLogger actualLogger = logger != null ? logger : new ConsoleDecompilerLogger();
        
        try {
            actualLogger.writeMessage("开始反编译文件: " + inputFile.getAbsolutePath(), 
                                    IFernflowerLogger.Severity.INFO);
            actualLogger.writeMessage("输出目录: " + outputDir.getAbsolutePath(), 
                                    IFernflowerLogger.Severity.INFO);
            
            // 准备参数
            List<String> argsList = new ArrayList<>();
            
            // 添加选项参数
            for (Map.Entry<String, String> entry : options.entrySet()) {
                argsList.add("-" + entry.getKey() + "=" + entry.getValue());
                actualLogger.writeMessage("设置选项: " + entry.getKey() + "=" + entry.getValue(), 
                                        IFernflowerLogger.Severity.TRACE);
            }
            
            // 添加输入文件和输出目录
            argsList.add(inputFile.getAbsolutePath());
            argsList.add(outputDir.getAbsolutePath());
            
            String[] args = argsList.toArray(new String[0]);
            
            // 执行反编译
            ConsoleDecompiler.main(args);
            
            actualLogger.writeMessage("反编译完成: " + inputFile.getName(), 
                                    IFernflowerLogger.Severity.INFO);
            
            return new DecompileResult(true, "反编译成功完成", inputFile.getName(), outputDir.getAbsolutePath());
            
        } catch (Exception e) {
            actualLogger.writeMessage("反编译失败: " + e.getMessage(), 
                                    IFernflowerLogger.Severity.ERROR, e);
            return new DecompileResult(false, "反编译失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量反编译文件
     * @param inputFiles 输入文件列表
     * @param outputDir 输出目录
     * @return 批量反编译结果
     */
    public static BatchDecompileResult batchDecompile(List<File> inputFiles, File outputDir) {
        return batchDecompile(inputFiles, outputDir, DEFAULT_OPTIONS);
    }
    
    /**
     * 批量反编译文件（带自定义选项）
     * @param inputFiles 输入文件列表
     * @param outputDir 输出目录
     * @param options 反编译选项
     * @return 批量反编译结果
     */
    public static BatchDecompileResult batchDecompile(List<File> inputFiles, File outputDir, Map<String, String> options) {
        List<DecompileResult> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        
        for (File file : inputFiles) {
            DecompileResult result = decompile(file, outputDir, options);
            results.add(result);
            
            if (result.isSuccess()) {
                successCount++;
            } else {
                failureCount++;
            }
        }
        
        return new BatchDecompileResult(results, successCount, failureCount);
    }
    
    /**
     * 获取默认反编译选项
     * @return 默认选项映射
     */
    public static Map<String, String> getDefaultOptions() {
        return new ConcurrentHashMap<>(DEFAULT_OPTIONS);
    }
    
    /**
     * 单个文件反编译结果
     */
    public static class DecompileResult {
        private final boolean success;
        private final String message;
        private final String fileName;
        private final String outputPath;
        
        public DecompileResult(boolean success, String message) {
            this(success, message, null, null);
        }
        
        public DecompileResult(boolean success, String message, String fileName, String outputPath) {
            this.success = success;
            this.message = message;
            this.fileName = fileName;
            this.outputPath = outputPath;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getFileName() { return fileName; }
        public String getOutputPath() { return outputPath; }
        
        @Override
        public String toString() {
            return String.format("DecompileResult{success=%s, message='%s', fileName='%s'}", 
                               success, message, fileName);
        }
    }
    
    /**
     * 批量反编译结果
     */
    public static class BatchDecompileResult {
        private final List<DecompileResult> results;
        private final int successCount;
        private final int failureCount;
        
        public BatchDecompileResult(List<DecompileResult> results, int successCount, int failureCount) {
            this.results = results;
            this.successCount = successCount;
            this.failureCount = failureCount;
        }
        
        public List<DecompileResult> getResults() { return results; }
        public int getSuccessCount() { return successCount; }
        public int getFailureCount() { return failureCount; }
        public int getTotalCount() { return results.size(); }
        
        public double getSuccessRate() {
            return getTotalCount() > 0 ? (double) successCount / getTotalCount() * 100 : 0;
        }
        
        @Override
        public String toString() {
            return String.format("BatchDecompileResult{total=%d, success=%d, failure=%d, rate=%.2f%%}", 
                               getTotalCount(), successCount, failureCount, getSuccessRate());
        }
    }
    
    /**
     * 控制台日志记录器
     */
    private static class ConsoleDecompilerLogger extends IFernflowerLogger {
        @Override
        public void writeMessage(String message, Severity severity) {
            // 静默处理日志消息
        }
        
        @Override
        public void writeMessage(String message, Severity severity, Throwable t) {
            // 静默处理带异常的日志消息
        }
    }
}