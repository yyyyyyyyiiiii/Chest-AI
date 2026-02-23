from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from ultralytics import YOLO
import requests
import cv2
import numpy as np
import base64
import gc
from PIL import Image, ImageDraw, ImageFont

# ================= 🔧 配置区域 =================
# 本地模型路径
MODEL_PATH = r"E:\yolov9_vindr_service_code\yolov8s_vindr_service_result\weights\best.pt"

# 字体路径 (确保文件存在)
FONT_PATH = "C:/Windows/Fonts/msyh.ttc" 

# 置信度阈值
CONF_THRESHOLD = 0.25 
# =================================================

app = FastAPI(title="VinDr AI Diagnostic Service")

# 全局加载模型 (单例模式)
print(f"🚀 Loading YOLO model from: {MODEL_PATH}")
model = YOLO(MODEL_PATH)

# 请求体定义
class PredictRequest(BaseModel):
    image_url: str

def cv2_add_chinese_text(img, text, position, text_color=(255, 0, 0), text_size=20):
    """ PIL 绘制中文工具函数 """
    if (isinstance(img, np.ndarray)):
        img = Image.fromarray(cv2.cvtColor(img, cv2.COLOR_BGR2RGB))
    draw = ImageDraw.Draw(img)
    try:
        fontStyle = ImageFont.truetype(FONT_PATH, text_size, encoding="utf-8")
    except OSError:
        fontStyle = ImageFont.load_default()
    draw.text(position, text, fill=text_color, font=fontStyle)
    return cv2.cvtColor(np.asarray(img), cv2.COLOR_RGB2BGR)

@app.post("/predict_url")
async def predict_by_url(req: PredictRequest):
    img = None
    display_img = None
    
    try:
        # 1. 下载图片
        print(f"📥 Downloading: {req.image_url}")
        resp = requests.get(req.image_url, timeout=15)
        if resp.status_code != 200:
            raise HTTPException(status_code=400, detail="图片下载失败")
            
        image_bytes = np.frombuffer(resp.content, np.uint8)
        img = cv2.imdecode(image_bytes, cv2.IMREAD_COLOR)
        
        if img is None:
            raise HTTPException(status_code=400, detail="图片解码失败")

        # 2. 推理
        results = model.predict(img, conf=CONF_THRESHOLD)
        result = results[0]

        # 3. 解析与绘图
        detections = []
        display_img = img.copy()
        
        # 随机颜色池
        np.random.seed(42)
        colors = np.random.randint(0, 255, size=(20, 3), dtype='uint8')

        for box in result.boxes:
            x1, y1, x2, y2 = map(int, box.xyxy[0])
            cls_id = int(box.cls[0])
            score = float(box.conf[0])
            label_name = result.names[cls_id] # 直接用模型里的中文名
            
            # 添加结果
            detections.append({
                "class_id": cls_id,
                "class_name": label_name,
                "score": round(score, 4),
                "box": [x1, y1, x2, y2]
            })

            # 绘图
            color = tuple(map(int, colors[cls_id]))
            cv2.rectangle(display_img, (x1, y1), (x2, y2), color, 4)
            
            label_text = f"{label_name} {score:.2f}"
            # 动态计算背景条宽度 (大概估算: 中文*2 + 数字*1)
            text_len = len(label_name) * 2 + 5 
            text_bg_w = text_len * 15
            
            cv2.rectangle(display_img, (x1, y1 - 35), (x1 + text_bg_w, y1), color, -1)
            display_img = cv2_add_chinese_text(display_img, label_text, (x1, y1 - 30), (255, 255, 255), 25)

        # 4. 图片压缩 (瘦身计划)
        h, w = display_img.shape[:2]
        max_size = 800 # 限制最大边长
        if max(h, w) > max_size:
            scale = max_size / max(h, w)
            new_w, new_h = int(w * scale), int(h * scale)
            display_img = cv2.resize(display_img, (new_w, new_h))
        
        # JPEG 质量 70%
        encode_param = [int(cv2.IMWRITE_JPEG_QUALITY), 70]
        _, buffer = cv2.imencode('.jpg', display_img, encode_param)
        img_base64 = base64.b64encode(buffer).decode('utf-8')

        # 5. 构造返回
        response_data = {
            "code": 200,
            "msg": "success",
            "data": {
                "count": len(detections),
                "results": detections,
                "result_image_base64": f"data:image/jpeg;base64,{img_base64}"
            }
        }
        
        return response_data

    except Exception as e:
        print(f"❌ Error: {e}")
        return {"code": 500, "msg": str(e)}
        
    finally:
        # 6. 内存清理 (手动释放大对象)
        del img
        del display_img
        gc.collect() # 强制垃圾回收

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
