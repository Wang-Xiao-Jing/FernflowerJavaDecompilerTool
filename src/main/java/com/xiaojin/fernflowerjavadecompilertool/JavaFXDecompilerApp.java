package com.xiaojin.fernflowerjavadecompilertool;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.application.Preloader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * Fernflower Java反编译工具主应用程序
 */
public class JavaFXDecompilerApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // 创建主界面
            DecompilerUI ui = new DecompilerUI(primaryStage);
            
            // 设置场景
            Scene scene = new Scene(ui, 900, 800);
            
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
            
            // 设置窗口关闭事件
            primaryStage.setOnCloseRequest(this::handleCloseRequest);
            
            // 显示窗口
            primaryStage.show();
            
            // 在结果区域显示欢迎信息
            ui.appendToResult("欢迎使用Fernflower Java反编译工具！");
            ui.appendToResult("请选择要反编译的.class或.jar文件，然后指定输出目录开始反编译。");
            ui.appendToResult("支持单文件和批量反编译模式。");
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
        // 直接退出程序，不使用系统托盘
        forceExit();
    }

    /**
     * 强制退出应用程序
     */
    private void forceExit() {
        System.out.println("正在退出应用程序...");
        
        // 退出JavaFX平台
        Platform.exit();
        
        // 强制退出JVM
        System.exit(0);
    }
    
    @Override
    public void stop() throws Exception {
        System.out.println("应用程序正在关闭...");
        super.stop();
        // 确保完全退出
        Platform.exit();
        System.exit(0);
    }
    
    public static void main(String[] args) {
        // 启动JavaFX应用程序
        launch(args);
    }
}