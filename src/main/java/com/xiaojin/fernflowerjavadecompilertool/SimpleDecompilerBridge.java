package com.xiaojin.fernflowerjavadecompilertool;


import org.jetbrains.java.decompiler.main.Fernflower;
import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.main.extern.IResultSaver;
import org.jetbrains.java.decompiler.util.InterpreterUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.Manifest;
import java.util.stream.Collectors;

/**
 * SimpleDecompiler API桥接类
 * 提供与原有UI代码兼容的接口
 */
public class SimpleDecompilerBridge {
    
    private static final Map<String, String> DEFAULT_OPTIONS = new ConcurrentHashMap<>();
    private static final Map<String, String> OPTION_DESCRIPTIONS = new ConcurrentHashMap<>();
    
    /**
     * 选项定义类
     */
    public static class OptionDefinition {
        private final String id;
        private final String defaultValue;
        private final String description;
        private final String category;
        
        public OptionDefinition(String id, String defaultValue, String description, String category) {
            this.id = id;
            this.defaultValue = defaultValue;
            this.description = description;
            this.category = category;
        }
        
        public String getId() { return id; }
        public String getDefaultValue() { return defaultValue; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
    }

    // Fernflower官方参数常量 - 严格按照IFernflowerPreferences定义
    public static final String REMOVE_BRIDGE = "rbr";
    public static final String REMOVE_SYNTHETIC = "rsy";
    public static final String DECOMPILE_INNER = "din";
    public static final String DECOMPILE_CLASS_1_4 = "dc4";
    public static final String DECOMPILE_ASSERTIONS = "das";
    public static final String HIDE_EMPTY_SUPER = "hes";
    public static final String HIDE_DEFAULT_CONSTRUCTOR = "hdc";
    public static final String DECOMPILE_GENERIC_SIGNATURES = "dgs";
    public static final String NO_EXCEPTIONS_RETURN = "ner";
    public static final String ENSURE_SYNCHRONIZED_MONITOR = "esm";
    public static final String DECOMPILE_ENUM = "den";
    public static final String REMOVE_GET_CLASS_NEW = "rgn";
    public static final String LITERALS_AS_IS = "lit";
    public static final String BOOLEAN_TRUE_ONE = "bto";
    public static final String ASCII_STRING_CHARACTERS = "asc";
    public static final String SYNTHETIC_NOT_SET = "snp";
    public static final String UNDEFINED_PARAM_TYPE_OBJECT = "upt";
    public static final String USE_DEBUG_VAR_NAMES = "udv";
    public static final String USE_METHOD_PARAMETERS = "ump";
    public static final String REMOVE_EMPTY_RANGES = "rer";
    public static final String FINALLY_DEINLINE = "fdi";
    public static final String IDEA_NOT_NULL_ANNOTATION = "inn";
    public static final String LAMBDA_TO_ANONYMOUS_CLASS = "lac";
    public static final String BYTECODE_SOURCE_MAPPING = "bsm";
    public static final String IGNORE_INVALID_BYTECODE = "iib";
    public static final String VERIFY_ANONYMOUS_CLASSES = "vac";
    public static final String INCLUDE_LINE_NUMBERS = "ln";
    public static final String INCLUDE_METADATA = "met";
    public static final String LOG_LEVEL = "log";
    public static final String MAX_PROCESSING_METHOD = "mpm";
    public static final String RENAME_ENTITIES = "ren";
    public static final String USER_RENAMER_CLASS = "urc";
    public static final String NEW_LINE_SEPARATOR = "nls";
    public static final String INDENT_STRING = "ind";
    public static final String PREFERRED_LINE_LENGTH = "pll";
    public static final String BANNER = "ban";
    public static final String ERROR_MESSAGE = "erm";
    public static final String JD_CORE_VERSION = "jcv";
    public static final String SKIP_EXTRA_FILES = "sef";
    public static final String THREADS = "thr";
    public static final String DUMP_ORIGINAL_LINES = "dol";
    public static final String DUMP_EXCEPTION_ON_ERROR = "dee";
    public static final String DECOMPILER_COMMENTS = "dec";
    
