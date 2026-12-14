from pathlib import Path
import json
R=Path(__file__).resolve().parents[1];W=R/'work/gems_gui_v69';S=W/'stage'
"""Nearest-texel mesh preview with opaque depth and back-to-front transparent panes."""
import math
import numpy as np
from PIL import Image

def render(model,texture,size=(570,515),yaw=16,pitch=8):
    W,H=size;T=np.asarray(texture);quads=[(p['vertices'],p['uv']) for p in model['mesh_faces']]
    ay,ax=map(math.radians,(yaw,pitch));cy,sy,cx,sx=math.cos(ay),math.sin(ay),math.cos(ax),math.sin(ax)
    R=np.array([[cy,0,sy],[sx*sy,cx,-sx*cy],[-cx*sy,sx,cx*cy]])
    points=np.concatenate([np.asarray(v)@R.T for v,uv in quads]);lo,hi=points.min(axis=0),points.max(axis=0)
    scale=min((W-18)/(hi[0]-lo[0]),(H-18)/(hi[1]-lo[1]));center=(lo+hi)/2
    out=np.zeros((H,W,4),dtype=np.uint8);zbuf=np.full((H,W),np.inf);triangles=[]
    for vertices,uv in quads:
        v=np.asarray(vertices,dtype=float);normal=np.cross(v[1]-v[0],v[2]-v[0]);normal/=max(1e-8,np.linalg.norm(normal))
        light=.86+.14*abs(float(normal@np.array([-.4,.55,-.73])))
        v=v@R.T;v[:,0]=(v[:,0]-center[0])*scale+W/2;v[:,1]=H/2-(v[:,1]-center[1])*scale
        uv=np.asarray(uv)*texture.width/16
        for ids in (((0,1,2),(0,2,3)) if len(v)==4 else ((0,1,2),)):
            triangles.append((v[list(ids)],uv[list(ids)],light))
    for transparent in (False,True):
        ordered=sorted(triangles,key=lambda t:float(t[0][:,2].mean()),reverse=True) if transparent else triangles
        for tri,uv,light in ordered:
            x0=max(0,int(tri[:,0].min()));x1=min(W-1,int(math.ceil(tri[:,0].max())))
            y0=max(0,int(tri[:,1].min()));y1=min(H-1,int(math.ceil(tri[:,1].max())))
            if x1<x0 or y1<y0:continue
            xx,yy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
            a,b,c=tri;den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
            if abs(den)<1e-9:continue
            A=((b[1]-c[1])*(xx-c[0])+(c[0]-b[0])*(yy-c[1]))/den
            B=((c[1]-a[1])*(xx-c[0])+(a[0]-c[0])*(yy-c[1]))/den;C=1-A-B
            depth=A*a[2]+B*b[2]+C*c[2];zb=zbuf[y0:y1+1,x0:x1+1]
            mask=(A>=-1e-6)&(B>=-1e-6)&(C>=-1e-6)&(depth<zb-1e-6)
            uu=np.clip((A*uv[0,0]+B*uv[1,0]+C*uv[2,0]).astype(int),0,texture.width-1)
            vv=np.clip((A*uv[0,1]+B*uv[1,1]+C*uv[2,1]).astype(int),0,texture.height-1)
            rgba=T[vv,uu].copy();rgba[:,:,:3]=(rgba[:,:,:3]*light).astype(np.uint8)
            dst=out[y0:y1+1,x0:x1+1]
            if transparent:
                mask&=(rgba[:,:,3]>0)&(rgba[:,:,3]<250)
                if not mask.any():continue
                source=rgba[mask].astype(float)/255;target=dst[mask].astype(float)/255
                alpha=source[:,3:4]+target[:,3:4]*(1-source[:,3:4])
                rgb=(source[:,:3]*source[:,3:4]+target[:,:3]*target[:,3:4]*(1-source[:,3:4]))/np.maximum(alpha,1e-9)
                dst[mask]=(np.concatenate([rgb,alpha],axis=1)*255).astype(np.uint8)
            else:
                mask&=rgba[:,:,3]>=250;dst[mask]=rgba[mask];zb[mask]=depth[mask]
    return Image.fromarray(out)

def write(p,d):
 p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,indent=2)+'\n',encoding='utf8')
for mid in ('ruby','jade','sapphire','topaz'):
 a=R/'src/main/resources/assets/metallurgia';m=json.loads((a/f'models/item/gems_v63/{mid}.json').read_text());t=Image.open(a/f'textures/item/gems_v63/{mid}.png').convert('RGBA')
 png=S/f'src/main/resources/assets/metallurgia/textures/item/gems_gui_v69/{mid}.png';png.parent.mkdir(parents=True,exist_ok=True);render(m,t,size=(32,32),yaw=35,pitch=20).save(png)
 icon='metallurgia:item/gems_gui_v69/'+mid
 write(S/f'src/main/resources/assets/metallurgia/models/item/gems_gui_v69/{mid}.json',{'parent':'minecraft:item/generated','textures':{'layer0':icon}})
 write(S/f'src/generated/resources/assets/metallurgia/items/{mid}.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':'gui','model':{'type':'minecraft:model','model':icon}}],'fallback':{'type':'minecraft:model','model':'metallurgia:item/gems_v63/'+mid}}})
print('Four gem GUI icons exported to',S)
