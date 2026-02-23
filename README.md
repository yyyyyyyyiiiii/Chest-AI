# ChestAI 智能胸片诊断系统

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-green" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-17-orange" alt="Java">
  <img src="https://img.shields.io/badge/YOLO-v8-blue" alt="YOLOv8">
  <img src="https://img.shields.io/badge/Python-3.8+-yellow" alt="Python">
  <img src="https://img.shields.io/badge/MyBatis--Plus-3.5.6-blue" alt="MyBatis-Plus">
  <img src="https://img.shields.io/badge/MySQL-8.x-yellow" alt="MySQL">
  <img src="https://img.shields.io/badge/License-MIT-lightgrey" alt="License">
</p>

## 项目简介

**ChestAI** 是一个基于人工智能技术的胸部X光片智能诊断系统，通过 **YOLOv8** 深度学习算法辅助医生进行胸部疾病的快速筛查和诊断。系统采用前后端分离架构，集成 AI 模型诊断、医生人工审核、诊断报告生成等完整功能，为医疗机构提供高效、准确的辅助诊断服务。

### 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        ChestAI 系统架构                       │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────┐      HTTP API      ┌──────────────────┐  │
│  │   前端 (Vue)  │ ◄────────────────► │   Java 后端      │  │
│  └──────────────┘                     │   (Spring Boot)  │  │
│                                       └────────┬─────────┘  │
│                                                │            │
│                                                ▼            │
│                                       ┌──────────────────┐  │
│                                       │   YOLOv8 AI     │  │
│                                       │   诊断服务       │  │
│                                       │   (Python API)  │  │
│                                       └──────────────────┘  │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

### 核心能力

- **YOLOv8 目标检测**: 基于 VinDr-CXR 数据集训练，支持 14 种胸部病变检测
- **实时诊断**: 秒级响应，实时返回检测结果和可视化标注
- **智能报告**: AI 自动分析 + 医生审核确认的双保险机制
- **多模态存储**: 支持本地/云存储，适应不同部署场景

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

### AI/ML 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| YOLOv8 | 8.x | 目标检测模型 |
| PyTorch | 2.0+ | 深度学习框架 |
| FastAPI | 0.100+ | AI服务API框架 |
| Ultralytics | - | YOLO官方库 |
| OpenCV | 4.x | 图像处理 |
| NumPy | - | 数值计算 |
| Pillow | - | 图像处理 |

### 存储支持

- **本地存储**: 适合开发测试环境
- **腾讯云 COS**: 企业级云存储方案
- **阿里云 OSS**: 高可用对象存储
- **MinIO**: 兼容S3的私有云存储

### AI 集成

- **YOLOv8 目标检测**: 胸部 X 光片病变检测（14 类）
  - **训练模块**: `yolov8s/yolov8s_vindr_service_train/`
  - **API 服务**: `yolov8s/yolov8s_vindr_service_api/`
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

### 6. YOLOv8 AI 诊断引擎
- ✅ 14 种胸部病变类型检测
- ✅ 实时图像推理分析
- ✅ 病变边界框标注
- ✅ 中文结果可视化输出
- ✅ 模型热更新支持

### 支持的病变类型

YOLOv8 模型可检测以下 14 种胸部病变：

| 类别 ID | 病变名称 | 英文名称 | 常见度 |
|---------|----------|----------|--------|
| 0 | 主动脉增大 | Aortic enlargement | ⭐⭐⭐ |
| 1 | 肺不张 | Atelectasis | ⭐⭐⭐ |
| 2 | 钙化 | Calcification | ⭐⭐ |
| 3 | 心脏肥大 | Cardiomegaly | ⭐⭐⭐⭐ |
| 4 | 实变 | Consolidation | ⭐⭐⭐ |
| 5 | 间质性肺疾病 | Interstitial lung disease | ⭐⭐ |
| 6 | 浸润 | Infiltration | ⭐⭐⭐ |
| 7 | 肺不透明 | Lung opacity | ⭐⭐⭐⭐ |
| 8 | 结节/肿块 | Nodule/Mass | ⭐⭐⭐⭐⭐ |
| 9 | 其他病变 | Other lesion | ⭐ |
| 10 | 胸腔积液 | Pleural effusion | ⭐⭐⭐⭐ |
| 11 | 胸膜增厚 | Pleural thickening | ⭐⭐ |
| 12 | 气胸 | Pneumothorax | ⭐⭐⭐ |
| 13 | 肺纤维化 | Pulmonary fibrosis | ⭐⭐ |