    // 新增的JAD兼容性选项常量
    public static final String INCLUDE_ENTIRE_CLASSPATH = "iec";
    public static final String INLINE_SIMPLE_LAMBDA = "isl";
    public static final String USE_RECORD_PATTERNS = "crp";
    public static final String USE_SWITCH_WITH_PATTERNS = "cps";
    public static final String HIDE_UNNECESSARY_RECORD_CONSTRUCTOR = "ucrc";
    public static final String CHECK_AUTO_CLOSEABLE = "cci";
    public static final String JAD_VARIABLE_NAMES = "jvn";
    public static final String JAD_PARAMETER_NAMES = "jpr";
    
    // 核心选项已定义在上方
    
    // 选项集合
    private static final List<OptionDefinition> OPTION_DEFINITIONS = new ArrayList<>();
    
    static {
        initializeOptions();
    }
    
    /**
     * 初始化所有选项定义 - 严格遵循Fernflower官方参数规范
     * 基于官方README文档的准确描述
     */
    private static void initializeOptions() {
        // 基础反编译选项 (基于官方README)
        addOption(REMOVE_BRIDGE, "1", "隐藏桥接方法", "基础选项");
        addOption(REMOVE_SYNTHETIC, "0", "隐藏synthetic类成员", "基础选项");
        addOption(DECOMPILE_INNER, "1", "反编译内部类", "基础选项");
        addOption(DECOMPILE_CLASS_1_4, "1", "折叠1.4类引用", "基础选项");
        addOption(DECOMPILE_ASSERTIONS, "1", "反编译断言", "基础选项");
        addOption(HIDE_EMPTY_SUPER, "1", "隐藏空的super()调用", "基础选项");
        addOption(HIDE_DEFAULT_CONSTRUCTOR, "1", "隐藏空的默认构造函数", "基础选项");
        addOption(DECOMPILE_GENERIC_SIGNATURES, "0", "反编译泛型签名", "基础选项");
        addOption(NO_EXCEPTIONS_RETURN, "1", "假设返回不抛出异常", "基础选项");
        addOption(DECOMPILE_ENUM, "1", "反编译枚举", "基础选项");
        addOption(REMOVE_GET_CLASS_NEW, "1", "移除getClass()调用（在限定new语句中）", "基础选项");
        
        // 代码格式化选项 (基于官方README)
        addOption(LITERALS_AS_IS, "0", "按原样输出数字字面量", "格式化选项");
        addOption(BOOLEAN_TRUE_ONE, "1", "将int 1解释为boolean true（编译器bug的解决方法）", "格式化选项");
        addOption(ASCII_STRING_CHARACTERS, "0", "将字符串和字符字面量中的非ASCII字符编码为Unicode转义", "格式化选项");
        addOption(SYNTHETIC_NOT_SET, "0", "允许未设置的synthetic属性（编译器bug的解决方法）", "格式化选项");
        addOption(UNDEFINED_PARAM_TYPE_OBJECT, "1", "将无名类型视为java.lang.Object（编译器架构缺陷的解决方法）", "格式化选项");
        
        // 调试信息和变量名
        addOption(USE_DEBUG_VAR_NAMES, "1", "使用调试变量名", "调试选项");
        addOption(USE_METHOD_PARAMETERS, "1", "使用方法参数", "调试选项");
        
        // 异常和范围处理
        addOption(REMOVE_EMPTY_RANGES, "1", "移除空范围", "异常处理");
        addOption(FINALLY_DEINLINE, "1", "finally去内联", "异常处理");
        
        // 注解处理
        addOption(IDEA_NOT_NULL_ANNOTATION, "1", "IDEA @NotNull注解", "注解处理");
        
        // Lambda处理
        addOption(LAMBDA_TO_ANONYMOUS_CLASS, "0", "Lambda转匿名类", "Lambda处理");
        
        // 字节码映射
        addOption(BYTECODE_SOURCE_MAPPING, "0", "字节码源码映射", "映射选项");
        addOption(IGNORE_INVALID_BYTECODE, "0", "忽略无效字节码", "映射选项");
        addOption(VERIFY_ANONYMOUS_CLASSES, "0", "验证匿名类", "映射选项");
        
        // 输出控制
        addOption(INCLUDE_LINE_NUMBERS, "1", "包含行号", "输出控制");
        addOption(INCLUDE_METADATA, "1", "包含元数据", "输出控制");
        addOption(MAX_PROCESSING_METHOD, "0", "最大处理方法", "输出控制");
        addOption(NEW_LINE_SEPARATOR, "0", "新行分隔符", "输出控制");
        addOption(INDENT_STRING, "   ", "缩进字符串", "输出控制");
        addOption(PREFERRED_LINE_LENGTH, "160", "首选行长度", "输出控制");
        addOption(BANNER, "", "横幅", "输出控制");
        addOption(ERROR_MESSAGE, "Corrupted stack traces encountered!", "错误消息", "输出控制");
        
        // 重命名
        addOption(RENAME_ENTITIES, "0", "重命名实体", "重命名选项");
        
        // 核心缺失选项
        addOption(LOG_LEVEL, "INFO", "日志级别 (TRACE, INFO, WARN, ERROR)", "输出控制");
        addOption(USER_RENAMER_CLASS, "", "用户重命名器类全名", "重命名选项");
        
        // 外部依赖支持选项 (-e= 参数)
        addOption("e", "", "外部库文件路径 (多个路径用;分隔)", "外部依赖");
            
        // 外部依赖支持选项 (-e= 参数)
        addOption("e", "", "外部库文件路径 (多个路径用;分隔)", "外部依赖");
        
        // JAD兼容性 (基于官方README)
        addOption(INCLUDE_ENTIRE_CLASSPATH, "0", "在反编译时包含整个类路径", "JAD兼容");
        addOption(INLINE_SIMPLE_LAMBDA, "1", "内联简单lambda表达式", "JAD兼容");
        addOption(USE_RECORD_PATTERNS, "0", "在可能的地方使用record模式", "JAD兼容");
        addOption(USE_SWITCH_WITH_PATTERNS, "0", "在可能的地方使用带模式的switch", "JAD兼容");
        addOption(HIDE_UNNECESSARY_RECORD_CONSTRUCTOR, "1", "隐藏不必要的record构造函数和getter", "JAD兼容");
        addOption(CHECK_AUTO_CLOSEABLE, "1", "检查try-with-resources中的资源是否实际实现了AutoCloseable接口", "JAD兼容");
        addOption(JAD_VARIABLE_NAMES, "0", "用JAD风格的名称覆盖任何局部变量名", "JAD兼容");
        addOption(JAD_PARAMETER_NAMES, "0", "在JAD命名中包含参数名", "JAD兼容");
        
        // 性能选项
        addOption(THREADS, "0", "线程数", "性能选项");
        addOption(DUMP_ORIGINAL_LINES, "0", "转储原始行", "性能选项");
        addOption(DUMP_EXCEPTION_ON_ERROR, "1", "错误时转储异常", "性能选项");
        addOption(DECOMPILER_COMMENTS, "1", "反编译器注释", "性能选项");
        
        // 自定义扩展选项 (非官方但常用的)
        addOption("isl", "1", "内联简单lambda", "Lambda处理");
        addOption("crp", "0", "使用record模式", "现代特性");
        addOption("ucrc", "1", "隐藏不必要的record构造函数", "现代特性");
        addOption("cps", "0", "使用带模式的switch", "现代特性");
        addOption("cci", "1", "检查AutoCloseable", "注解处理");
        addOption("iec", "0", "包含整个类路径", "映射选项");
        addOption("jvn", "0", "覆盖局部变量名", "JAD兼容");
        addOption("jpr", "0", "包含参数名", "JAD兼容");
    }
    
