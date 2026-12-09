"""Render the mod logo (dimensional antenna on a dark rounded square) to src/main/resources/logo.png.

Run: <venv with numpy + pillow>/bin/python -I tools/art/logo.py
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from designs import model_for
from render import render_scene

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
S = 512
ant = render_scene([((0, 0, 0), model_for('A', 'dimensional'))], yaw=45, pitch=30, scale=21, bg=(0, 0, 0, 0), pad=0)
a = np.asarray(ant).astype(float)

yy, xx = np.mgrid[0:S, 0:S]
d = (np.sqrt((xx - S / 2) ** 2 + (yy - S * 0.42) ** 2) / (S * 0.75)).clip(0, 1)[..., None]
bg = np.array([58, 54, 80]) * (1 - d) + np.array([16, 15, 24]) * d  # SFM cable indigo
bg_im = Image.fromarray(np.dstack([bg, np.full((S, S), 255)]).astype(np.uint8), 'RGBA')
mask = Image.new('L', (S, S), 0)
ImageDraw.Draw(mask).rounded_rectangle((0, 0, S - 1, S - 1), radius=72, fill=255)
canvas = Image.new('RGBA', (S, S), (0, 0, 0, 0))
canvas.paste(bg_im, (0, 0), mask)

glow_src = Image.fromarray(((a[..., 2] >= 215) & (a[..., 3] > 0)).astype(np.uint8) * 255, 'L')
ox, oy = (S - ant.width) // 2, (S - ant.height) // 2 + 6
for radius, alpha in ((28, 0.55), (10, 0.5)):
    g = Image.new('L', (S, S), 0)
    g.paste(glow_src, (ox, oy))
    g = g.filter(ImageFilter.GaussianBlur(radius))
    layer = Image.new('RGBA', (S, S), (200, 180, 255, 0))
    layer.putalpha(g.point(lambda v: int(v * alpha)))
    canvas = Image.alpha_composite(canvas, layer)
canvas.alpha_composite(ant, (ox, oy))

out = Image.new('RGBA', (S, S), (0, 0, 0, 0))
out.paste(canvas, (0, 0), mask)
out.save(os.path.join(ROOT, 'src', 'main', 'resources', 'logo.png'))
print('logo written')
