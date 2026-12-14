"""Map the straight 3D stock to Minecraft's diagonal crossbow sprite grip."""
import json,math
from pathlib import Path
import numpy as np
from bow_v29 import rotation
NATIVE=json.loads(Path(__file__).with_name('crossbow_native_v41.json').read_text())
GRIP=np.array([8,5,5],dtype=float)-8
# Centre of the native sprite's wrapped stock, measured in model coordinates.
NATIVE_GRIP=np.array([10,6,8],dtype=float)-8
ALIGN=rotation([0,0,45])

def actual(display,left=False):
    angles=list(display['rotation']);t=np.array(display['translation'],dtype=float)
    if left:angles[1]*=-1;angles[2]*=-1;t[0]*=-1
    return rotation(angles)@np.diag(display['scale']),t

def fit(display):
    for context,native in NATIVE.items():
        left=context.endswith('lefthand');r=list(native['rotation']);t=np.array(native['translation'],dtype=float)
        if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
        rn=rotation(r);matrix=rn@ALIGN;scale=native['scale']
        # The new grip occupies the very same transformed point as the native
        # wrapped stock; the forward axis matches its upper-left diagonal.
        target=t+rn@np.diag(scale)@NATIVE_GRIP
        translation=target-matrix@np.diag(scale)@GRIP
        angles=[math.degrees(math.atan2(-matrix[1,2],matrix[2,2])),math.degrees(math.asin(max(-1,min(1,matrix[0,2])))),math.degrees(math.atan2(-matrix[0,1],matrix[0,0]))]
        if left:angles[1]*=-1;angles[2]*=-1;translation[0]*=-1
        display[context]=dict(rotation=[round(v,6) for v in angles],translation=[round(float(v),6) for v in translation],scale=list(scale))
