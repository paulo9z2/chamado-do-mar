# percy_v4_voxelize.py — RODAR COM: blender --background --python este_script
# Voxeliza o modelo V4 "Eletrico" (percy3d_v4.blend) em grade 0.25 un do espaco
# ITEM (0..32, Y-up, centro x/z=8).
#
# Classificacao hybrida:
#  - primitivos (haste, pescoco, boss, colar, nucleo do pomo): ANALITICA
#    (cone/esfera/toro — os quads do cone tem 20 un de altura, centro de face
#    nao cobre a extremidade)
#  - curvas avaliadas (3 laminas + 2 asas da guarda): KDTree nos centros das
#    faces + teste de sinal da normal, com gate de distancia (faces da malha de
#    curva sao pequenas, o teste local funciona)
# Preenche o interior da fita (ribbon) = lamina solida, como no render.
# Finos (< 0.25) ficam parametricos no gerador: aneis, GlowPescoco, veias,
# arcos, pontas-glow.
# Saida: scripts/spec_v4_solid.json  { "metal": [box...], "glow": [box...] }
# box = [x0,y0,z0,x1,y1,z1] em unidades do espaco item. NAO salva o .blend.
import bpy
import json
import math
import os
from mathutils import Vector
from mathutils.kdtree import KDTree

BLEND = "C:/Users/9z2.pj/Desktop/Percy-3D/04-eletrico/percy3d_v4.blend"
OUT = "C:/Users/9z2.pj/Downloads/trident mod/chamado-do-mar/scripts/spec_v4_solid.json"

# curvas que vao p/ KDTree (o resto e analitico)
CURVES = {"PontaCentral", "PontaEsquerda", "PontaDireita", "GuardaDir", "GuardaEsq"}
CELL = 0.25

bpy.ops.wm.open_mainfile(filepath=BLEND)
deps = bpy.context.evaluated_depsgraph_get()

def get_world_faces(o):
    if o.type == 'MESH':
        me = o.data
    else:
        me = o.evaluated_get(deps).to_mesh()
    m = o.matrix_world
    m3 = m.to_3x3()
    pts, nrm = [], []
    for f in me.polygons:
        pts.append(m @ f.center)
        nrm.append((m3 @ f.normal).normalized())
    if o.type != 'MESH':
        o.evaluated_get(deps).to_mesh_clear()
    return pts, nrm

def kd(pts):
    t = KDTree(len(pts))
    for i, p in enumerate(pts):
        t.insert(p, i)
    t.balance()
    return t

# ---------- KDTree das curvas (laminas + asas) ----------
curve_objs = [o for o in bpy.context.scene.objects
              if o.type in ('MESH', 'CURVE') and o.name in CURVES]
assert len(curve_objs) == 5, "faltando curvas: " + str(CURVES - {o.name for o in curve_objs})
curve_trees = []
curve_pts = []
for o in curve_objs:
    pts, nrm = get_world_faces(o)
    assert pts, "malha vazia: " + o.name
    tag = "guarda" if o.name.startswith("Guarda") else "lamina"
    curve_trees.append((kd(pts), nrm, tag))
    curve_pts.extend(pts)

# ---------- classificacao analitica dos primitivos ----------
# (parametros exatos do percy3d_v4.py — mundo: z = eixo do tridente)
ZSHAFT_LO, ZSHAFT_HI = 0.5, 20.6     # Haste: cone r 0.42 -> 0.35
ZNECK_LO, ZNECK_HI = 20.6, 22.8      # Pescoco: cone r 0.38 -> 1.10
BOSS_Z, BOSS_R = 22.5, 0.46          # Boss: esfera
COLAR_Z, COLAR_R, COLAR_T = 11.0, 0.48, 0.11   # ColarMeio: toro
CORE_Z, CORE_R = 0.28, 0.48          # PomoNucleo: esfera (glow)

