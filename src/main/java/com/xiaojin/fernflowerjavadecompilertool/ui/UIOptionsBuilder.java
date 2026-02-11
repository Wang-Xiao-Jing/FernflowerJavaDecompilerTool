package com.xiaojin.fernflowerjavadecompilertool.ui;

import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UI选项构建器
 * 负责创建和管理反编译选项相关的UI组件
 *
 * @author xiaojin
 * @version 1.0
 */
public class UIOptionsBuilder {

	private final Map<String, Object> optionControls;

	public UIOptionsBuilder() {
		this.optionControls = new HashMap<>();
	}

	/**
	 * 获取选项控件映射
	 */
	public Map<String, Object> getOptionControls() {
		return optionControls;
	}

	/**
	 * 创建完整选项部分
	 */
	public VBox createFullOptionsSection() {
		VBox box = new VBox(15);
		box.setPadding(new Insets(10));
		box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-color: #f8f9fa;");

		Label optionsLabel = new Label("反编译选项:");
		optionsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");

		// 创建选项标签页
		TabPane tabPane = new TabPane();
		tabPane.setPrefHeight(300);
		tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

		// 基础选项标签
		Tab basicTab = new Tab("基础选项");
		basicTab.setClosable(false);
		basicTab.setContent(createBasicOptionsGrid());

		// 格式化选项标签
		Tab formatTab = new Tab("格式化");
		formatTab.setClosable(false);
		formatTab.setContent(createFormatOptionsGrid());

		// 调试选项标签
		Tab debugTab = new Tab("调试信息");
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

	/**
	 * 创建紧凑选项部分
	 */
	public VBox createCompactOptionsSection() {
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
			String optionId = option.id();
			String description = option.description();
			String defaultValue = option.defaultValue();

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
			String optionId = option.id();
			String description = option.description();
			String defaultValue = option.defaultValue();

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

		// 存储控件引用
		optionControls.put("log", levelCombo);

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

		TextField textField = new TextField(defaultValue != null ? defaultValue : "");
		textField.setPrefWidth(200);
		textField.setId("urcBox");

		// 存储控件引用
		optionControls.put("urc", textField);

		Button browseButton = new Button("浏览");
		browseButton.setOnAction(e -> {
			// TODO: 实现文件选择逻辑
		});

		// 添加提示信息
		if (description != null && !description.isEmpty()) {
			Tooltip tooltip = new Tooltip("urc: " + description);
			tooltip.setStyle("-fx-font-size: 12px; -fx-wrap-text: true; -fx-max-width: 300;");
			Tooltip.install(textField, tooltip);
		}

		box.getChildren().addAll(label, textField, browseButton);
		return box;
	}

	/**
	 * 创建外部库控制
	 */
	private HBox createExternalLibControl(String description, String defaultValue) {
		HBox box = new HBox(10);
		box.setAlignment(Pos.CENTER_LEFT);

		Label label = new Label("外部库:");
		label.setStyle("-fx-font-weight: bold;");

		TextField textField = new TextField(defaultValue != null ? defaultValue : "");
		textField.setPrefWidth(200);
		textField.setId("externalLibBox");

		// 存储控件引用
		optionControls.put("e", textField);

		Button browseButton = new Button("浏览");
		browseButton.setOnAction(e -> {
			// TODO: 实现文件选择逻辑
		});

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
	 * 创建选项复选框
	 */
	private CheckBox createOptionCheckBox(String optionId, String description, boolean defaultValue) {
		CheckBox checkBox = new CheckBox(description);
		checkBox.setSelected(defaultValue);
		checkBox.setId(optionId + "Box");

		// 存储控件引用
		optionControls.put(optionId, checkBox);

		// 添加提示信息
		Tooltip tooltip = new Tooltip(optionId + ": " + description);
		tooltip.setStyle("-fx-font-size: 12px; -fx-wrap-text: true; -fx-max-width: 300;");
		Tooltip.install(checkBox, tooltip);

		return checkBox;
	}

	/**
	 * 按类别创建选项网格
	 */
	private ScrollPane createOptionsGridByCategory(String category) {
		GridPane grid = new GridPane();
		grid.setHgap(20);
		grid.setVgap(12);
		grid.setPadding(new Insets(10));

		List<SimpleDecompilerBridge.OptionDefinition> options =
						SimpleDecompilerBridge.getOptionsByCategory(category);

		int row = 0;
		int col = 0;

		for (SimpleDecompilerBridge.OptionDefinition option : options) {
			String optionId = option.id();
			String description = option.description();
			String defaultValue = option.defaultValue();

			boolean boolValue = "1".equals(defaultValue);
			CheckBox checkBox = createOptionCheckBox(optionId, description, boolValue);
			grid.add(checkBox, col, row);

			col++;
			if (col > 1) {
				col = 0;
				row++;
			}
		}

		ScrollPane scrollPane = new ScrollPane(grid);
		scrollPane.setFitToWidth(true);
		return scrollPane;
	}

	/**
	 * 创建紧凑输出选项网格
	 */
	private ScrollPane createCompactOutputOptionsGrid() {
		GridPane grid = new GridPane();
		grid.setHgap(15);
		grid.setVgap(10);
		grid.setPadding(new Insets(8));

		// 精选关键输出选项
		String[] keyOptions = {"dgs", "asc", "rsy", "iec"};
		int row = 0;
		int col = 0;

		for (String optionId : keyOptions) {
			// 查找选项定义
			SimpleDecompilerBridge.OptionDefinition option = null;
			for (SimpleDecompilerBridge.OptionDefinition def : SimpleDecompilerBridge.getOptionDefinitions()) {
				if (def.id().equals(optionId)) {
					option = def;
					break;
				}
			}

			if (option != null) {
				boolean boolValue = "1".equals(option.defaultValue());
				CheckBox checkBox = createOptionCheckBox(optionId, option.description(), boolValue);
				grid.add(checkBox, col, row);

				col++;
				if (col > 1) {
					col = 0;
					row++;
				}
			}
		}

		ScrollPane scrollPane = new ScrollPane(grid);
		scrollPane.setFitToWidth(true);
		return scrollPane;
	}

	/**
	 * 创建简单选项统计
	 */
	private HBox createSimpleOptionStats() {
		HBox statsBox = new HBox(15);
		statsBox.setAlignment(Pos.CENTER_RIGHT);
		statsBox.setPadding(new Insets(5, 10, 5, 10));
		statsBox.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #ddd; -fx-border-radius: 3;");

		Label enabledCountLabel = new Label("启用: 0");
		enabledCountLabel.setId("enabledCountLabel");
		enabledCountLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");

		Label totalCountLabel = new Label("总计: " + SimpleDecompilerBridge.getOptionDefinitions().size());
		totalCountLabel.setId("totalCountLabel");
		totalCountLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

		statsBox.getChildren().addAll(enabledCountLabel, totalCountLabel);
		return statsBox;
	}
}