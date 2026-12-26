#!/usr/bin/env python3
"""
percy_v4_full_gen.py — Gera o modelo PERCY v4 "Elétrico" (VOXELIZADO DO BLENDER).

Diferença do percy_v4_gen.py (v3.3.0, 29 caixas manuais): as caixas de geometria
vêm de scripts/spec_v4_solid.json — voxelização 0.25 un da malha avaliada do
percy3d_v4.blend (lâminas/asa com curvas reais, haste/pescoco/boss analíticos).
+ partes paramétricas finas (colar, anel do pomo, anel do pescoço, veias, pontas).

Saídas (regeneradas do zero, determinístico):
  - assets/chamado_do_mar/models/item/trident_percy.json
  - assets/chamado_do_mar/models/item/trident_percy_throwing.json
  - client render/PercyTridentModel.java (entity, camada glow separada)
  - assets/chamado_do_mar/textures/item/trident_percy.png (256²)

Layout UV (redimensionado p/ ~220 partes):
  - ITEM: grade de células 2x2 px (128 colunas), UV = pixel central de cada célula.
  - ENTITY: 1 "slot" por parte = retângulo fill_w x fill_h px; caixas finas
    (dim < 1 un) usam 2px de largura (todas as 6 faces UV caem nesses 2 px);
    caixas largas usam o layout box padrão. Slot (u,v) inteiros = texOffs.
Convenções herdadas do v3.3.0 (validadas in-game):
  - ITEM: 0..32 Y-up, centro 8, pomo ~0.4, ponta ~29.6.
  - ENTITY: origem no item y=18.4, ponta -Y. Rotação Java = -ângulo item (rad).
  - Glow: light_emission=15 (item) + GLOW_PARTS (camada emissiva no thrown).
"""
import json
import math
import os

import PIL.Image

ROOT = os.path.dirname(os.path.abspath(__file__))          # .../chamado-do-mar/scripts
RES = os.path.normpath(ROOT + "/../src/main/resources")
ITEMS = RES + "/assets/chamado_do_mar/models/item"
TEXDIR = RES + "/assets/chamado_do_mar/textures/item"
JAVA = os.path.normpath(
    ROOT + "/../src/client/java/com/paulo9z2/chamado_do_mar/client/render/PercyTridentModel.java"
)
SPEC = ROOT + "/spec_v4_solid.json"

COLORS = {
    "steel":  (0.38, 0.40, 0.45),   # aço forjado (lâminas)
    "dark":   (0.20, 0.21, 0.24),   # aço escuro (haste/guarda/boss)
    "bronze": (0.48, 0.35, 0.20),   # bronze (colar/anel do pomo)
    "energy": (0.10, 0.65, 1.00),   # ciano (energia)
}
TAG_COLOR = {"haste": "dark", "pescoco": "dark", "boss": "dark",
             "guarda": "dark", "colar": "bronze", "lamina": "steel", "nucleo": "energy"}
FACE_SHADE = {"up": 1.0, "down": 0.68, "north": 1.0, "south": 0.90, "east": 0.80, "west": 0.80}
FACES = ["up", "down", "north", "east", "south", "west"]
GUARD_Y = 18.4

# ---------------------------------------------------------------- carrega spec
spec = json.load(open(SPEC, encoding="utf-8"))

P = []  # partes: name, f, t, col, glow, rz, ry, origin

def add(name, f, t, col, glow=False, rz=0.0, ry=0.0, origin=None):
    P.append(dict(name=name, f=list(f), t=list(t), col=col,
                  glow=glow, rz=rz, ry=ry, origin=origin))

# ---- voxelizado (spec) ----
for tag, boxes in spec["metal"].items():
    col = TAG_COLOR[tag]
    for i, b in enumerate(boxes):
        add(f"{tag}_{i}", b[:3], b[3:], col)
for i, b in enumerate(spec["glow"]):
    add(f"nucleo_{i}", b[:3], b[3:], "energy", glow=True)

