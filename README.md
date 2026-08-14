# 灯笼鱼商城 AI 智能购物助手 (ShoppingMall)

基于 **Spring AI 2.0 + Spring Boot 4** 的电商智能购物助手,集成 Agent 编排、Tool Calling、RAG 知识库、MCP 工具协议与 SSE 流式对话,让用户在商城场景中通过自然语言完成商品搜索、下单、订单管理、售后政策咨询等操作。

## ✨ 功能特性

### AI 智能助手
- **流式对话**:SSE 逐字输出,打字机式体验
- **Agent 编排**:Spring AI Advisor 链(ToolCalling → ChatMemory → RAG → 日志观测),按优先级可插拔
- **Tool Calling**:8 个业务工具(商品搜索/分类查询/创建订单/查订单/取消订单/完善收货信息等)
- **登录身份识别**:登录态 userId 经 ToolContext 注入工具层,所有订单操作按用户强隔离(防越权)
- **HITL 人工确认**:下单/取消订单前必须用户确认,写操作事务保护
- **RAG 知识库问答**:售后政策检索增强回答,防幻觉,未命中明确拒答
- **MCP 工具协议**:独立部署的天气服务(stdio 子进程)标准化接入
- **多轮记忆**:滑动窗口记忆,会话按用户隔离

### 商城业务
- 用户注册 / 登录 / 个人信息(含收货信息完整性校验)
- 商品浏览(电商风格页面)、分类筛选、商品详情
- 我的订单(按商品名查询、状态标签)
- 收货信息不完整禁止下单

## 🛠 技术栈

| 分类 | 技术 |
|---|---|
| 后端 | Java 17、Spring Boot 4.0.7、Spring AI 2.0.0 |
| AI | ChatClient、Advisor 链、Tool Calling、ChatMemory、MCP Client、Skills、RAG(QuestionAnswerAdvisor) |
| 数据 | MySQL(业务)、MyBatis-Plus 3.5.17、pgvector(向量库)、PostgreSQL JDBC |
| 模型 | 阿里云百炼 DashScope(text-embedding-v4 向量 / qwen-plus 对话,OpenAI 兼容协议) |
| 前端 | Vue 3 + Vite + Element Plus + vue-router + axios + marked |
| 基础设施 | Docker(pgvector 容器)、百度地图 MCP(可选) |

## 🏗 架构

```
┌─────────── 前端 (Vue3 + Element Plus) ───────────┐
│  登录/商城/商品详情/我的订单/个人信息 + 常驻 AI 右栏  │
└──────────────────────┬───────────────────────────┘
                       │ HTTP / SSE (前端 /api 代理)
┌──────────────────────▼───────────────────────────┐
│        后端 shopping-order (Spring Boot 4)         │
│  ┌──────────────────────────────────────────────┐ │
│  │ Agent 编排层: ChatClient + Advisor 链          │ │
│  │  ToolCalling(工具循环) → Memory(记忆)          │ │
│  │  → RAG(知识检索) → Logging(观测)               │ │
│  ├──────────────────────────────────────────────┤ │
│  │ 工具层: @Tool × 8 + ToolContext(登录身份注入)  │ │
│  │ MCP Client ↔ 天气服务(stdio 子进程)            │ │
│  ├──────────────────────────────────────────────┤ │
│  │ RAG: 文档分块 → text-embedding-v4 → pgvector  │ │
│  └──────────────────────────────────────────────┘ │
└──────────┬───────────────┬────────────────────────┘
           │               │
     MySQL(业务数据)   pgvector(向量库, Docker)
```

## 📁 项目结构

```
ShoppingMall/
├── init.sql                 # 数据库初始化脚本(建库/建表/种子数据)
├── pom.xml                  # 父 POM(聚合模块)
├── shopping-order/          # 后端主模块
│   └── src/main/java/com/xs/ai/
│       ├── Config/          # MybatisPlusConfig / RAGConfig / KnowledgeBaseConfig
│       ├── Controller/      # User / Store / Order / OpenAiController(SSE)
│       ├── Entity/          # User / Store / Order / OrderItem
│       ├── Mapper/          # MyBatis-Plus Mapper
│       ├── Service/         # 业务接口
│       ├── Service/imp/     # 业务实现
│       └── services/        # MallTools(@Tool 工具层)/ MyLoggingAdvisor
├── mcp-server/              # MCP Server(SSE 版示例)
├── mcp-stdio-server/        # MCP Server(stdio 版,主应用子进程拉起)
└── app/chatgpt-demo/        # 前端 (Vue3)
```

