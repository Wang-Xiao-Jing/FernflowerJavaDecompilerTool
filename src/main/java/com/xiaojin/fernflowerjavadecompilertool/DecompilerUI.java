package com.xiaojin.fernflowerjavadecompilertool;

import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge;
import com.xiaojin.fernflowerjavadecompilertool.ConfigManager;
import com.xiaojin.fernflowerjavadecompilertool.model.FileSelectionModel;
import com.xiaojin.fernflowerjavadecompilertool.service.DecompileService;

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
    private final FileSelectionModel fileModel;  // 文件选择模型
    private final DecompileService decompileService;  // 反编译服务
    private ListView<String> libraryListView;  // 库文件显示列表
    
    // 配置管理器
    private final ConfigManager configManager;
    
    // 保存上次使用的路径（从配置管理器获取）
    private String lastInputPath;
    private String lastOutputPath;
    
    public DecompilerUI(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // 初始化配置管理器
        configManager = new ConfigManager();
        
        // 初始化文件选择模型和服务
        fileModel = new FileSelectionModel();
        decompileService = new DecompileService(fileModel);
        
        // 从配置管理器获取路径配置
        lastInputPath = configManager.getLastInputPath();
        lastOutputPath = configManager.getLastOutputPath();
        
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
        
        libraryListView = new ListView<>();
        libraryListView.setPrefHeight(100);
        
        menuBar = new MenuBar();
        recentFiles = new ArrayList<>();
        
        // 初始化日志记录器
        decompilerLogger = new DecompilerLogger(resultArea);
        
        setupLayout();
        setupEventHandlers();
        setupDragAndDrop();
        
        // 加载配置和初始化UI状态
        loadAllConfig();
        initializeUIFromConfig();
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
        
        // 库文件选择区域
        VBox librarySelectionBox = createLibrarySelectionSection();
        
        // 优化的选项区域（紧凑布局）
        VBox optionsBox = createOptionsSection();
        
        leftPanel.getChildren().addAll(fileSelectionBox, librarySelectionBox, optionsBox);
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
        
        // 文件操作按钮区域
        HBox fileOperationRow = new HBox(10);
        Button removeSelectedButton = new Button("移除选中");
        removeSelectedButton.setPrefSize(100, 30);
        removeSelectedButton.setOnAction(e -> removeSelectedFile());
        
        Button clearFilesButton = new Button("清空列表");
        clearFilesButton.setPrefSize(100, 30);
        clearFilesButton.setOnAction(e -> clearSelectedFiles());
        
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
     * 创建库文件选择区域（类似主文件选择）
     */
    private VBox createLibrarySelectionSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");
        
        Label sectionLabel = new Label("外部依赖库:");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c5aa0;");
        
        // 库文件选择按钮区域
        HBox buttonRow = new HBox(10);
        Button addLibraryButton = new Button("添加库文件");
        addLibraryButton.setPrefSize(100, 30);
        addLibraryButton.setOnAction(e -> addLibraryFiles());
        
        Button removeLibraryButton = new Button("移除选中");
        removeLibraryButton.setPrefSize(100, 30);
        removeLibraryButton.setOnAction(e -> removeSelectedLibrary());
        
        Button clearLibraryButton = new Button("清空列表");
        clearLibraryButton.setPrefSize(100, 30);
        clearLibraryButton.setOnAction(e -> clearLibraryFiles());
        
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
        
        // 格式化选项标签
        Tab formatTab = new Tab("格式化");
        formatTab.setClosable(false);
        formatTab.setContent(createFormatOptionsGrid());
        
        // 调试选项标签
        Tab debugTab = new Tab("调试");
        debugTab.setClosable(false);
        debugTab.setContent(createDebugOptionsGrid());
        
        // 现代特性标签
        Tab modernTab = new Tab("现代特性");
        modernTab.setClosable(false);
        modernTab.setContent(createModernOptionsGrid());
        
        // 输出控制标签
        Tab outputTab = new Tab("输出控制");
        outputTab.setClosable(false);
        outputTab.setContent(createOutputOptionsGrid());
        
        // 重命名选项标签
        Tab renameTab = new Tab("重命名");
        renameTab.setClosable(false);
        renameTab.setContent(createRenameOptionsGrid());
        
        tabPane.getTabs().addAll(basicTab, formatTab, debugTab, modernTab, outputTab, renameTab);
        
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
        return createOptionsGridByCategory("基础选项");
    }
    
    private ScrollPane createAdvancedOptionsGrid() {
        return createOptionsGridByCategory("高级选项");
    }
    
    private ScrollPane createFormatOptionsGrid() {
        return createOptionsGridByCategory("格式化选项");
    }
    
    private ScrollPane createDebugOptionsGrid() {
        return createOptionsGridByCategory("调试选项");
    }
    
    private ScrollPane createOutputOptionsGrid() {
        return createSpecialOptionsGridByCategory("输出控制");
    }
    
    private ScrollPane createModernOptionsGrid() {
        return createOptionsGridByCategory("现代特性");
    }
    
    /**
     * 创建特殊类型选项网格（包含下拉框和文本框）
     */
    private ScrollPane createSpecialOptionsGridByCategory(String category) {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);
        grid.setPadding(new Insets(10));
        
        List<SimpleDecompilerBridge.OptionDefinition> options = 
            SimpleDecompilerBridge.getOptionsByCategory(category);
        
        int row = 0;
        
        for (SimpleDecompilerBridge.OptionDefinition option : options) {
            String optionId = option.getId();
            String description = option.getDescription();
            String defaultValue = option.getDefaultValue();
            
            // 为特殊选项创建适当的控件
            if ("log".equals(optionId)) {
                // 日志级别下拉框
                HBox logBox = createLogLevelControl(description);
                grid.add(logBox, 0, row++);
            } else if ("urc".equals(optionId)) {
                // 用户重命名器类文本框
                HBox urcBox = createUserRenamerControl(description, defaultValue);
                grid.add(urcBox, 0, row++);
            } else if ("e".equals(optionId)) {
                // 外部库文件文本框
                HBox externalBox = createExternalLibControl(description, defaultValue);
                grid.add(externalBox, 0, row++);
            } else {
                // 普通布尔选项
                boolean boolValue = "1".equals(defaultValue);
                CheckBox checkBox = createOptionCheckBox(optionId, description, boolValue);
                grid.add(checkBox, 0, row++);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }
    
    /**
     * 创建重命名选项网格
     */
    private ScrollPane createRenameOptionsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);
        grid.setPadding(new Insets(10));
        
        List<SimpleDecompilerBridge.OptionDefinition> options = 
            SimpleDecompilerBridge.getOptionsByCategory("重命名选项");
        
        int row = 0;
        
        for (SimpleDecompilerBridge.OptionDefinition option : options) {
            String optionId = option.getId();
            String description = option.getDescription();
            String defaultValue = option.getDefaultValue();
            
            if ("urc".equals(optionId)) {
                // 用户重命名器类文本框
                HBox urcBox = createUserRenamerControl(description, defaultValue);
                grid.add(urcBox, 0, row++);
            } else {
                // 普通布尔选项
                boolean boolValue = "1".equals(defaultValue);
                CheckBox checkBox = createOptionCheckBox(optionId, description, boolValue);
                grid.add(checkBox, 0, row++);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }
    
    /**
     * 创建日志级别控制
     */
    private HBox createLogLevelControl(String description) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        
        Label label = new Label("日志级别:");
        label.setStyle("-fx-font-weight: bold;");
        
        ComboBox<String> levelCombo = new ComboBox<>();
        levelCombo.getItems().addAll("TRACE", "INFO", "WARN", "ERROR");
        levelCombo.setValue("INFO");
        levelCombo.setId("logBox");
        levelCombo.setPrefWidth(120);
        
        // 添加提示信息
        if (description != null && !description.isEmpty()) {
            Tooltip tooltip = new Tooltip("log: " + description);
            tooltip.setStyle("-fx-font-size: 12px; -fx-wrap-text: true; -fx-max-width: 300;");
            Tooltip.install(levelCombo, tooltip);
        }
        
        box.getChildren().addAll(label, levelCombo);
        return box;
    }
    
    /**
     * 创建用户重命名器控制
     */
    private HBox createUserRenamerControl(String description, String defaultValue) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        
        Label label = new Label("重命名器类:");
        label.setStyle("-fx-font-weight: bold;");
        
        TextField textField = new TextField(defaultValue);
        textField.setId("urcBox");
        textField.setPrefWidth(200);
        textField.setPromptText("输入完整类名");
        
        // 添加提示信息
        if (description != null && !description.isEmpty()) {
            Tooltip tooltip = new Tooltip("urc: " + description);
            tooltip.setStyle("-fx-font-size: 12px; -fx-wrap-text: true; -fx-max-width: 300;");
            Tooltip.install(textField, tooltip);
        }
        
        box.getChildren().addAll(label, textField);
        return box;
    }
    
    /**
     * 创建外部库文件控制
     */
    private HBox createExternalLibControl(String description, String defaultValue) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        
        Label label = new Label("外部库:");
        label.setStyle("-fx-font-weight: bold;");
        
        TextField textField = new TextField(defaultValue);
        textField.setId("eBox");
        textField.setPrefWidth(200);
        textField.setPromptText("库文件路径(用;分隔)");
        
        Button browseButton = new Button("浏览");
        browseButton.setPrefSize(60, 25);
        browseButton.setOnAction(e -> browseExternalLibraries(textField));
        
        // 添加提示信息
        if (description != null && !description.isEmpty()) {
            Tooltip tooltip = new Tooltip("e: " + description);
            tooltip.setStyle("-fx-font-size: 12px; -fx-wrap-text: true; -fx-max-width: 300;");
            Tooltip.install(textField, tooltip);
        }
        
        box.getChildren().addAll(label, textField, browseButton);
        return box;
    }
    
    /**
     * 浏览外部库文件
     */
    private void browseExternalLibraries(TextField textField) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择外部库文件");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("库文件", "*.jar", "*.zip"),
            new FileChooser.ExtensionFilter("所有文件", "*.*")
        );
        
        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(primaryStage);
        if (selectedFiles != null && !selectedFiles.isEmpty()) {
            String paths = selectedFiles.stream()
                .map(File::getAbsolutePath)
                .collect(java.util.stream.Collectors.joining(";"));
            textField.setText(paths);
        }
    }
    
    private ScrollPane createCompactOutputOptionsGrid() {
        return createOptionsGridByCategory("输出控制");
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
        // 基于选项集合创建复选框，确保与选项管理系统一致
        CheckBox checkBox = new CheckBox(labelText + " (" + optionId + ")");
        checkBox.setSelected(defaultValue);
        checkBox.setId(optionId + "Box");
        
        // 从选项描述集合中获取提示信息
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
     * 根据类别动态创建选项网格
     */
    private ScrollPane createOptionsGridByCategory(String category) {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        
        List<SimpleDecompilerBridge.OptionDefinition> options = 
            SimpleDecompilerBridge.getOptionsByCategory(category);
        
        int row = 0;
        int col = 0;
        
        for (SimpleDecompilerBridge.OptionDefinition option : options) {
            boolean defaultValue = "1".equals(option.getDefaultValue());
            CheckBox checkBox = createOptionCheckBox(
                option.getId(), 
                option.getDescription(), 
                defaultValue
            );
            grid.add(checkBox, col, row++);
            
            // 每列最多6个选项
            if (row >= 6) {
                row = 0;
                col++;
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        return scrollPane;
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
        
        // 添加自动保存配置的事件监听器
        addAutoSaveListeners();
    }
    
    /**
     * 添加自动保存配置的事件监听器
     */
    private void addAutoSaveListeners() {
        // 监听选项变化并自动保存
        addOptionChangeListeners();
        
        // 监听窗口关闭事件
        primaryStage.setOnCloseRequest(e -> {
            saveAllConfig();
        });
    }
    
    /**
     * 为选项控件添加变化监听器
     */
    private void addOptionChangeListeners() {
        // 遍历所有子节点，为选项控件添加监听器
        for (javafx.scene.Node child : getChildren()) {
            if (child instanceof HBox) {
                HBox hbox = (HBox) child;
                for (javafx.scene.Node hboxChild : hbox.getChildren()) {
                    if (hboxChild instanceof VBox) {
                        addListenersToVBox((VBox) hboxChild);
                    }
                }
            }
        }
    }
    
    /**
     * 为VBox中的控件添加监听器
     */
    private void addListenersToVBox(VBox vbox) {
        for (javafx.scene.Node node : vbox.getChildren()) {
            if (node instanceof TabPane) {
                addListenersToTabPane((TabPane) node);
            } else if (node instanceof VBox) {
                addListenersToVBox((VBox) node);
            }
        }
    }
    
    /**
     * 为TabPane中的控件添加监听器
     */
    private void addListenersToTabPane(TabPane tabPane) {
        for (Tab tab : tabPane.getTabs()) {
            if (tab.getContent() instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) tab.getContent();
                if (scrollPane.getContent() instanceof GridPane) {
                    addListenersToGridPane((GridPane) scrollPane.getContent());
                }
            }
        }
    }
    
    /**
     * 为GridPane中的选项控件添加监听器
     */
    private void addListenersToGridPane(GridPane gridPane) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (node instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) node;
                // 添加选中状态变化监听器
                checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    scheduleAutoSave();
                });
            } else if (node instanceof HBox) {
                addListenersToHBox((HBox) node);
            }
        }
    }
    
    /**
     * 为HBox中的特殊控件添加监听器
     */
    private void addListenersToHBox(HBox hBox) {
        for (javafx.scene.Node node : hBox.getChildren()) {
            if (node instanceof ComboBox) {
                ComboBox<?> combo = (ComboBox<?>) node;
                combo.valueProperty().addListener((obs, oldVal, newVal) -> {
                    scheduleAutoSave();
                });
            } else if (node instanceof TextField) {
                TextField textField = (TextField) node;
                textField.textProperty().addListener((obs, oldVal, newVal) -> {
                    scheduleAutoSave();
                });
            }
        }
    }
    
    // 自动保存调度相关
    private java.util.Timer autoSaveTimer;
    private static final int AUTO_SAVE_DELAY = 2000; // 2秒延迟
    
    /**
     * 调度自动保存
     */
    private void scheduleAutoSave() {
        if (autoSaveTimer != null) {
            autoSaveTimer.cancel();
        }
        
        autoSaveTimer = new java.util.Timer();
        autoSaveTimer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    saveAllConfig();
                });
            }
        }, AUTO_SAVE_DELAY);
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
            fileModel.addFiles(files);
            updateFileListDisplay();
            
            // 保存第一个文件的父目录作为下次的初始目录
            lastInputPath = files.get(0).getParent();
            saveAllConfig();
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
                fileModel.addFiles(files);
                updateFileListDisplay();
                
                // 保存选择的目录作为下次的初始目录
                lastInputPath = selectedDirectory.getAbsolutePath();
                saveAllConfig();
                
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
        for (File file : fileModel.getSelectedFiles()) {
            fileList.getItems().add(file.getName());
        }
    }
    
    /**
     * 移除选中的文件
     */
    private void removeSelectedFile() {
        int selectedIndex = fileList.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            File removedFile = fileModel.removeFileAt(selectedIndex);
            if (removedFile != null) {
                updateFileListDisplay();
                resultArea.appendText(String.format("已移除文件: %s\n", removedFile.getName()));
                
                // 保存配置
                saveAllConfig();
            }
        } else {
            showAlert("操作失败", "请先选择要移除的文件");
        }
    }
    
    /**
     * 清空文件列表
     */
    private void clearSelectedFiles() {
        if (fileModel.hasFiles()) {
            int count = fileModel.getFileCount();
            fileModel.clearFiles();
            updateFileListDisplay();
            resultArea.appendText(String.format("已清空 %d 个文件\n", count));
            
            // 保存配置
            saveAllConfig();
        } else {
            resultArea.appendText("文件列表已为空\n");
        }
    }
    
    private void startDecompilation() {
        String outputPath = outputField.getText();
        if (!fileModel.hasFiles()) {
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
        
        // 验证前置条件
        DecompileService.ValidationResult validation = decompileService.validateDecompilePreconditions(outputDir);
        if (!validation.isValid()) {
            showAlert("验证失败", validation.getMessage());
            return;
        }
        
        decompileButton.setDisable(true);
        progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        statusLabel.setText("正在反编译...");
        resultArea.appendText("开始反编译...\n");
        
        // 使用服务层执行反编译
        Map<String, String> options = getSelectedOptions();
        decompileService.decompile(outputDir, options,
            progress -> javafx.application.Platform.runLater(() -> {
                progressBar.setProgress(progress);
                statusLabel.setText(String.format("反编译进度: %.0f%%", progress * 100));
            }),
            batchResult -> javafx.application.Platform.runLater(() -> {
                displayBatchSummary(batchResult);
                updateRecentFilesAfterDecompile();
                finishDecompilation();
            })
        );
    }
    
    private Map<String, String> getSelectedOptions() {
        Map<String, String> options = SimpleDecompilerBridge.getDefaultOptions();
        
        // 基于选项集合统一收集所有标签页中的设置
        collectOptionsFromTabs(options);
        
        // 添加库文件路径信息
        if (fileModel.hasLibraryFiles()) {
            String libPaths = fileModel.getLibraryFiles().stream()
                .map(File::getAbsolutePath)
                .collect(java.util.stream.Collectors.joining(";"));
            options.put("e", libPaths);
            resultArea.appendText(String.format("使用外部库文件: %d 个\n", fileModel.getLibraryFileCount()));
        }
        
        // 验证和标准化选项值
        validateAndStandardizeOptions(options);
        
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
     * 验证和标准化选项值
     */
    private void validateAndStandardizeOptions(Map<String, String> options) {
        // 遍历所有已知选项进行验证
        for (SimpleDecompilerBridge.OptionDefinition option : SimpleDecompilerBridge.getOptionDefinitions()) {
            String optionId = option.getId();
            String currentValue = options.get(optionId);
            
            if (currentValue != null) {
                // 验证选项值
                if (!SimpleDecompilerBridge.isValidOptionValue(optionId, currentValue)) {
                    // 使用默认值替代无效值
                    options.put(optionId, option.getDefaultValue());
                    resultArea.appendText(String.format("警告: 选项 %s 的值无效，已重置为默认值\n", optionId));
                }
            } else {
                // 确保所有选项都有值
                options.put(optionId, option.getDefaultValue());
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
            } else if (node instanceof HBox) {
                // 处理特殊控件
                collectOptionsFromHBox((HBox) node, options);
            }
        }
    }
    
    /**
     * 从HBox中收集特殊选项
     */
    private void collectOptionsFromHBox(HBox hBox, Map<String, String> options) {
        for (javafx.scene.Node node : hBox.getChildren()) {
            if (node instanceof ComboBox && "logBox".equals(node.getId())) {
                ComboBox<String> combo = (ComboBox<String>) node;
                options.put("log", combo.getValue());
            } else if (node instanceof TextField) {
                TextField textField = (TextField) node;
                String id = textField.getId();
                if ("urcBox".equals(id)) {
                    options.put("urc", textField.getText());
                } else if ("eBox".equals(id)) {
                    options.put("e", textField.getText());
                }
            }
        }
    }
    
    /**
     * 添加库文件（类似选择文件的体验）
     */
    private void addLibraryFiles() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择外部库文件");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("库文件", "*.jar", "*.zip"),
            new FileChooser.ExtensionFilter("Java文件", "*.class", "*.jar"),
            new FileChooser.ExtensionFilter("所有文件", "*.*")
        );
        
        // 设置初始目录为上次使用的路径
        File initialDir = new File(lastInputPath);
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }
        
        List<File> files = fileChooser.showOpenMultipleDialog(primaryStage);
        if (files != null && !files.isEmpty()) {
            int addedCount = 0;
            for (File file : files) {
                if (FileSelectionModel.isValidLibraryFile(file)) {
                    fileModel.addLibraryFile(file);
                    addedCount++;
                    resultArea.appendText(String.format("已添加库文件: %s\n", file.getName()));
                }
            }
            
            if (addedCount > 0) {
                updateLibraryListDisplay();
                // 保存第一个文件的父目录作为下次的初始目录
                lastInputPath = files.get(0).getParent();
                saveAllConfig();
                resultArea.appendText(String.format("成功添加 %d 个库文件\n", addedCount));
            } else {
                showAlert("添加失败", "所选文件中没有有效的库文件或已存在");
            }
        }
    }
    
    /**
     * 移除选中的库文件
     */
    private void removeSelectedLibrary() {
        int selectedIndex = libraryListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            File removedFile = fileModel.removeLibraryFileAt(selectedIndex);
            if (removedFile != null) {
                updateLibraryListDisplay();
                resultArea.appendText(String.format("已移除库文件: %s\n", removedFile.getName()));
            }
        } else {
            showAlert("操作失败", "请先选择要移除的库文件");
        }
    }
    
    /**
     * 清空库文件列表
     */
    private void clearLibraryFiles() {
        if (fileModel.hasLibraryFiles()) {
            int count = fileModel.getLibraryFileCount();
            fileModel.clearLibraryFiles();
            updateLibraryListDisplay();
            resultArea.appendText(String.format("已清空 %d 个库文件\n", count));
        } else {
            resultArea.appendText("库文件列表已为空\n");
        }
    }
    
    /**
     * 更新库文件显示列表
     */
    private void updateLibraryListDisplay() {
        javafx.collections.ObservableList<String> items = libraryListView.getItems();
        items.clear();
        for (File file : fileModel.getLibraryFiles()) {
            items.add(file.getName());
        }
    }
    
    /**
     * 验证是否为有效的库文件
     */
    private boolean isValidLibraryFile(File file) {
        return FileSelectionModel.isValidLibraryFile(file);
    }
    

    
    private void displaySingleResult(SimpleDecompilerBridge.DecompileResult result) {
        if (result.isSuccess()) {
            resultArea.appendText("✓ 成功反编译: " + result.getFileName() + "\n");
            resultArea.appendText("  输出路径: " + result.getOutputPath() + "\n");
        } else {
            resultArea.appendText("✗ 反编译失败: " + result.getMessage() + "\n");
        }
    }
    
    private void displayBatchResult(SimpleDecompilerBridge.BatchDecompileResult result) {
        resultArea.appendText(String.format("批量反编译完成: %d 成功, %d 失败 (%.2f%% 成功率)\n", 
                                          result.getSuccessCount(), 
                                          result.getFailureCount(), 
                                          result.getSuccessRate()));
        
        for (SimpleDecompilerBridge.DecompileResult singleResult : result.getResults()) {
            if (singleResult.isSuccess()) {
                resultArea.appendText("✓ " + singleResult.getFileName() + "\n");
            } else {
                resultArea.appendText("✗ " + singleResult.getFileName() + ": " + singleResult.getMessage() + "\n");
            }
        }
    }
    
    private void displayBatchSummary(SimpleDecompilerBridge.BatchDecompileResult result) {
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
            fileModel.addFiles(validFiles);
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
        return FileSelectionModel.isValidJavaFile(file);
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
        
        Menu configMenu = new Menu("配置");
        MenuItem saveConfigItem = new MenuItem("保存配置");
        saveConfigItem.setOnAction(e -> saveAllConfig());
        
        MenuItem resetConfigItem = new MenuItem("重置配置");
        resetConfigItem.setOnAction(e -> resetAllConfiguration());
        
        MenuItem deleteConfigItem = new MenuItem("删除配置文件");
        deleteConfigItem.setOnAction(e -> deleteAllConfigurationFiles());
        
        MenuItem reloadConfigItem = new MenuItem("重新加载配置");
        reloadConfigItem.setOnAction(e -> {
            loadAllConfig();
            initializeUIFromConfig();
            resultArea.appendText("配置已重新加载\n");
        });
        
        configMenu.getItems().addAll(saveConfigItem, resetConfigItem, deleteConfigItem, new SeparatorMenuItem(), reloadConfigItem);
        
        Menu helpMenu = new Menu("帮助");
        MenuItem aboutItem = new MenuItem("关于");
        aboutItem.setOnAction(e -> showAboutDialog());
        
        MenuItem diagnosticsItem = new MenuItem("系统诊断");
        diagnosticsItem.setOnAction(e -> showDiagnostics());
        
        helpMenu.getItems().addAll(aboutItem, diagnosticsItem);
        
        menuBar.getMenus().addAll(fileMenu, configMenu, helpMenu);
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
        if (file.exists() && FileSelectionModel.isValidJavaFile(file)) {
            fileModel.clearFiles();
            fileModel.addFile(file);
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
            // 忽略错误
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
            // 忽略错误
        }
    }
    
    /**
     * 加载所有配置
     */
    private void loadAllConfig() {
        configManager.loadAllConfig();
        
        // 更新本地变量
        lastInputPath = configManager.getLastInputPath();
        lastOutputPath = configManager.getLastOutputPath();
        recentFiles.clear();
        recentFiles.addAll(configManager.getRecentFiles());
        
        // 更新库文件列表
        fileModel.clearLibraryFiles();
        for (String libPath : configManager.getLibraryFiles()) {
            File libFile = new File(libPath);
            if (libFile.exists()) {
                fileModel.addLibraryFile(libFile);
            }
        }
        
        resultArea.appendText("配置已加载\n");
    }
    
    /**
     * 保存所有配置
     */
    private void saveAllConfig() {
        // 更新配置管理器中的数据
        configManager.setLastInputPath(lastInputPath);
        configManager.setLastOutputPath(lastOutputPath);
        
        // 保存选项配置
        Map<String, String> currentOptions = getSelectedOptions();
        configManager.setOptionConfig(currentOptions);
        
        // 保存库文件配置
        List<String> libPaths = new ArrayList<>();
        for (File libFile : fileModel.getLibraryFiles()) {
            libPaths.add(libFile.getAbsolutePath());
        }
        configManager.setLibraryFiles(libPaths);
        
        // 保存最近文件
        configManager.clearRecentFiles();
        for (String recentFile : recentFiles) {
            configManager.addToRecentFiles(recentFile);
        }
        
        configManager.saveAllConfig();
        resultArea.appendText("配置已保存\n");
    }
    
    /**
     * 从配置初始化UI状态
     */
    private void initializeUIFromConfig() {
        try {
            // 初始化选项状态
            initializeOptionsFromConfig();
            
            // 初始化库文件显示
            updateLibraryListDisplay();
            
            // 初始化最近文件菜单
            if (menuBar.getMenus().size() > 0) {
                Menu fileMenu = menuBar.getMenus().get(0);
                if (fileMenu.getItems().size() > 1) {
                    MenuItem recentItem = fileMenu.getItems().get(1);
                    if (recentItem instanceof Menu) {
                        updateRecentFilesMenu((Menu) recentItem);
                    }
                }
            }
            
            resultArea.appendText("UI状态已根据配置初始化\n");
        } catch (Exception e) {
            resultArea.appendText("初始化UI配置时出错: " + e.getMessage() + "\n");
            System.err.println("初始化UI配置失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 从配置初始化选项状态
     */
    private void initializeOptionsFromConfig() {
        Map<String, String> optionConfig = configManager.getOptionConfig();
        
        // 遍历所有选项控件并设置值
        for (javafx.scene.Node child : getChildren()) {
            if (child instanceof HBox) {
                HBox hbox = (HBox) child;
                for (javafx.scene.Node hboxChild : hbox.getChildren()) {
                    if (hboxChild instanceof VBox) {
                        setOptionsFromConfigInVBox((VBox) hboxChild, optionConfig);
                    }
                }
            }
        }
    }
    
    /**
     * 在VBox中根据配置设置选项
     */
    private void setOptionsFromConfigInVBox(VBox vbox, Map<String, String> optionConfig) {
        for (javafx.scene.Node node : vbox.getChildren()) {
            if (node instanceof TabPane) {
                setOptionsFromConfigInTabPane((TabPane) node, optionConfig);
            } else if (node instanceof VBox) {
                setOptionsFromConfigInVBox((VBox) node, optionConfig);
            }
        }
    }
    
    /**
     * 在TabPane中根据配置设置选项
     */
    private void setOptionsFromConfigInTabPane(TabPane tabPane, Map<String, String> optionConfig) {
        for (Tab tab : tabPane.getTabs()) {
            if (tab.getContent() instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) tab.getContent();
                if (scrollPane.getContent() instanceof GridPane) {
                    setOptionsFromConfigInGridPane((GridPane) scrollPane.getContent(), optionConfig);
                }
            }
        }
    }
    
    /**
     * 在GridPane中根据配置设置选项
     */
    private void setOptionsFromConfigInGridPane(GridPane gridPane, Map<String, String> optionConfig) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (node instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) node;
                String id = checkBox.getId();
                if (id != null && id.endsWith("Box")) {
                    String optionKey = id.substring(0, id.length() - 3);
                    String value = optionConfig.get(optionKey);
                    if (value != null) {
                        checkBox.setSelected("1".equals(value));
                    }
                }
            } else if (node instanceof HBox) {
                // 处理特殊控件
                setSpecialOptionsFromConfig((HBox) node, optionConfig);
            }
        }
    }
    
    /**
     * 设置特殊选项控件的值
     */
    private void setSpecialOptionsFromConfig(HBox hBox, Map<String, String> optionConfig) {
        for (javafx.scene.Node node : hBox.getChildren()) {
            if (node instanceof ComboBox && "logBox".equals(node.getId())) {
                ComboBox<String> combo = (ComboBox<String>) node;
                String logValue = optionConfig.get("log");
                if (logValue != null) {
                    combo.setValue(logValue);
                }
            } else if (node instanceof TextField) {
                TextField textField = (TextField) node;
                String id = textField.getId();
                if ("urcBox".equals(id)) {
                    String urcValue = optionConfig.get("urc");
                    if (urcValue != null) {
                        textField.setText(urcValue);
                    }
                } else if ("eBox".equals(id)) {
                    String eValue = optionConfig.get("e");
                    if (eValue != null) {
                        textField.setText(eValue);
                    }
                }
            }
        }
    }
    
    /**
     * 重置所有配置到默认值
     */
    private void resetAllConfiguration() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("确认重置");
        confirmAlert.setHeaderText("重置所有配置");
        confirmAlert.setContentText("确定要将所有配置重置为默认值吗？此操作不可撤销。\n\n将重置:\n- 所有选项设置\n- 库文件列表\n- 最近文件列表\n- 路径设置");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                try {
                    configManager.resetAllConfig();
                    
                    // 重新加载配置
                    loadAllConfig();
                    initializeUIFromConfig();
                    
                    resultArea.appendText("所有配置已重置为默认值\n");
                    showAlert("重置完成", "所有配置已成功重置为默认值");
                } catch (Exception e) {
                    resultArea.appendText("重置配置失败: " + e.getMessage() + "\n");
                    showAlert("重置失败", "重置配置时发生错误: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * 删除所有配置文件
     */
    private void deleteAllConfigurationFiles() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("确认删除");
        confirmAlert.setHeaderText("删除所有配置文件");
        confirmAlert.setContentText("确定要删除所有配置文件吗？此操作不可撤销。\n\n将删除:\n- paths_config.properties\n- options_config.properties\n- libraries_config.properties\n- recent_files.txt\n\n程序将使用默认配置重新启动。");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                try {
                    configManager.deleteAllConfigFiles();
                    
                    // 重新初始化UI
                    initializeUIFromConfig();
                    
                    resultArea.appendText("所有配置文件已删除，使用默认配置\n");
                    showAlert("删除完成", "所有配置文件已成功删除，程序将使用默认配置");
                } catch (Exception e) {
                    resultArea.appendText("删除配置文件失败: " + e.getMessage() + "\n");
                    showAlert("删除失败", "删除配置文件时发生错误: " + e.getMessage());
                }
            }
        });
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
        for (File file : fileModel.getSelectedFiles()) {
            addToRecentFiles(file.getAbsolutePath());
        }
    }
    
    private void previewSelectedFile() {
        if (!fileModel.hasFiles()) {
            showAlert("预览失败", "请先选择要预览的文件");
            return;
        }
        
        String previewInfo = decompileService.previewSelectedFiles();
        resultArea.appendText(previewInfo + "\n");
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
    
    /**
     * 显示诊断信息
     */
    private void showDiagnostics() {
        StringBuilder diagInfo = new StringBuilder();
        diagInfo.append("系统诊断信息\n");
        diagInfo.append("=".repeat(50)).append("\n\n");
        
        // Java环境信息
        diagInfo.append("Java环境信息:\n");
        diagInfo.append("  Java版本: ").append(System.getProperty("java.version")).append("\n");
        diagInfo.append("  Java供应商: ").append(System.getProperty("java.vendor")).append("\n");
        diagInfo.append("  Java主目录: ").append(System.getProperty("java.home")).append("\n");
        diagInfo.append("  操作系统: ").append(System.getProperty("os.name")).append(" ")
                .append(System.getProperty("os.version")).append("\n\n");
        
        // 内存信息
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();
        
        diagInfo.append("内存信息:\n");
        diagInfo.append(String.format("  已使用内存: %.2f MB\n", usedMemory / (1024.0 * 1024.0)));
        diagInfo.append(String.format("  总内存: %.2f MB\n", totalMemory / (1024.0 * 1024.0)));
        diagInfo.append(String.format("  最大内存: %.2f MB\n", maxMemory / (1024.0 * 1024.0)));
        diagInfo.append(String.format("  使用率: %.1f%%\n\n", (double) usedMemory / maxMemory * 100));
        
        // 文件信息
        diagInfo.append("当前文件状态:\n");
        diagInfo.append("  选择的文件数量: ").append(fileModel.getFileCount()).append("\n");
        diagInfo.append("  库文件数量: ").append(fileModel.getLibraryFileCount()).append("\n");
        diagInfo.append("  输出目录: ").append(outputField.getText()).append("\n\n");
        
        // 选项统计
        Map<String, Map<String, String>> allOptions = SimpleDecompilerBridge.getAllOptionInfo();
        long enabledOptions = allOptions.values().stream()
            .mapToLong(info -> "1".equals(info.get("value")) ? 1 : 0)
            .sum();
        
        diagInfo.append("选项配置:\n");
        diagInfo.append("  总选项数: ").append(allOptions.size()).append("\n");
        diagInfo.append("  启用选项: ").append(enabledOptions).append("\n");
        diagInfo.append("  禁用选项: ").append(allOptions.size() - enabledOptions).append("\n\n");
        
        // 显示诊断信息
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("系统诊断信息");
        alert.setHeaderText("Fernflower反编译工具诊断报告");
        alert.setContentText(diagInfo.toString());
        
        // 设置对话框大小
        javafx.scene.control.TextArea textArea = new javafx.scene.control.TextArea(diagInfo.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        
        javafx.scene.layout.GridPane expContent = new javafx.scene.layout.GridPane();
        expContent.setMaxWidth(Double.MAX_VALUE);
        expContent.add(new javafx.scene.control.Label("详细诊断信息:"), 0, 0);
        expContent.add(textArea, 0, 1);
        
        alert.getDialogPane().setExpandableContent(expContent);
        alert.getDialogPane().setExpanded(true);
        
        alert.showAndWait();
    }
}