# ---------------------------------------------------------------- paramétricas
# (posições em espaço ITEM, mapeadas do V4 com scale/zmin do spec)
# ---- colar de bronze (toro R 0.48 r 0.11 @ z 11) : 4 braços ----
CY0, CY1 = 9.65, 10.05
CR = (8.32, 8.50)   # raio item do braço (0.32..0.50)
add("colar_px", (8.32, CY0, 7.92), (8.50, CY1, 8.08), "bronze")
add("colar_mx", (7.50, CY0, 7.92), (7.68, CY1, 8.08), "bronze")
add("colar_pz", (7.92, CY0, 8.32), (8.08, CY1, 8.50), "bronze")
add("colar_mz", (7.92, CY0, 7.50), (8.08, CY1, 7.68), "bronze")

# ---- anel do pomo (toro R 0.66 r 0.08 @ z 0.28) : 4 braços ----
PY0, PY1 = 0.55, 0.95
add("pommel_ring_px", (8.44, PY0, 7.86), (8.68, PY1, 8.14), "bronze")
add("pommel_ring_mx", (7.32, PY0, 7.86), (7.56, PY1, 8.14), "bronze")
add("pommel_ring_pz", (7.86, PY0, 8.44), (8.14, PY1, 8.68), "bronze")
add("pommel_ring_mz", (7.86, PY0, 7.32), (8.14, PY1, 7.56), "bronze")

# ---- anel de energia do pescoço (toro R 0.80 r 0.07 @ z 22.2) : 8 links ----
NY0, NY1 = 19.13, 19.53
NRR = 0.68   # raio item
for i in range(8):
    a = math.radians(45.0 * i)
    cx = 8.0 + NRR * math.cos(a)
    cz = 8.0 + NRR * math.sin(a)
    add(f"neckring_{i}", (cx - 0.28, NY0, cz - 0.28), (cx + 0.28, NY1, cz + 0.28),
        "energy", glow=True)

# ---- veias de energia (nas lâminas, como no V4) ----
add("vein_c", (7.92, 19.30, 7.80), (8.08, 27.30, 7.94), "energy", glow=True)
OL = (7.41, 19.16, 7.87)
OR = (8.59, 19.16, 7.87)
add("vein_l", (7.33, 19.20, 7.80), (7.49, 25.60, 7.94), "energy", glow=True, rz=14.0, origin=OL)
add("vein_r", (8.51, 19.20, 7.80), (8.67, 25.60, 7.94), "energy", glow=True, rz=-14.0, origin=OR)

# ---- pontas-glow (esferas de energia nas pontas) ----
add("tip_c", (7.70, 28.90, 7.70), (8.30, 29.50, 8.30), "energy", glow=True)
add("tip_l", (5.47, 25.90, 7.70), (6.07, 26.50, 8.30), "energy", glow=True)
add("tip_r", (9.93, 25.90, 7.70), (10.53, 26.50, 8.30), "energy", glow=True)

names = [p["name"] for p in P]
assert len(names) == len(set(names)), "nome de parte duplicado!"
GLOW = [p["name"] for p in P if p["glow"]]

# ---------------------------------------------------------------- layout UV
# ITEM: células 2x2 px, 128 colunas, a partir de y=2. 6 células por parte.
# ENTITY: a partir de y=ITEM_END. Slot por parte; caixas finas usam 2 px de
# largura (as 6 faces UV caem nesses 2 px), caixas largas o layout box padrão.
ITEM_COLS = 128
ITEM_CELL = 2
ITEM_END = 2 + (len(P) * 6 + ITEM_COLS - 1) // ITEM_COLS * ITEM_CELL + 2  # fim da área item

def item_cell(i, k):
    idx = i * 6 + k
    c = idx % ITEM_COLS
    r = idx // ITEM_COLS
    return (2 + c * ITEM_CELL, 2 + r * ITEM_CELL)   # canto da célula 2x2

def strip_size(p):
    w = p["t"][0] - p["f"][0]
    h = p["t"][1] - p["f"][1]
    d = p["t"][2] - p["f"][2]
    fw = max(2, int(round(2 * w + 4 * d)) + 1)
    fh = max(1, int(round(max(h, d))))
    return fw, fh

