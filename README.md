# Fernflower Java反编译工具

一个基于Fernflower引擎的图形化Java字节码反编译工具，提供友好的用户界面和强大的反编译功能。

> Fernflower是第一个真正可用的Java高级编程语言分析反编译器，由JetBrains开发并集成到IntelliJ IDEA中。

## 特性

### 🎯 核心功能
- **图形化界面**：基于JavaFX的现代化用户界面
- **多格式支持**：支持.class、.jar、.zip文件反编译
- **批量处理**：支持单文件和批量反编译模式
- **拖拽操作**：支持文件和文件夹拖拽选择
- **智能预览**：反编译前可预览文件信息

### 🔧 高级特性
- **丰富选项**：提供30+种反编译配置选项
- **中文支持**：所有选项都有详细的中文说明
- **路径记忆**：自动保存和恢复上次使用的路径
- **最近文件**：快速访问历史反编译文件
- **结果导出**：支持将反编译结果导出为文本文件

### 📊 专业日志系统 ✨
- **多级别日志**：支持DEBUG、INFO、WARN、ERROR四个级别
- **双通道输出**：同时输出到控制台和文件
- **动态控制**：运行时可调整日志级别
- **文件管理**：支持日志文件导出和位置查看
- **性能监控**：专门的性能日志记录器
- **滚动归档**：自动按日期和大小分割日志文件

### 🖥️ 用户体验
- **系统托盘**：支持最小化到系统托盘
- **实时进度**：显示反编译进度和状态
- **错误处理**：完善的异常处理和错误提示
- **主题友好**：清晰的界面布局和视觉反馈

## 技术架构

### 核心组件
- **反编译引擎**：Fernflower - JetBrains开源反编译器
- **界面框架**：JavaFX 21
- **日志系统**：SLF4J + Logback
- **构建工具**：Gradle 9.2
- **兼容版本**：Java 17+

### 日志系统架构
```
日志输出目标：
├── 控制台 (Console)           # 实时显示
├── 应用日志 (application.log) # 主要日志文件
├── 错误日志 (error.log)       # 专门记录错误
├── 性能日志 (performance.log) # 性能监控数据
└── UI显示区                  # 界面内的日志显示

日志级别控制：
├── DEBUG  # 调试信息，开发时使用
├── INFO   # 一般信息，默认级别
├── WARN   # 警告信息
└── ERROR  # 错误信息
```

## 快速开始

### 系统要求
- Java 17 或更高版本
- Windows 10/11, macOS 10.15+, 或 Linux

### 构建和运行

```bash
# 克隆项目
git clone <repository-url>
cd Fernflower_Java_Decompiler_Tool

# 构建项目
./gradlew build

# 运行应用
./gradlew run
```

### 使用说明

1. **启动应用**：运行后会显示主界面
2. **选择文件**：
   - 点击"选择文件"按钮选择单个或多个文件
   - 点击"选择文件夹"按钮选择整个目录
   - 直接拖拽文件/文件夹到界面
3. **设置输出**：选择反编译结果的保存目录
4. **配置选项**：根据需要调整反编译参数
5. **开始反编译**：点击"开始反编译"按钮
6. **查看结果**：在结果区域查看反编译输出

### 日志使用指南

#### 界面日志控制
- **日志级别**：在"日志控制"区域选择不同级别
- **清空显示**：清除界面上的日志显示内容
- **导出日志**：将日志保存为文件
- **日志位置**：查看当前日志文件存储位置

#### 程序中使用日志
```java
// 基本日志记录
DecompilerLogger.info("应用程序启动");
DecompilerLogger.warn("这是一个警告");
DecompilerLogger.error("发生错误: {}", errorMessage);

// 性能日志
DecompilerLogger.performance("文件处理", durationMs);

// 获取特定Logger实例
Logger logger = DecompilerLogger.getLogger(MyClass.class);
logger.debug("调试信息");
```

#### 日志文件位置
```
项目根目录/logs/
├── application.log      # 主日志文件
├── application.2024-01-01.0.log  # 历史日志
├── error.log            # 错误日志
├── error.2024-01-01.0.log        # 历史错误日志
├── performance.log      # 性能日志
└── performance.2024-01-01.0.log  # 历史性能日志
```

## 配置选项说明

工具严格遵循Fernflower官方参数规范，提供完整的反编译配置选项，按功能分类：

### 基础选项 (IFernflowerPreferences标准)
- `rbr` - 移除桥接方法
- `rsy` - 移除synthetic成员
- `din` - 反编译内部类
- `dgs` - 反编译泛型签名
- `den` - 反编译枚举类型

