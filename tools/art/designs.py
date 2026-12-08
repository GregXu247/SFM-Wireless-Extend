"""Three antenna designs in SFM's style. Produces textures + model dicts + preview sheets."""
import sys, random, json, os
sys.path.insert(0, '/tmp/antenna_art')
from render import render_scene, frame0, cube
from PIL import Image, ImageDraw

OUT = os.environ.get('ART_OUT', '/tmp/antenna_art/out')
SFM = os.environ.get('SFM_TEXTURES', '/tmp/sfmcmp/a434/assets/sfm/textures/block/')

G = [(70, 70, 72), (81, 81, 81), (100, 100, 100), (112, 112, 112), (127, 127, 127), (142, 142, 142),
     (162, 162, 162), (173, 173, 173), (193, 193, 193)]
K = [(6, 6, 9), (11, 11, 15), (18, 18, 24)]
C = [(23, 22, 31), (28, 27, 36), (35, 34, 46), (42, 40, 55), (50, 48, 66), (57, 54, 73)]
TIERS = {
    'basic': [(110, 6, 18), (180, 12, 32), (255, 23, 45), (255, 140, 150)],
    'advanced': [(8, 64, 56), (18, 140, 118), (46, 214, 176), (190, 255, 236)],
    'dimensional': [(96, 70, 150), (176, 150, 230), (236, 230, 255), (255, 255, 255)],
}


def new(w=16, h=16, fill=(0, 0, 0, 0)):
    return Image.new('RGBA', (w, h), fill)


def px(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), tuple(c) + (255,) if len(c) == 3 else tuple(c))


