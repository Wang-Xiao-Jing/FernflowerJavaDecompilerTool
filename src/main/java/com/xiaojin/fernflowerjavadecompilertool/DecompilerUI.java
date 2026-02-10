package com.xiaojin.fernflowerjavadecompilertool;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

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
    private final CheckBox batchModeCheckBox;
    private final ListView<String> fileList;
    private final MenuBar menuBar;
    private final java.util.List<String> recentFiles;
    private final DecompilerLogger decompilerLogger;
    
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
        
        batchModeCheckBox = new CheckBox("批量模式");
        
        fileList = new ListView<>();
        fileList.setPrefHeight(100);
        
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
        setPadding(new Insets(20));
        setSpacing(15);
        
        // 标题
        Label titleLabel = new Label("Fernflower Java反编译工具");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        // 输入区域
        VBox inputBox = createInputSection();
        
        // 选项区域
        VBox optionsBox = createOptionsSection();
        
        // 控制按钮区域
        HBox buttonBox = createButtonSection();
        
        // 结果显示区域
        VBox resultBox = createResultSection();
        
        // 状态栏
        HBox statusBox = new HBox(10, statusLabel, progressBar);
        
        // 设置事件处理器
        setupEventHandlers();
        statusBox.setAlignment(Pos.CENTER_LEFT);
        
        getChildren().addAll(
            titleLabel,
            inputBox,
            optionsBox,
            buttonBox,
            resultBox,
            statusBox
        );
    }
    
    private VBox createInputSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label inputLabel = new Label("输入文件:");
        Button browseInputButton = new Button("浏览...");
        browseInputButton.setOnAction(e -> browseInputFile());
        HBox inputRow = new HBox(10, inputField, browseInputButton);
        inputRow.setAlignment(Pos.CENTER_LEFT);
        
        Label outputLabel = new Label("输出目录:");
        Button browseOutputButton = new Button("浏览...");
        browseOutputButton.setOnAction(e -> browseOutputDirectory());
        HBox outputRow = new HBox(10, outputField, browseOutputButton);
        outputRow.setAlignment(Pos.CENTER_LEFT);
        
        box.getChildren().addAll(inputLabel, inputRow, outputLabel, outputRow);
        return box;
    }
    
    private VBox createOptionsSection() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        
        Label optionsLabel = new Label("反编译选项:");
        
        // 创建选项网格
        GridPane optionsGrid = new GridPane();
        optionsGrid.setHgap(20);
        optionsGrid.setVgap(8);
        
        // 常用选项
        CheckBox rbrBox = new CheckBox("隐藏桥接方法 (rbr)");
        rbrBox.setSelected(true);
        rbrBox.setId("rbrBox");
        
        CheckBox rsyBox = new CheckBox("隐藏synthetic成员 (rsy)");
        rsyBox.setSelected(false);
        rsyBox.setId("rsyBox");
        
        CheckBox dinBox = new CheckBox("反编译内部类 (din)");
        dinBox.setSelected(true);
        dinBox.setId("dinBox");
        
        CheckBox dgsBox = new CheckBox("反编译泛型签名 (dgs)");
        dgsBox.setSelected(false);
        dgsBox.setId("dgsBox");
        
        CheckBox dc4Box = new CheckBox("折叠1.4类引用 (dc4)");
        dc4Box.setSelected(true);
        dc4Box.setId("dc4Box");
        
        CheckBox dasBox = new CheckBox("反编译断言 (das)");
        dasBox.setSelected(true);
        dasBox.setId("dasBox");
        
        CheckBox hesBox = new CheckBox("隐藏空super()调用 (hes)");
        hesBox.setSelected(true);
        hesBox.setId("hesBox");
        
        CheckBox hdcBox = new CheckBox("隐藏空默认构造函数 (hdc)");
        hdcBox.setSelected(true);
        hdcBox.setId("hdcBox");
        
        // 高级选项
        CheckBox nerBox = new CheckBox("假设返回不抛异常 (ner)");
        nerBox.setSelected(true);
        nerBox.setId("nerBox");
        
        CheckBox denBox = new CheckBox("反编译枚举 (den)");
        denBox.setSelected(true);
        denBox.setId("denBox");
        
        CheckBox rgnBox = new CheckBox("移除getClass()调用 (rgn)");
        rgnBox.setSelected(true);
        rgnBox.setId("rgnBox");
        
        CheckBox litBox = new CheckBox("原样输出数字字面量 (lit)");
        litBox.setSelected(false);
        litBox.setId("litBox");
        
        CheckBox ascBox = new CheckBox("编码非ASCII字符 (asc)");
        ascBox.setSelected(false);
        ascBox.setId("ascBox");
        
        CheckBox btoBox = new CheckBox("int 1作boolean true (bto)");
        btoBox.setSelected(true);
        btoBox.setId("btoBox");
        
        CheckBox fdiBox = new CheckBox("反内联finally结构 (fdi)");
        fdiBox.setSelected(true);
        fdiBox.setId("fdiBox");
        
        CheckBox renBox = new CheckBox("重命名模糊类 (ren)");
        renBox.setSelected(false);
        renBox.setId("renBox");
        
        optionsGrid.add(rbrBox, 0, 0);
        optionsGrid.add(rsyBox, 1, 0);
        optionsGrid.add(dinBox, 0, 1);
        optionsGrid.add(dgsBox, 1, 1);
        optionsGrid.add(dc4Box, 0, 2);
        optionsGrid.add(dasBox, 1, 2);
        optionsGrid.add(hesBox, 0, 3);
        optionsGrid.add(hdcBox, 1, 3);
        optionsGrid.add(nerBox, 0, 4);
        optionsGrid.add(denBox, 1, 4);
        optionsGrid.add(rgnBox, 0, 5);
        optionsGrid.add(litBox, 1, 5);
        optionsGrid.add(ascBox, 0, 6);
        optionsGrid.add(btoBox, 1, 6);
        optionsGrid.add(fdiBox, 0, 7);
        optionsGrid.add(renBox, 1, 7);
        
        box.getChildren().addAll(optionsLabel, optionsGrid, batchModeCheckBox);
        return box;
    }
    
    private HBox createButtonSection() {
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
    
    private void setupEventHandlers() {
        // 反编译按钮
        decompileButton.setOnAction(e -> startDecompilation());
        
        // 批量模式切换
        batchModeCheckBox.setOnAction(e -> toggleBatchMode());
    }
    
    private void browseInputFile() {
        if (batchModeCheckBox.isSelected()) {
            // 批量模式：显示选择对话框让用户选择文件或文件夹
            showBatchSelectionDialog();
        } else {
            // 单文件模式：显示文件选择对话框
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("选择要反编译的文件");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Java文件和压缩包", "*.class", "*.jar", "*.zip"),
                new FileChooser.ExtensionFilter("Java文件", "*.class", "*.jar"),
                new FileChooser.ExtensionFilter("压缩文件", "*.zip", "*.jar"),
                new FileChooser.ExtensionFilter("所有文件", "*.*")
            );
            
            File selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile != null) {
                selectedFiles = new ArrayList<>();
                selectedFiles.add(selectedFile);
                inputField.setText(selectedFile.getAbsolutePath());
                
                // 保存文件的父目录作为下次的初始目录
                lastInputPath = selectedFile.getParent();
                savePaths();
            }
        }
    }
    
    /**
     * 批量选择对话框 - 支持选择文件或文件夹
     */
    private void showBatchSelectionDialog() {
        // 创建自定义对话框
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("批量选择");
        dialog.setHeaderText("请选择要反编译的文件或文件夹");
        
        // 创建按钮
        ButtonType selectFilesBtn = new ButtonType("选择文件", ButtonBar.ButtonData.OK_DONE);
        ButtonType selectFolderBtn = new ButtonType("选择文件夹", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("取消", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        dialog.getDialogPane().getButtonTypes().addAll(selectFilesBtn, selectFolderBtn, cancelBtn);
        
        // 显示对话框
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent()) {
            if (result.get() == selectFilesBtn) {
                // 选择多个文件
                selectMultipleFiles();
            } else if (result.get() == selectFolderBtn) {
                // 选择文件夹
                selectFolder();
            }
        }
    }
    
    /**
     * 选择多个文件
     */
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
            inputField.setText(selectedFiles.size() + " 个文件已选择");
            
            // 保存第一个文件的父目录作为下次的初始目录
            lastInputPath = files.get(0).getParent();
            savePaths();
        }
    }
    
    /**
     * 选择文件夹
     */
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
            // 递归收集文件夹中的所有有效文件
            List<File> files = collectValidFiles(selectedDirectory);
            if (!files.isEmpty()) {
                selectedFiles = files;
                updateFileListDisplay();
                inputField.setText(selectedDirectory.getAbsolutePath() + " (文件夹，共" + files.size() + "个文件)");
                
                // 保存选择的目录作为下次的初始目录
                lastInputPath = selectedDirectory.getAbsolutePath();
                savePaths();
            } else {
                showAlert("无有效文件", "选定的文件夹中没有找到.class、.jar或.zip文件");
            }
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
    
    private void toggleBatchMode() {
        selectedFiles.clear();
        inputField.clear();
        fileList.getItems().clear();
        if (batchModeCheckBox.isSelected()) {
            inputField.setPromptText("点击浏览选择多个文件");
        } else {
            inputField.setPromptText("选择要反编译的.class或.jar文件");
        }
    }
    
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
                
                if (batchModeCheckBox.isSelected()) {
                    // 批量反编译，显示具体进度
                    int totalFiles = selectedFiles.size();
                    int processedFiles = 0;
                    List<SimpleDecompiler.DecompileResult> results = new ArrayList<>();
                    int successCount = 0;
                    int failureCount = 0;
                    
                    for (int i = 0; i < totalFiles; i++) {
                        File file = selectedFiles.get(i);
                        final int currentIndex = i + 1;
                        
                        // 更新进度
                        javafx.application.Platform.runLater(() -> {
                            double progress = (double) currentIndex / totalFiles;
                            progressBar.setProgress(progress);
                            statusLabel.setText(String.format("正在反编译 (%d/%d): %s", 
                                currentIndex, totalFiles, file.getName()));
                        });
                        
                        // 执行单个文件反编译
                        SimpleDecompiler.DecompileResult result = 
                            SimpleDecompiler.decompile(file, outputDir, options);
                        results.add(result);
                        
                        if (result.isSuccess()) {
                            successCount++;
                        } else {
                            failureCount++;
                        }
                        
                        processedFiles++;
                        
                        // 显示每个文件的结果
                        javafx.application.Platform.runLater(() -> {
                            if (result.isSuccess()) {
                                resultArea.appendText(String.format("✓ [%d/%d] %s - 成功\n", 
                                    currentIndex, totalFiles, file.getName()));
                            } else {
                                resultArea.appendText(String.format("✗ [%d/%d] %s - 失败: %s\n", 
                                    currentIndex, totalFiles, file.getName(), result.getMessage()));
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
                    
                    // 显示最终结果
                    SimpleDecompiler.BatchDecompileResult batchResult = 
                        new SimpleDecompiler.BatchDecompileResult(results, successCount, failureCount);
                    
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
                    
                    SimpleDecompiler.DecompileResult result = 
                        SimpleDecompiler.decompile(selectedFiles.get(0), outputDir, options);
                    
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
        Map<String, String> options = SimpleDecompiler.getDefaultOptions();
        
        // 获取所有选项复选框的状态
        VBox optionsBox = (VBox) getChildren().get(2); // 选项区域是第3个子元素
        GridPane optionsGrid = (GridPane) optionsBox.getChildren().get(1); // GridPane是选项区域的第二个子元素
        
        // 遍历GridPane中的所有CheckBox
        for (javafx.scene.Node node : optionsGrid.getChildren()) {
            if (node instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) node;
                String id = checkBox.getId();
                if (id != null && id.length() >= 3) {
                    String optionKey = id.substring(0, 3); // 提取前3个字符作为选项键
                    options.put(optionKey, checkBox.isSelected() ? "1" : "0");
                }
            }
        }
        
        // 特殊处理一些默认值不同的选项
        // rsy默认应该是0
        if (!options.containsKey("rsy")) {
            options.put("rsy", "0");
        }
        // dgs默认应该是0
        if (!options.containsKey("dgs")) {
            options.put("dgs", "0");
        }
        // ren默认应该是0
        if (!options.containsKey("ren")) {
            options.put("ren", "0");
        }
        // lit默认应该是0
        if (!options.containsKey("lit")) {
            options.put("lit", "0");
        }
        // asc默认应该是0
        if (!options.containsKey("asc")) {
            options.put("asc", "0");
        }
        
        return options;
    }
    
    private void displaySingleResult(SimpleDecompiler.DecompileResult result) {
        if (result.isSuccess()) {
            resultArea.appendText("✓ 成功反编译: " + result.getFileName() + "\n");
            resultArea.appendText("  输出路径: " + result.getOutputPath() + "\n");
        } else {
            resultArea.appendText("✗ 反编译失败: " + result.getMessage() + "\n");
        }
    }
    
    private void displayBatchResult(SimpleDecompiler.BatchDecompileResult result) {
        resultArea.appendText(String.format("批量反编译完成: %d 成功, %d 失败 (%.2f%% 成功率)\n", 
                                          result.getSuccessCount(), 
                                          result.getFailureCount(), 
                                          result.getSuccessRate()));
        
        for (SimpleDecompiler.DecompileResult singleResult : result.getResults()) {
            if (singleResult.isSuccess()) {
                resultArea.appendText("✓ " + singleResult.getFileName() + "\n");
            } else {
                resultArea.appendText("✗ " + singleResult.getFileName() + ": " + singleResult.getMessage() + "\n");
            }
        }
    }
    
    private void displayBatchSummary(SimpleDecompiler.BatchDecompileResult result) {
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
            if (validFiles.size() == 1) {
                // 单文件模式
                batchModeCheckBox.setSelected(false);
                selectedFiles = validFiles;
                inputField.setText(validFiles.get(0).getAbsolutePath());
            } else {
                // 批量模式
                batchModeCheckBox.setSelected(true);
                selectedFiles = validFiles;
                updateFileListDisplay();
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
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        // 递归处理子文件夹
                        validFiles.addAll(collectValidFiles(file));
                    } else if (isValidJavaOrZipFile(file)) {
                        // 添加有效文件
                        validFiles.add(file);
                    }
                }
            }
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
        openItem.setOnAction(e -> browseInputFile());
        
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
            batchModeCheckBox.setSelected(false);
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