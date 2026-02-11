package com.xiaojin.fernflowerjavadecompilertool.ui;

import com.xiaojin.fernflowerjavadecompilertool.model.FileSelectionModel;
import javafx.scene.control.ListView;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

/**
 * 文件操作处理器
 * 负责处理文件选择、添加、移除等操作
 */
public class UIFileHandler {

	private final Stage primaryStage;
	private final FileSelectionModel fileModel;
	private final ListView<String> fileList;
	private final ListView<String> libraryListView;
	private String lastInputPath;

	public UIFileHandler(Stage primaryStage, FileSelectionModel fileModel,
	                     ListView<String> fileList, ListView<String> libraryListView,
	                     String lastInputPath) {
		this.primaryStage = primaryStage;
		this.fileModel = fileModel;
		this.fileList = fileList;
		this.libraryListView = libraryListView;
		this.lastInputPath = lastInputPath;
	}

	/**
	 * 选择多个文件
	 */
	public void selectMultipleFiles(Runnable onSuccess) {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("选择要反编译的文件");
		fileChooser.getExtensionFilters().addAll(
						new FileChooser.ExtensionFilter("Java文件和压缩包", "*.class", "*.jar", "*.zip")
		);

		List<File> files = fileChooser.showOpenMultipleDialog(primaryStage);
		if (files != null && !files.isEmpty()) {
			fileModel.addFiles(files);
			updateFileListDisplay();

			// 保存第一个文件的父目录作为下次的初始目录
			lastInputPath = files.get(0).getParent();
			onSuccess.run();
		}
	}

	/**
	 * 选择文件夹
	 */
	public void selectFolder(Runnable onSuccess, Runnable onEmpty, Runnable onError) {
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
				fileModel.addFiles(files);
				updateFileListDisplay();

				// 保存选择的目录作为下次的初始目录
				lastInputPath = selectedDirectory.getAbsolutePath();
				onSuccess.run();
			} else {
				onEmpty.run();
			}
		} else {
			onError.run();
		}
	}

	/**
	 * 递归收集有效文件
	 */
	private List<File> collectValidFiles(File directory) {
		List<File> validFiles = new java.util.ArrayList<>();

		if (directory.exists() && directory.isDirectory()) {
			File[] files = directory.listFiles();
			if (files != null) {
				for (File file : files) {
					if (file.isDirectory()) {
						// 递归处理子目录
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

	/**
	 * 移除选中的文件
	 */
	public void removeSelectedFile(Runnable onSuccess, Runnable onError) {
		int selectedIndex = fileList.getSelectionModel().getSelectedIndex();
		if (selectedIndex >= 0) {
			File removedFile = fileModel.removeFileAt(selectedIndex);
			if (removedFile != null) {
				updateFileListDisplay();
				onSuccess.run();
			}
		} else {
			onError.run();
		}
	}

	/**
	 * 清空文件列表
	 */
	public void clearSelectedFiles(Runnable onSuccess) {
		if (fileModel.hasFiles()) {
			fileModel.clearFiles();
			updateFileListDisplay();
			onSuccess.run();
		} else {
			onSuccess.run(); // 已为空时也调用成功回调
		}
	}

	/**
	 * 添加库文件
	 */
	public void addLibraryFiles(Runnable onSuccess, Runnable onError) {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("选择外部库文件");
		fileChooser.getExtensionFilters().addAll(
						new FileChooser.ExtensionFilter("库文件", "*.jar", "*.zip")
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
				if (isValidLibraryFile(file)) {
					fileModel.addLibraryFile(file);
					addedCount++;
				}
			}

			if (addedCount > 0) {
				updateLibraryListDisplay();
				// 保存第一个文件的父目录作为下次的初始目录
				lastInputPath = files.get(0).getParent();
				onSuccess.run();
			} else {
				onError.run();
			}
		}
	}

	/**
	 * 检查是否为有效的库文件
	 */
	private boolean isValidLibraryFile(File file) {
		String name = file.getName().toLowerCase();
		return name.endsWith(".jar") || name.endsWith(".zip");
	}

	/**
	 * 移除选中的库文件
	 */
	public void removeSelectedLibrary(Runnable onSuccess, Runnable onError) {
		int selectedIndex = libraryListView.getSelectionModel().getSelectedIndex();
		if (selectedIndex >= 0) {
			File removedFile = fileModel.removeLibraryFileAt(selectedIndex);
			if (removedFile != null) {
				updateLibraryListDisplay();
				onSuccess.run();
			}
		} else {
			onError.run();
		}
	}

	/**
	 * 清空库文件列表
	 */
	public void clearLibraryFiles(Runnable onSuccess) {
		if (fileModel.hasLibraryFiles()) {
			fileModel.clearLibraryFiles();
			updateLibraryListDisplay();
			onSuccess.run();
		} else {
			onSuccess.run(); // 已为空时也调用成功回调
		}
	}

	/**
	 * 更新文件列表显示
	 */
	private void updateFileListDisplay() {
		fileList.getItems().clear();
		for (File file : fileModel.getSelectedFiles()) {
			fileList.getItems().add(file.getName());
		}
	}

	/**
	 * 更新库文件列表显示
	 */
	private void updateLibraryListDisplay() {
		libraryListView.getItems().clear();
		for (File file : fileModel.getLibraryFiles()) {
			libraryListView.getItems().add(file.getName());
		}
	}
}