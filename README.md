# ChestAI 智能胸片诊断系统

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-green" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-17-orange" alt="Java">
  <img src="https://img.shields.io/badge/MyBatis--Plus-3.5.6-blue" alt="MyBatis-Plus">
  <img src="https://img.shields.io/badge/MySQL-8.x-yellow" alt="MySQL">
  <img src="https://img.shields.io/badge/License-MIT-lightgrey" alt="License">
</p>

## 项目简介

**ChestAI** 是一个基于人工智能技术的胸部X光片智能诊断系统，通过深度学习算法辅助医生进行胸部疾病的快速筛查和诊断。系统集成了AI模型诊断、医生人工审核、诊断报告生成等完整功能，为医疗机构提供高效、准确的辅助诊断服务。

## 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 核心框架 |
| Java | 17 | 编程语言 |
| MyBatis-Plus | 3.5.6 | ORM框架 |
| MySQL | 8.x | 关系型数据库 |
| Redis | - | 缓存与消息队列 |
| Sa-Token | 1.37.0 | 权限认证框架 |
| JWT | 0.11.5 | Token认证 |
| Knife4j | 4.4.0 | API文档生成 |
| Hutool | 5.8.26 | 工具类库 |
| OpenPDF | 2.0.2 | PDF生成 |

### 存储支持

- **本地存储**: 适合开发测试环境
- **腾讯云 COS**: 企业级云存储方案
- **阿里云 OSS**: 高可用对象存储
- **MinIO**: 兼容S3的私有云存储

### AI 集成

- **Coze 工作流**: AI智能分析与报告生成

## 核心功能

### 1. 用户与权限管理
- ✅ JWT + Sa-Token 双认证机制
- ✅ RBAC 角色权限控制
- ✅ 操作日志记录与审计

### 2. 文件管理
- ✅ 多存储策略支持
- ✅ 文件上传/下载/预览
- ✅ 图片格式自动校验

### 3. 诊断任务中心
- ✅ 创建诊断任务
- ✅ AI自动诊断分析
- ✅ 医生人工审核确认
- ✅ 诊断状态实时追踪

### 4. AI 智能诊断
- ✅ 调用 Coze 工作流进行AI分析
- ✅ 一键智能解读胸片
- ✅ 结构化诊断结果输出

### 5. 报告管理
- ✅ PDF诊断报告自动生成
- ✅ 报告在线预览（集成KKFileView）
- ✅ 报告导出与下载

### 6. 系统监控
- ✅ 操作日志记录
- ✅ 异常全局处理
- ✅ API接口文档（Swagger/Knife4j）

## 项目结构

```
ChestAI_backend/
├── src/main/java/com/gy/
│   ├── ChestAiApplication.java          # 应用启动类
│   ├── config/                          # 配置类
│   │   ├── Knife4jConfig.java          # API文档配置
│   │   ├── MybatisPlusConfig.java      # MyBatis-Plus配置
│   │   ├── SaTokenConfig.java          # 权限认证配置
│   │   ├── CozeConfig.java             # AI服务配置
│   │   └── storage/                    # 存储配置
│   ├── controller/                      # 控制器层
│   │   ├── SysUserController.java      # 用户管理
│   │   ├── MedicalTaskController.java  # 诊断任务
│   │   ├── SysFileController.java      # 文件管理
│   │   └── SysLogController.java       # 日志管理
│   ├── service/                         # 服务层
│   │   ├── CozeService.java            # AI诊断服务
│   │   ├── MedicalTaskService.java     # 诊断任务服务
│   │   └── impl/                       # 实现类
│   ├── entity/                          # 实体类
│   │   ├── SysUser.java                # 用户实体
│   │   ├── MedicalTask.java            # 诊断任务实体
│   │   └── SysFile.java                # 文件实体
│   ├── mapper/                          # 数据访问层
│   ├── common/                          # 公共组件
│   │   ├── result/                     # 统一响应
│   │   ├── exception/                  # 异常处理
│   │   ├── util/                       # 工具类
│   │   └── context/                    # 上下文
│   ├── storage/                         # 存储策略
│   │   ├── StorageStrategy.java        # 策略接口
│   │   ├── LocalStorageStrategy.java   # 本地存储
│   │   ├── TencentCosStrategy.java     # 腾讯云COS
│   │   ├── AliyunOssStrategy.java      # 阿里云OSS
│   │   └── RustfsStrategy.java         # MinIO存储
│   └── model/                           # 模型对象
│       ├── dto/                        # 数据传输对象
│       ├── vo/                         # 视图对象
│       └── qo/                         # 查询对象
├── src/main/resources/
│   ├── application.yml                  # 主配置文件
│   ├── application-dev.yml             # 开发环境
│   └── application-prod.yml            # 生产环境
├── src/test/                            # 测试代码
└── pom.xml                              # Maven配置
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/yyyyyyyyiiiii/Chest-AI.git
cd Chest-AI
```

