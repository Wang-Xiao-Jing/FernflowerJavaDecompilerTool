// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.xiaojin.fernflowerjavadecompilertool.api;

import org.jetbrains.java.decompiler.main.DecompilerContext;
import org.jetbrains.java.decompiler.main.Fernflower;
import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.main.extern.IFernflowerPreferences;
import org.jetbrains.java.decompiler.main.extern.IResultSaver;
import org.jetbrains.java.decompiler.util.InterpreterUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 简单的Fernflower反编译器封装类
 * 提供便捷的方法调用来进行Java字节码反编译
 * 
 * 使用示例：
 * <pre>
 * SimpleDecompiler decompiler = new SimpleDecompiler();
 * decompiler.decompileClassFile("/path/to/MyClass.class", "/output/dir/");
 * </pre>
 */
public class SimpleDecompiler {
    
    private final Map<String, Object> options;
    private final SimpleLogger logger;
    
    /**
     * 使用默认配置创建反编译器实例
     */
    public SimpleDecompiler() {
        this(new HashMap<>());
    }
    
    /**
     * 使用自定义配置创建反编译器实例
     * @param customOptions 自定义选项配置
     */
    public SimpleDecompiler(Map<String, Object> customOptions) {
        this.options = new HashMap<>(IFernflowerPreferences.DEFAULTS);
        if (customOptions != null) {
            this.options.putAll(customOptions);
        }
        this.logger = new SimpleLogger();
    }
    
    /**
     * 反编译单个class文件
     * @param classFilePath class文件路径
     * @param outputDirectory 输出目录
     * @return 反编译结果
     * @throws DecompileException 反编译过程中发生错误
     */
    public DecompileResult decompileClassFile(String classFilePath, String outputDirectory) 
            throws DecompileException {
        return decompileClassFile(new File(classFilePath), new File(outputDirectory));
    }
    
    /**
     * 反编译单个class文件
     * @param classFile class文件
     * @param outputDir 输出目录
     * @return 反编译结果
     * @throws DecompileException 反编译过程中发生错误
     */
    public DecompileResult decompileClassFile(File classFile, File outputDir) 
            throws DecompileException {
        validateInputs(classFile, outputDir);
        
        InternalResultSaver resultSaver = new InternalResultSaver();
        Fernflower engine = null;
        
        try {
            engine = new Fernflower(new FileBytecodeProvider(), resultSaver, options, logger);
            engine.addSource(classFile);
            
            engine.decompileContext();
            
            return new DecompileResult(resultSaver.getDecompiledContent(), true, null);
            
        } catch (Exception e) {
            throw new DecompileException("反编译失败: " + e.getMessage(), e);
        } finally {
            if (engine != null) {
                engine.clearContext();
            }
        }
    }
    
    /**
     * 反编译整个目录下的所有class文件
     * @param sourceDirectory 源目录
     * @param outputDirectory 输出目录
     * @return 反编译结果统计
     * @throws DecompileException 反编译过程中发生错误
     */
    public BatchDecompileResult decompileDirectory(String sourceDirectory, String outputDirectory) 
            throws DecompileException {
        return decompileDirectory(new File(sourceDirectory), new File(outputDirectory));
    }
    
    /**
     * 反编译整个目录下的所有class文件
     * @param sourceDir 源目录
     * @param outputDir 输出目录
     * @return 反编译结果统计
     * @throws DecompileException 反编译过程中发生错误
     */
    public BatchDecompileResult decompileDirectory(File sourceDir, File outputDir) 
            throws DecompileException {
        validateInputs(sourceDir, outputDir);
        
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            throw new DecompileException("源目录不存在或不是目录: " + sourceDir.getAbsolutePath());
        }
        
        DirectoryResultSaver resultSaver = new DirectoryResultSaver(outputDir);
        Fernflower engine = null;
        int successCount = 0;
        int totalCount = 0;
        
