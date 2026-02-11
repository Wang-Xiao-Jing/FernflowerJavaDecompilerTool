package com.xiaojin.fernflowerjavadecompilertool;

import com.xiaojin.fernflowerjavadecompilertool.api.SimpleDecompiler;

import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SimpleDecompiler API桥接类
 * 提供与原有UI代码兼容的接口
 */
public class SimpleDecompilerBridge {
    
    private static final Map<String, String> DEFAULT_OPTIONS = new ConcurrentHashMap<>();
    // 选项描述信息
    private static final Map<String, String> OPTION_DESCRIPTIONS = new ConcurrentHashMap<>();
    
    static {
        // ==================== 基础反编译选项 ====================
        // 类和成员处理
        setOptionWithDescription("rbr", "1", "hide bridge methods - 隐藏桥接方法");
        setOptionWithDescription("rsy", "0", "hide synthetic class members - 隐藏synthetic类成员");
        setOptionWithDescription("din", "1", "decompile inner classes - 反编译内部类");
        setOptionWithDescription("dc4", "1", "collapse 1.4 class references - 折叠1.4类引用");
        setOptionWithDescription("das", "1", "decompile assertions - 反编译断言");
        setOptionWithDescription("den", "1", "decompile enumerations - 反编译枚举");
        
        // 构造函数和方法处理
        setOptionWithDescription("hes", "1", "hide empty super invocation - 隐藏空的super()调用");
        setOptionWithDescription("hdc", "1", "hide empty default constructor - 隐藏空的默认构造函数");
        setOptionWithDescription("rgn", "1", "remove getClass() invocation - 移除getClass()调用");
        
        // 泛型和签名
        setOptionWithDescription("dgs", "0", "decompile generic signatures - 反编译泛型签名");
        
        // 异常处理
        setOptionWithDescription("ner", "1", "assume return not throwing exceptions - 假设返回不抛异常");
        setOptionWithDescription("rer", "1", "remove empty exception ranges - 移除空异常范围");
        setOptionWithDescription("fdi", "1", "de-inline finally structures - 反内联finally结构");
        
        // ==================== 代码格式化选项 ====================
        // 字面量处理
        setOptionWithDescription("lit", "0", "output numeric literals \"as-is\" - 按原样输出数字字面量");
        setOptionWithDescription("asc", "0", "encode non-ASCII characters - 编码非ASCII字符");
        
        // 编译器兼容性
        setOptionWithDescription("bto", "1", "interpret int 1 as boolean true - 将int 1解释为boolean true");
        setOptionWithDescription("nns", "0", "allow for not set synthetic attribute - 允许未设置的synthetic属性");
        setOptionWithDescription("uto", "1", "consider nameless types as Object - 将无名类型视为Object");
        
        // 变量和参数名重构
        setOptionWithDescription("udv", "1", "reconstruct variable names - 重构变量名");
        setOptionWithDescription("ump", "1", "reconstruct parameter names - 重构参数名");
        
        // ==================== Lambda和现代Java特性 ====================
        setOptionWithDescription("lac", "0", "decompile lambda to anonymous - 将lambda反编译为匿名类");
        setOptionWithDescription("isl", "1", "inline simple lambda - 内联简单lambda");
        
        // Record相关
        setOptionWithDescription("crp", "0", "use record patterns - 使用record模式");
        setOptionWithDescription("ucrc", "1", "hide unnecessary record constructor - 隐藏不必要的record构造函数");
        
        // Switch模式匹配
        setOptionWithDescription("cps", "0", "use switch with patterns - 使用带模式的switch");
        
        // ==================== 注解和特殊处理 ====================
        setOptionWithDescription("inn", "1", "check @NotNull annotation - 检查@NotNull注解");
        setOptionWithDescription("cci", "1", "check AutoCloseable - 检查AutoCloseable");
        
        // ==================== 重命名和混淆处理 ====================
        setOptionWithDescription("ren", "0", "rename ambiguous classes - 重命名模糊类");
        
        // ==================== 输出格式控制 ====================
        setOptionWithDescription("nls", "0", "new line character - 换行符");
        setOptionWithDescription("ind", "   ", "indentation string - 缩进字符串");
        
        // ==================== 性能和调试选项 ====================
        setOptionWithDescription("mpm", "0", "maximum processing time - 最大处理时间");
        setOptionWithDescription("log", "INFO", "logging level - 日志级别");
        setOptionWithDescription("iec", "0", "include entire classpath - 包含整个类路径");
        
        // ==================== JAD兼容性选项 ====================
        setOptionWithDescription("jvn", "0", "overwrite local variable names - 覆盖局部变量名");
        setOptionWithDescription("jpr", "0", "include parameter names - 包含参数名");
    }
    
