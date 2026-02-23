# YOLOv8 胸部 X 光诊断 API 服务

<p align="center">
  <img src="https://img.shields.io/badge/YOLO-v8-blue" alt="YOLOv8">
  <img src="https://img.shields.io/badge/FastAPI-0.100+-green" alt="FastAPI">
  <img src="https://img.shields.io/badge/Python-3.8+-yellow" alt="Python">
</p>

## 简介

本模块是基于 **YOLOv8** 目标检测模型构建的胸部 X 光片 AI 诊断 API 服务，专门用于检测和识别胸部 X 光片中的 14 种常见病变。

## 功能特性

- ✅ **实时诊断**: 通过 HTTP API 接收图片 URL，返回检测结果
- ✅ **病变检测**: 支持 14 种胸部病变类型检测
- ✅ **可视化输出**: 返回带标注框的诊断结果图片 (Base64)
- ✅ **中文标注**: 使用微软雅黑字体显示中文病变名称
- ✅ **高性能**: 单例模式加载模型，支持并发请求
- ✅ **内存优化**: 自动垃圾回收，防止内存泄漏

## 支持的病变类型

模型可检测以下 14 种胸部病变：

| 类别 ID | 病变名称 | 英文名称 |
|---------|----------|----------|
| 0 | 主动脉增大 | Aortic enlargement |
| 1 | 肺不张 | Atelectasis |
| 2 | 钙化 | Calcification |
| 3 | 心脏肥大 | Cardiomegaly |
| 4 | 实变 | Consolidation |
| 5 | 间质性肺疾病 | Interstitial lung disease |
| 6 | 浸润 | Infiltration |
| 7 | 肺不透明 | Lung opacity |
| 8 | 结节/肿块 | Nodule/Mass |
| 9 | 其他病变 | Other lesion |
| 10 | 胸腔积液 | Pleural effusion |
| 11 | 胸膜增厚 | Pleural thickening |
| 12 | 气胸 | Pneumothorax |
| 13 | 肺纤维化 | Pulmonary fibrosis |

## 项目结构

```
yolov8s_vindr_service_api/
├── main.py                 # 主程序入口（生产环境）
├── main_dev.py            # 开发调试版本
├── best.pt                # 训练好的 YOLOv8 模型权重文件
├── requirements.txt       # Python 依赖包
├── 1.html                 # 测试页面（可视化测试工具）
└── README.md             # 本文档
```

## 环境要求

- Python 3.8+
- CUDA 11.0+ (推荐，用于 GPU 加速)
- Windows/Linux/macOS

## 安装步骤

### 1. 创建虚拟环境

```bash
# Windows
python -m venv venv
venv\Scripts\activate

# Linux/Mac
python3 -m venv venv
source venv/bin/activate
```

### 2. 安装依赖

```bash
pip install -r requirements.txt
```

### 3. 配置模型路径

编辑 `main.py` 中的配置区域：

```python
# ================= 🔧 配置区域 =================
# 本地模型路径（根据实际路径修改）
MODEL_PATH = r"E:\yolov9_vindr_service_code\yolov8s_vindr_service_result\weights\best.pt"

# 字体路径 (确保文件存在，Windows 系统默认路径)
FONT_PATH = "C:/Windows/Fonts/msyh.ttc"

# 置信度阈值 (0.0 - 1.0，越低检测越严格)
CONF_THRESHOLD = 0.25
# =================================================
```

## 启动服务

### 生产环境

```bash
python main.py
```

服务将在 `http://0.0.0.0:8000` 启动

### 开发调试

```bash
python main_dev.py
```

## API 接口文档

### 1. 诊断接口

**URL**: `POST /predict_url`

**请求体**:
```json
{
  "image_url": "https://example.com/chest-xray.jpg"
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "count": 3,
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

**字段说明**:
- `count`: 检测到的病变数量
- `results`: 检测结果数组
  - `class_id`: 病变类别 ID
  - `class_name`: 病变中文名称
  - `score`: 置信度分数 (0-1)
  - `box`: 边界框坐标 [x1, y1, x2, y2]
- `result_image_base64`: Base64 编码的标注结果图片

### 2. 接口测试

#### 使用 curl

```bash
curl -X POST "http://localhost:8000/predict_url" \
  -H "Content-Type: application/json" \
  -d '{"image_url": "https://your-image-url.jpg"}'