def rect(im, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(im, x, y, c)


def noisy(im, x0, y0, x1, y1, cols, seed):
    r = random.Random(seed)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(im, x, y, r.choice(cols))


def frame_band(im, x0, y0, x1, y1, seed=1):
    """SFM-like stone frame band: light top/left bevel, dark bottom/right, noisy body."""
    noisy(im, x0, y0, x1, y1, [G[3], G[4], G[4], G[5]], seed)
    for x in range(x0, x1 + 1):
        px(im, x, y0, G[7] if x % 5 else G[6]); px(im, x, y1, G[1])
    for y in range(y0, y1 + 1):
        px(im, x0, y, G[6]); px(im, x1, y, G[2])
    px(im, x0, y0, G[8]); px(im, x1, y1, G[0])


def rivet(im, x, y):
    px(im, x, y, G[8]); px(im, x + 1, y, G[6]); px(im, x, y + 1, G[6]); px(im, x + 1, y + 1, G[1])


def frame16(seed=1, inset=3):
    """Full 16x16 frame with dark recessed centre (returns image, centre is K)."""
    im = new()
    frame_band(im, 0, 0, 15, 15, seed)
    a, b = inset, 15 - inset
    rect(im, a, b, b, b, K[1])
    rect(im, a, a, b, b, K[1])
    for x in range(a - 1, b + 2):  # recess lip: dark top/left, light bottom/right
        px(im, x, a - 1, G[1]); px(im, x, b + 1, G[7])
    for y in range(a - 1, b + 2):
        px(im, a - 1, y, G[1]); px(im, b + 1, y, G[6])
    for (x, y) in ((1, 1), (13, 1), (1, 13), (13, 13)):
        rivet(im, x, y)
    return im


def glow_tex(t):
    a = TIERS[t]
    im = new(fill=a[2] + (255,))
    for y in range(16):
        for x in range(16):
            if (x + y) % 7 == 0: px(im, x, y, a[3])
            if (x * 3 + y) % 11 == 0: px(im, x, y, a[1])
    # 2x2 / 3x3 centre tuned for small tips sampled at 7..9 / 6..10
    rect(im, 6, 6, 9, 9, a[2]); px(im, 7, 7, a[3]); px(im, 6, 6, a[3]); px(im, 8, 8, a[1]); px(im, 9, 9, a[1])
    return im


def cable_tex():
    # SFM's own cable texture (extract it from the SFM jar to SFM; only needed for previews)
    path = SFM + 'cable.png'
    return frame0(Image.open(path)) if os.path.exists(path) else new(fill=C[2] + (255,))


# ---------------------------------------------------------------- Design A: mast on a framed base
def A_textures(t):
    a = TIERS[t]
    side = new()
    frame_band(side, 2, 10, 13, 15, seed=3)
    rect(side, 4, 11, 11, 14, K[0])  # window
    for x in range(4, 12):
        px(side, x, 10, G[7])
    px(side, 3, 11, G[8]); px(side, 12, 11, G[6]); px(side, 3, 14, G[2]); px(side, 12, 14, G[1])
    for i, h in enumerate((1, 2, 3, 4)):  # signal bars, 1px wide with gaps
        x = 4 + i * 2 + 1
        for y in range(15 - h, 15):
            px(side, x, y, a[3] if y == 15 - h else a[2])
    rect(side, 4, 14, 11, 14, K[1])
    for i, h in enumerate((1, 2, 3, 4)):
        x = 4 + i * 2 + 1
        for y in range(14 - h, 14):
            if y >= 11:
                px(side, x, y, a[3] if y == max(11, 14 - h) else a[2])
    top = new()
    frame_band(top, 2, 2, 13, 13, seed=5)
    rect(top, 5, 5, 10, 10, C[1])  # cable socket around the mast
    for x in range(5, 11):
        px(top, x, 4, G[1]); px(top, x, 5, C[4]); px(top, x, 10, C[0]); px(top, x, 11, G[6])
    for y in range(4, 12):
        px(top, 4, y, G[1]); px(top, 11, y, G[6])
    for (x, y) in ((3, 3), (11, 3), (3, 11), (11, 11)):
        rivet(top, x, y)
    bot = new()
    frame_band(bot, 2, 2, 13, 13, seed=9)
    rect(bot, 5, 5, 10, 10, G[2])
    return {'base_side': side, 'base_top': top, 'base_bot': bot,
            'cable': cable_tex(), 'glow': glow_tex(t), 'metal': metal_tex()}


def metal_tex():
    im = new()
    noisy(im, 0, 0, 15, 15, [G[5], G[6], G[6], G[7]], 11)
    for x in range(16):
        px(im, x, 0, G[8])
    return im


def box(f, t, tex, faces=('up', 'down', 'north', 'south', 'east', 'west'), glow=False, uv=None):
    d = {}
    for k in faces:
        d[k] = {'texture': '#' + tex}
        if uv and k in uv:
            d[k]['uv'] = uv[k]
    return {'from': list(f), 'to': list(t), 'faces': d, 'glow': glow}


def A_model(t):
    els = [
        box((2, 0, 2), (14, 6, 14), 'base_side', faces=('north', 'south', 'east', 'west')),
        dict(box((2, 0, 2), (14, 6, 14), 'base_top', faces=('up',))),
        dict(box((2, 0, 2), (14, 6, 14), 'base_bot', faces=('down',))),
        box((6, 6, 6), (10, 8, 10), 'metal'),
        box((7, 8, 7), (9, 14, 9), 'cable'),
        box((7, 14, 7), (9, 16, 9), 'glow', glow=True),
    ]
    # merge the three base boxes into one element
    base = els[0]; base['faces'].update(els[1]['faces']); base['faces'].update(els[2]['faces'])
    els = [base] + els[3:]
    arms = [11] if t == 'basic' else [9, 12]
    for y in arms:
        span = 4 if y == arms[-1] and len(arms) > 1 else 3
        els.append(box((span, y, 7.5), (16 - span, y + 1, 8.5), 'metal'))
        els.append(box((7.5, y, span), (8.5, y + 1, 16 - span), 'metal'))
        for (x, z) in ((span - 1, 7.5), (16 - span, 7.5), (7.5, span - 1), (7.5, 16 - span)):
            els.append(box((x, y, z), (x + 1, y + 1, z + 1), 'glow', glow=True))
    if t == 'dimensional':
        # halo ring around the tip
        r0, r1, y = 4, 12, 13
        els += [box((r0, y, r0), (r1, y + 1, r0 + 1), 'glow', glow=True),
                box((r0, y, r1 - 1), (r1, y + 1, r1), 'glow', glow=True),
                box((r0, y, r0 + 1), (r0 + 1, y + 1, r1 - 1), 'glow', glow=True),
                box((r1 - 1, y, r0 + 1), (r1, y + 1, r1 - 1), 'glow', glow=True)]
    return els


# ---------------------------------------------------------------- Design B: relay cube with signal screen
def B_textures(t, frame=3):
    a = TIERS[t]
    side = frame16(seed=21, inset=3)
    ICON = ["..........",
            ".a......a.",
            "a..b..b..a",
            "a.b.cc.b.a",
            "a.b.cc.b.a",
            "a..b..b..a",
            ".a..mm..a.",
            "....mm....",
            "...m..m...",
            "..m....m.."]
    for j, row in enumerate(ICON):
        for i, ch in enumerate(row):
            x, y = 3 + i, 3 + j
            if ch == 'c': px(side, x, y, a[3])
            elif ch == 'm': px(side, x, y, G[5] if ch == 'm' and j < 8 else G[3])
            elif ch == 'b': px(side, x, y, a[2] if frame >= 1 else a[0])
            elif ch == 'a': px(side, x, y, a[2] if frame >= 2 else a[0])
    top = frame16(seed=23, inset=3)
    # emitter grid: concentric squares
    rect(top, 5, 5, 10, 10, C[2])
    for x in range(5, 11):
        px(top, x, 5, C[4]); px(top, x, 10, C[0])
    for y in range(5, 11):
        px(top, 5, y, C[4]); px(top, 10, y, C[0])
    rect(top, 7, 7, 8, 8, a[2]); px(top, 7, 7, a[3])
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        px(top, x, y, a[1])
    return {'side': side, 'top': top, 'bot': frame16(seed=25, inset=3)}


def B_model(t):
    return [{'from': [0, 0, 0], 'to': [16, 16, 16], 'glow': False, 'faces': {
        'up': {'texture': '#top'}, 'down': {'texture': '#bot'},
        'north': {'texture': '#side'}, 'south': {'texture': '#side'},
        'east': {'texture': '#side'}, 'west': {'texture': '#side'}}}]


# ---------------------------------------------------------------- Design C: dish on a pedestal
def C_textures(t):
    a = TIERS[t]
    side = new()
    frame_band(side, 0, 12, 15, 15, seed=31)
    rect(side, 4, 13, 11, 14, K[1])
    n = {'basic': 1, 'advanced': 2, 'dimensional': 3}[t]
    for i in range(3):
        x = 5 + i * 2
        px(side, x, 13, a[3] if i < n else a[0]); px(side, x + 1, 13, a[2] if i < n else a[0])
        px(side, x, 14, a[2] if i < n else a[0]); px(side, x + 1, 14, a[1] if i < n else a[0])
    top = frame16(seed=33, inset=4)
    rect(top, 5, 5, 10, 10, C[1])
    for x in range(5, 11):
        px(top, x, 5, C[4]); px(top, x, 10, C[0])
    dish = new()
    noisy(dish, 0, 0, 15, 15, [G[6], G[7], G[7], G[8]], 35)
    for i in range(0, 16, 4):
        for j in range(16):
            px(dish, i, j, G[5]); px(dish, j, i, G[5])
    under = new()
    noisy(under, 0, 0, 15, 15, [G[2], G[3], G[3]], 37)
    return {'base_side': side, 'base_top': top, 'base_bot': frame16(seed=39, inset=3), 'cable': cable_tex(),
            'dish': dish, 'under': under, 'glow': glow_tex(t), 'metal': metal_tex()}


def ring(y0, y1, o, i, tex):
    """Square ring: outer [o,16-o], hole [i,16-i]."""
    O1 = 16 - o; I1 = 16 - i
    f = dict(up='dish', down='under', north='under', south='under', east='under', west='under')
    def bx(a, b):
        e = {'from': list(a), 'to': list(b), 'glow': False, 'faces': {k: {'texture': '#' + v} for k, v in f.items()}}
        return e
    return [bx((o, y0, o), (O1, y1, i)), bx((o, y0, I1), (O1, y1, O1)),
            bx((o, y0, i), (i, y1, I1)), bx((I1, y0, i), (O1, y1, I1))]


def C_model(t, tilt=-22.5):
    base = {'from': [1, 0, 1], 'to': [15, 4, 15], 'glow': False, 'faces': {
        'up': {'texture': '#base_top'}, 'down': {'texture': '#base_bot'},
        **{k: {'texture': '#base_side'} for k in ('north', 'south', 'east', 'west')}}}
    els = [base, box((6, 4, 6), (10, 8, 10), 'cable')]
    rot = {'origin': [8, 9, 8], 'axis': 'x', 'angle': tilt}
    dishf = {'up': {'texture': '#dish'}, **{k: {'texture': '#under'} for k in ('down', 'north', 'south', 'east', 'west')}}
    dish = [{'from': [5, 9, 5], 'to': [11, 10, 11], 'glow': False, 'faces': dishf},
            box((6, 8, 6), (10, 9, 10), 'metal')]
    dish += ring(10, 11, 3, 5, 'dish')
    dish += ring(11, 12, 1, 3, 'dish')
    dish.append(box((7.5, 10, 7.5), (8.5, 15, 8.5), 'metal'))
    tip = ((7, 15, 7), (9, 17, 9)) if t != 'dimensional' else ((6.5, 14.5, 6.5), (9.5, 17.5, 9.5))
    dish.append(box(*tip, 'glow', glow=True))
    for e in dish:
        e['rotation'] = rot
    els += dish
    return els


DESIGNS = {'A': (A_textures, A_model), 'B': (B_textures, B_model), 'C': (C_textures, C_model)}


def model_for(d, t):
    tf, mf = DESIGNS[d]
    return {'textures': tf(t), 'elements': mf(t)}


def sfm_blocks():
    tx = {k: frame0(Image.open(SFM + k + '.png')) for k in ['manager_top', 'manager_side', 'manager_bot', 'cable']}
    return cube(tx, '#manager_top', '#manager_bot', '#manager_side'), cube(tx, '#cable', '#cable', '#cable')


def label(im, text):
    out = Image.new('RGBA', (im.width, im.height + 26), (52, 52, 58, 255))
    out.paste(im, (0, 0))
    ImageDraw.Draw(out).text((10, im.height + 6), text, fill=(235, 235, 235, 255))
    return out


def hstack(ims, gap=8, bg=(40, 40, 46, 255)):
    H = max(i.height for i in ims)
    W = sum(i.width for i in ims) + gap * (len(ims) + 1)
    s = Image.new('RGBA', (W, H + 2 * gap), bg)
    x = gap
    for i in ims:
        s.paste(i, (x, gap + (H - i.height))); x += i.width + gap
    return s


def vstack(ims, gap=8, bg=(40, 40, 46, 255)):
    W = max(i.width for i in ims)
    H = sum(i.height for i in ims) + gap * (len(ims) + 1)
    s = Image.new('RGBA', (W + 2 * gap, H), bg)
    y = gap
    for i in ims:
        s.paste(i, (gap, y)); y += i.height + gap
    return s


if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    which = sys.argv[1] if len(sys.argv) > 1 else 'all'
    mgr, cab = sfm_blocks()
    rows = []
    for d in 'ABC':
        cells = [label(render_scene([((0, 0, 0), model_for(d, t))], scale=16), f'{d} {t}') for t in TIERS]
        rows.append(hstack(cells))
    vstack(rows).save(f'{OUT}/grid.png')
    ctx = []
    for d in 'ABC':
        scene = [((0, 0, 0), mgr), ((1, 0, 0), cab), ((2, 0, 0), cab), ((2, 1, 0), model_for(d, 'advanced')),
                 ((0, 1, 0), model_for(d, 'basic'))]
        ctx.append(label(render_scene(scene, scale=9), f'{d} in world'))
    hstack(ctx).save(f'{OUT}/context.png')
