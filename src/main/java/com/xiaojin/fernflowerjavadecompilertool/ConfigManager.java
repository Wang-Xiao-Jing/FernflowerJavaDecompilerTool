package com.xiaojin.fernflowerjavadecompilertool;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * 统一配置管理器
 * 负责处理所有配置的保存、加载和重置功能
 */
public class ConfigManager {
    
    // 配置文件路径
    private static final String PATHS_CONFIG_FILE = "paths_config.properties";
    private static final String OPTIONS_CONFIG_FILE = "options_config.properties";
    private static final String LIBRARIES_CONFIG_FILE = "libraries_config.properties";
    private static final String RECENT_FILES_FILE = "recent_files.txt";
    
    // 默认配置值
    private static final String DEFAULT_INPUT_PATH = System.getProperty("user.home");
    private static final String DEFAULT_OUTPUT_PATH = System.getProperty("user.home");
    private static final String DEFAULT_LOG_LEVEL = "INFO";
    
    // 配置数据缓存
    private Map<String, String> pathConfig;
    private Map<String, String> optionConfig;
    private List<String> libraryFiles;
    private List<String> recentFiles;
    
    public ConfigManager() {
        pathConfig = new HashMap<>();
        optionConfig = new HashMap<>();
        libraryFiles = new ArrayList<>();
        recentFiles = new ArrayList<>();
        loadAllConfig();
    }
    
    /**
     * 加载所有配置
     */
    public void loadAllConfig() {
        System.out.println("开始加载所有配置...");
        loadPaths();
        loadOptions();
        loadLibraryFiles();
        loadRecentFiles();
        System.out.println("配置加载完成");
    }
    
    /**
     * 保存所有配置
     */
    public void saveAllConfig() {
        System.out.println("开始保存所有配置...");
        savePaths();
        saveOptions();
        saveLibraryFiles();
        saveRecentFiles();
        System.out.println("配置保存完成");
    }
    
    // ==================== 路径配置管理 ====================
    
