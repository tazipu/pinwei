import os
from PIL import Image, ImageChops

SRC = r"C:\Users\Administrator\Desktop\“品味”食谱APP图标设计.png"
RES = r"G:\Android\Projects\CookMan\app\src\main\res"
OUT_PREVIEW = r"G:\Android\Projects\CookMan\design\icon-preview.png"

SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

im = Image.open(SRC).convert("RGB")
w, h = im.size
print("source:", w, h)

# 设计稿四周留了浅色底和柔和投影，直接裁出中间的圆角卡片，
# 让图标内容尽量填满画布（先按比例裁，再目检预览图）
FRACTION = 0.845
side = int(min(w, h) * FRACTION)
left = (w - side) // 2
top = (h - side) // 2
crop = im.crop((left, top, left + side, top + side))
print("crop:", side, "px at", (left, top))

os.makedirs(os.path.dirname(OUT_PREVIEW), exist_ok=True)
crop.resize((512, 512), Image.LANCZOS).save(OUT_PREVIEW)
crop.resize((512, 512), Image.LANCZOS).save(
    r"G:\Android\Projects\CookMan\design\ic_launcher-512.png"
)

for folder, size in SIZES.items():
    target = os.path.join(RES, folder, "ic_launcher.png")
    crop.resize((size, size), Image.LANCZOS).save(target, optimize=True)
    print("wrote", target, size)