def metal_analitic(pt):
    z = pt.z
    r2 = pt.x * pt.x + pt.y * pt.y
    if ZSHAFT_LO <= z <= ZSHAFT_HI:
        r = 0.42 + (0.35 - 0.42) * (z - ZSHAFT_LO) / (ZSHAFT_HI - ZSHAFT_LO)
        if math.sqrt(r2) <= r:
            return "haste"
    if ZNECK_LO <= z <= ZNECK_HI:
        r = 0.38 + (1.10 - 0.38) * (z - ZNECK_LO) / (ZNECK_HI - ZNECK_LO)
        if math.sqrt(r2) <= r:
            return "pescoco"
    if (pt.z - BOSS_Z) ** 2 + r2 <= BOSS_R ** 2:
        return "boss"
    rr = math.sqrt(r2)
    if (rr - COLAR_R) ** 2 + (z - COLAR_Z) ** 2 <= COLAR_T ** 2:
        return "colar"
    return None

def metal_curves(pt):
    gate = 0.45 * (1.0 / SCALE)  # item 0.45 un em un mundo
    for kt, nrm, tag in curve_trees:
        co, idx, dist = kt.find(pt)
        if co is None or dist > gate:
            continue
        if (pt - co).dot(nrm[idx]) < 0.0:
            return tag
    return None

def in_metal(pt):
    return metal_analitic(pt) or metal_curves(pt)

def in_glow(pt):
    return (pt.z - CORE_Z) ** 2 + pt.x * pt.x + pt.y * pt.y <= CORE_R ** 2

# ---------- escala p/ espaco item ----------
# z: do fundo do pomo (-0.20) ate a ponta da lamina central (max z das curvas)
zmin = min(CORE_Z - CORE_R, min(p.z for p in curve_pts))
zmax = max(max(p.z for p in curve_pts), BOSS_Z + BOSS_R)
H = zmax - zmin
SCALE = 29.2 / H   # item y 0.4..29.6
INV = 1.0 / SCALE

def to_item(pt):
    return Vector((8.0 + pt.x * SCALE, 0.4 + (pt.z - zmin) * SCALE,
                   8.0 + pt.y * SCALE))

def to_world(c_item):
    return Vector(((c_item.x - 8.0) * INV,
                   (c_item.z - 8.0) * INV,
                   (c_item.y - 0.4) * INV + zmin))

# ---------- grade ----------
# alcance x/z: das curvas (asas ±2.77) + margem
xs = [p.x for p in curve_pts]; ys = [p.y for p in curve_pts]
pad = 0.2
wx0, wx1 = min(xs) - pad, max(xs) + pad
wy0, wy1 = min(ys) - pad, max(ys) + pad
wx0, wx1 = min(wx0, -0.6), max(wx1, 0.6)   # haste/colar
wy0, wy1 = min(wy0, -0.6), max(wy1, 0.6)
i0 = to_item(Vector((wx0, wy0, zmin)))
i1 = to_item(Vector((wx1, wy1, zmax)))

def grid_range(a, b):
    return int(math.floor(a / CELL)), int(math.ceil(b / CELL))

gx0, gx1 = grid_range(i0.x, i1.x)
gy0, gy1 = grid_range(i0.y, i1.y)
gz0, gz1 = grid_range(i0.z, i1.z)