def pack_slots():
    # shelf packing por altura decrescente
    order = sorted(range(len(P)), key=lambda i: -strip_size(P[i])[1])
    slots = {}
    u = v = ITEM_END
    shelf_h = 0
    for i in order:
        fw, fh = strip_size(P[i])
        if u + fw + 2 > 254:
            u = 2
            v += shelf_h + 1
            shelf_h = 0
        assert v + fh + 1 <= 254, f"área entity estourou (parte {P[i]['name']})"
        slots[i] = (u, v)
        u += fw + 2
        shelf_h = max(shelf_h, fh)
    return slots

SLOTS = pack_slots()

# ---------------------------------------------------------------- item JSON
def build_item_json(display):
    elements = []
    for i, p in enumerate(P):
        f, t = p["f"], p["t"]
        el = {"name": p["name"], "from": list(f), "to": list(t), "faces": {}}
        for k, face in enumerate(FACES):
            u0, v0 = item_cell(i, k)
            d = {"uv": [u0 + 0.5, v0 + 0.5, u0 + 1.5, v0 + 1.5], "texture": "#trident"}
            if p["glow"]:
                d["light_emission"] = 15
            el["faces"][face] = d
        if p["rz"] or p["ry"]:
            el["rotation"] = {
                "origin": list(p["origin"]),
                "axis": "z" if p["rz"] else "y",
                "angle": p["rz"] if p["rz"] else p["ry"],
            }
        elements.append(el)
    return {
        "texture_size": [256, 256],
        "textures": {"trident": "chamado_do_mar:textures/item/trident_percy.png"},
        "elements": elements,
        "display": display,
    }

# ---------------------------------------------------------------- textura 256²
def shade(col, face):
    s = FACE_SHADE[face]
    return tuple(int(round(c * s * 255)) for c in COLORS[col])

def draw_texture():
    img = PIL.Image.new("RGB", (256, 256), (16, 18, 22))
    px = img.load()

    def fill_rect(u0, v0, w, h, rgb):
        for y in range(int(round(v0)), int(round(v0 + h))):
            for x in range(int(round(u0)), int(round(u0 + w))):
                if 0 <= x < 256 and 0 <= y < 256:
                    px[x, y] = rgb

    for i, p in enumerate(P):
        col = p["col"]
        # item: 6 células 2x2 (cor da face, UV = pixel central)
        for k, face in enumerate(FACES):
            u0, v0 = item_cell(i, k)
            fill_rect(u0, v0, ITEM_CELL, ITEM_CELL, shade(col, face))
        # entity: slot (fill_w x fill_h) com a cor "north" (faces finas
        # todas amostram esses 2 px; caixas largas idem — cor uniforme)
        u, v = SLOTS[i]
        fw, fh = strip_size(p)
        fill_rect(u, v, fw, fh, shade(col, "north"))

    img.save(TEXDIR + "/trident_percy.png")
    print(f"UV: item y 2..{ITEM_END} | entity y {ITEM_END}..254 | partes {len(P)}")

# ---------------------------------------------------------------- Java
def fnum(x):
    s = f"{x:.4f}".rstrip("0").rstrip(".")
    return s if s else "0"

