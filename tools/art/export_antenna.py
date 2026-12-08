"""Export design A (mast tower) textures + block models into the mod resources.

Run: <venv>/bin/python -I tools/art/export_antenna.py  (needs numpy + pillow; SFM textures extracted at SFM path in designs.py)
"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from designs import A_textures, A_model, TIERS

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'sfm_wireless_extend')
TEX = os.path.join(ROOT, 'textures', 'block')
MOD = os.path.join(ROOT, 'models', 'block')
NS = 'sfm_wireless_extend:block/'

for t in TIERS:
    tx = A_textures(t)
    tx['base_side'].save(os.path.join(TEX, f'antenna_base_side_{t}.png'))
    tx['glow'].save(os.path.join(TEX, f'antenna_light_{t}.png'))
    if t == 'basic':
        tx['base_top'].save(os.path.join(TEX, 'antenna_base_top.png'))
        tx['base_bot'].save(os.path.join(TEX, 'antenna_base_bottom.png'))
        tx['metal'].save(os.path.join(TEX, 'antenna_metal.png'))
    elements = []
    for e in A_model(t):
        out = {'from': e['from'], 'to': e['to'], 'faces': {}}
        for k, f in e['faces'].items():
            face = {'texture': f['texture']}
            if e['from'][1] == 0 and k == 'down':
                face['cullface'] = 'down'
            out['faces'][k] = face
        if e.get('glow'):
            out['shade'] = False
            out['neoforge_data'] = {'block_light': 15, 'sky_light': 15, 'ambient_occlusion': False}
        elements.append(out)
    model = {
        'parent': 'minecraft:block/block',
        'textures': {
            'particle': NS + 'antenna_metal',
            'base_side': NS + f'antenna_base_side_{t}',
            'base_top': NS + 'antenna_base_top',
            'base_bot': NS + 'antenna_base_bottom',
            'metal': NS + 'antenna_metal',
            'glow': NS + f'antenna_light_{t}',
            'cable': 'sfm:block/cable',
        },
        'elements': elements,
    }
    with open(os.path.join(MOD, f'wireless_antenna_{t}.json'), 'w') as fh:
        json.dump(model, fh, indent=2)
        fh.write('\n')

# blockstate: tier x facing; facing = direction the mast points (like the end rod)
ROT = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180},
       'east': {'x': 90, 'y': 90}, 'west': {'x': 90, 'y': 270}}
variants = {}
for t in TIERS:
    for f, r in ROT.items():
        variants[f'facing={f},tier={t}'] = {'model': f'sfm_wireless_extend:block/wireless_antenna_{t}', **r}
with open(os.path.join(ROOT, 'blockstates', 'wireless_antenna.json'), 'w') as fh:
    json.dump({'variants': variants}, fh, indent=2)
    fh.write('\n')
print('exported')