### 格式化选项
- `lit` - 字面量原样输出
- `asc` - ASCII字符串字符
- `bto` - boolean true为1

### 调试选项
- `udv` - 使用调试变量名
- `ump` - 使用方法参数

### Lambda和现代特性
- `lac` - Lambda转匿名类
- `isl` - 内联简单lambda
- `crp` - 使用record模式
- `cps` - 使用带模式的switch

完整的选项说明请参考[Fernflower官方文档](https://github.com/JetBrains/intellij-community/tree/master/plugins/java-decompiler/engine)和应用界面中的详细中文描述。

## 🛠️ 配置管理功能

### 自动配置保存
- **路径记忆**：自动保存输入输出目录路径
- **选项持久化**：保存所有反编译选项的状态
- **库文件管理**：保存外部依赖库文件列表
- **最近文件追踪**：记录最近使用的文件历史

### 手动配置操作
通过菜单栏"配置"选项可以进行：
- **保存配置** - 立即保存当前所有设置
- **重置配置** - 恢复所有配置到默认值
- **删除配置文件** - 彻底清除所有配置文件
- **重新加载配置** - 从文件重新加载配置

### 配置文件说明
系统会自动生成以下配置文件：
- `paths_config.properties` - 路径配置
- `options_config.properties` - 选项配置
- `libraries_config.properties` - 库文件配置
- `recent_files.txt` - 最近文件列表

详细配置管理说明请参考 [CONFIGURATION_MANAGEMENT.md](CONFIGURATION_MANAGEMENT.md)

## 开发指南

### 项目结构
```
src/
├── main/
│   ├── java/              # Java源代码
│   │   └── com/xiaojin/fernflowerjavadecompilertool/
│   │       ├── api/       # 核心反编译API
│   │       ├── DecompilerUI.java      # 主界面
│   │       ├── DecompilerLogger.java  # 日志系统
│   │       ├── ConfigManager.java     # 配置管理器
│   │       └── SimpleDecompilerBridge.java  # API桥接
│   └── resources/         # 资源文件
│       └── logback.xml    # 日志配置
└── test/                  # 测试代码
```

### 扩展日志功能
```java
// 创建自定义日志记录器
public class MyComponent {
    private static final Logger logger = DecompilerLogger.getLogger(MyComponent.class);
    
    public void processData() {
        logger.info("开始处理数据");
        try {
            // 处理逻辑
            logger.debug("处理细节: {}", data);
        } catch (Exception e) {
            logger.error("处理失败", e);
        }
    }
}
```

### 添加新的反编译选项
1. 在`SimpleDecompilerBridge.initializeAllOptions()`方法中添加选项定义
2. 在UI中相应标签页添加对应的CheckBox控件
3. 选项会自动被选项管理系统处理

## 故障排除

### 常见问题

**Q: 应用启动时报错"JavaFX运行时组件缺失"**
A: 确保使用Java 17+版本，并且正确配置了JavaFX模块路径

**Q: 反编译结果为空或不完整**
A: 检查输入文件是否为有效的Java字节码文件，尝试调整反编译选项

**Q: 日志文件没有生成**
A: 检查logs目录权限，确认应用有写入权限

**Q: 界面响应缓慢**
A: 对于大型JAR文件，反编译过程可能需要较长时间，请耐心等待

### 日志分析
- 查看`logs/error.log`了解具体的错误信息
- 使用DEBUG级别获取详细的调试信息
- 性能日志可以帮助识别瓶颈操作

## 贡献指南

欢迎提交Issue和Pull Request来改进这个项目！

### 开发环境设置
1. Fork项目仓库
2. 克隆到本地
3. 导入到IDE（推荐IntelliJ IDEA）
4. 运行测试确保环境正常

### 代码规范
- 遵循Java编码规范
- 添加适当的日志记录
- 编写单元测试
- 保持中文注释和文档

## 许可证

本项目基于MIT许可证发布。

Fernflower引擎基于[Apache License Version 2.0](http://www.apache.org/licenses/LICENSE-2.0)许可证。

## 致谢

- [Fernflower](https://github.com/JetBrains/intellij-community/tree/master/plugins/java-decompiler/engine) - 反编译引擎（最初由[Stiver](https://blog.jetbrains.com/idea/2024/11/in-memory-of-stiver)开发）
- [SLF4J](http://www.slf4j.org/) - 日志门面
- [Logback](https://logback.qos.ch/) - 日志实现
- [JavaFX](https://openjfx.io/) - 界面框架

特别感谢JetBrains团队对Fernflower的持续维护和支持。