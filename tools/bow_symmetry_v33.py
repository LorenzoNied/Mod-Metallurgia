"""Canonical upper body, reflected geometry and shared UVs below the nock."""
import copy


def mirror_parts(w,start,axis=1,plane=8):
    result=[]
    for source in w.meshes[start:]:
        p=copy.deepcopy(source)
        p['name']+='_mirrored' if axis==1 else '_mirrored_z'
        low,high=p['from'][axis],p['to'][axis]
        p['from'][axis],p['to'][axis]=2*plane-high,2*plane-low
        for f in p['surfaces']:
            f['vertices']=[list(v) for v in reversed(f['vertices'])]
            for v in f['vertices']:v[axis]=2*plane-v[axis]
            if 'uv_local' in f:f['uv_local'].reverse()
        if 'curve_centers' in p:
            p['curve_centers']=[list(v) for v in p['curve_centers']]
            for v in p['curve_centers']:v[axis]=2*plane-v[axis]
            p['curve_rings']=[[list(v) for v in ring] for ring in p['curve_rings']]
            for ring in p['curve_rings']:
                for v in ring:v[axis]=2*plane-v[axis]
        if axis==2 and 'bow_lateral_source' in p:p['bow_lateral_source']=False
        if 'voxel3d_cells' in p:
            n=round(2*plane/p['voxel3d_grid']);cells=[]
            for cell in p['voxel3d_cells']:
                q=list(cell);q[axis]=n-q[axis]-1;cells.append(tuple(q))
            p['voxel3d_cells']=cells
        if 'voxel_cells' in p and axis==1:
            assert 'author_transform' not in p,p['name']
            n=round(16/p['voxel_grid'])
            p['voxel_cells']=[(x,n-y-1) for x,y in p['voxel_cells']]
        if 'limb_signs' in p:p['limb_signs'][0 if axis==1 else 1]*=-1
        for key in ('tip','nock'):
            if key in p:p[key][axis]=2*plane-p[key][axis]
        result.append(p)
    w.meshes.extend(result)
    return result


def finish_model(model):
    """Reflect upper faces with the same UVs, including fittings across Y=8.

    Clipping center fittings avoids separate atlas painting on the two halves.
    The arrow remains a single rigid projectile and is excluded from reflection.
    """
    body=[];arrow=[]
    for face in model['mesh_faces']:
        if face.pop('_bow_arrow',False):
            arrow.append(face);continue
        poly=list(zip(face['vertices'],face['uv']))
        clipped=[]
        for (a,u),(b,v) in zip(poly,poly[1:]+poly[:1]):
            ina=a[1]>=8;inb=b[1]>=8
            if ina:clipped.append((list(a),list(u)))
            if ina!=inb:
                t=(8-a[1])/(b[1]-a[1])
                clipped.append(([round(A+t*(B-A),5) for A,B in zip(a,b)],
                                [round(A+t*(B-A),6) for A,B in zip(u,v)]))
        unique=[]
        for p in clipped:
            if not unique or p[0]!=unique[-1][0]:unique.append(p)
        if len(unique)>1 and unique[0][0]==unique[-1][0]:unique.pop()
        if len(unique)<3 or all(v[1]==8 for v,u in unique):continue
        polygons=[unique] if len(unique)<=4 else [[unique[0],unique[i],unique[i+1]] for i in range(1,len(unique)-1)]
        for poly in polygons:
            f={k:v for k,v in face.items() if k not in ('vertices','uv')}
            f.update(vertices=[v for v,u in poly],uv=[u for v,u in poly])
            lower=copy.deepcopy(f)
            lower['vertices']=[[x,round(16-y,5),z] for x,y,z in reversed(f['vertices'])]
            lower['uv']=list(reversed(f['uv']))
            body.extend((f,lower))
    model['mesh_faces']=body+arrow
    model['metallurgia:bow_body_faces']=len(body)
    model['metallurgia:bow_symmetry_plane']=8
