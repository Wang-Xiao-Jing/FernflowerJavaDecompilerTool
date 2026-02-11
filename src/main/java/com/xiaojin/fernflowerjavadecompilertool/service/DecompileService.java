package com.xiaojin.fernflowerjavadecompilertool.service;

import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge;
import com.xiaojin.fernflowerjavadecompilertool.model.FileSelectionModel;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * 反编译服务类
 * 负责处理反编译相关的业务逻辑
 */
public class DecompileService {
    
    private final FileSelectionModel fileModel;
    
    public DecompileService(FileSelectionModel fileModel) {
        this.fileModel = fileModel;
    }
    
    /**
     * 执行反编译操作
     * @param outputDir 输出目录
     * @param options 反编译选项
     * @param progressCallback 进度回调
     * @param resultCallback 结果回调
     */
    public void decompile(File outputDir, 
                         Map<String, String> options,
                         Consumer<Double> progressCallback,
                         Consumer<SimpleDecompilerBridge.BatchDecompileResult> resultCallback) {
        
        CompletableFuture.supplyAsync(() -> {
            List<File> files = fileModel.getSelectedFiles();
            
            // 执行批量反编译
            SimpleDecompilerBridge.BatchDecompileResult result = 
                SimpleDecompilerBridge.batchDecompile(files, outputDir, options);
            
            // 模拟进度更新
            for (int i = 0; i <= 100; i += 10) {
                try {
                    Thread.sleep(50);
                    if (progressCallback != null) {
                        progressCallback.accept(i / 100.0);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            
            return result;
        }).thenAccept(resultCallback);
    }
    
    /**
     * 验证反编译前置条件
     * @return 验证结果
     */
    public ValidationResult validateDecompilePreconditions(File outputDir) {
        // 验证选中文件
        SimpleDecompilerBridge.ValidationResult fileValidation = 
            SimpleDecompilerBridge.validateInputFiles(fileModel.getSelectedFiles());
        
        if (!fileValidation.isValid()) {
            return new ValidationResult(false, "文件验证失败: " + fileValidation.getMessage());
        }
        
        // 验证输出目录
        SimpleDecompilerBridge.ValidationResult dirValidation = 
            SimpleDecompilerBridge.validateOutputDirectory(outputDir);
        
        if (!dirValidation.isValid()) {
            return new ValidationResult(false, "输出目录验证失败: " + dirValidation.getMessage());
        }
        
        return new ValidationResult(true, "验证通过");
    }
    
    /**
     * 预览选中文件信息
     * @return 文件预览信息
     */
    public String previewSelectedFiles() {
        StringBuilder preview = new StringBuilder();
        List<File> files = fileModel.getSelectedFiles();
        
        if (files.isEmpty()) {
            return "未选择任何文件";
        }
        
        preview.append("选中文件预览:\n");
        preview.append("=".repeat(40)).append("\n");
        preview.append(String.format("总文件数: %d\n\n", files.size()));
        
        for (int i = 0; i < files.size(); i++) {
            File file = files.get(i);
            preview.append(String.format("[%d] %s\n", i + 1, file.getName()));
            preview.append(String.format("    类型: %s\n", FileSelectionModel.getFileTypeDescription(file)));
            preview.append(String.format("    大小: %s\n", FileSelectionModel.formatFileSize(file.length())));
            preview.append(String.format("    路径: %s\n", file.getAbsolutePath()));
            preview.append("\n");
        }
        
        preview.append("=".repeat(40));
        return preview.toString();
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
    }
}