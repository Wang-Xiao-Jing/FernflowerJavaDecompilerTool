package com.xiaojin.fernflowerjavadecompilertool.api;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.List;

public class MultiFileFolderChooser extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("JavaFX 多选文件和文件夹");

        // 创建选择按钮
        Button chooseButton = new Button("选择文件/文件夹");
        chooseButton.setOnAction(e -> showMultiFileFolderChooser(primaryStage));

        // 布局
        VBox vbox = new VBox(20, chooseButton);
        vbox.setStyle("-fx-padding: 20px;");
        Scene scene = new Scene(vbox, 400, 200);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 显示可同时选择文件和文件夹的对话框
     */
    private void showMultiFileFolderChooser(Stage ownerStage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择文件和文件夹");

        // 关键设置：允许选择多个项（文件+文件夹）
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        // 显示对话框并获取选择的所有项
        List<File> selectedItems = fileChooser.showOpenMultipleDialog(ownerStage);

        // 处理选择结果
        if (selectedItems != null && !selectedItems.isEmpty()) {
            System.out.println("===== 选择的文件/文件夹 =====");
            for (File item : selectedItems) {
                String type = item.isDirectory() ? "文件夹" : "文件";
                System.out.printf("%s: %s%n", type, item.getAbsolutePath());
            }
        } else {
            System.out.println("未选择任何文件/文件夹");
        }
    }
}