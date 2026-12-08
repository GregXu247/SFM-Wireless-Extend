import sys; sys.path.insert(0,'/tmp/antenna_art')
import numpy as np, copy
from designs import *
from render import render_scene, frame0
from PIL import Image
mgr, cab = sfm_blocks()
ft = frame0(Image.open(SFM+'fancy_cable.png'))
def fancy(dirs):
    els=[{'from':[4,4,4],'to':[12,12,12],'faces':{k:{'texture':'#f','uv':[8,0,16,8]} for k in ('up','down','north','south','east','west')}}]
    seg={'north':((5,5,0),(11,11,4)),'south':((5,5,12),(11,11,16)),'west':((0,5,5),(4,11,11)),'east':((12,5,5),(16,11,11)),'down':((5,0,5),(11,4,11)),'up':((5,12,5),(11,16,11))}
    for d in dirs:
        f,t=seg[d]; els.append({'from':list(f),'to':list(t),'faces':{k:{'texture':'#f','uv':[0,0,5,6]} for k in ('up','down','north','south','east','west')}})
    return {'textures':{'f':ft},'elements':els}
def rot_to(d):
    # rotation taking +Y to direction d
    c,s=0.0,1.0
    Rx=lambda a: np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]])
    Rz=lambda a: np.array([[np.cos(a),-np.sin(a),0],[np.sin(a),np.cos(a),0],[0,0,1]])
    return {'up':np.eye(3),'down':Rx(np.pi),'south':Rx(np.pi/2),'north':Rx(-np.pi/2),'east':Rz(-np.pi/2),'west':Rz(np.pi/2)}[d]
def A_small(t, w=12):
    m=model_for('A',t); m=copy.deepcopy(m)
    o=(16-w)/2
    m['elements'][0]['from']=[o,0,o]; m['elements'][0]['to']=[16-o,6,16-o]
    return m
def scenes(Am, tag):
    out=[]
    # 1 on top of fancy cable running E-W, with up arm
    out.append(label(render_scene([((0,0,0),fancy(['east','west','up'])),((1,0,0),fancy(['west','east'])),((-1,0,0),fancy(['east'])),((0,1,0),Am('basic'))],scale=9),f'{tag}: on fancy cable'))
    # 2 side-mounted on manager's south & east faces
    out.append(label(render_scene([((0,0,0),mgr),((0,0,1),Am('basic'),rot_to('south')),((1,0,0),Am('advanced'),rot_to('east'))],scale=9),f'{tag}: on manager sides'))
    # 3 side-mounted on fancy cable, hanging under
    out.append(label(render_scene([((0,1,0),fancy(['south','east','down'])),((0,1,1),fancy(['north'])),((1,1,0),Am('basic'),rot_to('east')),((0,0,0),Am('dimensional'),rot_to('down'))],scale=9),f'{tag}: fancy side / ceiling'))
    return hstack(out)
tiers=hstack([label(render_scene([((0,0,0),model_for('A',t))],scale=12),t) for t in TIERS])
rows=[tiers, scenes(lambda t: model_for('A',t),'base 12')]
vstack(rows).save('/tmp/antenna_art/out/placement.png')
