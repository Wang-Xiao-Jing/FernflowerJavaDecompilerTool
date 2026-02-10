package com.xiaojin.fernflowerjavadecompilertool;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * Fernflower Java反编译工具主应用程序
 */
public class JavaFXDecompilerApp extends Application {
    
    private SystemTrayManager trayManager;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // 创建主界面
            DecompilerUI ui = new DecompilerUI(primaryStage);
            
            // 设置场景
            Scene scene = new Scene(ui, 900, 800);
            
            // 应用样式（暂时注释掉）
//             scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            
            // 配置舞台
            primaryStage.setTitle("Fernflower Java反编译工具 v1.0");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            
            // 设置图标（如果有的话）
            try {
                primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icon.png")));
            } catch (Exception e) {
                // 图标加载失败不影响程序运行
            }
            
            // 初始化系统托盘
            trayManager = new SystemTrayManager(primaryStage);
            
//             设置窗口关闭事件
//            primaryStage.setOnCloseRequest(this::handleCloseRequest);
            
            // 显示窗口
            primaryStage.show();
            
            // 在结果区域显示欢迎信息
            ui.appendToResult("欢迎使用Fernflower Java反编译工具！");
            ui.appendToResult("请选择要反编译的.class或.jar文件，然后指定输出目录开始反编译。");
            ui.appendToResult("支持单文件和批量反编译模式。");
            if (trayManager.isTrayAvailable()) {
                ui.appendToResult("系统托盘功能已启用，可以最小化到托盘。");
            }
            ui.appendToResult("=" .repeat(50));
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("启动应用程序时发生错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理窗口关闭请求
     */
    private void handleCloseRequest(WindowEvent event) {
        if (trayManager != null && trayManager.isTrayAvailable()) {
            // 如果系统托盘可用，最小化到托盘而不是退出
            event.consume(); // 阻止默认的关闭行为
            trayManager.minimizeToTray();
        } else {
            // 如果系统托盘不可用，正常退出
            System.exit(0);
        }
    }
    
    @Override
    public void stop() throws Exception {
        System.out.println("应用程序正在关闭...");
        super.stop();
    }
    
    public static void main(String[] args) {
        // 启动JavaFX应用程序
        launch(args);
    }
}