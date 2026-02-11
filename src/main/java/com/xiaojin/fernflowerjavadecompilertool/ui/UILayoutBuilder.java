package com.xiaojin.fernflowerjavadecompilertool.ui;

import com.xiaojin.fernflowerjavadecompilertool.DecompilerLogger;
import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;

/**
 * UI布局构建器
 * 负责创建和组织界面的各种组件和布局
 */
public class UILayoutBuilder {
    
    private final DecompilerLogger decompilerLogger;
    private ComboBox<String> logLevelComboBox;
    
    public UILayoutBuilder(DecompilerLogger decompilerLogger) {
        this.decompilerLogger = decompilerLogger;
    }
    
    /**
     * 创建主布局
     */
    public VBox createMainLayout(Label titleLabel, HBox topButtonBox, SplitPane mainSplitPane, HBox statusBox) {
        VBox mainLayout = new VBox();
        mainLayout.setPadding(new Insets(10));
        mainLayout.setSpacing(8);
        
        mainLayout.getChildren().addAll(
            titleLabel,
            topButtonBox,
            mainSplitPane,
            statusBox
        );
        
        VBox.setVgrow(mainSplitPane, Priority.ALWAYS);
        return mainLayout;
    }
    
    /**
     * 创建标题标签
     */
    public Label createTitleLabel() {
        Label titleLabel = new Label("Fernflower Java反编译工具");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c5aa0;");
        return titleLabel;
    }
    
    /**
     * 创建状态栏
     */
    public HBox createStatusBar(Label statusLabel, ProgressBar progressBar) {
        HBox statusBox = new HBox(10, statusLabel, progressBar);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        statusBox.setPadding(new Insets(5));
        return statusBox;
    }
    
    /**
     * 创建左侧面板
     */
    public VBox createLeftPanel(VBox fileSelectionBox, VBox librarySelectionBox, VBox optionsBox) {
        VBox leftPanel = new VBox(12);
        leftPanel.setPadding(new Insets(8));
        
        leftPanel.getChildren().addAll(fileSelectionBox, librarySelectionBox, optionsBox);
        VBox.setVgrow(optionsBox, Priority.ALWAYS);
        return leftPanel;
    }
    
    /**
     * 创建右侧面板分割区域
     */
    public SplitPane createRightSplitPane(VBox outputBox, VBox resultBox, VBox logControlBox) {
        SplitPane rightSplitPane = new SplitPane();
        rightSplitPane.setOrientation(javafx.geometry.Orientation.VERTICAL);
        rightSplitPane.setDividerPositions(0.15, 0.75);
        
        rightSplitPane.getItems().addAll(outputBox, resultBox, logControlBox);
        SplitPane.setResizableWithParent(logControlBox, Boolean.TRUE);
        return rightSplitPane;
    }
    
    /**
     * 创建主分割面板
     */
    public SplitPane createMainSplitPane(VBox leftPanel, SplitPane rightSplitPane) {
        SplitPane mainSplitPane = new SplitPane();
        mainSplitPane.setDividerPositions(0.35);
        mainSplitPane.getItems().addAll(leftPanel, rightSplitPane);
        return mainSplitPane;
    }
    
    /**
     * 创建文件选择区域
     */
    public VBox createFileSelectionSection(ListView<String> fileList, Runnable selectFilesAction, 
                                         Runnable selectFolderAction, Runnable removeSelectedAction, 
                                         Runnable clearFilesAction) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label sectionLabel = new Label("文件选择:");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // 选择按钮区域
        HBox buttonRow = new HBox(10);
        Button selectFilesButton = new Button("选择文件");
        selectFilesButton.setPrefSize(100, 30);
        selectFilesButton.setOnAction(e -> selectFilesAction.run());
        
        Button selectFolderButton = new Button("选择文件夹");
        selectFolderButton.setPrefSize(100, 30);
        selectFolderButton.setOnAction(e -> selectFolderAction.run());
        
        buttonRow.getChildren().addAll(selectFilesButton, selectFolderButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);
        
        // 文件操作按钮区域
        HBox fileOperationRow = new HBox(10);
        Button removeSelectedButton = new Button("移除选中");
        removeSelectedButton.setPrefSize(100, 30);
        removeSelectedButton.setOnAction(e -> removeSelectedAction.run());
        
        Button clearFilesButton = new Button("清空列表");
        clearFilesButton.setPrefSize(100, 30);
        clearFilesButton.setOnAction(e -> clearFilesAction.run());
        
        fileOperationRow.getChildren().addAll(removeSelectedButton, clearFilesButton);
        fileOperationRow.setAlignment(Pos.CENTER_LEFT);
        
