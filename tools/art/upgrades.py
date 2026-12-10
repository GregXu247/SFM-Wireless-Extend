"""Draw the two antenna-upgrade item textures (16x16) into src/main/resources.

Run: <venv with pillow>/bin/python -I tools/art/upgrades.py [preview.png]
"""
import os, sys
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'sfm_wireless_extend', 'textures', 'item')

CARD = [
    ".......KK.......",
    "......KabK......",
    "......KbcK......",
    "......KhdK......",
    "..KKKKKKKKKKKK..",
    "..KHHHHHHHHHhK..",
    "..KHmmSSSSmmdK..",
    "..KHmS####SmdK..",
    "..KHmS####SmdK..",
    "..KHmS####SmdK..",
    "..KHmS####SmdK..",
    "..KHmmSSSSmmdK..",
    "..KhddddddddDK..",
    "..KKKKKKKKKKKK..",
    "...KgK.KgK.KgK..",
    "...KKK.KKK.KKK..",
]
# Ender pearl (4x4 at x6..9, y7..10) and nether-star-like plus (6x6 at x5..10, y6..11; 'S' keeps the card).
PEARL = ["1321", "3W21", "2221", "1111"]
STAR = ["SS32SS", "S1WW1S", "32WW23", "23WW32", "S1WW1S", "SS23SS"]

BASE = {'K': (24, 20, 34), 'H': (193, 193, 193), 'h': (162, 162, 162), 'm': (127, 127, 127),
        'd': (100, 100, 100), 'D': (81, 81, 81), 'S': (14, 14, 20), 'g': (232, 192, 64),
        'W': (255, 255, 255)}
TIERS = {
    'advanced': [(8, 64, 56), (18, 140, 118), (46, 214, 176), (190, 255, 236)],
    'dimensional': [(96, 70, 150), (176, 150, 230), (236, 230, 255), (255, 255, 255)],
}


def draw(tier):
    rows = [list(r) for r in CARD]
    if tier == 'advanced':
        for j, r in enumerate(PEARL):
            rows[7 + j][6:10] = list(r)
    else:
        for j, r in enumerate(STAR):
            for i, ch in enumerate(r):
                if ch != 'S':
                    rows[6 + j][5 + i] = ch
    c = TIERS[tier]
    pal = dict(BASE, **{'1': c[1], '2': c[2], '3': c[3], 'a': c[3], 'b': c[2], 'c': c[1]})
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                im.putpixel((x, y), pal[ch] + (255,))
    return im


if __name__ == '__main__':
    ims = {t: draw(t) for t in TIERS}
    for t, im in ims.items():
        im.save(os.path.join(OUT, f'{t}_antenna_upgrade.png'))
    if len(sys.argv) > 1:
        sheet = Image.new('RGBA', (2 * 160 + 2 * 48 + 40, 170), (52, 52, 58, 255))
        x = 10
        for im in ims.values():
            sheet.alpha_composite(im.resize((144, 144), Image.NEAREST), (x, 12)); x += 160
        for im in ims.values():
            sheet.alpha_composite(im.resize((32, 32), Image.NEAREST), (x, 60)); x += 48
        sheet.save(sys.argv[1])
    print('upgrades written')