### 7. 系统监控
- ✅ 操作日志记录
- ✅ 异常全局处理
- ✅ API接口文档（Swagger/Knife4j）

## 项目结构

### 整体架构

```
ChestAI/
├── src/                                  # Java 后端源码
│   └── main/java/com/gy/
│       ├── controller/                  # 控制器层
│       ├── service/                     # 服务层
│       ├── entity/                      # 实体类
│       ├── mapper/                      # 数据访问层
│       ├── common/                      # 公共组件
│       ├── storage/                     # 存储策略
│       └── model/                       # 模型对象
├── yolov8s/                             # YOLOv8 AI 诊断模块 ⭐
│   ├── yolov8s_vindr_service_api/      # AI 推理 API 服务
│   │   ├── main.py                     # 主程序入口
│   │   ├── requirements.txt            # Python 依赖
│   │   └── README.md                   # API 服务文档
│   └── yolov8s_vindr_service_train/    # 模型训练模块
│       ├── models/
│       │   ├── train.py                # 训练脚本
│       │   ├── yolov8s.pt              # 预训练权重
│       │   └── coco8_CN.yaml           # 数据集配置
│       └── README.md                   # 训练文档
├── frontend/                            # Vue 前端 (如存在)
├── src/main/resources/                  # 配置文件
├── pom.xml                              # Maven配置
└── README.md                            # 项目文档
```

### Java 后端详细结构

```
src/main/java/com/gy/
├── ChestAiApplication.java              # 应用启动类
├── config/                              # 配置类
│   ├── Knife4jConfig.java              # API文档配置
│   ├── MybatisPlusConfig.java          # MyBatis-Plus配置
│   ├── SaTokenConfig.java              # 权限认证配置
│   ├── CozeConfig.java                 # AI服务配置
│   └── storage/                        # 存储配置
├── controller/                          # 控制器层
│   ├── SysUserController.java          # 用户管理
│   ├── MedicalTaskController.java      # 诊断任务
│   ├── SysFileController.java          # 文件管理
│   └── SysLogController.java           # 日志管理
├── service/                             # 服务层
│   ├── CozeService.java                # AI诊断服务
│   ├── MedicalTaskService.java         # 诊断任务服务
│   └── impl/                           # 实现类
├── entity/                              # 实体类
├── mapper/                              # 数据访问层
├── common/                              # 公共组件
├── storage/                             # 存储策略
└── model/                               # 模型对象
```

### YOLOv8 AI 模块详细结构

```
yolov8s/
├── yolov8s_vindr_service_api/          # AI 推理服务
│   ├── main.py                         # FastAPI 服务主程序
│   ├── main_dev.py                     # 开发调试版本
│   ├── best.pt                         # 训练好的模型权重
│   ├── requirements.txt                # Python 依赖包
│   ├── 1.html                          # 测试页面
│   └── README.md                       # 详细使用文档
│
└── yolov8s_vindr_service_train/        # 模型训练
    └── models/
        ├── train.py                    # 训练脚本入口
        ├── yolov8n.pt                  # YOLOv8 nano 权重
        ├── yolov8s.pt                  # YOLOv8 small 权重
        ├── coco8_CN.yaml               # 中文数据集配置
        └── runs/                       # 训练结果
            └── detect/
                ├── train/              # 第1次训练结果
                ├── train2/             # 第2次训练结果
                └── ...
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

5. **配置 YOLO 服务地址**

在 `application-dev.yml` 中添加：
```yaml
yolo:
  api:
    url: http://localhost:8000  # YOLOv8 AI 服务地址
```

6. **编译运行**
```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run
```

6. **访问 API 文档**

打开浏览器访问: http://localhost:8080/api/doc.html

### YOLOv8 AI 服务部署

#### 1. 环境准备

```bash
# 进入 AI 服务目录
cd yolov8s/yolov8s_vindr_service_api

# 创建虚拟环境
python -m venv venv

# Windows
venv\Scripts\activate

