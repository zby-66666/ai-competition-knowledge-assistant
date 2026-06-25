# 第2天：Ollama 与开发环境检查

## 当前本机检查结果

| 项目 | 当前状态 | 是否满足项目 |
| --- | --- | --- |
| Java | `1.8.0_162` | 不满足，项目 `pom.xml` 需要 Java 17 |
| Maven | 未找到 `mvn` 命令 | 不满足，需要安装 Maven 或配置 IDE 自带 Maven |
| Node.js | `v22.16.0` | 满足，前端要求 Node.js 18+ |
| Ollama | 未找到 `ollama` 命令 | 不满足，需要安装 |

第2天优先级：

```text
1. 安装 JDK 17
2. 安装 Maven
3. 安装 Ollama
4. 拉取并运行 qwen3:8b
```

## 1. 安装JDK 17

后端 `pom.xml` 中已经声明：

```xml
<java.version>17</java.version>
```

所以当前 Java 8 不能运行这个 Spring Boot 3 项目。安装 JDK 17 后，在新的 PowerShell 窗口检查：

```powershell
java -version
```

期望看到类似：

```text
version "17.x.x"
```

如果还是 Java 8，说明 `PATH` 或 `JAVA_HOME` 还没有切到 JDK 17。

### 常见问题：安装了JDK 17，但仍显示Java 8

先检查当前命令到底调用了哪个 `java.exe`：

```powershell
where.exe java
```

如果最前面出现类似：

```text
C:\ProgramData\Oracle\Java\javapath\java.exe
C:\Program Files\Common Files\Oracle\Java\javapath\java.exe
```

说明系统优先使用了旧版 Oracle Java 的快捷路径。此时即使 `JAVA_HOME` 指向 JDK 17，`java -version` 仍可能显示 Java 8。

修复思路：

```text
1. 确认 JDK 17 的真实目录，例如 D:\jdk17
2. 设置 JAVA_HOME = D:\jdk17
3. 把 %JAVA_HOME%\bin 或 D:\jdk17\bin 放到系统 Path 最前面
4. 重新打开 PowerShell，再执行 java -version
```

本机当前已确认：

```text
D:\jdk17\bin\java.exe 是 Java 17.0.12
```

可以临时验证：

```powershell
& 'D:\jdk17\bin\java.exe' -version
```

## 2. 安装Maven

安装 Maven 后检查：

```powershell
mvn -version
```

期望能看到 Maven 版本和 Java 17 路径。

后续后端启动命令会用到：

```powershell
mvn spring-boot:run
```

## 3. 安装Ollama

Ollama 官方 Windows 下载页：

```text
https://ollama.com/download/windows
```

官方页面给出的 PowerShell 安装命令是：

```powershell
irm https://ollama.com/install.ps1 | iex
```

也可以直接点击页面里的 Windows 安装包下载。安装完成后，重新打开 PowerShell，检查：

```powershell
ollama --version
```

## 4. 拉取Qwen3模型

Ollama 官方模型页确认 `qwen3:8b` 可用，大小约 5.2GB，上下文窗口约 40K。

```powershell
ollama pull qwen3:8b
```

拉取完成后运行：

```powershell
ollama run qwen3:8b
```

可以先问一句：

```text
你好，请用一句话解释RAG是什么。
```

如果模型能回答，说明第2天 Ollama 环境完成。

## 5. API连通性检查

Ollama 默认本地服务地址：

```text
http://localhost:11434
```

可以先打开浏览器访问这个地址，或者后续用后端 LangChain4j 连接它。

第2天完成标准：

```text
1. java -version 显示 Java 17
2. mvn -version 可用
3. ollama --version 可用
4. ollama run qwen3:8b 能正常对话
```

参考：

```text
Ollama Windows下载：https://ollama.com/download/windows
Qwen3模型页：https://ollama.com/library/qwen3
```
