# HiFly AI - 智能短视频文案工具平台

## 项目简介

HiFly AI 是一个功能完整的智能短视频文案工具平台，提供短视频链接文案提取、AI智能改写、数字人视频生成、算力充值支付和推荐分销等功能。

## 主要功能

### 🎯 核心功能
- **链接转文字**: 支持抖音、快手、小红书、B站等平台的视频文案提取
- **AI智能改写**: 基于大语言模型的文案智能改写，内置多种提示词模板
- **数字人视频**: 对接数字人视频生成系统，支持多种声音和头像选择
- **算力充值**: 集成支付宝、微信支付，支持多种充值套餐
- **推荐分销**: 10%佣金比例的推荐系统，支持提现功能

### 🛠 技术特色
- **Spring Boot 3.x**: 现代化Java后端框架
- **Spring Security + JWT**: 安全的用户认证授权
- **MySQL + JPA**: 数据持久化方案
- **Redis**: 缓存和会话管理
- **Bootstrap 5**: 响应式前端UI框架
- **RESTful API**: 标准化API设计

## 技术架构

```
├── 前端 (Bootstrap 5 + JavaScript)
│   ├── 首页展示页面
│   ├── 用户工作台
│   └── 响应式设计
├── 后端 (Spring Boot 3.x)
│   ├── 用户认证授权
│   ├── 文案处理服务
│   ├── AI集成服务
│   ├── 支付处理
│   └── 推荐分销系统
├── 数据库 (MySQL)
│   ├── 用户管理
│   ├── 文案存储
│   ├── 订单记录
│   └── 推荐关系
└── 外部集成
    ├── OpenAI API
    ├── 数字人视频API
    └── 支付平台接口
```

## 项目结构

```
src/
├── main/
│   ├── java/com/hifly/platform/
│   │   ├── controller/          # 控制器层
│   │   ├── service/             # 业务逻辑层
│   │   ├── repository/          # 数据访问层
│   │   ├── entity/              # 实体类
│   │   ├── dto/                 # 数据传输对象
│   │   ├── config/              # 配置类
│   │   ├── security/            # 安全配置
│   │   ├── util/                # 工具类
│   │   └── exception/           # 异常处理
│   └── resources/
│       ├── static/              # 静态资源
│       │   ├── index.html       # 首页
│       │   ├── dashboard.html   # 工作台
│       │   └── js/              # JavaScript文件
│       └── application.yml      # 配置文件
└── test/                        # 测试代码
```

## 快速开始

### 环境要求
- Java 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 安装步骤

1. **克隆项目**
```bash
git clone [项目地址]
cd hifly-ai-platform
```

2. **数据库配置**
```sql
CREATE DATABASE ai_video_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **修改配置文件**
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_video_platform
    username: your_username
    password: your_password
  
# 配置API密钥
ai:
  openai:
    api-key: your-openai-api-key
  digital-human:
    api-key: your-digital-human-api-key

# 配置支付信息
payment:
  alipay:
    app-id: your-alipay-app-id
  wechat:
    app-id: your-wechat-app-id
```

4. **启动应用**
```bash
mvn spring-boot:run
```

5. **访问应用**
- 前端页面: http://localhost:8080
- API文档: http://localhost:8080/api

## API 接口

### 用户认证
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录

### 文案管理
- `POST /api/video-scripts/extract` - 提取视频文案
- `POST /api/video-scripts/rewrite` - AI改写文案
- `GET /api/video-scripts` - 获取文案列表

### 数字人视频
- `POST /api/digital-human/generate-video` - 生成视频
- `GET /api/digital-human/task/{taskId}` - 查询任务状态

### 支付系统
- `POST /api/payment/create-order` - 创建订单
- `POST /api/payment/callback/*` - 支付回调

### 推荐系统
- `GET /api/referral/stats` - 推荐统计
- `POST /api/referral/withdraw` - 申请提现

## 数据库设计

### 主要表结构
- `users` - 用户信息表
- `video_scripts` - 文案内容表
- `video_tasks` - 视频任务表
- `orders` - 订单表
- `withdrawals` - 提现记录表
- `prompt_templates` - 提示词模板表

## 部署说明

### Docker 部署
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/ai-video-platform-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### 生产环境配置
- 配置SSL证书
- 设置应用防火墙
- 配置负载均衡
- 设置监控告警

## 功能扩展

系统预留了扩展接口，便于未来添加新的AI功能：

1. **AI功能插件化**: 可轻松集成新的AI服务
2. **支付方式扩展**: 支持添加新的支付渠道
3. **平台支持扩展**: 可添加更多视频平台支持
4. **多语言支持**: 预留国际化接口

## 技术特点

- **微服务就绪**: 模块化设计，易于拆分为微服务
- **高可用**: 支持集群部署和负载均衡
- **安全性**: JWT认证、数据加密、SQL注入防护
- **可扩展**: 插件化架构，易于功能扩展
- **性能优化**: Redis缓存、数据库索引优化

## 许可证

MIT License

## 联系方式

如有任何问题或建议，请通过以下方式联系：
- 邮箱: [your-email@example.com]
- 项目地址: [GitHub链接]