        try {
            engine = new Fernflower(new FileBytecodeProvider(), resultSaver, options, logger);
            engine.addSource(sourceDir);
            
            engine.decompileContext();
            
            successCount = resultSaver.getSuccessCount();
            totalCount = resultSaver.getTotalCount();
            
            return new BatchDecompileResult(successCount, totalCount, null);
            
        } catch (Exception e) {
            throw new DecompileException("批量反编译失败: " + e.getMessage(), e);
        } finally {
            if (engine != null) {
                engine.clearContext();
            }
        }
    }
    
    /**
     * 反编译JAR文件
     * @param jarFilePath JAR文件路径
     * @param outputDirectory 输出目录
     * @return 反编译结果统计
     * @throws DecompileException 反编译过程中发生错误
     */
    public BatchDecompileResult decompileJar(String jarFilePath, String outputDirectory) 
            throws DecompileException {
        return decompileJar(new File(jarFilePath), new File(outputDirectory));
    }
    
    /**
     * 反编译JAR文件
     * @param jarFile JAR文件
     * @param outputDir 输出目录
     * @return 反编译结果统计
     * @throws DecompileException 反编译过程中发生错误
     */
    public BatchDecompileResult decompileJar(File jarFile, File outputDir) 
            throws DecompileException {
        validateInputs(jarFile, outputDir);
        
        if (!jarFile.exists() || !jarFile.isFile()) {
            throw new DecompileException("JAR文件不存在或不是文件: " + jarFile.getAbsolutePath());
        }
        
        JarResultSaver resultSaver = new JarResultSaver(outputDir, jarFile.getName());
        Fernflower engine = null;
        int successCount = 0;
        int totalCount = 0;
        
        try {
            engine = new Fernflower(new FileBytecodeProvider(), resultSaver, options, logger);
            engine.addSource(jarFile);
            
            engine.decompileContext();
            
            successCount = resultSaver.getSuccessCount();
            totalCount = resultSaver.getTotalCount();
            
            return new BatchDecompileResult(successCount, totalCount, null);
            
        } catch (Exception e) {
            throw new DecompileException("JAR反编译失败: " + e.getMessage(), e);
        } finally {
            if (engine != null) {
                engine.clearContext();
            }
        }
    }
    
    /**
     * 获取当前配置选项
     * @return 配置选项映射
     */
    public Map<String, Object> getOptions() {
        return new HashMap<>(options);
    }
    
    /**
     * 设置配置选项
     * @param key 选项键
     * @param value 选项值
     */
    public void setOption(String key, Object value) {
        options.put(key, value);
    }
    
    /**
     * 获取日志级别
     * @return 当前日志级别
     */
    public IFernflowerLogger.Severity getLogLevel() {
        return logger.getSeverity();
    }
    
    /**
     * 设置日志级别
     * @param level 日志级别
     */
    public void setLogLevel(IFernflowerLogger.Severity level) {
        logger.setSeverity(level);
    }
    
    /**
     * 验证输入参数
     */
    private void validateInputs(File source, File output) throws DecompileException {
        if (source == null) {
            throw new DecompileException("源文件不能为null");
        }
        if (output == null) {
            throw new DecompileException("输出目录不能为null");
        }
        if (!source.exists()) {
            throw new DecompileException("源文件不存在: " + source.getAbsolutePath());
        }
    }
    
    /**
     * 单个文件反编译结果
     */
    public static class DecompileResult {
        private final String decompiledContent;
        private final boolean success;
        private final String errorMessage;
        
        public DecompileResult(String content, boolean success, String errorMessage) {
            this.decompiledContent = content;
            this.success = success;
            this.errorMessage = errorMessage;
        }
        
        public String getDecompiledContent() {
            return decompiledContent;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
    
    /**
     * 批量反编译结果
     */
    public static class BatchDecompileResult {
        private final int successCount;
        private final int totalCount;
        private final String errorMessage;
        
        public BatchDecompileResult(int successCount, int totalCount, String errorMessage) {
            this.successCount = successCount;
            this.totalCount = totalCount;
            this.errorMessage = errorMessage;
        }
        
        public int getSuccessCount() {
            return successCount;
        }
        
        public int getTotalCount() {
            return totalCount;
        }
        
        public int getFailureCount() {
            return totalCount - successCount;
        }
        
        public double getSuccessRate() {
            return totalCount > 0 ? (double) successCount / totalCount : 0.0;
        }
        
        public boolean isSuccess() {
            return errorMessage == null;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
    
    /**
     * 自定义异常类
     */
    public static class DecompileException extends Exception {
        public DecompileException(String message) {
            super(message);
        }
        
        public DecompileException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * 简单日志实现
     */
    private static class SimpleLogger extends IFernflowerLogger {
        private Severity severity = Severity.INFO;
        
        public Severity getSeverity() {
            return severity;
        }
        
        @Override
        public void writeMessage(String message, Severity severity) {
            if (accepts(severity)) {
                System.out.println(severity.prefix + message);
            }
        }
        
        @Override
        public void writeMessage(String message, Severity severity, Throwable t) {
            if (accepts(severity)) {
                System.err.println(severity.prefix + message);
                if (t != null) {
                    t.printStackTrace();
                }
            }
        }
    }
    
    /**
     * 文件字节码提供者
     */
    private static class FileBytecodeProvider implements IBytecodeProvider {
        @Override
        public byte[] getBytecode(String externalPath, String internalPath) throws IOException {
            File file = new File(externalPath);
            if (internalPath == null) {
                return InterpreterUtil.getBytes(file);
            } else {
                try (ZipFile archive = new ZipFile(file)) {
                    ZipEntry entry = archive.getEntry(internalPath);
                    if (entry == null) {
                        throw new IOException("Entry not found: " + internalPath);
                    }
                    return InterpreterUtil.getBytes(archive, entry);
                }
            }
        }
    }
    
    /**
     * 内部结果保存器（用于单文件反编译）
     */
    private static class InternalResultSaver implements IResultSaver {
        private String decompiledContent;
        
        @Override
        public void saveFolder(String path) {
            // 不需要创建文件夹
        }
        
        @Override
        public void copyFile(String source, String path, String entryName) {
            // 不需要复制文件
        }
        
        @Override
        public void saveClassFile(String path, String qualifiedName, String entryName, String content, int[] mapping) {
            this.decompiledContent = content;
        }
        
        @Override
        public void createArchive(String path, String archiveName, Manifest manifest) {
            // 不需要创建归档
        }
        
        @Override
        public void saveDirEntry(String path, String archiveName, String entryName) {
            // 不需要保存目录条目
        }
        
        @Override
        public void copyEntry(String source, String path, String archiveName, String entryName) {
            // 不需要复制条目
        }
        
        @Override
        public void saveClassEntry(String path, String archiveName, String qualifiedName, String entryName, String content) {
            // 不需要保存类条目
        }
        
        @Override
        public void closeArchive(String path, String archiveName) {
            // 不需要关闭归档
        }
        
        public String getDecompiledContent() {
            return decompiledContent;
        }
    }
    
    /**
     * 目录结果保存器（用于目录批量反编译）
     */
    private static class DirectoryResultSaver implements IResultSaver {
        private final File outputDir;
        private int successCount = 0;
        private int totalCount = 0;
        
        public DirectoryResultSaver(File outputDir) {
            this.outputDir = outputDir;
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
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
                DecompilerContext.getLogger().writeMessage("Cannot copy " + source + " to " + entryName, ex);
            }
        }
        
        @Override
        public void saveClassFile(String path, String qualifiedName, String entryName, String content, int[] mapping) {
            totalCount++;
            try {
                File destDir = new File(outputDir, path);
                if (!destDir.exists()) {
                    destDir.mkdirs();
                }
                File file = new File(destDir, entryName);
                try (Writer out = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                    out.write(content);
                    successCount++;
                }
            } catch (IOException ex) {
                DecompilerContext.getLogger().writeMessage("Cannot write class file " + entryName, ex);
            }
        }
        
        @Override
        public void createArchive(String path, String archiveName, Manifest manifest) {
            // 目录模式不需要创建归档
        }
        
        @Override
        public void saveDirEntry(String path, String archiveName, String entryName) {
            // 目录模式不需要保存目录条目
        }
        
        @Override
        public void copyEntry(String source, String path, String archiveName, String entryName) {
            // 目录模式不需要复制条目
        }
        
        @Override
        public void saveClassEntry(String path, String archiveName, String qualifiedName, String entryName, String content) {
            // 目录模式不需要保存类条目
        }
        
        @Override
        public void closeArchive(String path, String archiveName) {
            // 目录模式不需要关闭归档
        }
        
        public int getSuccessCount() {
            return successCount;
        }
        
        public int getTotalCount() {
            return totalCount;
        }
    }
    
    /**
     * JAR结果保存器（用于JAR文件反编译）
     */
    private static class JarResultSaver implements IResultSaver {
        private final File outputDir;
        private final String outputJarName;
        private ZipOutputStream zipStream;
        private int successCount = 0;
        private int totalCount = 0;
        
        public JarResultSaver(File outputDir, String originalJarName) {
            this.outputDir = outputDir;
            this.outputJarName = originalJarName.replace(".jar", "-decompiled.jar");
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
        }
        
        @Override
        public void saveFolder(String path) {
            // JAR模式不需要创建文件夹
        }
        
        @Override
        public void copyFile(String source, String path, String entryName) {
            // JAR模式不需要复制文件
        }
        
        @Override
        public void saveClassFile(String path, String qualifiedName, String entryName, String content, int[] mapping) {
            totalCount++;
            try {
                if (zipStream == null) {
                    File outputFile = new File(outputDir, outputJarName);
                    zipStream = new ZipOutputStream(new FileOutputStream(outputFile));
                }
                
                ZipEntry entry = new ZipEntry(entryName);
                zipStream.putNextEntry(entry);
                zipStream.write(content.getBytes(StandardCharsets.UTF_8));
                zipStream.closeEntry();
                successCount++;
                
            } catch (IOException ex) {
                DecompilerContext.getLogger().writeMessage("Cannot write class entry " + entryName, ex);
            }
        }
        
        @Override
        public void createArchive(String path, String archiveName, Manifest manifest) {
            // 已在saveClassFile中处理
        }
        
        @Override
        public void saveDirEntry(String path, String archiveName, String entryName) {
            try {
                if (zipStream == null) {
                    File outputFile = new File(outputDir, outputJarName);
                    zipStream = new ZipOutputStream(new FileOutputStream(outputFile));
                }
                ZipEntry entry = new ZipEntry(entryName);
                zipStream.putNextEntry(entry);
                zipStream.closeEntry();
            } catch (IOException ex) {
                DecompilerContext.getLogger().writeMessage("Cannot create directory entry " + entryName, ex);
            }
        }
        
        @Override
        public void copyEntry(String source, String path, String archiveName, String entryName) {
            // JAR模式不需要复制条目
        }
        
        @Override
        public void saveClassEntry(String path, String archiveName, String qualifiedName, String entryName, String content) {
            saveClassFile(path, qualifiedName, entryName, content, null);
        }
        
        @Override
        public void closeArchive(String path, String archiveName) {
            if (zipStream != null) {
                try {
                    zipStream.close();
                } catch (IOException ex) {
                    DecompilerContext.getLogger().writeMessage("Cannot close archive", IFernflowerLogger.Severity.WARN);
                }
            }
        }
        
        public int getSuccessCount() {
            return successCount;
        }
        
        public int getTotalCount() {
            return totalCount;
        }
    }
}