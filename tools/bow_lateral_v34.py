"""One canonical quadrant for the four exactly matching X-bow arms."""
import copy


def reflect(face,axis,plane):
    f=copy.deepcopy(face)
    f['vertices']=[list(v) for v in reversed(f['vertices'])]
    for v in f['vertices']:v[axis]=round(2*plane-v[axis],5)
    f['uv']=list(reversed(f['uv']))
    return f


def finish_fourfold(model):
    n=model['metallurgia:bow_body_faces'];arrow=model['mesh_faces'][n:];body=[]
    for face in model['mesh_faces'][:n:2]:
        if face.get('_bow_lateral_source') is False:continue
        poly=list(zip(face['vertices'],face['uv']));clipped=[]
        for (a,u),(b,v) in zip(poly,poly[1:]+poly[:1]):
            ina=a[2]>=4;inb=b[2]>=4
            if ina:clipped.append((list(a),list(u)))
            if ina!=inb:
                t=(4-a[2])/(b[2]-a[2])
                clipped.append(([round(A+t*(B-A),5) for A,B in zip(a,b)],
                                [round(A+t*(B-A),6) for A,B in zip(u,v)]))
        unique=[]
        for p in clipped:
            if not unique or p[0]!=unique[-1][0]:unique.append(p)
        if len(unique)>1 and unique[0][0]==unique[-1][0]:unique.pop()
        if len(unique)<3 or all(v[2]==4 for v,u in unique):continue
        polygons=[unique] if len(unique)<=4 else [[unique[0],unique[i],unique[i+1]] for i in range(1,len(unique)-1)]
        for poly in polygons:
            f={k:v for k,v in face.items() if k not in ('vertices','uv','_bow_lateral_source')}
            f.update(vertices=[v for v,u in poly],uv=[u for v,u in poly])
            opposite=reflect(f,2,4)
            body.extend((f,reflect(f,1,8),opposite,reflect(opposite,1,8)))
    model['mesh_faces']=body+arrow
    model['metallurgia:bow_body_faces']=len(body)
    model['metallurgia:bow_lateral_symmetry_plane']=4