# Linux/Mac
source venv/bin/activate
```

#### 2. 安装依赖

```bash
pip install ultralytics fastapi uvicorn opencv-python pillow numpy requests
```

#### 3. 配置模型路径

编辑 `main.py` 文件，修改以下配置：

```python
# 本地模型路径（根据实际路径修改）
MODEL_PATH = r"E:\path\to\your\best.pt"

# 字体路径 (Windows 默认路径)
FONT_PATH = "C:/Windows/Fonts/msyh.ttc"

# 置信度阈值 (0.0 - 1.0)
CONF_THRESHOLD = 0.25
```

#### 4. 启动 AI 服务

```bash
python main.py
```

服务将在 `http://localhost:8000` 启动

#### 5. 测试 AI 服务

```bash
# 使用 curl 测试
curl -X POST "http://localhost:8000/predict_url" \
  -H "Content-Type: application/json" \
  -d '{"image_url": "https://your-xray-image.jpg"}'
```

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

### YOLOv8 AI 服务
- `POST /predict_url` - 胸部 X 光病变检测
  - 请求: `{"image_url": "https://xxx.jpg"}`
  - 响应: 检测结果 + 标注图片 (Base64)
  
**请求示例**:
```bash
curl -X POST "http://localhost:8000/predict_url" \
  -H "Content-Type: application/json" \
  -d '{"image_url": "https://example.com/chest-xray.jpg"}'
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "count": 2,
    "results": [
      {
        "class_id": 10,
        "class_name": "胸腔积液",
        "score": 0.9234,
        "box": [245, 320, 380, 450]
      },
      {
        "class_id": 3,
        "class_name": "心脏肥大",
        "score": 0.8567,
        "box": [180, 280, 420, 480]
      }
    ],
    "result_image_base64": "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQ..."
  }
}
```

## YOLOv8 模型训练

### 快速开始训练

```bash
# 进入训练模块目录
cd yolov8s/yolov8s_vindr_service_train/models

# 安装依赖
pip install ultralytics

# 开始训练
python train.py
```

### 训练参数配置

编辑 `train.py` 自定义训练参数：

```python
from ultralytics import YOLO

# 加载预训练模型
model = YOLO('yolov8s.pt')

# 训练配置
results = model.train(
    data='../datasets/coco8_CN.yaml',  # 数据集配置
    epochs=100,                         # 训练轮数
    imgsz=640,                          # 输入尺寸
    batch=16,                           # 批次大小
    device=0,                           # GPU 设备
    lr0=0.01,                           # 初始学习率
    lrf=0.0001,                         # 最终学习率
)
```

### 数据集准备

1. **下载 VinDr-CXR 数据集**
2. **按 YOLO 格式组织目录结构**：
```
datasets/
└── vindr-cxr/
    ├── images/
    │   ├── train/          # 训练图片
    │   ├── val/            # 验证图片
    │   └── test/           # 测试图片
    └── labels/
        ├── train/          # 训练标注
        ├── val/            # 验证标注
        └── test/           # 测试标注
```

3. **编辑数据集配置文件** `coco8_CN.yaml`：
```yaml
path: /path/to/your/dataset  # 数据集根目录
train: images/train
val: images/val
test: images/test

names:
  0: "主动脉增大"
  1: "肺不张"
  # ... 其他 12 类病变
```

详细训练文档请参考：
- [API 服务文档](yolov8s/yolov8s_vindr_service_api/README.md)
- [训练模块文档](yolov8s/yolov8s_vindr_service_train/README.md)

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

### 后端技术栈
- [Spring Boot](https://spring.io/projects/spring-boot)
- [MyBatis-Plus](https://baomidou.com/)
- [Sa-Token](https://sa-token.cc/)
- [Knife4j](https://doc.xiaominfo.com/)
- [Hutool](https://hutool.cn/)

### AI/ML 技术栈
- [YOLOv8 by Ultralytics](https://github.com/ultralytics/ultralytics)
- [PyTorch](https://pytorch.org/)
- [FastAPI](https://fastapi.tiangolo.com/)
- [OpenCV](https://opencv.org/)

### 数据集
- [VinDr-CXR Dataset](https://vindr.ai/datasets/cxr) - 胸部 X 光数据集

---

<p align="center">Made with ❤️ by ChestAI Team</p>
