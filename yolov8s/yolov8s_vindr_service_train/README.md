# YOLOv8 胸部 X 光诊断模型训练

<p align="center">
  <img src="https://img.shields.io/badge/YOLO-v8-blue" alt="YOLOv8">
  <img src="https://img.shields.io/badge/PyTorch-2.0+-red" alt="PyTorch">
  <img src="https://img.shields.io/badge/Python-3.8+-yellow" alt="Python">
</p>

## 简介

本模块包含用于训练 **YOLOv8** 胸部 X 光病变检测模型的全部代码和配置。基于 [VinDr-CXR](https://vindr.ai/datasets/cxr) 数据集进行训练，可识别 14 种常见胸部病变。

## 功能特性

- ✅ **预训练模型**: 基于 COCO 数据集预训练的 YOLOv8 权重
- ✅ **中文标注**: 支持中文病变名称的数据集配置
- ✅ **多版本模型**: 支持 YOLOv8n/s/m/l/x 多种模型规模
- ✅ **GPU 加速**: 支持 CUDA 加速训练
- ✅ **训练可视化**: 自动保存训练日志和结果图表
- ✅ **断点续训**: 支持从上次训练结果继续训练

## 项目结构

```
yolov8s_vindr_service_train/
├── models/
│   ├── train.py              # 训练脚本入口
│   ├── yolov8n.pt            # YOLOv8 nano 预训练权重
│   ├── yolov8s.pt            # YOLOv8 small 预训练权重
│   ├── yolo26n.pt            # 自定义模型权重
│   ├── coco8.yaml            # 原始 COCO8 数据集配置
│   ├── coco8_CN.yaml         # 中文标注数据集配置 ⭐
│   └── runs/
│       └── detect/
│           ├── train/        # 训练结果 1
│           ├── train2/       # 训练结果 2
│           ├── train3/       # 训练结果 3
│           ├── train4/       # 训练结果 4
│           └── train5/       # 训练结果 5
└── README.md                 # 本文档
```

## 环境要求

### 硬件要求

- **GPU**: NVIDIA GPU (推荐 8GB+ 显存)
- **内存**: 16GB+
- **存储**: 50GB+ 可用空间

### 软件要求

- Python 3.8+
- CUDA 11.0+ (推荐)
- PyTorch 2.0+

## 安装步骤

### 1. 安装 Ultralytics

```bash
pip install ultralytics
```

### 2. 验证安装

```bash
yolo checks
```

### 3. 准备数据集

下载 VinDr-CXR 数据集并解压到指定目录：

```
datasets/
└── vindr-cxr/
    ├── images/
    │   ├── train/          # 训练集图片
    │   ├── val/            # 验证集图片
    │   └── test/           # 测试集图片
    └── labels/
        ├── train/          # 训练集标注
        ├── val/            # 验证集标注
        └── test/           # 测试集标注
```

### 4. 配置数据集路径

编辑 `coco8_CN.yaml` 文件：

```yaml
path: E:/BaiduNetdiskDownload/医疗识别/vinbigdata/vinbigdata/datasets  # 修改为你的数据集路径
train: images/train
val: images/val
test: images/test
```

## 快速开始

### 基础训练

```bash
cd models
python train.py
```

### 自定义训练参数

```python
from ultralytics import YOLO

# 加载模型
model = YOLO('yolov8s.pt')

# 训练
results = model.train(
    data='../datasets/coco8_CN.yaml',  # 数据集配置
    epochs=100,                         # 训练轮数
    imgsz=640,                          # 输入尺寸
    batch=16,                           # 批次大小
    device=0,                           # GPU 设备号
    lr0=0.01,                           # 初始学习率
    lrf=0.0001,                         # 最终学习率
    patience=20,                        # 早停耐心值
    save=True,                          # 保存模型
    project='runs/detect',             # 项目路径
    name='exp',                         # 实验名称
)
```

## 训练参数详解

| 参数 | 默认值 | 说明 |
|------|--------|------|
| `data` | - | 数据集配置文件路径 (YAML) |
| `epochs` | 100 | 训练总轮数 |
| `imgsz` | 640 | 输入图片尺寸 |
| `batch` | 16 | 批次大小 (-1 表示自动) |
| `device` | 0 | 训练设备 (0=GPU, cpu=CPU) |
| `lr0` | 0.01 | 初始学习率 |
| `lrf` | 0.01 | 最终学习率 (lr0 * lrf) |
| `momentum` | 0.937 | SGD 动量 / Adam beta1 |
| `weight_decay` | 0.0005 | 权重衰减系数 |
| `patience` | 50 | 早停等待轮数 |
| `save` | True | 保存检查点 |
| `workers` | 8 | 数据加载线程数 |

更多参数请参考：[Ultralytics Train Mode](https://docs.ultralytics.com/modes/train/#key-features-of-train-mode)

## 数据集配置

### 病变类别定义

```yaml
names:
  0: "主动脉增大"          # Aortic enlargement
  1: "肺不张"              # Atelectasis
  2: "钙化"                # Calcification
  3: "心脏肥大"            # Cardiomegaly
  4: "实变"                # Consolidation
  5: "间质性肺疾病"        # Interstitial lung disease
  6: "浸润"                # Infiltration
  7: "肺不透明"            # Lung opacity
  8: "结节/肿块"           # Nodule/Mass
  9: "其他病变"            # Other lesion
  10: "胸腔积液"           # Pleural effusion
  11: "胸膜增厚"           # Pleural thickening
  12: "气胸"               # Pneumothorax
  13: "肺纤维化"           # Pulmonary fibrosis
```

### 标注格式

YOLO 格式：每行代表一个目标
```
<class_id> <x_center> <y_center> <width> <height>
```

所有坐标均为相对于图片尺寸的归一化值 (0-1)。

示例：
```
10 0.456789 0.567890 0.123456 0.234567
3 0.345678 0.456789 0.234567 0.345678
```

## 模型选择

YOLOv8 提供多种模型规模供选择：

| 模型 | 大小 | mAP | 速度 | 适用场景 |
|------|------|-----|------|----------|
| YOLOv8n | 6.3M | 37.3 | 最快 | 边缘设备、移动端 |
| YOLOv8s | 11.2M | 44.9 | 快 | 实时应用 |
| YOLOv8m | 25.9M | 50.2 | 中等 | 平衡速度与精度 |
| YOLOv8l | 43.7M | 52.9 | 慢 | 高精度需求 |
| YOLOv8x | 68.2M | 53.9 | 最慢 | 极致精度 |

### 推荐配置

- **开发测试**: YOLOv8n.pt (快速迭代)
- **生产环境**: YOLOv8s.pt (平衡方案) ⭐推荐
- **高精度需求**: YOLOv8m.pt ( sacrificies speed)

## 训练结果

训练完成后，结果保存在 `runs/detect/train*/` 目录：

```
runs/detect/train/
├── weights/
│   ├── best.pt              # 最佳模型权重
│   └── last.pt              # 最后训练权重
├── args.yaml                # 训练参数配置
├── results.csv              # 训练指标 CSV
├── confusion_matrix.png     # 混淆矩阵
├── F1_curve.png             # F1 分数曲线
├── P_curve.png              # 精确率曲线
├── PR_curve.png             # PR 曲线
├── R_curve.png              # 召回率曲线
├── labels.jpg               # 标签分布图
├── train_batch*.jpg         # 训练批次可视化
└── val_batch*_pred.jpg      # 验证预测结果
```

### 关键指标解读

- **mAP@0.5**: IoU=0.5 时的平均精度
- **mAP@0.5:0.95**: 不同 IoU 阈值 (0.5-0.95) 的平均 mAP
- **Precision**: 精确率 (预测为正样本中真正为正样本的比例)
- **Recall**: 召回率 (所有正样本中被正确预测的比例)
- **F1-Score**: 精确率和召回率的调和平均数

## 断点续训

如果训练中断，可以从上次保存的权重继续训练：

```python
# 加载上次保存的权重
model = YOLO('runs/detect/train/weights/last.pt')

# 继续训练
results = model.train(resume=True)
```

## 模型验证

训练完成后验证模型性能：

```python
from ultralytics import YOLO

# 加载训练好的模型
model = YOLO('runs/detect/train/weights/best.pt')

# 验证
metrics = model.val()
print(f"mAP@0.5: {metrics.box.map50:.4f}")
print(f"mAP@0.5:0.95: {metrics.box.map:.4f}")
```

## 模型导出

导出为不同格式以适应不同部署场景：

```python
# ONNX 格式 (推荐)
model.export(format='onnx')

# TensorRT 格式 (GPU 加速)
model.export(format='engine')

# OpenVINO 格式 (Intel CPU)
model.export(format='openvino')

# CoreML 格式 (Apple 设备)
model.export(format='coreml')
```

## 性能优化建议

### 1. 数据增强

在 `coco8_CN.yaml` 中添加增强策略：

```yaml
# 数据增强参数
augment:
  hsv_h: 0.015        # HSV 色调增强
  hsv_s: 0.7          # HSV 饱和度增强
  hsv_v: 0.4          # HSV 亮度增强
  degrees: 0.0        # 旋转角度
  translate: 0.1      # 平移
  scale: 0.5          # 缩放
  shear: 0.0          # 剪切
  perspective: 0.0    # 透视变换
  flipud: 0.0         # 上下翻转
  fliplr: 0.5         # 左右翻转
```

### 2. 学习率调度

使用余弦退火策略：

```python
results = model.train(
    data='coco8_CN.yaml',
    epochs=100,
    lr0=0.01,
    lrf=0.0001,  # 余弦退火到 0.001
    cos_lr=True,  # 启用余弦学习率
)
```

### 3. 冻结层训练

先冻结骨干网络训练，再解冻微调：

```python
# 冻结前 10 层训练
model = YOLO('yolov8s.pt')
model.train(data='coco8_CN.yaml', epochs=50, freeze=10)

# 解冻后微调
model = YOLO('runs/detect/train/weights/best.pt')
model.train(data='coco8_CN.yaml', epochs=50, lr0=0.001)
```

## 故障排查

### 问题 1: CUDA out of memory

**症状**: 训练过程中显存不足

**解决**:
```python
# 减小批次大小
model.train(batch=4)  # 或 batch=2

# 减小输入尺寸
model.train(imgsz=320)

# 使用 CPU 训练
model.train(device='cpu')
```

### 问题 2: 找不到数据集

**症状**: `Dataset not found`

**解决**:
1. 检查 `coco8_CN.yaml` 中的 `path` 路径是否正确
2. 确保数据集目录结构正确
3. 使用绝对路径

### 问题 3: 标注文件格式错误

**症状**: `Label format error`

**解决**:
1. 检查标注文件是否为 YOLO 格式
2. 确保坐标值为 0-1 之间的浮点数
3. 类别 ID 从 0 开始

### 问题 4: 多进程错误 (Windows)

**症状**: `RuntimeError: An attempt has been made to start a new process`

**解决**: 确保训练代码放在 `if __name__ == '__main__':` 块中

```python
import multiprocessing
from ultralytics import YOLO

if __name__ == '__main__':
    multiprocessing.freeze_support()  # Windows 必需
    model = YOLO('yolov8s.pt')
    model.train(data='coco8_CN.yaml')
```

## 最佳实践

1. **数据集划分**
   - 训练集: 70%
   - 验证集: 20%
   - 测试集: 10%

2. **训练策略**
   - 先使用小规模模型快速迭代
   - 确定超参数后再使用大模型
   - 使用早停防止过拟合

3. **模型选择**
   - 移动端: YOLOv8n
   - 服务端: YOLOv8s/m
   - 高精度场景: YOLOv8l/x

4. **持续优化**
   - 定期使用新数据微调
   - 监控模型在生产环境的表现
   - 收集 bad case 优化训练集

## 参考资源

- [YOLOv8 官方文档](https://docs.ultralytics.com/)
- [YOLOv8 训练模式](https://docs.ultralytics.com/modes/train/)
- [VinDr-CXR 数据集论文](https://arxiv.org/abs/2012.15029)
- [PyTorch 官方文档](https://pytorch.org/docs/)

## 许可证

MIT License

---

<p align="center">Happy Training! 🚀</p>
