from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from ultralytics import YOLO
import cv2
import numpy as np
import aiohttp # 必须装 pip install aiohttp
import asyncio

# ================= 🔧 配置区域 =================
MODEL_PATH = r"E:\yolov8_vindr_service_code\yolov8s_vindr_service_result\weights\best.pt"
CONF_THRESHOLD = 0.25 
# =================================================

# 1. 初始化 APP (必须在最前面)
app = FastAPI(title="VinDr AI High-Performance Service")

# 2. 加载模型
print(f"🚀 Loading YOLO model...")
model = YOLO(MODEL_PATH)

# 请求体定义
class PredictRequest(BaseModel):
    imageUrl: str

@app.post("/predict_url")
async def predict_by_url(req: PredictRequest):
    """
    极速接口：异步下载 -> 内存解码 -> 推理 -> 返回纯JSON
    """
    try:
        # 1. 异步下载图片 (非阻塞，高并发核心)
        async with aiohttp.ClientSession() as session:
            try:
                async with session.get(req.imageUrl, timeout=10) as resp:
                    if resp.status != 200:
                        raise HTTPException(status_code=400, detail=f"下载失败: HTTP {resp.status}")
                    image_bytes = await resp.read()
            except asyncio.TimeoutError:
                raise HTTPException(status_code=408, detail="下载超时")
            except Exception as e:
                raise HTTPException(status_code=400, detail=f"下载错误: {str(e)}")

        # 2. 内存解码 (CPU操作)
        # np.frombuffer 是零拷贝操作，极快
        img_array = np.frombuffer(image_bytes, np.uint8)
        img = cv2.imdecode(img_array, cv2.IMREAD_COLOR)
        
        if img is None:
            raise HTTPException(status_code=400, detail="图片解码失败，文件可能已损坏")

        # 3. YOLO 推理 (GPU操作)
        # half=False: 如果你是在CPU上跑，不要开half=True，会报错
        # 如果是在显卡上，可以加 half=True 提速
        results = model.predict(img, conf=CONF_THRESHOLD) 
        result = results[0]

        # 4. 数据组装
        detections = []
        
        # 获取原图尺寸 (返给前端，前端可能需要根据它计算缩放比例)
        h, w = img.shape[:2]

        for box in result.boxes:
            # 提取坐标 (转成int列表)
            x1, y1, x2, y2 = map(int, box.xyxy[0])
            
            cls_id = int(box.cls[0])
            score = float(box.conf[0])
            
            # 获取中文或英文名
            # 如果你的模型自带中文names就直接用，否则这里可以加字典映射
            label_name = result.names[cls_id] 
            
            detections.append({
                "class_id": cls_id,
                "class_name": label_name,
                "score": round(score, 4),
                "box": [x1, y1, x2, y2]
            })

        # 5. 返回轻量级 JSON
        return {
            "code": 200,
            "msg": "success",
            "data": {
                "image_width": w,
                "image_height": h,
                "count": len(detections),
                "results": detections
            }
        }

    except HTTPException as he:
        raise he
    except Exception as e:
        print(f"❌ System Error: {e}")
        return {"code": 500, "msg": f"Internal Error: {str(e)}"}

if __name__ == "__main__":
    import uvicorn
    # workers=1 即可，因为 aiohttp 已经实现了异步并发
    uvicorn.run(app, host="0.0.0.0", port=8000)
