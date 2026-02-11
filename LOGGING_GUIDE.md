# 日志系统配置说明

## 概述

本项目采用 SLF4J + Logback 作为日志框架，提供了企业级的日志管理功能。

## 配置文件

### logback.xml 主要配置项

```xml
<!-- 控制台输出配置 -->
<appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
        <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
    </encoder>
</appender>

<!-- 文件输出配置 -->
<appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
    <file>logs/decompiler.log</file>
    <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
        <fileNamePattern>logs/decompiler.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
        <maxHistory>30</maxHistory>  <!-- 保留30天 -->
        <maxFileSize>10MB</maxFileSize>  <!-- 单文件最大10MB -->
    </rollingPolicy>
</appender>
```

## 日志级别说明

| 级别 | 用途 | 示例 |
|------|------|------|
| DEBUG | 详细调试信息 | 变量值、方法调用详情 |
| INFO | 一般信息 | 应用启动、重要操作完成 |
| WARN | 警告信息 | 可能的问题、非关键错误 |
| ERROR | 错误信息 | 严重错误、异常情况 |

## 日志文件结构

```
logs/
├── decompiler.log              # 当前主日志文件
├── decompiler.2024-01-01.0.log # 历史日志文件
├── error.log                   # 错误专用日志
├── error.2024-01-01.0.log      # 历史错误日志
├── performance.log             # 性能日志
└── performance.2024-01-01.0.log # 历史性能日志
```

## 在代码中使用日志

### 基本用法

```java
// 使用静态方法（推荐用于简单场景）
DecompilerLogger.info("应用程序启动");

// 使用带参数的方法（避免字符串拼接）
DecompilerLogger.info("处理文件: {}, 大小: {} bytes", fileName, fileSize);

// 记录异常
try {
    // 业务逻辑
} catch (Exception e) {
    DecompilerLogger.error("处理失败", e);
}
```

### 高级用法

```java
// 获取特定类的Logger实例
private static final Logger logger = DecompilerLogger.getLogger(MyClass.class);

// 条件日志记录（提高性能）
if (logger.isDebugEnabled()) {
    logger.debug("详细信息: {}", expensiveOperation());
}

// 性能日志
long startTime = System.currentTimeMillis();
// 执行操作
DecompilerLogger.performance("操作名称", System.currentTimeMillis() - startTime);
```

## 运行时日志控制

### UI界面控制
- 在界面底部可以动态调整日志级别
- 支持清空当前日志显示
- 支持导出日志到文件

### 编程方式控制
```java
// 动态改变日志级别
LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
ch.qos.logback.classic.Logger rootLogger = loggerContext.getLogger("ROOT");
rootLogger.setLevel(Level.DEBUG);
```

## 最佳实践

1. **优先使用参数化日志**：避免不必要的字符串拼接
2. **合理使用日志级别**：根据信息重要性选择合适级别
3. **记录足够的上下文信息**：便于问题排查
4. **异常信息要完整**：使用 `logger.error(message, exception)` 格式
5. **性能敏感场景使用条件判断**：避免DEBUG级别下的性能损耗

## 故障排除

### 日志不输出
- 检查日志级别设置
- 确认配置文件位置正确
- 查看是否有权限写入日志目录

### 日志文件过大
- 调整 `maxFileSize` 和 `maxHistory` 参数
- 考虑增加更多的日志分类

### 编码问题
- 确保 `<charset>UTF-8</charset>` 配置正确
- 检查控制台编码设置