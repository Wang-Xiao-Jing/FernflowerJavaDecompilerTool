package com.xiaojin.fernflowerjavadecompilertool.model;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 文件选择模型类
 * 负责管理选中的文件列表及其相关操作
 */
public class FileSelectionModel {
    
    private final List<File> selectedFiles;
    private final List<File> libraryFiles;
    
    public FileSelectionModel() {
        this.selectedFiles = new ArrayList<>();
        this.libraryFiles = new ArrayList<>();
    }
    
    // ========== 主文件管理 ==========
    
    /**
     * 添加文件到选中列表
     */
    public void addFile(File file) {
        if (file != null && !selectedFiles.contains(file)) {
            selectedFiles.add(file);
        }
    }
    
    /**
     * 批量添加文件
     */
    public void addFiles(List<File> files) {
        if (files != null) {
            for (File file : files) {
                addFile(file);
            }
        }
    }
    
    /**
     * 移除指定文件
     */
    public boolean removeFile(File file) {
        return selectedFiles.remove(file);
    }
    
    /**
     * 移除指定索引的文件
     */
    public File removeFileAt(int index) {
        if (index >= 0 && index < selectedFiles.size()) {
            return selectedFiles.remove(index);
        }
        return null;
    }
    
    /**
     * 清空所有选中文件
     */
    public void clearFiles() {
        selectedFiles.clear();
    }
    
    /**
     * 获取选中文件列表
     */
    public List<File> getSelectedFiles() {
        return new ArrayList<>(selectedFiles);
    }
    
    /**
     * 获取选中文件数量
     */
    public int getFileCount() {
        return selectedFiles.size();
    }
    
    /**
     * 检查是否有选中文件
     */
    public boolean hasFiles() {
        return !selectedFiles.isEmpty();
    }
    
    /**
     * 获取指定索引的文件
     */
    public File getFileAt(int index) {
        if (index >= 0 && index < selectedFiles.size()) {
            return selectedFiles.get(index);
        }
        return null;
    }
    
    // ========== 库文件管理 ==========
    
    /**
     * 添加库文件
     */
    public void addLibraryFile(File file) {
        if (file != null && !libraryFiles.contains(file)) {
            libraryFiles.add(file);
        }
    }
    
    /**
     * 批量添加库文件
     */
    public void addLibraryFiles(List<File> files) {
        if (files != null) {
            for (File file : files) {
                addLibraryFile(file);
            }
        }
    }
    
    /**
     * 移除库文件
     */
    public boolean removeLibraryFile(File file) {
        return libraryFiles.remove(file);
    }
    
    /**
     * 移除指定索引的库文件
     */
    public File removeLibraryFileAt(int index) {
        if (index >= 0 && index < libraryFiles.size()) {
            return libraryFiles.remove(index);
        }
        return null;
    }
    
    /**
     * 清空库文件列表
     */
    public void clearLibraryFiles() {
        libraryFiles.clear();
    }
    
    /**
     * 获取库文件列表
     */
    public List<File> getLibraryFiles() {
        return new ArrayList<>(libraryFiles);
    }
    
    /**
     * 获取库文件数量
     */
    public int getLibraryFileCount() {
        return libraryFiles.size();
    }
    
    /**
     * 检查是否有库文件
     */
    public boolean hasLibraryFiles() {
        return !libraryFiles.isEmpty();
    }
    
    // ========== 排序功能 ==========
    
    /**
     * 按文件名排序（升序）
     */
    public void sortByNameAscending() {
        Collections.sort(selectedFiles, Comparator.comparing(File::getName));
    }
    
    /**
     * 按文件名排序（降序）
     */
    public void sortByNameDescending() {
        Collections.sort(selectedFiles, Comparator.comparing(File::getName).reversed());
    }
    
    /**
     * 按文件大小排序（升序）
     */
    public void sortBySizeAscending() {
        Collections.sort(selectedFiles, Comparator.comparing(File::length));
    }
    
    /**
     * 按文件大小排序（降序）
     */
    public void sortBySizeDescending() {
        Collections.sort(selectedFiles, Comparator.comparing(File::length).reversed());
    }
    
    /**
     * 按修改时间排序（升序）
     */
    public void sortByDateAscending() {
        Collections.sort(selectedFiles, Comparator.comparing(File::lastModified));
    }
    
    /**
     * 按修改时间排序（降序）
     */
    public void sortByDateDescending() {
        Collections.sort(selectedFiles, Comparator.comparing(File::lastModified).reversed());
    }
    
    // ========== 工具方法 ==========
    
    /**
     * 检查文件是否为有效的Java相关文件
     */
    public static boolean isValidJavaFile(File file) {
        if (file == null || !file.exists() || !file.canRead()) {
            return false;
        }
        
        String name = file.getName().toLowerCase();
        return name.endsWith(".class") || name.endsWith(".jar") || name.endsWith(".zip");
    }
    
    /**
     * 检查文件是否为有效的库文件
     */
    public static boolean isValidLibraryFile(File file) {
        if (file == null || !file.exists() || !file.canRead()) {
            return false;
        }
        
        String name = file.getName().toLowerCase();
        return name.endsWith(".jar") || name.endsWith(".zip") || name.endsWith(".class");
    }
    
    /**
     * 获取文件类型描述
     */
    public static String getFileTypeDescription(File file) {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".class")) {
            return "Java字节码文件";
        } else if (name.endsWith(".jar")) {
            return "Java归档文件(JAR)";
        } else if (name.endsWith(".zip")) {
            return "ZIP压缩文件";
        } else {
            return "未知文件类型";
        }
    }
    
    /**
     * 格式化文件大小
     */
    public static String formatFileSize(long size) {
        if (size < 1024) return size + " 字节";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        return String.format("%.2f MB", size / (1024.0 * 1024.0));
    }
}