    /**
     * 添加选项定义
     */
    private static void addOption(String id, String defaultValue, String description, String category) {
        OptionDefinition option = new OptionDefinition(id, defaultValue, description, category);
        OPTION_DEFINITIONS.add(option);
        DEFAULT_OPTIONS.put(id, defaultValue);
        OPTION_DESCRIPTIONS.put(id, description);
    }
    
    /**
     * 获取所有选项定义
     */
    public static List<OptionDefinition> getOptionDefinitions() {
        return new ArrayList<>(OPTION_DEFINITIONS);
    }
    
    /**
     * 按类别获取选项定义
     */
    public static Map<String, List<OptionDefinition>> getOptionsByCategory() {
        Map<String, List<OptionDefinition>> categorized = new HashMap<>();
        for (OptionDefinition option : OPTION_DEFINITIONS) {
            categorized.computeIfAbsent(option.getCategory(), k -> new ArrayList<>()).add(option);
        }
        return categorized;
    }
    
    /**
     * 获取特定类别的选项
     */
    public static List<OptionDefinition> getOptionsByCategory(String category) {
        return OPTION_DEFINITIONS.stream()
            .filter(option -> option.getCategory().equals(category))
            .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * 获取所有类别名称
     */
    public static Set<String> getAllCategories() {
        return OPTION_DEFINITIONS.stream()
            .map(OptionDefinition::getCategory)
            .collect(Collectors.toSet());
    }
    
    /**
     * 获取选项的默认值
     */
    public static String getOptionDefaultValue(String optionId) {
        return DEFAULT_OPTIONS.get(optionId);
    }
    
    /**
     * 验证选项值是否有效
     */
    public static boolean isValidOptionValue(String optionId, String value) {
        // 对于布尔选项，只接受0或1
        if (getOptionDefaultValue(optionId) != null) {
            return "0".equals(value) || "1".equals(value);
        }
        return true; // 其他类型的选项暂不验证
    }
    
    /**
     * 格式化选项显示名称
     */
    public static String formatOptionDisplayName(String optionId) {
        String description = getOptionDescription(optionId);
        return description != null ? description : optionId;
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
            String fileName = inputFile.getName().toLowerCase();
            if (fileName.endsWith(".class")) {
                return decompileSingleClass(inputFile, outputDir, options);
            } else if (fileName.endsWith(".jar") || fileName.endsWith(".zip")) {
                return decompileArchiveFile(inputFile, outputDir, options);
            } else {
                return new DecompileResult(false, "不支持的文件类型: " + fileName);
            }
        } catch (Exception e) {
            return new DecompileResult(false, "反编译失败: " + e.getMessage());
        }
    }
    
