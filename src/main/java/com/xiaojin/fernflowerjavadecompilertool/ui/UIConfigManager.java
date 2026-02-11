package com.xiaojin.fernflowerjavadecompilertool.ui;

import com.xiaojin.fernflowerjavadecompilertool.ConfigManager;
import com.xiaojin.fernflowerjavadecompilertool.SimpleDecompilerBridge;
import com.xiaojin.fernflowerjavadecompilertool.model.FileSelectionModel;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * 配置管理器
 * 负责处理配置的加载、保存和UI初始化
 */
public class UIConfigManager {
    
    private final ConfigManager configManager;
    private final FileSelectionModel fileModel;
    
    public UIConfigManager(ConfigManager configManager, FileSelectionModel fileModel) {
        this.configManager = configManager;
        this.fileModel = fileModel;
    }
    
    /**
     * 加载所有配置
     */
    public void loadAllConfig() {
        configManager.loadAllConfig();
    }
    
    /**
     * 保存所有配置
     */
    public void saveAllConfig(String lastInputPath, String lastOutputPath, 
                            Map<String, String> currentOptions, List<String> recentFiles) {
        // 更新配置管理器中的数据
        configManager.setLastInputPath(lastInputPath);
        configManager.setLastOutputPath(lastOutputPath);
        
        // 保存选项配置
        configManager.setOptionConfig(currentOptions);
        
        // 保存库文件配置
        List<String> libPaths = fileModel.getLibraryFiles().stream()
            .map(File::getAbsolutePath)
            .toList();
        configManager.setLibraryFiles(libPaths);
        
        // 保存最近文件
        configManager.clearRecentFiles();
        for (String recentFile : recentFiles) {
            configManager.addToRecentFiles(recentFile);
        }
        
        configManager.saveAllConfig();
    }
    
    /**
     * 从配置初始化UI状态
     */
    public void initializeUIFromConfig(Node rootNode, MenuBar menuBar, ListView<String> libraryListView,
                                     Runnable updateRecentFilesMenu) {
        try {
            // 初始化选项状态
            initializeOptionsFromConfig(rootNode);
            
            // 初始化库文件显示
            updateLibraryListDisplay(libraryListView);
            
            // 初始化最近文件菜单
            if (menuBar.getMenus().size() > 0) {
                Menu fileMenu = menuBar.getMenus().get(0);
                if (fileMenu.getItems().size() > 1) {
                    MenuItem recentItem = fileMenu.getItems().get(1);
                    if (recentItem instanceof Menu) {
                        updateRecentFilesMenu.run();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("初始化UI配置失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 从配置初始化选项状态
     */
    private void initializeOptionsFromConfig(Node rootNode) {
        Map<String, String> optionConfig = configManager.getOptionConfig();
        
        // 遍历所有选项控件并设置值
        if (rootNode instanceof VBox) {
            setOptionsFromConfigInVBox((VBox) rootNode, optionConfig);
        }
    }
    
    /**
     * 在VBox中根据配置设置选项
     */
    private void setOptionsFromConfigInVBox(VBox vbox, Map<String, String> optionConfig) {
        for (Node node : vbox.getChildren()) {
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
        for (Node node : gridPane.getChildren()) {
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
        for (Node node : hBox.getChildren()) {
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
     * 更新库文件显示列表
     */
    private void updateLibraryListDisplay(ListView<String> libraryListView) {
        libraryListView.getItems().clear();
        for (File file : fileModel.getLibraryFiles()) {
            libraryListView.getItems().add(file.getName());
        }
    }
    
    /**
     * 获取配置管理器
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    /**
     * 重置所有配置到默认值
     */
    public void resetAllConfiguration(Runnable onSuccess, Runnable onError) {
        try {
            configManager.resetAllConfig();
            onSuccess.run();
        } catch (Exception e) {
            onError.run();
        }
    }
    
    /**
     * 删除所有配置文件
     */
    public void deleteAllConfigurationFiles(Runnable onSuccess, Runnable onError) {
        try {
            configManager.deleteAllConfigFiles();
            onSuccess.run();
        } catch (Exception e) {
            onError.run();
        }
    }
}