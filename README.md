<!-- AI参与创作标识：本文件由AI辅助编写，主要负责技术文档结构设计、内容组织和技术术语规范化。AI贡献度约80%，人类作者负责最终审核和责任承担。 -->

# Fernflower Java反编译工具

## 项目概述

基于Fernflower反编译引擎开发的图形化Java字节码反编译工具。该工具提供直观的用户界面，支持.class文件和.jar包的反编译操作，并集成多种反编译配置选项。

## 技术特性

### 核心功能
- **多格式支持**：兼容.class、.jar、.zip等Java字节码文件格式
- **批量处理**：支持单文件及批量反编译模式
- **配置管理**：持久化存储反编译选项和路径配置
- **实时日志**：集成控制台输出和文件日志记录

### 架构设计
- **模块化结构**：采用分层架构设计，职责分离清晰
- **事件驱动**：基于JavaFX的响应式UI设计
- **异步处理**：支持后台反编译任务执行
- **配置中心**：统一的配置管理和持久化机制

### 技术栈
- **核心框架**：Java 17 + JavaFX 21.0.2
- **反编译引擎**：Fernflower (JetBrains开源项目)
- **构建工具**：Gradle 8.x
- **日志框架**：SLF4J + Logback
- **依赖管理**：Apache Commons Lang 3.14.0

## 系统要求

- JDK 17 或更高版本
- 支持的操作系统：Windows、Linux、macOS
- 内存建议：4GB RAM以上
- 存储空间：至少500MB可用空间

## 快速开始

### 构建项目
```bash
# 克隆仓库
git clone <repository-url>
cd Fernflower_Java_Decompiler_Tool

# 构建项目
./gradlew build

# 运行应用
./gradlew run
```

### 基本使用流程
1. 启动应用程序
2. 通过"选择文件"或"选择文件夹"添加待反编译文件
3. 指定输出目录
4. 配置反编译选项（可选）
5. 点击"开始反编译"执行操作

## 配置选项说明

工具提供丰富的反编译配置选项，主要分类如下：

### 基础反编译选项
- 桥接方法处理
- Synthetic成员过滤
- 内部类反编译控制
- 泛型签名解析

### 代码格式化
- 字面量输出格式
- 缩进样式配置
- 行长度限制
- 字符编码处理

### 调试信息
- 变量名保留策略
- 行号信息包含
- 元数据导出控制

### 现代Java特性
- Lambda表达式处理
- Record类型支持
- Pattern matching转换

详细配置项可通过UI界面进行调整，所有设置将自动保存至配置文件。

## 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/xiaojin/fernflowerjavadecompilertool/
│   │       ├── exception/          # 异常处理模块
│   │       ├── model/              # 数据模型
│   │       ├── service/            # 业务服务层
│   │       ├── ui/                 # 用户界面组件
│   │       ├── util/               # 工具类
│   │       ├── ConfigManager.java  # 配置管理器
│   │       ├── DecompilerLogger.java # 日志记录器
│   │       ├── DecompilerUI.java   # 主界面控制器
│   │       ├── JavaFXDecompilerApp.java # 应用入口
│   │       └── SimpleDecompilerBridge.java # 反编译桥接层
│   └── resources/
│       └── logback.xml             # 日志配置
├── test/                           # 测试代码
└── lib/                            # 本地依赖库
```

## 开发指南

### 环境搭建
```bash
# 安装JDK 17+
# 配置JAVA_HOME环境变量
# 克隆项目并导入IDE
```

### 代码规范
- 遵循Google Java Style Guide
- 使用清晰的方法和变量命名
- 保持适当的注释覆盖率
- 单元测试覆盖率达到80%以上

### 构建命令
```bash
# 清理构建
./gradlew clean

# 编译项目
./gradlew compileJava

# 运行测试
./gradlew test

# 打包应用
./gradlew distZip
```

## 许可证信息

本项目采用Apache License 2.0许可证发布。

```
Copyright [year] [copyright holder]

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## 致谢

特别感谢以下开源项目的贡献者：

- **Fernflower反编译器**：由Egor Udovchenko (Stiver) 开发，JetBrains团队维护
- **JavaFX**：Oracle提供的现代化Java GUI框架
- **Gradle**：强大的构建自动化工具
- **SLF4J/Logback**：优秀的日志框架组合

## 联系方式

如有问题或建议，请通过以下方式联系：
- 提交GitHub Issues
- 发送邮件至项目维护者

---

*注：`本文档由AI辅助编写`，技术内容经过人工审核确认准确性。*