2. **创建数据库**
```sql
CREATE DATABASE chest_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **配置数据库**

编辑 `src/main/resources/application-dev.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/chest_ai?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: your_redis_password
```

4. **配置 AI 服务**

编辑 Coze 配置:
```yaml
coze:
  api-key: your_coze_api_key
  workflow-id: your_workflow_id
  api-url: https://api.coze.cn/v1/workflow/run
```

5. **编译运行**
```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run
```

6. **访问 API 文档**

打开浏览器访问: http://localhost:8080/api/doc.html

### 生产环境部署

```bash
# 打包应用
mvn clean package -DskipTests

# 运行jar包
java -jar target/ChestAI_backend-1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

## API 接口概览

### 用户管理
- `POST /user/login` - 用户登录
- `POST /user/register` - 用户注册
- `GET /user/info` - 获取当前用户信息
- `PUT /user` - 更新用户信息

### 诊断任务
- `GET /task/page` - 分页查询任务列表
- `POST /task` - 创建诊断任务
- `POST /task/diagnose` - 执行AI诊断
- `POST /task/{id}/confirm` - 医生确认诊断结果
- `GET /task/{id}/export-pdf` - 导出诊断报告

### 文件管理
- `POST /file/upload` - 上传文件
- `GET /file/{id}` - 获取文件信息
- `GET /file/{id}/download` - 下载文件

### 系统管理
- `GET /log/page` - 查看操作日志
- `GET /dict/list` - 获取字典数据

## 配置说明

### 存储策略配置

```yaml
storage:
  strategy: local  # 可选: local, tencent-cos, aliyun-oss, minio
  
  # 本地存储配置
  local:
    upload-path: /data/uploads
    access-url: http://localhost:8080/uploads
  
  # 腾讯云COS配置
  tencent-cos:
    secret-id: your_secret_id
    secret-key: your_secret_key
    region: ap-guangzhou
    bucket-name: your_bucket
  
  # 阿里云OSS配置
  aliyun-oss:
    access-key: your_access_key
    secret-key: your_secret_key
    endpoint: oss-cn-hangzhou.aliyuncs.com
    bucket-name: your_bucket
```

### JWT 配置

```yaml
jwt:
  secret: your_jwt_secret_key_here
  expiration: 86400000  # 24小时，单位毫秒
```

## 开发规范

### 代码风格
- 缩进：4个空格
- 编码：UTF-8
- 最大行宽：120字符
- 使用 Lombok 简化代码

### 命名规范
- 类名：PascalCase
- 方法/变量：camelCase
- 常量：UPPER_SNAKE_CASE
- 包名：小写

### 提交规范
```
feat: 新增功能
fix: 修复bug
docs: 文档更新
style: 代码格式调整
refactor: 代码重构
test: 测试相关
chore: 构建/工具相关
```

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建 Pull Request

## 开源协议

本项目基于 [MIT License](LICENSE) 开源。

## 联系我们

如有问题或建议，欢迎通过以下方式联系：

- 项目地址: https://github.com/yyyyyyyyiiiii/Chest-AI
- 问题反馈: https://github.com/yyyyyyyyiiiii/Chest-AI/issues

## 致谢

感谢以下开源项目的支持：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [MyBatis-Plus](https://baomidou.com/)
- [Sa-Token](https://sa-token.cc/)
- [Knife4j](https://doc.xiaominfo.com/)
- [Hutool](https://hutool.cn/)

---

<p align="center">Made with ❤️ by ChestAI Team</p>