    /**
     * 反编译单个class文件
     */
    private static DecompileResult decompileSingleClass(File classFile, File outputDir, Map<String, String> options) {
        try {
            // 确保输出目录存在
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
            
            // 创建结果保存器
            SingleFileResultSaver resultSaver = new SingleFileResultSaver(outputDir);
            
            // 创建Fernflower实例
            Fernflower engine = new Fernflower(
                new FileBytecodeProvider(), 
                resultSaver, 
                convertOptions(options), 
                new BridgeLogger()
            );
            
            // 添加源文件并执行反编译
            engine.addSource(classFile);
            engine.decompileContext();
            engine.clearContext();
            
            return new DecompileResult(true, "反编译成功完成", classFile.getName(), outputDir.getAbsolutePath());
            
        } catch (Exception e) {
            return new DecompileResult(false, "反编译失败: " + e.getMessage(), classFile.getName(), outputDir.getAbsolutePath());
        }
    }
    
    /**
     * 反编译JAR/ZIP文件
     */
    private static DecompileResult decompileArchiveFile(File archiveFile, File outputDir, Map<String, String> options) {
        try {
            // 确保输出目录存在
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
            
            // 创建结果保存器
            ArchiveResultSaver resultSaver = new ArchiveResultSaver(outputDir, archiveFile.getName());
            
            // 创建Fernflower实例
            Fernflower engine = new Fernflower(
                new FileBytecodeProvider(), 
                resultSaver, 
                convertOptions(options), 
                new BridgeLogger()
            );
            
            // 添加源文件并执行反编译
            engine.addSource(archiveFile);
            engine.decompileContext();
            engine.clearContext();
            
            return new DecompileResult(true, 
                String.format("%s反编译成功: %d个文件", 
                    archiveFile.getName().toUpperCase().endsWith(".JAR") ? "JAR" : "ZIP",
                    resultSaver.getSuccessCount()), 
                archiveFile.getName(), 
                outputDir.getAbsolutePath());
            
        } catch (Exception e) {
            return new DecompileResult(false, "反编译失败: " + e.getMessage(), archiveFile.getName(), outputDir.getAbsolutePath());
        }
    }
    