    /**
     * 加载路径配置
     */
    private void loadPaths() {
        try {
            Properties props = new Properties();
            File configFile = new File(PATHS_CONFIG_FILE);
            
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
                
                pathConfig.put("lastInputPath", 
                    props.getProperty("lastInputPath", DEFAULT_INPUT_PATH));
                pathConfig.put("lastOutputPath", 
                    props.getProperty("lastOutputPath", DEFAULT_OUTPUT_PATH));
            } else {
                // 使用默认值
                pathConfig.put("lastInputPath", DEFAULT_INPUT_PATH);
                pathConfig.put("lastOutputPath", DEFAULT_OUTPUT_PATH);
            }
        } catch (Exception e) {
            System.err.println("加载路径配置失败: " + e.getMessage());
            // 使用默认值
            pathConfig.put("lastInputPath", DEFAULT_INPUT_PATH);
            pathConfig.put("lastOutputPath", DEFAULT_OUTPUT_PATH);
        }
    }
    
    /**
     * 保存路径配置
     */
    private void savePaths() {
        try {
            Properties props = new Properties();
            props.setProperty("lastInputPath", pathConfig.getOrDefault("lastInputPath", DEFAULT_INPUT_PATH));
            props.setProperty("lastOutputPath", pathConfig.getOrDefault("lastOutputPath", DEFAULT_OUTPUT_PATH));
            
            try (FileOutputStream fos = new FileOutputStream(PATHS_CONFIG_FILE)) {
                props.store(fos, "Fernflower Decompiler Paths Configuration");
            }
        } catch (Exception e) {
            System.err.println("保存路径配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取输入路径
     */
    public String getLastInputPath() {
        return pathConfig.get("lastInputPath");
    }
    
    /**
     * 设置输入路径
     */
    public void setLastInputPath(String path) {
        pathConfig.put("lastInputPath", path);
    }
    
    /**
     * 获取输出路径
     */
    public String getLastOutputPath() {
        return pathConfig.get("lastOutputPath");
    }
    
    /**
     * 设置输出路径
     */
    public void setLastOutputPath(String path) {
        pathConfig.put("lastOutputPath", path);
    }
    
    // ==================== 选项配置管理 ====================
    
    /**
     * 加载选项配置
     */
    private void loadOptions() {
        try {
            Properties props = new Properties();
            File configFile = new File(OPTIONS_CONFIG_FILE);
            
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
                
                // 加载所有选项配置
                for (Object key : props.keySet()) {
                    String optionKey = (String) key;
                    optionConfig.put(optionKey, props.getProperty(optionKey));
                }
            } else {
                // 使用默认选项配置
                loadDefaultOptions();
            }
        } catch (Exception e) {
            System.err.println("加载选项配置失败: " + e.getMessage());
            loadDefaultOptions();
        }
    }
    
    /**
     * 保存选项配置
     */
    private void saveOptions() {
        try {
            Properties props = new Properties();
            
            // 保存所有选项配置
            for (Map.Entry<String, String> entry : optionConfig.entrySet()) {
                props.setProperty(entry.getKey(), entry.getValue());
            }
            
            try (FileOutputStream fos = new FileOutputStream(OPTIONS_CONFIG_FILE)) {
                props.store(fos, "Fernflower Decompiler Options Configuration");
            }
        } catch (Exception e) {
            System.err.println("保存选项配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载默认选项配置
     */
    private void loadDefaultOptions() {
        optionConfig.clear();
        
        // 基础选项
        optionConfig.put("rbr", "1");  // 隐藏桥接方法
        optionConfig.put("rsy", "0");  // 隐藏合成属性和方法
        optionConfig.put("din", "1");  // 反混淆标识符名称
        optionConfig.put("dc4", "1");  // 反混淆Java 1.4属性名称
        optionConfig.put("das", "1");  // 反混淆断言
        optionConfig.put("hes", "1");  // 隐藏空异常范围
        optionConfig.put("hdc", "1");  // 隐藏空异常范围调试信息
        optionConfig.put("dgs", "0");  // 解码泛型签名
        optionConfig.put("ner", "1");  // 假设返回值不为空
        optionConfig.put("den", "1");  // 反混淆枚举
        optionConfig.put("rgn", "1");  // 删除泛型
        optionConfig.put("lit", "0");  // 输出数字文字
        optionConfig.put("asc", "0");  // 允许异常传播
        optionConfig.put("bto", "1");  // 解释同步块
        optionConfig.put("nns", "0");  // 允许非标准类名称
        optionConfig.put("uto", "1");  // 重新使用变量声明
        optionConfig.put("udv", "1");  // 移除未使用的变量定义
        optionConfig.put("rer", "1");  // 移除空返回
        optionConfig.put("fdi", "1");  // 反混淆字段名称
        optionConfig.put("ren", "1");  // 重命名ambiguous(模糊的)类和字段
        optionConfig.put("inn", "1");  // 检查实例of
        optionConfig.put("lac", "0");  // 将lambda表达式转换为匿名类
        optionConfig.put("mpm", "0");  // 最大处理方法数
        optionConfig.put("mpl", "0");  // 最大处理局部变量数
        
        // 格式化选项
        optionConfig.put("ind", "   ");  // 缩进字符串
        optionConfig.put("ban", "0");   // 匿名类名称
        optionConfig.put("bsm", "0");   // lambda表达式名称
        optionConfig.put("iec", "0");   // 允许导入错误
        
        // 调试选项
        optionConfig.put("log", DEFAULT_LOG_LEVEL);  // 日志级别
        optionConfig.put("nls", "0");   // 不允许本地符号表
        optionConfig.put("ncs", "0");   // 不允许常量池
        
        // 现代特性
        optionConfig.put("jrt", "0");   // Java运行时模块
        optionConfig.put("lac", "0");   // Lambda转匿名类
        
        // 输出控制
        optionConfig.put("ump", "0");   // 使用模块路径
        optionConfig.put("rei", "0");   // 重抛异常信息
        optionConfig.put("rer", "1");   // 移除空返回语句
        optionConfig.put("fdi", "1");   // 反混淆字段名称
        optionConfig.put("asc", "0");   // 允许异常传播
        
        // 重命名选项
        optionConfig.put("urc", "");    // 用户重命名器类
        optionConfig.put("ren", "1");   // 重命名ambiguous类和字段
        optionConfig.put("inn", "1");   // 检查instanceof
        optionConfig.put("lac", "0");   // Lambda转匿名类
    }
    
    /**
     * 获取选项配置
     */
    public Map<String, String> getOptionConfig() {
        return new HashMap<>(optionConfig);
    }
    
    /**
     * 设置选项配置
     */
    public void setOptionConfig(Map<String, String> options) {
        this.optionConfig.clear();
        this.optionConfig.putAll(options);
    }
    
    /**
     * 获取特定选项值
     */
    public String getOptionValue(String optionKey, String defaultValue) {
        return optionConfig.getOrDefault(optionKey, defaultValue);
    }
    
    /**
     * 设置特定选项值
     */
    public void setOptionValue(String optionKey, String value) {
        optionConfig.put(optionKey, value);
    }
    
    // ==================== 库文件配置管理 ====================
    
    /**
     * 加载库文件配置
     */
    private void loadLibraryFiles() {
        libraryFiles.clear(); // 清空现有列表
        try {
            Properties props = new Properties();
            File configFile = new File(LIBRARIES_CONFIG_FILE);
            
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
                
                String libPaths = props.getProperty("libraryPaths", "");
                if (!libPaths.isEmpty()) {
                    String[] paths = libPaths.split(";");
                    for (String path : paths) {
                        if (!path.trim().isEmpty()) {
                            libraryFiles.add(path.trim());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("加载库文件配置失败: " + e.getMessage());
            libraryFiles.clear();
        }
    }
    
    /**
     * 保存库文件配置
     */
    private void saveLibraryFiles() {
        try {
            Properties props = new Properties();
            
            if (!libraryFiles.isEmpty()) {
                String libPaths = String.join(";", libraryFiles);
                props.setProperty("libraryPaths", libPaths);
            }
            
            try (FileOutputStream fos = new FileOutputStream(LIBRARIES_CONFIG_FILE)) {
                props.store(fos, "Fernflower Decompiler Libraries Configuration");
            }
        } catch (Exception e) {
            System.err.println("保存库文件配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取库文件列表
     */
    public List<String> getLibraryFiles() {
        return new ArrayList<>(libraryFiles);
    }
    
    /**
     * 设置库文件列表
     */
    public void setLibraryFiles(List<String> files) {
        this.libraryFiles.clear();
        this.libraryFiles.addAll(files);
    }
    
    /**
     * 添加库文件
     */
    public void addLibraryFile(String filePath) {
        if (!libraryFiles.contains(filePath)) {
            libraryFiles.add(filePath);
        }
    }
    
    /**
     * 移除库文件
     */
    public void removeLibraryFile(String filePath) {
        libraryFiles.remove(filePath);
    }
    
    /**
     * 清空库文件列表
     */
    public void clearLibraryFiles() {
        libraryFiles.clear();
    }
    
    // ==================== 最近文件管理 ====================
    
    /**
     * 加载最近文件列表
     */
    private void loadRecentFiles() {
        recentFiles.clear(); // 清空现有列表
        try {
            File configFile = new File(RECENT_FILES_FILE);
            if (configFile.exists()) {
                java.util.Scanner scanner = new java.util.Scanner(configFile);
                while (scanner.hasNextLine() && recentFiles.size() < 10) {
                    String line = scanner.nextLine().trim();
                    if (!line.isEmpty()) {
                        recentFiles.add(line);
                    }
                }
                scanner.close();
            }
        } catch (Exception e) {
            System.err.println("加载最近文件配置失败: " + e.getMessage());
            recentFiles.clear();
        }
    }
    
    /**
     * 保存最近文件列表
     */
    private void saveRecentFiles() {
        try {
            java.io.PrintWriter writer = new java.io.PrintWriter(RECENT_FILES_FILE);
            for (String filePath : recentFiles) {
                writer.println(filePath);
            }
            writer.close();
        } catch (Exception e) {
            System.err.println("保存最近文件配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取最近文件列表
     */
    public List<String> getRecentFiles() {
        return new ArrayList<>(recentFiles);
    }
    
    /**
     * 添加到最近文件列表
     */
    public void addToRecentFiles(String filePath) {
        recentFiles.remove(filePath);
        recentFiles.add(0, filePath);
        if (recentFiles.size() > 10) {
            recentFiles.remove(10);
        }
    }
    
    /**
     * 清空最近文件列表
     */
    public void clearRecentFiles() {
        recentFiles.clear();
    }
    
    // ==================== 配置重置功能 ====================
    
    /**
     * 重置所有配置到默认值
     */
    public void resetAllConfig() {
        resetPaths();
        resetOptions();
        resetLibraryFiles();
        resetRecentFiles();
        saveAllConfig();
    }
    
    /**
     * 重置路径配置
     */
    public void resetPaths() {
        pathConfig.clear();
        pathConfig.put("lastInputPath", DEFAULT_INPUT_PATH);
        pathConfig.put("lastOutputPath", DEFAULT_OUTPUT_PATH);
    }
    
    /**
     * 重置选项配置
     */
    public void resetOptions() {
        loadDefaultOptions();
    }
    
    /**
     * 重置库文件配置
     */
    public void resetLibraryFiles() {
        libraryFiles.clear();
    }
    
    /**
     * 重置最近文件配置
     */
    public void resetRecentFiles() {
        recentFiles.clear();
    }
    
    /**
     * 检查配置文件是否存在
     */
    public boolean isConfigExists() {
        return new File(PATHS_CONFIG_FILE).exists() ||
               new File(OPTIONS_CONFIG_FILE).exists() ||
               new File(LIBRARIES_CONFIG_FILE).exists() ||
               new File(RECENT_FILES_FILE).exists();
    }
    
    /**
     * 删除所有配置文件
     */
    public void deleteAllConfigFiles() {
        try {
            deleteFileIfExists(PATHS_CONFIG_FILE);
            deleteFileIfExists(OPTIONS_CONFIG_FILE);
            deleteFileIfExists(LIBRARIES_CONFIG_FILE);
            deleteFileIfExists(RECENT_FILES_FILE);
            
            // 重置内存中的配置
            resetAllConfig();
        } catch (Exception e) {
            System.err.println("删除配置文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除指定文件（如果存在）
     */
    private void deleteFileIfExists(String fileName) {
        try {
            // 首先尝试在当前目录删除
            File file = new File(fileName);
            if (file.exists()) {
                if (file.delete()) {
                    System.out.println("成功删除文件: " + fileName);
                } else {
                    System.err.println("删除文件失败: " + fileName);
                }
                return;
            }
            
            // 如果在当前目录找不到，尝试在系统属性指定的目录中查找
            String userDir = System.getProperty("user.dir");
            if (userDir != null && !userDir.isEmpty()) {
                File fileInUserDir = new File(userDir, fileName);
                if (fileInUserDir.exists()) {
                    if (fileInUserDir.delete()) {
                        System.out.println("成功删除文件: " + fileInUserDir.getAbsolutePath());
                    } else {
                        System.err.println("删除文件失败: " + fileInUserDir.getAbsolutePath());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("删除文件失败 " + fileName + ": " + e.getMessage());
        }
    }
}