def voxel_boxes(classify):
    # classify(pt) -> tag ou None; RLE separada por tag (cores no gerador)
    occs = {}
    for gx in range(gx0, gx1 + 1):
        for gy in range(gy0, gy1 + 1):
            for gz in range(gz0, gz1 + 1):
                c = Vector(((gx + 0.5) * CELL, (gy + 0.5) * CELL, (gz + 0.5) * CELL))
                tag = classify(to_world(c))
                if tag:
                    occs.setdefault(tag, set()).add((gx, gy, gz))
    for tag in occs:
        print("OCC", tag, len(occs[tag]), "celulas")

    def rle(occ):
        by_col = {}
        for (gx, gy, gz) in occ:
            by_col.setdefault((gx, gz), []).append(gy)
        boxes = []  # (gx0,gx1,gy0,gy1,gz0,gz1)
        for (gx, gz), ysv in by_col.items():
            ysv.sort()
            run = [ysv[0], ysv[0]]
            for y in ysv[1:]:
                if y == run[1] + 1:
                    run[1] = y
                else:
                    boxes.append((gx, gx, run[0], run[1], gz, gz))
                    run = [y, y]
            boxes.append((gx, gx, run[0], run[1], gz, gz))
        return boxes

    def merge_pass(bs, axis):
        best = {}
        for b in bs:
            key = tuple(b[i] for i in range(6) if i not in (axis, axis + 1))
            best.setdefault(key, []).append(b)
        out = []
        for _key, grp in best.items():
            grp.sort(key=lambda b: b[axis])
            cur = list(grp[0])
            for b in grp[1:]:
                if b[axis] == cur[axis + 1]:
                    cur[axis + 1] = b[axis + 1]
                else:
                    out.append(tuple(cur))
                    cur = list(b)
            out.append(tuple(cur))
        return out

    result = {}
    for tag, occ in occs.items():
        boxes = rle(occ)
        boxes = merge_pass(boxes, 0)  # x
        boxes = merge_pass(boxes, 2)  # y
        boxes = merge_pass(boxes, 4)  # z
        boxes = [b for b in boxes
                 if (b[1] - b[0] + 1) * (b[3] - b[2] + 1) * (b[5] - b[4] + 1) >= 2]
        result[tag] = [[a * CELL, c * CELL, e * CELL,
                        (b + 1) * CELL, (d + 1) * CELL, (f + 1) * CELL]
                       for (a, b, c, d, e, f) in boxes]
    return result

metal_tags = voxel_boxes(in_metal)
glow_tags = voxel_boxes(lambda pt: "nucleo" if in_glow(pt) else None)
glow_boxes = glow_tags.get("nucleo", [])

def inter_vol(a, b):
    v = 1.0
    for i in range(3):
        v *= max(0.0, min(a[i + 3], b[i + 3]) - max(a[i], b[i]))
    return v

def box_vol(a):
    return (a[3] - a[0]) * (a[4] - a[1]) * (a[5] - a[2])

# glow tem prioridade SOMENTE se cobre > 50% da caixa de metal
# (toque parcial, ex: coluna da haste encostando no pomo, NAO descarta)
for tag in list(metal_tags.keys()):
    metal_tags[tag] = [m for m in metal_tags[tag]
                       if not any(inter_vol(m, g) / box_vol(m) > 0.5 for g in glow_boxes)]

spec = {"cell": CELL, "scale": SCALE,
        "zmin": zmin, "zmax": zmax,
        "metal": metal_tags, "glow": glow_boxes}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w", encoding="utf-8") as fh:
    json.dump(spec, fh, indent=1)

total = sum(len(v) for v in metal_tags.values())
print("SCALE", round(SCALE, 4), "| zmin", round(zmin, 2), "| zmax", round(zmax, 2))
print("BOXES metal:", total, {t: len(v) for t, v in sorted(metal_tags.items())},
      "| glow:", len(glow_boxes))
allm = [b for v in metal_tags.values() for b in v]
print("bbox item:", [round(v, 2) for v in i0], "->", [round(v, 2) for v in i1])
print("max y metal:", round(max(b[4] for b in allm), 2))
print("min x metal:", round(min(b[0] for b in allm), 2),
      "| max x:", round(max(b[3] for b in allm), 2))
print("SAMPLE haste:", [[round(v, 2) for v in b] for b in metal_tags.get("haste", [])[:2]])
print("SAMPLE glow:", [[round(v, 2) for v in b] for b in glow_boxes[:3]])
print("VOX_OK")
