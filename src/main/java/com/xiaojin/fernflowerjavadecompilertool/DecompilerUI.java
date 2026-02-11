package com.xiaojin.fernflowerjavadecompilertool;

import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge;
import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge.DecompileResult;
import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge.BatchDecompileResult;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.*;

/**
 * Fernflower反编译工具的JavaFX用户界面
 */
public class DecompilerUI extends VBox {
    
    private final TextField inputField;
    private final TextField outputField;
    private final TextArea resultArea;
    private final ProgressBar progressBar;
    private final Label statusLabel;
    private final Button decompileButton;
    private final ListView<String> fileList;
    private final MenuBar menuBar;
    private final java.util.List<String> recentFiles;
    private final DecompilerLogger decompilerLogger;
    private ComboBox<String> logLevelComboBox;
    
    private final Stage primaryStage;
    private List<File> selectedFiles = new ArrayList<>();
    
    // 保存上次使用的路径
    private static String lastInputPath = System.getProperty("user.home");
    private static String lastOutputPath = System.getProperty("user.home");
    
    public DecompilerUI(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // 初始化UI组件
        inputField = new TextField();
        inputField.setPromptText("选择要反编译的.class或.jar文件");
        inputField.setEditable(false);
        
        outputField = new TextField();
        outputField.setPromptText("选择输出目录");
        outputField.setEditable(false);
        
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(200);
        
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(Double.MAX_VALUE);
        
        statusLabel = new Label("就绪");
        statusLabel.setStyle("-fx-font-weight: bold;");
        
        decompileButton = new Button("开始反编译");
        decompileButton.setPrefSize(120, 40);
        decompileButton.setStyle("-fx-font-size: 14px;");
        
        fileList = new ListView<>();
        fileList.setPrefHeight(120);
        
        menuBar = new MenuBar();
        recentFiles = new ArrayList<>();
        
        // 初始化日志记录器
        decompilerLogger = new DecompilerLogger(resultArea);
        
        // 加载保存的路径配置
        loadPaths();
        
        setupLayout();
        setupEventHandlers();
        setupDragAndDrop();
        loadRecentFiles();
    }
    
    private void setupLayout() {
        setPadding(new Insets(10));
        setSpacing(8);
        
        // 标题
        Label titleLabel = new Label("Fernflower Java反编译工具");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c5aa0;");
        
        // 顶部操作按钮区域
        HBox topButtonBox = createTopButtonSection();
        
        // 主要内容区域（使用SplitPane实现可拉伸）
        SplitPane mainSplitPane = new SplitPane();
        mainSplitPane.setDividerPositions(0.35); // 左侧占35%
        
        // 左侧面板
        VBox leftPanel = createLeftPanel();
        
        // 右侧面板（使用垂直SplitPane实现上下可拉伸）
        SplitPane rightSplitPane = new SplitPane();
        rightSplitPane.setOrientation(javafx.geometry.Orientation.VERTICAL);
        rightSplitPane.setDividerPositions(0.15, 0.75); // 输出目录15%，结果区域60%，日志区域25%
        
        // 输出目录区域
        VBox outputBox = createOutputSection();
        
        // 结果显示区域
        VBox resultBox = createResultSection();
        
        // 日志控制区域（缩小并放在底部）
        VBox logControlBox = createCompactLogControlSection();
        
        rightSplitPane.getItems().addAll(outputBox, resultBox, logControlBox);
        SplitPane.setResizableWithParent(logControlBox, Boolean.TRUE); // 日志区域可拉伸
        
        mainSplitPane.getItems().addAll(leftPanel, rightSplitPane);
        
        // 状态栏
        HBox statusBox = new HBox(10, statusLabel, progressBar);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        statusBox.setPadding(new Insets(5));
        
        // 设置事件处理器
        setupEventHandlers();
        
        getChildren().addAll(
            titleLabel,
            topButtonBox,
            mainSplitPane,
            statusBox
        );
        
        // 设置主分割面板的生长策略
        VBox.setVgrow(mainSplitPane, Priority.ALWAYS);
    }
    
    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(12);
        leftPanel.setPadding(new Insets(8));
        
        // 文件选择区域
        VBox fileSelectionBox = createFileSelectionSection();
        
        // 优化的选项区域（紧凑布局）
        VBox optionsBox = createOptionsSection();
        