    /**
     * 转换选项格式
     */
    private static Map<String, Object> convertOptions(Map<String, String> stringOptions) {
        Map<String, Object> objectOptions = new HashMap<>();
        for (Map.Entry<String, String> entry : stringOptions.entrySet()) {
            objectOptions.put(entry.getKey(), entry.getValue());
        }
        return objectOptions;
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
    
    /**
     * 验证文件输入的有效性
     */
    public static ValidationResult validateInputFiles(List<File> files) {
        if (files == null || files.isEmpty()) {
            return new ValidationResult(false, "未选择任何文件");
        }
        
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        for (File file : files) {
            if (!file.exists()) {
                errors.add("文件不存在: " + file.getAbsolutePath());
                continue;
            }
            
            if (!file.canRead()) {
                errors.add("文件无法读取: " + file.getAbsolutePath());
                continue;
            }
            
            String fileName = file.getName().toLowerCase();
            if (!(fileName.endsWith(".class") || fileName.endsWith(".jar") || fileName.endsWith(".zip"))) {
                warnings.add("文件类型可能不受支持: " + file.getName());
            }
        }
        
        if (!errors.isEmpty()) {
            return new ValidationResult(false, String.join("; ", errors));
        }
        
        String warningMsg = warnings.isEmpty() ? null : String.join("; ", warnings);
        return new ValidationResult(true, warningMsg);
    }
    
    /**
     * 验证输出目录
     */
    public static ValidationResult validateOutputDirectory(File outputDir) {
        if (outputDir == null) {
            return new ValidationResult(false, "输出目录不能为空");
        }
        
        if (outputDir.exists() && !outputDir.isDirectory()) {
            return new ValidationResult(false, "输出路径必须是目录");
        }
        
        if (!outputDir.exists()) {
            try {
                if (!outputDir.mkdirs()) {
                    return new ValidationResult(false, "无法创建输出目录");
                }
            } catch (SecurityException e) {
                return new ValidationResult(false, "没有权限创建输出目录");
            }
        }
        
        if (!outputDir.canWrite()) {
            return new ValidationResult(false, "输出目录不可写");
        }
        
        return new ValidationResult(true, null);
    }
    
    /**
     * 验证结果类
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        
        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
        
        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
        
        @Override
        public String toString() {
            return String.format("ValidationResult{valid=%s, message='%s'}", valid, message);
        }
    }
    
    // ==================== 内部工具类 ====================
    
    /**
     * 单文件结果保存器
     */
    private static class SingleFileResultSaver implements IResultSaver {
        private final File outputDir;
        private String className;
        
        public SingleFileResultSaver(File outputDir) {
            this.outputDir = outputDir;
        }
        
        @Override
        public void saveFolder(String path) {
            // 单文件模式不需要创建文件夹
        }
        
        @Override
        public void copyFile(String source, String path, String entryName) {
            // 单文件模式不复制文件
        }
        
        @Override
        public void saveClassFile(String path, String qualifiedName, String entryName, String content, int[] mapping) {
            try {
                className = qualifiedName.replace('.', '/') + ".java";
                File outputFile = new File(outputDir, className);
                
                // 确保父目录存在
                File parentDir = outputFile.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
                
                try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                    fos.write(content.getBytes("UTF-8"));
                }
            } catch (Exception e) {
                throw new RuntimeException("保存文件失败: " + e.getMessage(), e);
            }
        }
        
        @Override
        public void createArchive(String path, String archiveName, Manifest manifest) {
            // 单文件模式不需要创建归档
        }
        
        @Override
        public void saveDirEntry(String path, String archiveName, String entryName) {
            // 单文件模式不需要保存目录条目
        }
        
        @Override
        public void copyEntry(String source, String path, String archiveName, String entry) {
            // 单文件模式不需要复制条目
        }
        
        @Override
        public void saveClassEntry(String path, String archiveName, String qualifiedName, String entryName, String content) {
            saveClassFile(path, qualifiedName, entryName, content, null);
        }
        
        @Override
        public void closeArchive(String path, String archiveName) {
            // 单文件模式不需要关闭归档
        }
    }
    
