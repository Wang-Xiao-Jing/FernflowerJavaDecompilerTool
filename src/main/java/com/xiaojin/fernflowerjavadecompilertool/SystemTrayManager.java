package com.xiaojin.fernflowerjavadecompilertool;

import javafx.application.Platform;
import javafx.stage.Stage;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 系统托盘管理器
 * 提供最小化到系统托盘和托盘菜单功能
 */
public class SystemTrayManager {
    
    private final Stage primaryStage;
    private TrayIcon trayIcon;
    private SystemTray systemTray;
    
    public SystemTrayManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
        initSystemTray();
    }
    
    /**
     * 初始化系统托盘
     */
    private void initSystemTray() {
        // 检查系统是否支持系统托盘
        if (!SystemTray.isSupported()) {
            System.out.println("系统不支持系统托盘功能");
            return;
        }
        
        try {
            systemTray = SystemTray.getSystemTray();
            
            // 创建托盘图标（使用默认图标）
            Image image = null;
            java.net.URL iconUrl = getClass().getResource("/icon.png");
            if (iconUrl != null) {
                image = Toolkit.getDefaultToolkit().createImage(iconUrl);
            } else {
                image = Toolkit.getDefaultToolkit().getImage("icon.png");
            }
            
            // 如果找不到图标，创建一个简单的图像
            if (image == null) {
                image = createDefaultImage();
            }
            
            // 创建弹出菜单
            PopupMenu popup = createPopupMenu();
            
            // 创建托盘图标
            trayIcon = new TrayIcon(image, "Fernflower反编译工具", popup);
            trayIcon.setImageAutoSize(true);
            
            // 添加鼠标监听器
            trayIcon.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Platform.runLater(() -> restoreWindow());
                }
            });
            
            // 添加到系统托盘
            systemTray.add(trayIcon);
            
            System.out.println("系统托盘初始化成功");
            
        } catch (Exception e) {
            System.err.println("初始化系统托盘失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建弹出菜单
     */
    private PopupMenu createPopupMenu() {
        PopupMenu popup = new PopupMenu();
        
        // 恢复窗口菜单项
        MenuItem restoreItem = new MenuItem("恢复窗口");
        restoreItem.addActionListener(e -> Platform.runLater(this::restoreWindow));
        popup.add(restoreItem);
        
        popup.addSeparator();
        
        // 开始反编译菜单项
        MenuItem decompileItem = new MenuItem("开始反编译");
        decompileItem.addActionListener(e -> Platform.runLater(() -> {
            restoreWindow();
        }));
        popup.add(decompileItem);
        
        popup.addSeparator();
        
        // 退出菜单项
        MenuItem exitItem = new MenuItem("退出");
        exitItem.addActionListener(e -> Platform.runLater(this::exitApplication));
        popup.add(exitItem);
        
        return popup;
    }
    
    /**
     * 加载托盘图标
     */
    private Image loadTrayIcon() {
        try {
            java.net.URL iconUrl = getClass().getResource("/icon.png");
            if (iconUrl != null) {
                return Toolkit.getDefaultToolkit().createImage(iconUrl);
            }
            return Toolkit.getDefaultToolkit().getImage("icon.png");
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 创建默认图标
     */
    private Image createDefaultImage() {
        // 创建一个16x16的简单图标
        int width = 16;
        int height = 16;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width, height, 
                                                                             java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        // 绘制简单的图标
        g2d.setColor(Color.BLUE);
        g2d.fillRect(0, 0, width, height);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        String text = "FD";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        int y = (height - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(text, x, y);
        
        g2d.dispose();
        return image;
    }
    
    /**
     * 最小化到系统托盘
     */
    public void minimizeToTray() {
        if (trayIcon != null) {
            Platform.runLater(() -> {
                primaryStage.hide();
                showNotification("程序已在系统托盘中运行", TrayIcon.MessageType.INFO);
            });
        } else {
            // 如果系统托盘不可用，则正常最小化
            primaryStage.setIconified(true);
        }
    }
    
    /**
     * 恢复窗口
     */
    public void restoreWindow() {
        Platform.runLater(() -> {
            primaryStage.show();
            primaryStage.toFront();
            primaryStage.setIconified(false);
        });
    }
    
    /**
     * 显示托盘通知
     */
    public void showNotification(String message, TrayIcon.MessageType type) {
        if (trayIcon != null) {
            trayIcon.displayMessage("Fernflower反编译工具", message, type);
        }
    }
    
    /**
     * 显示信息通知
     */
    public void showInfo(String message) {
        showNotification(message, TrayIcon.MessageType.INFO);
    }
    
    /**
     * 显示警告通知
     */
    public void showWarning(String message) {
        showNotification(message, TrayIcon.MessageType.WARNING);
    }
    
    /**
     * 显示错误通知
     */
    public void showError(String message) {
        showNotification(message, TrayIcon.MessageType.ERROR);
    }
    
    /**
     * 退出应用程序
     */
    public void exitApplication() {
        // 移除托盘图标
        if (systemTray != null && trayIcon != null) {
            systemTray.remove(trayIcon);
        }
        
        // 关闭应用程序
        Platform.exit();
        System.exit(0);
    }
    
    /**
     * 检查系统托盘是否可用
     */
    public boolean isTrayAvailable() {
        return trayIcon != null;
    }
    
    /**
     * 获取托盘图标
     */
    public TrayIcon getTrayIcon() {
        return trayIcon;
    }
}