        // 已选择文件显示区域
        Label selectedLabel = new Label("已选择的文件/文件夹:");
        ScrollPane fileListScrollPane = new ScrollPane(fileList);
        fileListScrollPane.setPrefHeight(150);
        fileListScrollPane.setFitToWidth(true);
        
        box.getChildren().addAll(sectionLabel, buttonRow, fileOperationRow, selectedLabel, fileListScrollPane);
        return box;
    }
    
    /**
     * 创建库文件选择区域
     */
    public VBox createLibrarySelectionSection(ListView<String> libraryListView, 
                                            Runnable addLibraryAction, Runnable removeLibraryAction, 
                                            Runnable clearLibraryAction) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");
        
        Label sectionLabel = new Label("外部依赖库:");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c5aa0;");
        
        // 库文件选择按钮区域
        HBox buttonRow = new HBox(10);
        Button addLibraryButton = new Button("添加库文件");
        addLibraryButton.setPrefSize(100, 30);
        addLibraryButton.setOnAction(e -> addLibraryAction.run());
        
        Button removeLibraryButton = new Button("移除选中");
        removeLibraryButton.setPrefSize(100, 30);
        removeLibraryButton.setOnAction(e -> removeLibraryAction.run());
        
        Button clearLibraryButton = new Button("清空列表");
        clearLibraryButton.setPrefSize(100, 30);
        clearLibraryButton.setOnAction(e -> clearLibraryAction.run());
        
        buttonRow.getChildren().addAll(addLibraryButton, removeLibraryButton, clearLibraryButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);
        
        // 已选择库文件显示区域
        Label selectedLabel = new Label("已添加的库文件:");
        ScrollPane libraryListScrollPane = new ScrollPane(libraryListView);
        libraryListScrollPane.setPrefHeight(120);
        libraryListScrollPane.setFitToWidth(true);
        
        box.getChildren().addAll(sectionLabel, buttonRow, selectedLabel, libraryListScrollPane);
        return box;
    }
    
    /**
     * 创建输出目录区域
     */
    public VBox createOutputSection(TextField outputField, Runnable browseOutputAction) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label outputLabel = new Label("输出目录:");
        Button browseOutputButton = new Button("浏览...");
        browseOutputButton.setOnAction(e -> browseOutputAction.run());
        
        HBox outputBox = new HBox(10, outputField, browseOutputButton);
        outputBox.setAlignment(Pos.CENTER_LEFT);
        
        box.getChildren().addAll(outputLabel, outputBox);
        return box;
    }
    
    /**
     * 创建结果显示区域
     */
    public VBox createResultSection(TextArea resultArea) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label resultLabel = new Label("反编译结果:");
        ScrollPane scrollPane = new ScrollPane(resultArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(200);
        
        box.getChildren().addAll(resultLabel, scrollPane);
        return box;
    }
    
    /**
     * 创建紧凑型日志控制区域
     */
    public VBox createCompactLogControlSection(Runnable clearLogAction, Runnable exportLogAction, 
                                             Runnable showLogPathAction) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-border-color: #dddddd; -fx-border-radius: 3; -fx-background-color: #f5f5f5;");
        
        Label logControlLabel = new Label("日志控制");
        logControlLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #444444;");
        
        // 紧凑型日志控制
        HBox controlBox = new HBox(8);
        controlBox.setAlignment(Pos.CENTER_LEFT);
        
        // 日志级别下拉框（更小）
        logLevelComboBox = new ComboBox<>();
        logLevelComboBox.getItems().addAll("DEBUG", "INFO", "WARN", "ERROR");
        logLevelComboBox.setValue("INFO");
        logLevelComboBox.setPrefWidth(80);
        logLevelComboBox.setStyle("-fx-font-size: 11px;");
        
        // 紧凑型按钮
        Button clearBtn = new Button("清空");
        clearBtn.setPrefSize(60, 25);
        clearBtn.setStyle("-fx-font-size: 11px;");
        clearBtn.setOnAction(e -> clearLogAction.run());
        
        Button exportBtn = new Button("导出");
        exportBtn.setPrefSize(60, 25);
        exportBtn.setStyle("-fx-font-size: 11px;");
        exportBtn.setOnAction(e -> exportLogAction.run());
        
        Button pathBtn = new Button("位置");
        pathBtn.setPrefSize(60, 25);
        pathBtn.setStyle("-fx-font-size: 11px;");
        pathBtn.setOnAction(e -> showLogPathAction.run());
        
        controlBox.getChildren().addAll(logLevelComboBox, clearBtn, exportBtn, pathBtn);
        box.getChildren().addAll(logControlLabel, controlBox);
        return box;
    }
    
    /**
     * 获取日志级别组合框
     */
    public ComboBox<String> getLogLevelComboBox() {
        return logLevelComboBox;
    }
}