## 🚀 快速开始

### 环境要求
- JDK 17+、Maven 3.9+
- Node.js 18+、MySQL 5.7+
- Docker Desktop(pgvector 容器)
- 阿里云百炼 API Key

### 1. 初始化数据库

```bash
mysql -uroot -p < init.sql
# 执行后生成 agent_demo 库 + 4 张表 + 30 商品 + 测试用户
# 测试用户: 13800001111 / 123456
```

### 2. 配置环境变量(必配)

| 变量 | 说明 |
|---|---|
| `DASHSCOPE_API_KEY` | 阿里云百炼 API Key(对话 + 向量模型共用) |
| `MYSQL_PASSWORD` | 本地 MySQL root 密码 |

```bash
# Windows PowerShell
[Environment]::SetEnvironmentVariable("DASHSCOPE_API_KEY","sk-xxx","User")
[Environment]::SetEnvironmentVariable("MYSQL_PASSWORD","你的密码","User")
# 设置后重启 IDEA/终端
```

### 3. 启动 pgvector

```bash
docker run -d --name pgvector -p 15432:5432 \
  -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres \
  pgvector/pgvector:0.8.0-pg17
```

### 4. 启动后端

```bash
mvn install -DskipTests
# IDEA 打开根 pom,运行 shopping-order 的 SpringAiDemoApplication(端口 8080)
```

### 5. 启动前端

```bash
cd app/chatgpt-demo
npm install
npm run dev   # 默认 8088,前端 /api 已代理到 8080
```

访问 `http://localhost:8088`(注册 → 登录 → 逛商城 → 使用 AI 助手)。

## 🔑 核心接口

| 接口 | 说明 |
|---|---|
| `POST /user/register` | 注册(用户名/密码/手机号) |
| `POST /user/login` | 登录(返回 userId) |
| `GET /store/list` `GET /store/search` | 商品列表/搜索(库存降序) |
| `GET /store/detail?id=` | 商品详情 |
| `GET /order/my?userId=&productName=` | 我的订单(带明细) |
| `GET /ai/generateStreamAsString?message=&userId=` | **AI 对话(SSE 流式)** |
| `GET /user/detail?id=` `PUT /user/update` | 用户信息查询/更新 |

## 🤖 AI 助手演示

| 对话 | 预期行为 |
|---|---|
| "推荐一款5000以内的手机" | 调工具查商品库,返回真实商品 |
| "我要买 1 部 iPhone 16 Pro" | 先确认商品与金额,收货信息完整才下单 |
| "查我的订单" / "取消订单 ABC..." | 按登录身份查/改(需确认),数据按用户隔离 |
| "退换货政策是什么?" | **RAG 检索知识库回答**,有出处 |
| "支持以旧换新吗?"(库外问题) | 回复"知识库中未找到相关信息" |
| "我是张三,手机号...,地址..." | 调 updateUserInfo 保存收货信息 |

## ⚠️ 注意事项

- **启动顺序**:Docker Desktop → pgvector → 后端(否则 RAG 初始化连接失败)
- **短信验证码为开发模式**(前端本地生成),接入真实短信服务时替换 `SmsCodeInput` 的发送逻辑
- **MCP 天气服务**:`mcp-servers-config.json` 使用相对路径引用 jar,需先执行 `mvn install` 编译出 `mcp-stdio-server/target/mcp-stdio-server-xs-1.0.jar`
- 百度地图 MCP 需自行申请 AK 后配置 `mcp-servers-config.json`

## 📌 待办/可扩展

- [ ] Redis 会话记忆持久化(当前为内存)
- [ ] Redis Stream 异步任务(知识库向量化)
- [ ] AI 接口限流(Redis + Lua)
- [ ] 查询改写 / Rerank 重排(RAG 调优)
- [ ] 多模型一键切换(deepseek / qwen)