    /**
     * 归档文件结果保存器
     */
    private static class ArchiveResultSaver implements IResultSaver {
        private final File outputDir;
        private final String archiveName;
        private int successCount = 0;
        
        public ArchiveResultSaver(File outputDir, String archiveName) {
            this.outputDir = outputDir;
            this.archiveName = archiveName;
        }
        
        @Override
        public void saveFolder(String path) {
            File dir = new File(outputDir, path);
            if (!(dir.mkdirs() || dir.isDirectory())) {
                throw new RuntimeException("Cannot create directory " + dir);
            }
        }
        
        @Override
        public void copyFile(String source, String path, String entryName) {
            try {
                File destDir = new File(outputDir, path);
                if (!destDir.exists()) {
                    destDir.mkdirs();
                }
                InterpreterUtil.copyFile(new File(source), new File(destDir, entryName));
            } catch (IOException ex) {
                throw new RuntimeException("Cannot copy file " + source, ex);
            }
        }
        
        @Override
        public void saveClassFile(String path, String qualifiedName, String entryName, String content, int[] mapping) {
            try {
                File file = new File(outputDir, path + "/" + entryName + ".java");
                File parent = file.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(content.getBytes("UTF-8"));
                }
                successCount++;
            } catch (Exception e) {
                throw new RuntimeException("保存文件失败: " + e.getMessage(), e);
            }
        }
        
        @Override
        public void createArchive(String path, String archiveName, Manifest manifest) {
            // 归档模式处理
        }
        
        @Override
        public void saveDirEntry(String path, String archiveName, String entryName) {
            saveFolder(path + "/" + entryName);
        }
        
        @Override
        public void copyEntry(String source, String path, String archiveName, String entry) {
            try {
                File destDir = new File(outputDir, path);
                if (!destDir.exists()) {
                    destDir.mkdirs();
                }
                InterpreterUtil.copyFile(new File(source), new File(destDir, entry));
            } catch (IOException ex) {
                throw new RuntimeException("Cannot copy file " + source, ex);
            }
        }
        
        @Override
        public void saveClassEntry(String path, String archiveName, String qualifiedName, String entryName, String content) {
            saveClassFile(path, qualifiedName, entryName, content, null);
        }
        
        @Override
        public void closeArchive(String path, String archiveName) {
            // 归档模式不需要特殊处理
        }
        
        public int getSuccessCount() {
            return successCount;
        }
    }
    
    /**
     * 字节码提供者实现
     */
    private static class FileBytecodeProvider implements IBytecodeProvider {
        @Override
        public byte[] getBytecode(String externalPath, String internalPath) throws IOException {
            File file = new File(externalPath, internalPath);
            if (internalPath.endsWith(".class")) {
                return InterpreterUtil.getBytes(file);
            } else {
                return InterpreterUtil.getBytes(new File(externalPath));
            }
        }
    }
    
    /**
     * 桥接日志记录器
     */
    private static class BridgeLogger extends IFernflowerLogger {
        @Override
        public void writeMessage(String message, Severity severity) {
            // 简单的日志记录
            System.out.println("[" + severity + "] " + message);
        }
        
        @Override
        public void writeMessage(String message, Severity severity, Throwable t) {
            writeMessage(message, severity);
            if (t != null) {
                t.printStackTrace();
            }
        }
    }
}