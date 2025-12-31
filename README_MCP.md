# Spring AI MCP Server - 加法计算器

这是一个使用 Spring AI 实现的 MCP (Model Context Protocol) Server，提供两个数字相加的功能。

## 功能

- **add**: 两个数字相加工具（同步）
  - 输入参数：
    - `a`: 第一个数字 (double)
    - `b`: 第二个数字 (double)
  - 返回：两数之和 (double)

- **addStream**: 流式加法工具（显示计算过程）
  - 输入参数：
    - `a`: 第一个数字 (double)
    - `b`: 第二个数字 (double)
  - 返回：流式输出计算步骤和结果
    - "开始计算 a + b"
    - "计算中..."
    - "结果：result"

- **REST API 端点**（用于测试）：
  - `GET /api/calculator/add?a=5&b=3` - 普通加法
  - `POST /api/calculator/add` - 普通加法（JSON Body）
  - `GET /api/calculator/add-stream?a=5&b=3` - 流式加法（SSE）
  - `POST /api/calculator/add-stream` - 流式加法（SSE，JSON Body）

## 技术栈

- Spring Boot 3.5.9
- Spring AI 1.1.2
- Java 17
- MCP (Model Context Protocol)

## 项目结构

```
spring-ai-mcp/
├── src/
│   └── main/
│       ├── java/
│       │   └── spring/ai/example/spring_ai_mcp/
│       │       ├── SpringAiMcpApplication.java    # 主应用类
│       │       └── config/
│       │           └── McpToolConfig.java         # MCP工具配置
│       └── resources/
│           └── application.properties              # 应用配置
├── pom.xml
└── README_MCP.md
```

## 运行要求

- Java 17 或更高版本
- Maven 3.x

## 如何运行

### 1. 编译项目

```bash
# 设置Java 17环境
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home

# 编译项目
./mvnw clean package -DskipTests
```

### 2. 启动HTTP服务器

```bash
# 运行应用（HTTP模式）
java -jar target/spring-ai-mcp-0.0.1-SNAPSHOT.jar
```

应用会启动在端口8080，MCP端点自动暴露在 `http://localhost:8080/mcp`

### 3. 配置Claude Code（HTTP方式）

#### 方式一：项目级配置（推荐）

在项目根目录的 `.mcp.json` 文件已配置为HTTP/SSE方式：

```json
{
  "spring-ai-calculator": {
    "type": "sse",
    "url": "http://localhost:8080/mcp/sse",
    "timeout": 30000
  }
}
```

**备选配置**（如果上述不工作）：
```json
{
  "spring-ai-calculator": {
    "type": "http",
    "url": "http://localhost:8080/mcp"
  }
}
```

#### 方式二：全局配置

或者在 `~/.claude/settings.json` 中添加：

```json
{
  "mcpServers": {
    "spring-ai-calculator": {
      "type": "sse",
      "url": "http://localhost:8080/mcp/sse",
      "timeout": 30000
    }
  }
}
```

#### 旧的stdio配置（已弃用）

如果需要使用stdio方式，可以配置：

```json
{
  "spring-ai-calculator": {
    "type": "stdio",
    "command": "java",
    "args": [
      "-jar",
      "target/spring-ai-mcp-0.0.1-SNAPSHOT.jar"
    ],
    "env": {
      "JAVA_HOME": "/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home"
    }
  }
}
```

### 4. 重启Claude Code会话

配置完成后，需要重启Claude Code会话使配置生效。

**注意**：使用HTTP方式时，需要先手动启动应用，Claude Code会连接到运行中的HTTP服务器。

### 5. 测试REST API端点

在应用启动后，可以使用curl或Postman测试：

#### 测试普通加法
```bash
# GET方式
curl "http://localhost:8080/api/calculator/add?a=5&b=3"

# POST方式
curl -X POST http://localhost:8080/api/calculator/add \
  -H "Content-Type: application/json" \
  -d '{"a": 5, "b": 3}'
```

**预期输出**：`{"result":8.0}`

#### 测试流式加法（SSE）
```bash
# GET方式
curl -N "http://localhost:8080/api/calculator/add-stream?a=5&b=3"

# POST方式
curl -N -X POST http://localhost:8080/api/calculator/add-stream \
  -H "Content-Type: application/json" \
  -d '{"a": 5, "b": 3}'
```

**预期输出**（每条消息间隔500ms）：
```
data: 开始计算 5.0 + 3.0

data: 计算中...

data: 结果：8.0
```

**注意**：`-N` 参数禁用缓冲，实时显示SSE流。

### 6. MCP Server 配置

在 `application.properties` 中的配置：

```properties
# HTTP Server
server.port=8080

# MCP Server
spring.ai.mcp.server.name=calculator-mcp
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.description=A simple calculator MCP server with addition function
spring.ai.mcp.server.basePath=/mcp
```

## 工具实现

### 同步加法工具
```java
@Bean
@Description("将两个数字相加并返回结果")
public Function<AddRequest, Double> add() {
    return request -> request.a() + request.b();
}
```

### 流式加法工具
```java
@Bean
@Description("流式计算两个数字的和，显示计算过程")
public Function<AddRequest, Flux<String>> addStream() {
    return request -> {
        double result = request.a() + request.b();
        return Flux.just(
            "开始计算 " + request.a() + " + " + request.b(),
            "计算中...",
            "结果：" + result
        ).delayElements(Duration.ofMillis(500));
    };
}
```

**技术说明**：
- 使用Project Reactor的`Flux<String>`实现流式响应
- `delayElements()`在每条消息间插入500ms延迟（非阻塞）
- Spring AI MCP自动识别Flux返回类型并通过SSE逐步发送

## MCP协议

MCP Server支持以下功能：
- Tools (工具调用)
- Resources (资源访问)
- Prompts (提示模板)
- Completions (自动补全)

## 使用示例

### 通过Claude Code使用MCP工具

在Claude Code中，确保应用已启动并重启会话后可以直接使用：

**同步加法**：
```
请使用add工具计算 5 + 3
```

Claude Code会调用 `mcp__spring-ai-calculator__add` 工具并返回结果 8.0。

**流式加法**：
```
请使用addStream工具计算 5 + 3
```

Claude Code会调用 `mcp__spring-ai-calculator__addStream` 工具并逐步显示：
- 开始计算 5.0 + 3.0
- 计算中...
- 结果：8.0

### 通过REST API使用

直接访问HTTP端点（不需要Claude Code）：
```bash
curl "http://localhost:8080/api/calculator/add?a=5&b=3"
curl -N "http://localhost:8080/api/calculator/add-stream?a=5&b=3"
```

## 注意事项

1. **Java版本**：确保使用Java 17或更高版本
2. **通信方式**：MCP Server使用HTTP/SSE协议通信（端口8080）
3. **手动启动**：使用HTTP方式时需要先手动启动应用
4. **工具前缀**：工具在Claude Code中会有前缀 `mcp__spring-ai-calculator__`
5. **JAR文件**：需要先编译生成JAR文件才能运行
6. **端口占用**：确保8080端口未被占用
7. **流式响应**：流式工具会逐步返回结果，每条消息间隔500ms

## 开发说明

要添加新的MCP工具：

1. 在 `McpToolConfig` 类中创建新的 Function Bean
2. 使用 `@Description` 注解描述工具功能
3. 定义输入输出的Record类，使用Jackson注解添加描述
4. 重启应用，工具会自动注册

## License

本项目仅用于学习和演示目的。
