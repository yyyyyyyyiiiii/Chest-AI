# 参数详细注释：https://docs.ultralytics.com/modes/train/#key-features-of-train-mode
import multiprocessing

from ultralytics import YOLO

# Load a model
model = YOLO('yolov8s.pt')  # load a pretrained model (recommended for training)

if __name__ == '__main__':
    # Train the model
    results = model.train(
        data='../datasets/coco8_CN.yaml',  # 数据集配置文件
        epochs=50,  # 训练次数
        device=0,  # 使用GPU（如果用CPU训练 device=cpu）
        imgsz=640,  # 图像大小(默认640)
        batch=8,  # 批次（-1=根据GPU自动调整,默认16）
        lr0=0.01,  # 初始学习率(默认0.01)
        lrf=0.0001,  # 结束学习率(默认0.01)
    )