def build_java():
    glow_str = ", ".join(f'"{n}"' for n in GLOW)
    L = []
    L.append("package com.paulo9z2.chamado_do_mar.client.render;")
    L.append("")
    L.append("import net.minecraft.client.model.Model;")
    L.append("import net.minecraft.client.model.geom.ModelLayerLocation;")
    L.append("import net.minecraft.client.model.geom.ModelPart;")
    L.append("import net.minecraft.client.model.geom.PartPose;")
    L.append("import net.minecraft.client.model.geom.builders.CubeListBuilder;")
    L.append("import net.minecraft.client.model.geom.builders.LayerDefinition;")
    L.append("import net.minecraft.client.model.geom.builders.MeshDefinition;")
    L.append("import net.minecraft.client.model.geom.builders.PartDefinition;")
    L.append("import net.minecraft.client.renderer.rendertype.RenderTypes;")
    L.append("import net.minecraft.resources.Identifier;")
    L.append("import net.minecraft.util.Unit;")
    L.append("")
    L.append("// Estilo PERCY v4 'Eletrico' — malha VOXELIZADA do percy3d_v4.blend (04/12/2026) —")
    L.append("// gerado por scripts/percy_v4_full_gen.py a partir de scripts/spec_v4_solid.json.")
    L.append("// NAO editar na mao: rode o voxelizador + o gerador.")
    L.append("// Espaco entity: origem no topo da guarda (item y=18.4), ponta -Y (LoyalTridentModel).")
    L.append("public class PercyTridentModel extends Model<Unit> {")
    L.append('   public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("chamado_do_mar", "textures/item/trident_percy.png");')
    L.append('   public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "percy_trident"), "main");')
    L.append('   public static final ModelLayerLocation GLOW_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "percy_trident_glow"), "main");')
    L.append("   // nucleo do pomo + anel do pescoco + veias + pontas = camada emissiva (glow) no thrown")
    L.append(f"   private static final java.util.Set<String> GLOW_PARTS = java.util.Set.of({glow_str});")
    L.append("")
    L.append("   public PercyTridentModel(ModelPart root) {")
    L.append("      super(root, RenderTypes::entitySolid);")
    L.append("   }")
    L.append("")
    L.append("   public static LayerDefinition createLayer() {")
    L.append("      return LayerDefinition.create(buildMesh(), 256, 256);")
    L.append("   }")
    L.append("")
    L.append("   public static LayerDefinition createGlowLayer() {")
    L.append("      MeshDefinition mesh = buildMesh();")
    L.append("      mesh.getRoot().retainPartsAndChildren(GLOW_PARTS);")
    L.append("      return LayerDefinition.create(mesh, 256, 256);")
    L.append("   }")
    L.append("")
    L.append("   private static MeshDefinition buildMesh() {")
    L.append("      MeshDefinition mesh = new MeshDefinition();")
    L.append("      PartDefinition root = mesh.getRoot();")
    for i, p in enumerate(P):
        f, t = p["f"], p["t"]
        w, h, d = t[0] - f[0], t[1] - f[1], t[2] - f[2]
        x0, y0, z0 = f[0] - 8.0, GUARD_Y - t[1], f[2] - 8.0
        u, v = SLOTS[i]
        cube = (f"CubeListBuilder.create().texOffs({int(u)}, {int(v)})"
                f".addBox({fnum(x0)}F, {fnum(y0)}F, {fnum(z0)}F, {fnum(w)}F, {fnum(h)}F, {fnum(d)}F)")
        if p["rz"] or p["ry"]:
            ox, oy, oz = p["origin"][0] - 8.0, GUARD_Y - p["origin"][1], p["origin"][2] - 8.0
            ang = math.radians(-(p["rz"] if p["rz"] else p["ry"]))
            pose = (f"PartPose.offsetAndRotation({fnum(ox)}F, {fnum(oy)}F, {fnum(oz)}F, "
                    f"0F, 0F, {ang:.4f}F)")
        else:
            pose = "PartPose.ZERO"
        L.append(f'      root.addOrReplaceChild("{p["name"]}", {cube}, {pose});')
    L.append("      return mesh;")
    L.append("   }")
    L.append("}")
    return "\n".join(L) + "\n"

# ---------------------------------------------------------------- main
def main():
    # display: reusar do arquivo atual (validado in-game)
    with open(ITEMS + "/trident_percy.json", encoding="utf-8") as fh:
        display = json.load(fh)["display"]

    os.makedirs(ITEMS, exist_ok=True)
    os.makedirs(TEXDIR, exist_ok=True)
    payload = json.dumps(build_item_json(display), indent=2, ensure_ascii=False)
    for fname in ("trident_percy.json", "trident_percy_throwing.json"):
        with open(ITEMS + "/" + fname, "w", encoding="utf-8") as fh:
            fh.write(payload + "\n")

    draw_texture()
    with open(JAVA, "w", encoding="utf-8") as fh:
        fh.write(build_java())

    print(f"partes: {len(P)} | glow: {len(GLOW)}")
    print("OK: trident_percy.json + throwing + PercyTridentModel.java + trident_percy.png")

if __name__ == "__main__":
    main()