```

#### 使用 Python

```python
import requests

url = "http://localhost:8000/predict_url"
data = {
    "image_url": "https://your-image-url.jpg"
}

response = requests.post(url, json=data)
result = response.json()

print(f"检测到 {result['data']['count']} 个病变")
for item in result['data']['results']:
    print(f"- {item['class_name']}: {item['score']:.2%}")
```

#### 使用浏览器

直接打开 `1.html` 文件，在可视化界面中测试 API。

## 核心代码解析

### 模型加载

```python
# 全局加载模型（单例模式，避免重复加载）
model = YOLO(MODEL_PATH)
```

### 推理流程

1. **下载图片**: 从 URL 下载胸部 X 光图片
2. **模型推理**: 使用 YOLOv8 进行目标检测
3. **结果解析**: 提取病变类别、置信度、边界框
4. **可视化**: 在原图上绘制边界框和中文标签
5. **压缩编码**: JPEG 压缩并转为 Base64
6. **内存清理**: 手动释放资源，防止内存泄漏

### 中文标注实现

由于 OpenCV 默认不支持中文，使用 PIL 进行中文绘制：

```python
def cv2_add_chinese_text(img, text, position, text_color=(255, 0, 0), text_size=20):
    """ PIL 绘制中文工具函数 """
    if (isinstance(img, np.ndarray)):
        img = Image.fromarray(cv2.cvtColor(img, cv2.COLOR_BGR2RGB))
    draw = ImageDraw.Draw(img)
    fontStyle = ImageFont.truetype(FONT_PATH, text_size, encoding="utf-8")
    draw.text(position, text, fill=text_color, font=fontStyle)
    return cv2.cvtColor(np.asarray(img), cv2.COLOR_RGB2BGR)
```

## 性能优化

### 1. 图片压缩

- 限制最大边长为 800 像素
- JPEG 质量设置为 70%
- 大幅减少网络传输体积

### 2. 内存管理

```python
finally:
    # 手动释放大对象
    del img
    del display_img
    gc.collect()  # 强制垃圾回收
```

### 3. 模型缓存

- 全局单例模式加载模型
- 避免每次请求重复加载

## 故障排查

### 问题 1: 模型加载失败

**症状**: `FileNotFoundError: best.pt not found`

**解决**: 检查 `MODEL_PATH` 路径是否正确

### 问题 2: 中文显示为方框

**症状**: 标注框中的中文显示为 □□□

**解决**: 
1. 检查 `FONT_PATH` 路径是否正确
2. 确保 `msyh.ttc`（微软雅黑）字体文件存在
3. Linux 系统需安装中文字体

### 问题 3: 显存不足

**症状**: `CUDA out of memory`

**解决**: 
1. 减小 `batch` 大小
2. 使用 CPU 推理（修改 `device='cpu'`）
3. 降低输入图片分辨率

### 问题 4: 端口被占用

**症状**: `Address already in use`

**解决**:
```bash
# 查看占用端口的进程
netstat -ano | findstr :8000

# 结束进程
 taskkill /PID <进程ID> /F
```

## 与后端集成

Java 后端调用示例：

```java
@RestController
public class DiagnosisController {
    
    @Value("${yolo.api.url}")
    private String yoloApiUrl;
    
    @PostMapping("/diagnose")
    public Result diagnose(@RequestBody DiagnosisRequest request) {
        // 调用 YOLO API
        Map<String, Object> yoloRequest = new HashMap<>();
        yoloRequest.put("image_url", request.getImageUrl());
        
        ResponseEntity<Map> response = restTemplate.postForEntity(
            yoloApiUrl + "/predict_url", 
            yoloRequest, 
            Map.class
        );
        
        // 解析结果并保存到数据库
        Map<String, Object> result = response.getBody();
        return Result.success(result);
    }
}
```

## 版本历史

- **v1.0.0** (2024-02): 初始版本，支持 14 类病变检测
- **v1.1.0** (2024-02): 添加内存优化和中文标注

## 参考文档

- [YOLOv8 官方文档](https://docs.ultralytics.com/)
- [FastAPI 官方文档](https://fastapi.tiangolo.com/)
- [VinDr-CXR 数据集](https://vindr.ai/datasets/cxr)

## 许可证

MIT License

---

<p align="center">Powered by YOLOv8 & FastAPI</p>
