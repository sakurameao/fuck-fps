from PIL import Image, ImageDraw, ImageFont
import math

W, H = 1600, 1000
img = Image.new('RGBA', (W, H), (20, 22, 28, 255))
d = ImageDraw.Draw(img, 'RGBA')
title_f = ImageFont.truetype(r'C:\Windows\Fonts\msyh.ttc', 46)
sub_f = ImageFont.truetype(r'C:\Windows\Fonts\msyh.ttc', 24)
lab_f = ImageFont.truetype(r'C:\Windows\Fonts\msyh.ttc', 26)
small = ImageFont.truetype(r'C:\Windows\Fonts\msyh.ttc', 22)
bold = ImageFont.truetype(r'C:\Windows\Fonts\msyhbd.ttc', 28)

d.text((50, 34), 'fuck fps 遮挡剔除', font=title_f, fill=(240, 244, 255))
d.text((52, 96), '实体/方块实体：包围盒 15 个采样点，相机向每个点连一条射线', font=sub_f, fill=(152, 162, 180))

# isometric box
s = 130
ox, oy = 430, 380
def P(x, y, z):
    # x right, z depth, y up
    sx = ox + (x - z) * math.cos(math.radians(30)) * s
    sy = oy + (x + z) * math.sin(math.radians(30)) * s - y * s
    return (sx, sy)

# box [0,2]^3
edges = []
for y in (0, 2):
    edges += [((0,y,0),(2,y,0)),((2,y,0),(2,y,2)),((2,y,2),(0,y,2)),((0,y,2),(0,y,0))]
for x in (0,2):
    for z in (0,2):
        edges.append(((x,0,z),(x,2,z)))
for a,b in edges:
    d.line([P(*a), P(*b)], fill=(120, 132, 155), width=3)

# face shading
def poly(pts, fill):
    d.polygon([P(*p) for p in pts], fill=fill)
poly([(0,0,0),(2,0,0),(2,2,0),(0,2,0)], (70, 90, 130, 120))   # front z=0
poly([(2,0,0),(2,0,2),(2,2,2),(2,2,0)], (50, 66, 100, 120))    # right x=2
poly([(0,2,0),(2,2,0),(2,2,2),(0,2,2)], (60, 76, 112, 120))    # top y=2

corners = [(x,y,z) for x in (0,2) for y in (0,2) for z in (0,2)]
face_centers = [(1,0,1),(1,2,1),(0,1,1),(2,1,1),(1,1,0),(1,1,2)]
center = [(1,1,1)]

cam = (168, 812)
d.ellipse([cam[0]-26, cam[1]-26, cam[0]+26, cam[1]+26], fill=(60, 130, 220, 255))
d.text((cam[0]-22, cam[1]+34), '相机', font=small, fill=(200, 220, 250))

pts = [(p, (86, 156, 255)) for p in corners] + [(p, (255, 170, 80)) for p in face_centers] + [(p, (255, 96, 120)) for p in center]
for p, col in pts:
    q = P(*p)
    d.line([cam, q], fill=(col[0], col[1], col[2], 55), width=1)
for p, col in pts:
    q = P(*p)
    r = 8 if p not in center else 11
    d.ellipse([q[0]-r, q[1]-r, q[0]+r, q[1]+r], fill=col, outline=(20,22,28), width=2)

# legend
lx, ly = 930, 190
def item(y, col, label):
    d.rounded_rectangle([lx, y, lx+30, y+30], radius=8, fill=col)
    d.text((lx+48, y-2), label, font=lab_f, fill=(225, 232, 245))
item(ly, (86, 156, 255), '8 个角点 — 覆盖包围盒的边角')
item(ly+60, (255, 170, 80), '6 个面中心 — 覆盖每个面的中间')
item(ly+120, (255, 96, 120), '1 个几何中心 — 物体自身位置')
d.line([(lx, ly+190), (lx+610, ly+190)], fill=(60, 68, 88), width=2)
d.text((lx, ly+210), '判定规则', font=bold, fill=(240, 244, 255))
d.text((lx, ly+252), '任意一条射线通畅  ->  保留渲染', font=lab_f, fill=(130, 226, 160))
d.text((lx, ly+292), '15 条全被不透明方块挡住  ->  剔除', font=lab_f, fill=(255, 130, 130))
d.text((lx, ly+334), '玻璃/水/树叶不参与遮挡', font=lab_f, fill=(160, 200, 255))

# note box
d.rounded_rectangle([930, 590, 1550, 790], radius=18, fill=(34, 38, 50, 255), outline=(64, 72, 96), width=2)
d.text((956, 612), '为什么是 15 点？', font=bold, fill=(240, 244, 255))
notes = ['8 角防漏边，6 面心防漏面中部，中心代表实体位置，', '点越多越保守（越少误剔除），但每条射线都要走一次', 'level.clip，15 条 × 每实体 × 每帧，就是 CPU 压力来源。']
for i, t in enumerate(notes):
    d.text((956, 654 + i*32), t, font=small, fill=(200, 208, 224))

# formula bottom-left
d.text((60, 940), '包围盒 AABB → 15 个采样点：8 角 + 6 面心 + 1 中心', font=small, fill=(140, 150, 170))

img.convert('RGB').save(r'D:\minecraft\fuck-fps\docs\culling-15points.png')
print('saved')