    /**
     * 同时设置选项值和描述
     */
    private static void setOptionWithDescription(String key, String value, String description) {
        DEFAULT_OPTIONS.put(key, value);
        OPTION_DESCRIPTIONS.put(key, description);
    }
    
    /**
     * 反编译单个文件
     */
    public static DecompileResult decompile(File inputFile, File outputDir) {
        return decompile(inputFile, outputDir, DEFAULT_OPTIONS);
    }
    
    /**
     * 反编译单个文件（带选项）
     */
    public static DecompileResult decompile(File inputFile, File outputDir, Map<String, String> options) {
        try {
            SimpleDecompiler apiDecompiler = new SimpleDecompiler();
            
            // 设置选项
            for (Map.Entry<String, String> entry : options.entrySet()) {
                apiDecompiler.setOption(entry.getKey(), entry.getValue());
            }
            
            String fileName = inputFile.getName().toLowerCase();
            if (fileName.endsWith(".class")) {
                com.xiaojin.fernflowerjavadecompilertool.api.SimpleDecompiler.DecompileResult result = 
                    apiDecompiler.decompileClassFile(inputFile, outputDir);
                return new DecompileResult(
                    result.isSuccess(), 
                    result.isSuccess() ? "反编译成功完成" : (result.getErrorMessage() != null ? result.getErrorMessage() : "反编译失败"),
                    inputFile.getName(), 
                    outputDir.getAbsolutePath()
                );
            } else if (fileName.endsWith(".jar")) {
                com.xiaojin.fernflowerjavadecompilertool.api.SimpleDecompiler.BatchDecompileResult batchResult = 
                    apiDecompiler.decompileJar(inputFile, outputDir);
                return new DecompileResult(
                    batchResult.isSuccess(), 
                    batchResult.isSuccess() ? "JAR反编译成功" : (batchResult.getErrorMessage() != null ? batchResult.getErrorMessage() : "JAR反编译失败"),
                    inputFile.getName(), 
                    outputDir.getAbsolutePath()
                );
            } else {
                return new DecompileResult(false, "不支持的文件类型: " + fileName);
            }
        } catch (Exception e) {
            return new DecompileResult(false, "反编译失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量反编译
     */
    public static BatchDecompileResult batchDecompile(List<File> inputFiles, File outputDir) {
        return batchDecompile(inputFiles, outputDir, DEFAULT_OPTIONS);
    }
    
    /**
     * 批量反编译（带选项）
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
     * 获取默认选项
     */
    public static Map<String, String> getDefaultOptions() {
        return new ConcurrentHashMap<>(DEFAULT_OPTIONS);
    }
    
    /**
     * 获取选项描述
     */
    public static Map<String, String> getOptionDescriptions() {
        return new ConcurrentHashMap<>(OPTION_DESCRIPTIONS);
    }
    
    /**
     * 获取特定选项的描述
     */
    public static String getOptionDescription(String optionKey) {
        return OPTION_DESCRIPTIONS.get(optionKey);
    }
    
    /**
     * 获取所有选项信息（包含值和描述）
     */
    public static Map<String, Map<String, String>> getAllOptionInfo() {
        Map<String, Map<String, String>> allInfo = new ConcurrentHashMap<>();
        for (String key : DEFAULT_OPTIONS.keySet()) {
            Map<String, String> optionInfo = new ConcurrentHashMap<>();
            optionInfo.put("value", DEFAULT_OPTIONS.get(key));
            optionInfo.put("description", OPTION_DESCRIPTIONS.get(key));
            allInfo.put(key, optionInfo);
        }
        return allInfo;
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
}