        leftPanel.getChildren().addAll(fileSelectionBox, optionsBox);
        VBox.setVgrow(optionsBox, Priority.ALWAYS);
        return leftPanel;
    }
    
    private VBox createRightPanel() {
        VBox rightPanel = new VBox(15);
        
        // 输出目录区域
        VBox outputBox = createOutputSection();
        
        // 结果显示区域
        VBox resultBox = createResultSection();
        
        // 日志控制区域
        VBox logControlBox = createLogControlSection();
        
        rightPanel.getChildren().addAll(outputBox, resultBox, logControlBox);
        return rightPanel;
    }
    
    private VBox createFileSelectionSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label sectionLabel = new Label("文件选择:");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // 选择按钮区域
        HBox buttonRow = new HBox(10);
        Button selectFilesButton = new Button("选择文件");
        selectFilesButton.setPrefSize(100, 30);
        selectFilesButton.setOnAction(e -> selectMultipleFiles());
        
        Button selectFolderButton = new Button("选择文件夹");
        selectFolderButton.setPrefSize(100, 30);
        selectFolderButton.setOnAction(e -> selectFolder());
        
        buttonRow.getChildren().addAll(selectFilesButton, selectFolderButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);
        
        // 已选择文件显示区域
        Label selectedLabel = new Label("已选择的文件/文件夹:");
        ScrollPane fileListScrollPane = new ScrollPane(fileList);
        fileListScrollPane.setPrefHeight(150);
        fileListScrollPane.setFitToWidth(true);
        
        box.getChildren().addAll(sectionLabel, buttonRow, selectedLabel, fileListScrollPane);
        return box;
    }
    
    private VBox createOutputSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label outputLabel = new Label("输出目录:");
        Button browseOutputButton = new Button("浏览...");
        browseOutputButton.setOnAction(e -> browseOutputDirectory());
        HBox outputRow = new HBox(10, outputField, browseOutputButton);
        outputRow.setAlignment(Pos.CENTER_LEFT);
        
        box.getChildren().addAll(outputLabel, outputRow);
        return box;
    }
    
    private VBox createOptionsSection() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label optionsLabel = new Label("反编译选项:");
        optionsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // 创建选项标签页
        TabPane tabPane = new TabPane();
        tabPane.setPrefHeight(300);
        
        // 基础选项标签
        Tab basicTab = new Tab("基础选项");
        basicTab.setClosable(false);
        basicTab.setContent(createBasicOptionsGrid());
        
        // 高级选项标签
        Tab advancedTab = new Tab("高级选项");
        advancedTab.setClosable(false);
        advancedTab.setContent(createAdvancedOptionsGrid());
        
        // 现代Java特性标签
        Tab modernTab = new Tab("现代特性");
        modernTab.setClosable(false);
        modernTab.setContent(createModernOptionsGrid());
        
        // 输出控制标签
        Tab outputTab = new Tab("输出控制");
        outputTab.setClosable(false);
        outputTab.setContent(createCompactOutputOptionsGrid());
        
        tabPane.getTabs().addAll(basicTab, advancedTab, modernTab, outputTab);
        
        box.getChildren().addAll(optionsLabel, tabPane);
        return box;
    }
    
    private VBox createCompactOptionsSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #fafafa;");
        
        Label optionsLabel = new Label("反编译选项:");
        optionsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #333333;");
        
        // 创建紧凑型选项标签页
        TabPane tabPane = new TabPane();
        tabPane.setPrefHeight(250);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // 基础选项标签
        Tab basicTab = new Tab("基础");
        basicTab.setContent(createBasicOptionsGrid());
        
        // 高级选项标签
        Tab advancedTab = new Tab("高级");
        advancedTab.setContent(createAdvancedOptionsGrid());
        
        // 现代Java特性标签
        Tab modernTab = new Tab("现代");
        modernTab.setContent(createModernOptionsGrid());
        
        // 输出控制标签
        Tab outputTab = new Tab("输出");
        outputTab.setContent(createCompactOutputOptionsGrid());
        
        tabPane.getTabs().addAll(basicTab, advancedTab, modernTab, outputTab);
        
        // 添加选项统计信息（简化版）
        HBox statsBox = createSimpleOptionStats();
        
        box.getChildren().addAll(optionsLabel, tabPane, statsBox);
        return box;
    }
    
    private ScrollPane createBasicOptionsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        
        // 第一列
        int row = 0;
        grid.add(createOptionCheckBox("rbr", "隐藏桥接方法", true), 0, row++);
        grid.add(createOptionCheckBox("rsy", "隐藏synthetic成员", false), 0, row++);
        grid.add(createOptionCheckBox("din", "反编译内部类", true), 0, row++);
        grid.add(createOptionCheckBox("dc4", "折叠1.4类引用", true), 0, row++);
        grid.add(createOptionCheckBox("das", "反编译断言", true), 0, row++);
        grid.add(createOptionCheckBox("den", "反编译枚举", true), 0, row++);
        
        // 第二列
        row = 0;
        grid.add(createOptionCheckBox("hes", "隐藏空super()调用", true), 1, row++);
        grid.add(createOptionCheckBox("hdc", "隐藏空默认构造函数", true), 1, row++);
        grid.add(createOptionCheckBox("rgn", "移除getClass()调用", true), 1, row++);
        grid.add(createOptionCheckBox("ner", "假设返回不抛异常", true), 1, row++);
        grid.add(createOptionCheckBox("rer", "移除空异常范围", true), 1, row++);
        grid.add(createOptionCheckBox("fdi", "反内联finally结构", true), 1, row++);
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }
    
    private ScrollPane createAdvancedOptionsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        
        int row = 0;
        grid.add(createOptionCheckBox("dgs", "反编译泛型签名", false), 0, row++);
        grid.add(createOptionCheckBox("lit", "原样输出数字字面量", false), 0, row++);
        grid.add(createOptionCheckBox("asc", "编码非ASCII字符", false), 0, row++);
        grid.add(createOptionCheckBox("bto", "int 1作boolean true", true), 0, row++);
        grid.add(createOptionCheckBox("nns", "允许未设置的synthetic属性", false), 0, row++);
        grid.add(createOptionCheckBox("uto", "将无名类型视为Object", true), 0, row++);
        
        grid.add(createOptionCheckBox("udv", "重构变量名", true), 1, row++);
        grid.add(createOptionCheckBox("ump", "重构参数名", true), 1, row++);
        grid.add(createOptionCheckBox("inn", "检查@NotNull注解", true), 1, row++);
        grid.add(createOptionCheckBox("cci", "检查AutoCloseable", true), 1, row++);
        grid.add(createOptionCheckBox("ren", "重命名模糊类", false), 1, row++);
        grid.add(createOptionCheckBox("mpm", "最大处理时间", false), 1, row++);
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }
    
    private ScrollPane createModernOptionsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        
        int row = 0;
        grid.add(createOptionCheckBox("lac", "将lambda反编译为匿名类", false), 0, row++);
        grid.add(createOptionCheckBox("isl", "内联简单lambda", true), 0, row++);
        grid.add(createOptionCheckBox("crp", "使用record模式", false), 0, row++);
        grid.add(createOptionCheckBox("ucrc", "隐藏不必要的record构造函数", true), 0, row++);
        grid.add(createOptionCheckBox("cps", "使用带模式的switch", false), 0, row++);
        
        grid.add(createOptionCheckBox("nls", "换行符", false), 1, row++);
        grid.add(createOptionCheckBox("ind", "缩进字符串", true), 1, row++);
        grid.add(createOptionCheckBox("log", "日志级别", true), 1, row++);
        grid.add(createOptionCheckBox("iec", "包含整个类路径", false), 1, row++);
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }
    
    private ScrollPane createCompactOutputOptionsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(8);
        grid.setPadding(new Insets(8));
        
        int row = 0;
        grid.add(createCompactOptionCheckBox("jvn", "变量名覆盖", false), 0, row);
        grid.add(createCompactOptionCheckBox("jpr", "参数名", false), 1, row++);
        
        // 简化的说明文本
        Label noteLabel = new Label("提示：部分选项需特定输入格式");
        noteLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");
        grid.add(noteLabel, 0, row++, 2, 1);
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(80);
        return scrollPane;
    }
    
    /**
     * 创建分隔符
     */
    private Pane createSeparator() {
        Pane separator = new Pane();
        separator.setPrefWidth(20);
        separator.setMaxWidth(20);
        return separator;
    }
    
    private CheckBox createOptionCheckBox(String optionId, String labelText, boolean defaultValue) {
        CheckBox checkBox = new CheckBox(labelText + " (" + optionId + ")");
        checkBox.setSelected(defaultValue);
        checkBox.setId(optionId + "Box");
        
        // 添加鼠标悬停提示（如果有描述的话）
        String description = SimpleDecompilerBridge.getOptionDescription(optionId);
        if (description != null && !description.isEmpty()) {
            Tooltip tooltip = new Tooltip(description);
            Tooltip.install(checkBox, tooltip);
        }
        
        return checkBox;
    }
    
    /**
     * 创建紧凑型选项复选框
     */
    private CheckBox createCompactOptionCheckBox(String optionId, String labelText, boolean defaultValue) {
        CheckBox checkBox = new CheckBox(labelText);
        checkBox.setSelected(defaultValue);
        checkBox.setId(optionId + "Box");
        checkBox.setStyle("-fx-font-size: 12px;");
        
        // 添加鼠标悬停提示（包含完整描述）
        String description = SimpleDecompilerBridge.getOptionDescription(optionId);
        if (description != null && !description.isEmpty()) {
            Tooltip tooltip = new Tooltip(optionId + ": " + description);
            tooltip.setStyle("-fx-font-size: 12px; -fx-wrap-text: true; -fx-max-width: 300;");
            Tooltip.install(checkBox, tooltip);
        }
        
        return checkBox;
    }
    
    /**
     * 创建简化的选项统计信息
     */
    private HBox createSimpleOptionStats() {
        HBox statsBox = new HBox(15);
        statsBox.setAlignment(Pos.CENTER_RIGHT);
        statsBox.setPadding(new Insets(5, 0, 0, 0));
        
        Map<String, Map<String, String>> allOptionInfo = SimpleDecompilerBridge.getAllOptionInfo();
        int totalOptions = allOptionInfo.size();
        long enabledByDefault = allOptionInfo.values().stream()
            .mapToLong(info -> "1".equals(info.get("value")) ? 1 : 0)
            .sum();
        
        Label statsLabel = new Label(String.format("选项: %d/%d", enabledByDefault, totalOptions));
        statsLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        
        statsBox.getChildren().add(statsLabel);
        return statsBox;
    }
    
    /**
     * 创建选项信息显示区域
     */
    private VBox createOptionInfoSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #f0f8ff;");
        
        Label infoLabel = new Label("选项信息:");
        infoLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c5aa0;");
        
        // 显示选项统计信息
        Map<String, Map<String, String>> allOptionInfo = SimpleDecompilerBridge.getAllOptionInfo();
        int totalOptions = allOptionInfo.size();
        long enabledByDefault = allOptionInfo.values().stream()
            .mapToLong(info -> "1".equals(info.get("value")) ? 1 : 0)
            .sum();
        
        Label statsLabel = new Label(
            String.format("总计选项: %d 个 | 默认启用: %d 个 | 默认禁用: %d 个", 
                         totalOptions, enabledByDefault, totalOptions - enabledByDefault));
        statsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        
        // 添加刷新按钮
        Button refreshInfoButton = new Button("刷新选项信息");
        refreshInfoButton.setPrefSize(120, 30);
        refreshInfoButton.setOnAction(e -> refreshOptionInfo(box));
        
        HBox buttonBox = new HBox(refreshInfoButton);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        
        box.getChildren().addAll(infoLabel, statsLabel, buttonBox);
        return box;
    }
    
    /**
     * 刷新选项信息显示
     */
    private void refreshOptionInfo(VBox infoBox) {
        // 清除旧的信息
        infoBox.getChildren().removeIf(node -> node instanceof Label && 
            ((Label) node).getText().startsWith("总计选项:"));
        
        // 重新计算并显示
        Map<String, Map<String, String>> allOptionInfo = SimpleDecompilerBridge.getAllOptionInfo();
        int totalOptions = allOptionInfo.size();
        long enabledByDefault = allOptionInfo.values().stream()
            .mapToLong(info -> "1".equals(info.get("value")) ? 1 : 0)
            .sum();
        
        Label statsLabel = new Label(
            String.format("总计选项: %d 个 | 默认启用: %d 个 | 默认禁用: %d 个", 
                         totalOptions, enabledByDefault, totalOptions - enabledByDefault));
        statsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        
        // 插入到适当位置
        infoBox.getChildren().add(1, statsLabel);
        
        resultArea.appendText(String.format("选项信息已刷新: %d个选项，%d个默认启用\n", 
                                          totalOptions, enabledByDefault));
    }
    
    private HBox createTopButtonSection() {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #f5f5f5;");
        
        Label actionsLabel = new Label("操作:");
        actionsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // 主要操作按钮
        decompileButton.setPrefSize(120, 40);
        decompileButton.setStyle("-fx-font-size: 14px;");
        
        Button previewButton = new Button("预览文件");
        previewButton.setPrefSize(100, 40);
        previewButton.setOnAction(e -> previewSelectedFile());
        
        Button exportButton = new Button("导出结果");
        exportButton.setPrefSize(100, 40);
        exportButton.setOnAction(e -> exportResults());
        
        // 辅助操作按钮
        Button clearResultButton = new Button("清空结果");
        clearResultButton.setPrefSize(100, 40);
        clearResultButton.setOnAction(e -> resultArea.clear());
        
        Button clearLogButton = new Button("清空日志");
        clearLogButton.setPrefSize(100, 40);
        clearLogButton.setOnAction(e -> {
            if (decompilerLogger != null) {
                decompilerLogger.clearLogFile();
                resultArea.appendText("日志文件已清除\n");
            }
        });
        
        box.getChildren().addAll(
            actionsLabel,
            decompileButton,
            previewButton,
            exportButton,
            createSeparator(),
            clearResultButton,
            clearLogButton
        );
        return box;
    }
    
    private HBox createButtonSection() {
        // 这个方法现在不再使用，但保留以防万一
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10));
        
        Button clearButton = new Button("清空结果");
        clearButton.setPrefSize(100, 30);
        clearButton.setOnAction(e -> resultArea.clear());
        
        Button clearLogButton = new Button("清空日志");
        clearLogButton.setPrefSize(100, 30);
        clearLogButton.setOnAction(e -> {
            if (decompilerLogger != null) {
                decompilerLogger.clearLogFile();
                resultArea.appendText("日志文件已清除\n");
            }
        });
        
        Button previewButton = new Button("预览文件");
        previewButton.setPrefSize(100, 30);
        previewButton.setOnAction(e -> previewSelectedFile());
        
        Button exportButton = new Button("导出结果");
        exportButton.setPrefSize(100, 30);
        exportButton.setOnAction(e -> exportResults());
        
        box.getChildren().addAll(decompileButton, previewButton, clearButton, clearLogButton);
        return box;
    }
    
    private VBox createResultSection() {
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
    
    private VBox createLogControlSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #f8f8f8;");
        
        Label logControlLabel = new Label("日志控制:");
        logControlLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // 日志级别控制
        HBox levelControlBox = new HBox(10);
        levelControlBox.setAlignment(Pos.CENTER_LEFT);
        
        Label levelLabel = new Label("日志级别:");
        logLevelComboBox = new ComboBox<>();
        logLevelComboBox.getItems().addAll("DEBUG", "INFO", "WARN", "ERROR");
        logLevelComboBox.setValue("INFO");
        logLevelComboBox.setPrefWidth(100);
        logLevelComboBox.setOnAction(e -> changeLogLevel(logLevelComboBox.getValue()));
        
        levelControlBox.getChildren().addAll(levelLabel, logLevelComboBox);
        
        // 日志操作按钮
        HBox logActionBox = new HBox(10);
        logActionBox.setAlignment(Pos.CENTER_LEFT);
        
        Button clearLogDisplayButton = new Button("清空显示");
        clearLogDisplayButton.setPrefSize(100, 30);
        clearLogDisplayButton.setOnAction(e -> resultArea.clear());
        
        Button exportLogFileButton = new Button("导出日志");
        exportLogFileButton.setPrefSize(100, 30);
        exportLogFileButton.setOnAction(e -> exportLogFile());
        
        Button showLogPathButton = new Button("日志位置");
        showLogPathButton.setPrefSize(100, 30);
        showLogPathButton.setOnAction(e -> showLogPath());
        
        logActionBox.getChildren().addAll(clearLogDisplayButton, exportLogFileButton, showLogPathButton);
        
        box.getChildren().addAll(logControlLabel, levelControlBox, logActionBox);
        return box;
    }
    
    private VBox createCompactLogControlSection() {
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
        logLevelComboBox.setOnAction(e -> changeLogLevel(logLevelComboBox.getValue()));
        
        // 紧凑型按钮
        Button clearBtn = new Button("清空");
        clearBtn.setPrefSize(60, 25);
        clearBtn.setStyle("-fx-font-size: 11px;");
        clearBtn.setOnAction(e -> resultArea.clear());
        
        Button exportBtn = new Button("导出");
        exportBtn.setPrefSize(60, 25);
        exportBtn.setStyle("-fx-font-size: 11px;");
        exportBtn.setOnAction(e -> exportLogFile());
        
        controlBox.getChildren().addAll(
            new Label("级别:"), logLevelComboBox,
            new Pane(), // 分隔空间
            clearBtn, exportBtn
        );
        HBox.setHgrow(new Pane(), Priority.ALWAYS);
        
        box.getChildren().addAll(logControlLabel, controlBox);
        return box;
    }
    
    /**
     * 改变日志级别
     */
    private void changeLogLevel(String levelStr) {
        try {
            Level level = Level.valueOf(levelStr);
            LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
            ch.qos.logback.classic.Logger rootLogger = loggerContext.getLogger("ROOT");
            rootLogger.setLevel(level);
            
            DecompilerLogger.info("日志级别已切换到: {}", levelStr);
            resultArea.appendText(String.format("日志级别已切换到: %s\n", levelStr));
        } catch (Exception e) {
            DecompilerLogger.error("切换日志级别失败: {}", e.getMessage());
            resultArea.appendText(String.format("切换日志级别失败: %s\n", e.getMessage()));
        }
    }
    
    /**
     * 导出日志文件
     */
    private void exportLogFile() {
        try {
            String logFilePath = decompilerLogger.getLogFilePath();
            File logFile = new File(logFilePath);
            
            if (!logFile.exists()) {
                showAlert("导出失败", "日志文件不存在");
                return;
            }
            
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("导出日志文件");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("日志文件", "*.txt")
            );
            fileChooser.setInitialFileName("decompiler_log_" + 
                java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt");
            
            File exportFile = fileChooser.showSaveDialog(primaryStage);
            if (exportFile != null) {
                java.nio.file.Files.copy(logFile.toPath(), exportFile.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                DecompilerLogger.info("日志文件已导出到: {}", exportFile.getAbsolutePath());
                resultArea.appendText(String.format("日志文件已导出到: %s\n", exportFile.getAbsolutePath()));
            }
        } catch (Exception e) {
            DecompilerLogger.error("导出日志文件失败: {}", e.getMessage());
            showAlert("导出失败", "无法导出日志文件: " + e.getMessage());
        }
    }
    
    /**
     * 显示日志文件位置
     */
    private void showLogPath() {
        String logFilePath = decompilerLogger.getLogFilePath();
        resultArea.appendText(String.format("当前日志文件位置: %s\n", logFilePath));
        
        // 同时显示其他日志文件
        resultArea.appendText("其他日志文件:\n");
        resultArea.appendText("  - 应用日志: logs/application.log\n");
        resultArea.appendText("  - 错误日志: logs/error.log\n");
        resultArea.appendText("  - 性能日志: logs/performance.log\n");
    }
    
    private void setupEventHandlers() {
        // 反编译按钮
        decompileButton.setOnAction(e -> startDecompilation());
    }
    
    private void selectMultipleFiles() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择要反编译的文件");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Java文件和压缩包", "*.class", "*.jar", "*.zip"),
            new FileChooser.ExtensionFilter("Java文件", "*.class", "*.jar"),
            new FileChooser.ExtensionFilter("压缩文件", "*.zip", "*.jar"),
            new FileChooser.ExtensionFilter("所有文件", "*.*")
        );
        
        List<File> files = fileChooser.showOpenMultipleDialog(primaryStage);
        if (files != null && !files.isEmpty()) {
            selectedFiles = new ArrayList<>(files);
            updateFileListDisplay();
            
            // 保存第一个文件的父目录作为下次的初始目录
            lastInputPath = files.get(0).getParent();
            savePaths();
        }
    }
    
    private void selectFolder() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("选择包含要反编译文件的文件夹");
        
        // 设置初始目录为上次使用的路径
        File initialDir = new File(lastInputPath);
        if (initialDir.exists() && initialDir.isDirectory()) {
            directoryChooser.setInitialDirectory(initialDir);
        }
        
        File selectedDirectory = directoryChooser.showDialog(primaryStage);
        if (selectedDirectory != null) {
            resultArea.appendText(String.format("选择了文件夹: %s\n", selectedDirectory.getAbsolutePath()));
            
            // 递归收集文件夹中的所有有效文件
            List<File> files = collectValidFiles(selectedDirectory);
            resultArea.appendText(String.format("找到 %d 个有效文件\n", files.size()));
            
            if (!files.isEmpty()) {
                selectedFiles = files;
                updateFileListDisplay();
                
                // 保存选择的目录作为下次的初始目录
                lastInputPath = selectedDirectory.getAbsolutePath();
                savePaths();
                
                resultArea.appendText(String.format("成功加载 %d 个文件\n", files.size()));
            } else {
                showAlert("无有效文件", "选定的文件夹中没有找到.class、.jar或.zip文件");
                resultArea.appendText("未找到有效文件\n");
            }
        } else {
            resultArea.appendText("取消了文件夹选择\n");
        }
    }

    private void browseOutputDirectory() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("选择输出目录");
        
        File selectedDirectory = directoryChooser.showDialog(primaryStage);
        if (selectedDirectory != null) {
            outputField.setText(selectedDirectory.getAbsolutePath());
        }
    }
    
    // 批量模式已移除，文件选择默认支持多选
    
    private void updateFileListDisplay() {
        fileList.getItems().clear();
        for (File file : selectedFiles) {
            fileList.getItems().add(file.getName());
        }
    }
    
    private void startDecompilation() {
        String outputPath = outputField.getText();
        if (selectedFiles.isEmpty()) {
            showAlert("错误", "请先选择要反编译的文件");
            return;
        }
        
        if (outputPath.isEmpty()) {
            showAlert("错误", "请选择输出目录");
            return;
        }
        
        File outputDir = new File(outputPath);
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        decompileButton.setDisable(true);
        progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        statusLabel.setText("正在反编译...");
        resultArea.appendText("开始反编译...\n");
        
        // 在后台线程中执行反编译
        new Thread(() -> {
            try {
                Map<String, String> options = getSelectedOptions();
                
                // 使用SimpleDecompilerBridge的批量反编译功能
                if (selectedFiles.size() > 1) {
                    // 调用桥接类的批量反编译方法
                    SimpleDecompilerBridge.BatchDecompileResult batchResult = 
                        SimpleDecompilerBridge.batchDecompile(selectedFiles, outputDir, options);
                    
                    // 显示进度和结果
                    int totalFiles = selectedFiles.size();
                    for (int i = 0; i < totalFiles; i++) {
                        SimpleDecompilerBridge.DecompileResult result = batchResult.getResults().get(i);
                        final int currentIndex = i + 1;
                        final String fileName = selectedFiles.get(i).getName();
                        
                        javafx.application.Platform.runLater(() -> {
                            double progress = (double) currentIndex / totalFiles;
                            progressBar.setProgress(progress);
                            statusLabel.setText(String.format("正在反编译 (%d/%d): %s", 
                                currentIndex, totalFiles, fileName));
                            
                            if (result.isSuccess()) {
                                resultArea.appendText(String.format("✓ [%d/%d] %s - 成功\n", 
                                    currentIndex, totalFiles, fileName));
                            } else {
                                resultArea.appendText(String.format("✗ [%d/%d] %s - 失败: %s\n", 
                                    currentIndex, totalFiles, fileName, 
                                    result.getMessage() != null ? result.getMessage() : "未知错误"));
                            }
                        });
                        
                        // 小延迟以避免UI冻结
                        try {
                            Thread.sleep(50);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    
                    javafx.application.Platform.runLater(() -> {
                        displayBatchSummary(batchResult);
                        updateRecentFilesAfterDecompile();
                        finishDecompilation();
                    });
                } else {
                    // 单文件反编译
                    javafx.application.Platform.runLater(() -> {
                        statusLabel.setText("正在反编译: " + selectedFiles.get(0).getName());
                    });
                    
                    DecompileResult result = 
                        SimpleDecompilerBridge.decompile(selectedFiles.get(0), outputDir, options);
                    
                    javafx.application.Platform.runLater(() -> {
                        displaySingleResult(result);
                        updateRecentFilesAfterDecompile();
                        finishDecompilation();
                    });
                }
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    resultArea.appendText("反编译过程中发生错误: " + e.getMessage() + "\n");
                    e.printStackTrace();
                    finishDecompilation();
                });
            }
        }).start();
    }
    
    private Map<String, String> getSelectedOptions() {
        Map<String, String> options = SimpleDecompilerBridge.getDefaultOptions();
        
        // 通过遍历所有标签页中的选项来获取设置
        collectOptionsFromTabs(options);
        
        // 确保所有必需的默认选项都被设置
        ensureDefaultOptions(options);
        
        return options;
    }
    
    /**
     * 从所有标签页中收集选项设置
     */
    private void collectOptionsFromTabs(Map<String, String> options) {
        // 遍历所有子节点寻找TabPane
        for (javafx.scene.Node child : getChildren()) {
            if (child instanceof HBox) {
                HBox hbox = (HBox) child;
                for (javafx.scene.Node hboxChild : hbox.getChildren()) {
                    if (hboxChild instanceof VBox) {
                        collectOptionsFromVBox((VBox) hboxChild, options);
                    }
                }
            }
        }
    }
    
    /**
     * 从VBox容器中收集选项
     */
    private void collectOptionsFromVBox(VBox vbox, Map<String, String> options) {
        for (javafx.scene.Node node : vbox.getChildren()) {
            if (node instanceof TabPane) {
                collectOptionsFromTabPane((TabPane) node, options);
            } else if (node instanceof VBox) {
                collectOptionsFromVBox((VBox) node, options);
            }
        }
    }
    
    /**
     * 从TabPane中收集选项
     */
    private void collectOptionsFromTabPane(TabPane tabPane, Map<String, String> options) {
        for (Tab tab : tabPane.getTabs()) {
            if (tab.getContent() instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) tab.getContent();
                if (scrollPane.getContent() instanceof GridPane) {
                    collectOptionsFromGridPane((GridPane) scrollPane.getContent(), options);
                }
            }
        }
    }
    
    /**
     * 从GridPane中收集选项
     */
    private void collectOptionsFromGridPane(GridPane gridPane, Map<String, String> options) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (node instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) node;
                String id = checkBox.getId();
                if (id != null && id.endsWith("Box")) {
                    String optionKey = id.substring(0, id.length() - 3); // 移除"Box"后缀
                    options.put(optionKey, checkBox.isSelected() ? "1" : "0");
                }
            }
        }
    }
    
    /**
     * 确保所有默认选项都被正确设置
     */
    private void ensureDefaultOptions(Map<String, String> options) {
        // 定义需要特殊处理的默认值
        Map<String, String> specialDefaults = new HashMap<>();
        specialDefaults.put("rsy", "0");  // 隐藏synthetic成员
        specialDefaults.put("dgs", "0");  // 反编译泛型签名
        specialDefaults.put("ren", "0");  // 重命名模糊类
        specialDefaults.put("lit", "0");  // 原样输出数字字面量
        specialDefaults.put("asc", "0");  // 编码非ASCII字符
        specialDefaults.put("nns", "0");  // 允许未设置的synthetic属性
        specialDefaults.put("mpm", "0");  // 最大处理时间
        specialDefaults.put("lac", "0");  // 将lambda反编译为匿名类
        specialDefaults.put("nls", "0");  // 换行符
        specialDefaults.put("crp", "0");  // 使用record模式
        specialDefaults.put("cps", "0");  // 使用带模式的switch
        specialDefaults.put("iec", "0");  // 包含整个类路径
        specialDefaults.put("jvn", "0");  // 覆盖局部变量名
        specialDefaults.put("jpr", "0");  // 包含参数名
        
        // 确保这些选项都有正确的默认值
        for (Map.Entry<String, String> entry : specialDefaults.entrySet()) {
            if (!options.containsKey(entry.getKey())) {
                options.put(entry.getKey(), entry.getValue());
            }
        }
    }
    
    private void displaySingleResult(DecompileResult result) {
        if (result.isSuccess()) {
            resultArea.appendText("✓ 成功反编译: " + result.getFileName() + "\n");
            resultArea.appendText("  输出路径: " + result.getOutputPath() + "\n");
        } else {
            resultArea.appendText("✗ 反编译失败: " + result.getMessage() + "\n");
        }
    }
    
    private void displayBatchResult(BatchDecompileResult result) {
        resultArea.appendText(String.format("批量反编译完成: %d 成功, %d 失败 (%.2f%% 成功率)\n", 
                                          result.getSuccessCount(), 
                                          result.getFailureCount(), 
                                          result.getSuccessRate()));
        
        for (DecompileResult singleResult : result.getResults()) {
            if (singleResult.isSuccess()) {
                resultArea.appendText("✓ " + singleResult.getFileName() + "\n");
            } else {
                resultArea.appendText("✗ " + singleResult.getFileName() + ": " + singleResult.getMessage() + "\n");
            }
        }
    }
    
    private void displayBatchSummary(BatchDecompileResult result) {
        resultArea.appendText("\n" + "=".repeat(50) + "\n");
        resultArea.appendText("批量反编译总结\n");
        resultArea.appendText("=".repeat(50) + "\n");
        resultArea.appendText(String.format("总文件数: %d\n", result.getTotalCount()));
        resultArea.appendText(String.format("成功: %d\n", result.getSuccessCount()));
        resultArea.appendText(String.format("失败: %d\n", result.getFailureCount()));
        resultArea.appendText(String.format("成功率: %.2f%%\n", result.getSuccessRate()));
        resultArea.appendText("=".repeat(50) + "\n\n");
    }
    
    private void finishDecompilation() {
        decompileButton.setDisable(false);
        progressBar.setProgress(0);
        statusLabel.setText("反编译完成");
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * 在容器中查找指定文本的按钮
     */
    private Button findButtonInContainer(Pane container, String buttonText) {
        for (javafx.scene.Node node : container.getChildren()) {
            if (node instanceof Button && ((Button) node).getText().equals(buttonText)) {
                return (Button) node;
            } else if (node instanceof Pane) {
                Button found = findButtonInContainer((Pane) node, buttonText);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
    
    public void appendToResult(String text) {
        resultArea.appendText(text + "\n");
    }
    
    private void setupDragAndDrop() {
        // 为主面板设置拖拽支持
        setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });
        
        setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                handleDroppedFiles(db.getFiles());
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
        
        // 为输入区域添加视觉反馈
        inputField.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                inputField.setStyle("-fx-background-color: #e0e0e0;");
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });
        
        inputField.setOnDragExited(event -> {
            inputField.setStyle("");
            event.consume();
        });
    }
    
    private void handleDroppedFiles(List<File> files) {
        List<File> validFiles = new ArrayList<>();
        for (File file : files) {
            if (file.isDirectory()) {
                // 如果是文件夹，递归收集其中的有效文件
                validFiles.addAll(collectValidFiles(file));
            } else if (isValidJavaOrZipFile(file)) {
                // 如果是有效文件，直接添加
                validFiles.add(file);
            }
        }
        
        if (!validFiles.isEmpty()) {
            selectedFiles = validFiles;
            updateFileListDisplay();
            if (validFiles.size() == 1) {
                inputField.setText(validFiles.get(0).getAbsolutePath());
            } else {
                inputField.setText(validFiles.size() + " 个文件已拖入");
            }
            resultArea.appendText("已拖入 " + validFiles.size() + " 个有效文件\n");
        } else {
            showAlert("无效文件", "拖入的文件/文件夹中没有找到有效的.class、.jar或.zip文件");
        }
    }
    
    private boolean isValidJavaFile(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".class") || name.endsWith(".jar");
    }
    
    /**
     * 递归收集文件夹中的有效文件
     */
    private List<File> collectValidFiles(File directory) {
        List<File> validFiles = new ArrayList<>();
        resultArea.appendText(String.format("扫描目录: %s\n", directory.getAbsolutePath()));
        
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                resultArea.appendText(String.format("  发现 %d 个项目\n", files.length));
                for (File file : files) {
                    if (file.isDirectory()) {
                        resultArea.appendText(String.format("  进入子目录: %s\n", file.getName()));
                        // 递归处理子文件夹
                        validFiles.addAll(collectValidFiles(file));
                    } else {
                        boolean isValid = isValidJavaOrZipFile(file);
                        resultArea.appendText(String.format("  检查文件: %s -> %s\n", file.getName(), isValid ? "有效" : "无效"));
                        if (isValid) {
                            // 添加有效文件
                            validFiles.add(file);
                        }
                    }
                }
            } else {
                resultArea.appendText("  无法列出目录内容\n");
            }
        } else {
            resultArea.appendText(String.format("  目录不存在或不是目录: %s\n", directory.exists() ? "不是目录" : "不存在"));
        }
        return validFiles;
    }
    
    /**
     * 检查是否为有效的Java文件或压缩文件
     */
    private boolean isValidJavaOrZipFile(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".class") || name.endsWith(".jar") || name.endsWith(".zip");
    }
    
    private void setupMenuBar() {
        Menu fileMenu = new Menu("文件");
        MenuItem openItem = new MenuItem("打开文件...");
        openItem.setOnAction(e -> {
            // 使用新的文件选择方法
            selectMultipleFiles();
        });
        
        Menu recentMenu = new Menu("最近文件");
        updateRecentFilesMenu(recentMenu);
        
        MenuItem exitItem = new MenuItem("退出");
        exitItem.setOnAction(e -> {
            // 获取主应用实例并调用强制退出
            javafx.application.Platform.runLater(() -> {
                // 查找主应用窗口并触发关闭
                javafx.stage.Window window = primaryStage.getScene().getWindow();
                if (window instanceof javafx.stage.Stage) {
                    javafx.stage.Stage stage = (javafx.stage.Stage) window;
                    stage.fireEvent(new javafx.stage.WindowEvent(stage, javafx.stage.WindowEvent.WINDOW_CLOSE_REQUEST));
                }
            });
        });
        
        fileMenu.getItems().addAll(openItem, recentMenu, new SeparatorMenuItem(), exitItem);
        
        Menu helpMenu = new Menu("帮助");
        MenuItem aboutItem = new MenuItem("关于");
        aboutItem.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().add(aboutItem);
        
        menuBar.getMenus().addAll(fileMenu, helpMenu);
    }
    
    private void updateRecentFilesMenu(Menu recentMenu) {
        recentMenu.getItems().clear();
        if (recentFiles.isEmpty()) {
            MenuItem emptyItem = new MenuItem("(无最近文件)");
            emptyItem.setDisable(true);
            recentMenu.getItems().add(emptyItem);
        } else {
            for (String filePath : recentFiles) {
                MenuItem item = new MenuItem(filePath);
                item.setOnAction(e -> loadRecentFile(filePath));
                recentMenu.getItems().add(item);
            }
        }
    }
    
    private void loadRecentFile(String filePath) {
        File file = new File(filePath);
        if (file.exists() && isValidJavaFile(file)) {
            selectedFiles = new ArrayList<>();
            selectedFiles.add(file);
            inputField.setText(filePath);
            updateFileListDisplay();
            resultArea.appendText("已加载最近文件: " + filePath + "\n");
        } else {
            recentFiles.remove(filePath);
            saveRecentFiles();
            showAlert("文件不存在", "文件已被删除或移动: " + filePath);
        }
    }
    
    private void addToRecentFiles(String filePath) {
        recentFiles.remove(filePath);
        recentFiles.add(0, filePath);
        if (recentFiles.size() > 10) {
            recentFiles.remove(10);
        }
        saveRecentFiles();
        
        // 安全地更新最近文件菜单
        try {
            if (menuBar.getMenus().size() > 0) {
                Menu fileMenu = menuBar.getMenus().get(0);
                if (fileMenu.getItems().size() > 1) {
                    MenuItem recentItem = fileMenu.getItems().get(1);
                    if (recentItem instanceof Menu) {
                        updateRecentFilesMenu((Menu) recentItem);
                    }
                }
            }
        } catch (Exception e) {
            // 忽略菜单更新错误，不影响主要功能
            System.err.println("更新最近文件菜单时出错: " + e.getMessage());
        }
    }
    
    private void loadRecentFiles() {
        try {
            File configFile = new File("recent_files.txt");
            if (configFile.exists()) {
                Scanner scanner = new Scanner(configFile);
                while (scanner.hasNextLine() && recentFiles.size() < 10) {
                    String line = scanner.nextLine().trim();
                    if (!line.isEmpty()) {
                        recentFiles.add(line);
                    }
                }
                scanner.close();
            }
        } catch (Exception e) {
            // 忽略加载错误
        }
    }
    
    private void saveRecentFiles() {
        try {
            java.io.PrintWriter writer = new java.io.PrintWriter("recent_files.txt");
            for (String filePath : recentFiles) {
                writer.println(filePath);
            }
            writer.close();
        } catch (Exception e) {
            // 忽略保存错误
        }
    }
    
    /**
     * 保存路径配置到文件
     */
    private void savePaths() {
        try {
            java.util.Properties props = new java.util.Properties();
            props.setProperty("lastInputPath", lastInputPath);
            props.setProperty("lastOutputPath", lastOutputPath);
            
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream("paths_config.properties")) {
                props.store(fos, "Fernflower Decompiler Paths Configuration");
            }
        } catch (Exception e) {
            System.err.println("保存路径配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 从文件加载路径配置
     */
    private void loadPaths() {
        try {
            java.util.Properties props = new java.util.Properties();
            File configFile = new File("paths_config.properties");
            
            if (configFile.exists()) {
                try (java.io.FileInputStream fis = new java.io.FileInputStream(configFile)) {
                    props.load(fis);
                    
                    String inputPath = props.getProperty("lastInputPath");
                    String outputPath = props.getProperty("lastOutputPath");
                    
                    if (inputPath != null && new File(inputPath).exists()) {
                        lastInputPath = inputPath;
                    }
                    if (outputPath != null && new File(outputPath).exists()) {
                        lastOutputPath = outputPath;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("加载路径配置失败: " + e.getMessage());
        }
    }
    
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("关于");
        alert.setHeaderText("Fernflower Java反编译工具");
        alert.setContentText("版本: 1.0\n基于Fernflower反编译引擎\n支持.class和.jar文件反编译");
        alert.showAndWait();
    }
    
    // 在反编译完成后更新最近文件
    private void updateRecentFilesAfterDecompile() {
        for (File file : selectedFiles) {
            addToRecentFiles(file.getAbsolutePath());
        }
    }
    
    private void previewSelectedFile() {
        if (selectedFiles.isEmpty()) {
            showAlert("预览失败", "请先选择要预览的文件");
            return;
        }
        
        File file = selectedFiles.get(0);
        if (!file.exists()) {
            showAlert("预览失败", "文件不存在: " + file.getAbsolutePath());
            return;
        }
        
        StringBuilder previewInfo = new StringBuilder();
        previewInfo.append("文件信息预览\n");
        previewInfo.append("=".repeat(40)).append("\n");
        previewInfo.append("文件名: ").append(file.getName()).append("\n");
        previewInfo.append("完整路径: ").append(file.getAbsolutePath()).append("\n");
        previewInfo.append("文件大小: ").append(formatFileSize(file.length())).append("\n");
        previewInfo.append("最后修改: ").append(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .format(java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(file.lastModified()), 
                java.time.ZoneId.systemDefault()))).append("\n");
        previewInfo.append("文件类型: ").append(getFileTypeDescription(file)).append("\n");
        
        if (file.getName().toLowerCase().endsWith(".jar")) {
            previewInfo.append("JAR包内容预览:\n");
            try {
                java.util.jar.JarFile jarFile = new java.util.jar.JarFile(file);
                java.util.Enumeration<java.util.jar.JarEntry> entries = jarFile.entries();
                int count = 0;
                while (entries.hasMoreElements() && count < 20) { // 只显示前20个项目
                    java.util.jar.JarEntry entry = entries.nextElement();
                    previewInfo.append("  ").append(entry.getName()).append("\n");
                    count++;
                }
                if (count >= 20) {
                    previewInfo.append("  ... 还有更多文件\n");
                }
                jarFile.close();
            } catch (Exception e) {
                previewInfo.append("无法读取JAR包内容: ").append(e.getMessage()).append("\n");
            }
        }
        
        previewInfo.append("=".repeat(40));
        resultArea.appendText(previewInfo.toString() + "\n");
    }
    
    private String getFileTypeDescription(File file) {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".class")) {
            return "Java字节码文件";
        } else if (name.endsWith(".jar")) {
            return "Java归档文件(JAR)";
        } else {
            return "未知文件类型";
        }
    }
    
    private String formatFileSize(long size) {
        if (size < 1024) return size + " 字节";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        return String.format("%.2f MB", size / (1024.0 * 1024.0));
    }
    
    private void exportResults() {
        String content = resultArea.getText();
        if (content.trim().isEmpty()) {
            showAlert("导出失败", "没有可导出的结果");
            return;
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("导出反编译结果");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("文本文件", "*.txt")
        );
        fileChooser.setInitialFileName("反编译结果_" + java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt");
        
        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            try {
                java.io.FileWriter writer = new java.io.FileWriter(file);
                writer.write("Fernflower Java反编译工具 - 导出结果\n");
                writer.write("导出时间: " + java.time.LocalDateTime.now() + "\n");
                writer.write("=".repeat(50) + "\n\n");
                writer.write(content);
                writer.close();
                resultArea.appendText("结果已导出到: " + file.getAbsolutePath() + "\n");
            } catch (Exception e) {
                showAlert("导出失败", "无法写入文件: " + e.getMessage());
            }
        }
    }
}