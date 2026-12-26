#!/usr/bin/env python3
"""
percy_v4_gen.py — Gera o modelo PERCY v4 "Elétrico" pro mod Chamado do Mar.

Vencedor do torneio Blender 3D (5 variants, 03/12/2026 — Desktop\\Percy-3D\\04-eletrico).
Saídas (todas regeneradas do zero, determinístico):
  - assets/chamado_do_mar/models/item/trident_percy.json        (in-hand)
  - assets/chamado_do_mar/models/item/trident_percy_throwing.json (idêntico — verificado 03/12)
  - client render/PercyTridentModel.java                        (entity, espelhado)
  - assets/chamado_do_mar/textures/item/trident_percy.png       (256², regiões p/ item + entity)

Convenções (herdadas e validadas do v3.2.1):
  - Espaço ITEM: 0..32 Y-up, centro x/z = 8, pomo embaixo (y~0.4), ponta 29.6.
  - Espaço ENTITY: origem no item y=18.4 (topo da guarda), ponta -Y (como LoyalTridentModel).
  - Rotação Java (eixo Y) = -ângulo do item (rad) — espelhamento verificado no v3.2.1.
  - Item JSON: UV por face explícito (células 16px). Entity Java: box UV padrão MC
    (up/down norte/lste/sul/oeste a partir de texOffs) — textura desenhada p/ os dois layouts.
  - Glow: light_emission=15 no item JSON; GLOW_PARTS no Java (camada emissiva no thrown).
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

# ---------------------------------------------------------------- paleta V4
COLORS = {
    "steel":  (0.38, 0.40, 0.45),   # aço forjado (lâminas)
    "dark":   (0.20, 0.21, 0.24),   # aço escuro (haste/guarda/boss)
    "bronze": (0.48, 0.35, 0.20),   # bronze (colares/anel do pomo)
    "energy": (0.10, 0.65, 1.00),   # ciano (energia)
}
FACE_SHADE = {"up": 1.0, "down": 0.68, "north": 1.0, "south": 0.90, "east": 0.80, "west": 0.80}
FACES = ["up", "down", "north", "east", "south", "west"]
GUARD_Y = 18.4   # origem do entity (item y)

# ---------------------------------------------------------------- partes
P = []

def add(name, f, t, col, glow=False, rz=0.0, ry=0.0, origin=None):
    P.append(dict(name=name, f=f, t=t, col=col, glow=glow, rz=rz, ry=ry, origin=origin))

# ---- pomo = NÚCLEO DE ENERGIA (assinatura do V4) ----
add("pommel_base", (5.6, 0.4, 5.6), (10.4, 1.1, 10.4), "bronze")
add("pommel_core", (6.4, 1.1, 6.4), (9.6, 4.3, 9.6), "energy", glow=True)
add("pommel_ring", (5.9, 4.3, 5.9), (10.1, 4.9, 10.1), "bronze")

# ---- haste + colar de bronze ----
add("shaft_low", (6.7, 4.9, 6.7), (9.3, 9.0, 9.3), "dark")
add("shaft_collar", (6.3, 9.0, 6.3), (9.7, 10.4, 9.7), "bronze")
add("shaft_mid", (6.8, 10.4, 6.8), (9.2, 15.0, 9.2), "dark")
add("shaft_high", (6.9, 15.0, 6.9), (9.1, 17.0, 9.1), "dark")

# ---- boss + anel de energia do pescoço ----
add("boss", (6.4, 17.0, 6.4), (9.6, 19.4, 9.6), "dark")
add("neck_ring", (6.2, 18.4, 6.2), (9.8, 19.7, 9.8), "energy", glow=True, ry=45.0, origin=(8.0, 19.05, 8.0))

# ---- guarda ANGULAR (asas em degrau subindo, estilo CG) ----
add("guard_wing_l_lo", (4.6, 17.2, 7.4), (6.4, 18.6, 8.6), "dark")
add("guard_wing_l_hi", (4.1, 18.6, 7.5), (5.6, 19.8, 8.5), "dark")
add("guard_wing_r_lo", (9.6, 17.2, 7.4), (11.4, 18.6, 8.6), "dark")
add("guard_wing_r_hi", (10.4, 18.6, 7.5), (11.9, 19.8, 8.5), "dark")

# ---- anéis de energia na haste (4 + neck_ring = 5, como no V4) ----
add("arc_1", (6.9, 4.9, 6.9), (9.1, 7.1, 9.1), "energy", glow=True)
add("arc_2", (6.9, 10.2, 6.9), (9.1, 12.4, 9.1), "energy", glow=True, ry=30.0, origin=(8.0, 11.3, 8.0))
add("arc_3", (6.9, 13.4, 6.9), (9.1, 15.6, 9.1), "energy", glow=True, ry=-30.0, origin=(8.0, 14.5, 8.0))
add("arc_4", (6.9, 15.9, 6.9), (9.1, 18.1, 9.1), "energy", glow=True, ry=45.0, origin=(8.0, 17.0, 8.0))

# ---- lâmina central + veia de energia ----
add("prong_c_base", (7.3, 19.2, 7.4), (8.7, 23.0, 8.6), "steel")
add("prong_c_mid", (7.4, 23.0, 7.5), (8.6, 27.0, 8.5), "steel")
add("vein_c", (7.62, 19.6, 8.30), (8.38, 26.8, 8.85), "energy", glow=True)
add("prong_c_tip", (7.5, 27.0, 7.6), (8.5, 29.6, 8.4), "energy", glow=True)

# ---- lâminas laterais (±14° em z) + veias ----
OL = (6.0, 18.4, 8.0)
OR_ = (10.0, 18.4, 8.0)
add("prong_l_base", (5.4, 18.4, 7.35), (6.6, 20.2, 8.65), "steel", rz=14.0, origin=OL)
add("prong_l_mid", (5.5, 20.2, 7.45), (6.5, 22.0, 8.55), "steel", rz=14.0, origin=OL)
add("vein_l", (5.66, 18.8, 8.30), (6.34, 21.8, 8.85), "energy", glow=True, rz=14.0, origin=OL)
add("prong_l_tip", (5.55, 22.0, 7.55), (6.45, 23.6, 8.45), "energy", glow=True, rz=14.0, origin=OL)
add("prong_r_base", (9.4, 18.4, 7.35), (10.6, 20.2, 8.65), "steel", rz=-14.0, origin=OR_)
add("prong_r_mid", (9.5, 20.2, 7.45), (10.5, 22.0, 8.55), "steel", rz=-14.0, origin=OR_)
add("vein_r", (9.66, 18.8, 8.30), (10.34, 21.8, 8.85), "energy", glow=True, rz=-14.0, origin=OR_)
add("prong_r_tip", (9.55, 22.0, 7.55), (10.45, 23.6, 8.45), "energy", glow=True, rz=-14.0, origin=OR_)

names = [p["name"] for p in P]
assert len(names) == len(set(names)), "nome de parte duplicado!"
GLOW = [p["name"] for p in P if p["glow"]]

# ---------------------------------------------------------------- layout UV
# ÁREA ENTITY (topo, y 0..48): 3 linhas de 16px, 10 slots de 26px cada (30 >= 27)
# ÁREA ITEM (y 48..240): grade 14x12 de células 16px (168 >= 27*6)
def java_slot(i):
    return (2 + (i % 10) * 26, 2 + (i // 10) * 16)

def item_cell(i, k):
    c = i * 6 + k
    return (2 + (c % 14) * 16 + 2, 50 + (c // 14) * 16 + 2)  # +2 margem, rect 12x12

# ---------------------------------------------------------------- item JSON
def build_item_json(display):
    elements = []
    for i, p in enumerate(P):
        f, t = p["f"], p["t"]
        el = {"name": p["name"], "from": list(f), "to": list(t), "faces": {}}
        for k, face in enumerate(FACES):
            u0, v0 = item_cell(i, k)
            d = {"uv": [u0, v0, u0 + 12, v0 + 12], "texture": "#trident"}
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
    return tuple(int(round(c * s * 255)) for c in col)

def draw_texture():
    img = PIL.Image.new("RGB", (256, 256), (16, 18, 22))
    px = img.load()

    def fill_rect(u0, v0, w, h, rgb):
        for y in range(int(round(v0)), int(round(v0 + h))):
            for x in range(int(round(u0)), int(round(u0 + w))):
                px[x, y] = rgb

    for i, p in enumerate(P):
        col = COLORS[p["col"]]
        # item: 6 células
        for k, face in enumerate(FACES):
            u0, v0 = item_cell(i, k)
            fill_rect(u0, v0, 12, 12, shade(col, face))
        # entity: box UV padrão a partir do slot
        w = p["t"][0] - p["f"][0]
        h = p["t"][1] - p["f"][1]
        d = p["t"][2] - p["f"][2]
        u0, v0 = java_slot(i)
        fill_rect(u0, v0, w, d, shade(col, "up"))                    # up
        fill_rect(u0 + w, v0, w, d, shade(col, "down"))              # down
        fill_rect(u0 + 2 * w, v0, d, h, shade(col, "north"))         # north
        fill_rect(u0 + 2 * w + d, v0, d, h, shade(col, "east"))      # east
        fill_rect(u0 + 2 * w + 2 * d, v0, d, h, shade(col, "south")) # south
        fill_rect(u0 + 2 * w + 3 * d, v0, d, h, shade(col, "west"))  # west

    img.save(TEXDIR + "/trident_percy.png")

# ---------------------------------------------------------------- Java
def fnum(x):
    s = f"{x:.4f}".rstrip("0").rstrip(".")
    return s if s else "0"

def build_java():
    glow_str = ", ".join(f'"{n}"' for n in GLOW)
    lines = []
    lines.append("package com.paulo9z2.chamado_do_mar.client.render;")
    lines.append("")
    lines.append("import net.minecraft.client.model.Model;")
    lines.append("import net.minecraft.client.model.geom.ModelLayerLocation;")
    lines.append("import net.minecraft.client.model.geom.ModelPart;")
    lines.append("import net.minecraft.client.model.geom.PartPose;")
    lines.append("import net.minecraft.client.model.geom.builders.CubeListBuilder;")
    lines.append("import net.minecraft.client.model.geom.builders.LayerDefinition;")
    lines.append("import net.minecraft.client.model.geom.builders.MeshDefinition;")
    lines.append("import net.minecraft.client.model.geom.builders.PartDefinition;")
    lines.append("import net.minecraft.client.renderer.rendertype.RenderTypes;")
    lines.append("import net.minecraft.resources.Identifier;")
    lines.append("import net.minecraft.util.Unit;")
    lines.append("")
    lines.append("// Estilo PERCY v4 'Elétrico' (vencedor do torneio Blender 3D, 03/12/2026) — gerado por")
    lines.append("// scripts/percy_v4_gen.py. Pomo = nucleo de energia, veias cianas nas lamina, 5 aneis de")
    lines.append("// energia, guarda angular. NAO editar na mao: rode o gerador.")
    lines.append("// Espaco entity: origem no topo da guarda, ponta -Y (mesma convencao do LoyalTridentModel).")
    lines.append("public class PercyTridentModel extends Model<Unit> {")
    lines.append('   public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("chamado_do_mar", "textures/item/trident_percy.png");')
    lines.append('   public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "percy_trident"), "main");')
    lines.append('   public static final ModelLayerLocation GLOW_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "percy_trident_glow"), "main");')
    lines.append("   // nucleo do pomo + veias + aneis + pontas = camada emissiva (glow) no thrown")
    lines.append(f"   private static final java.util.Set<String> GLOW_PARTS = java.util.Set.of({glow_str});")
    lines.append("")
    lines.append("   public PercyTridentModel(ModelPart root) {")
    lines.append("      super(root, RenderTypes::entitySolid);")
    lines.append("   }")
    lines.append("")
    lines.append("   public static LayerDefinition createLayer() {")
    lines.append("      return LayerDefinition.create(buildMesh(), 256, 256);")
    lines.append("   }")
    lines.append("")
    lines.append("   public static LayerDefinition createGlowLayer() {")
    lines.append("      MeshDefinition mesh = buildMesh();")
    lines.append("      mesh.getRoot().retainPartsAndChildren(GLOW_PARTS);")
    lines.append("      return LayerDefinition.create(mesh, 256, 256);")
    lines.append("   }")
    lines.append("")
    lines.append("   private static MeshDefinition buildMesh() {")
    lines.append("      MeshDefinition mesh = new MeshDefinition();")
    lines.append("      PartDefinition root = mesh.getRoot();")
    for i, p in enumerate(P):
        f, t = p["f"], p["t"]
        w = t[0] - f[0]
        h = t[1] - f[1]
        d = t[2] - f[2]
        x0 = f[0] - 8.0
        y0 = GUARD_Y - t[1]
        z0 = f[2] - 8.0
        tu, tv = java_slot(i)
        cube = (f"CubeListBuilder.create().texOffs({fnum(tu)}, {fnum(tv)})"
                f".addBox({fnum(x0)}F, {fnum(y0)}F, {fnum(z0)}F, {fnum(w)}F, {fnum(h)}F, {fnum(d)}F)")
        if p["rz"] or p["ry"]:
            ox = p["origin"][0] - 8.0
            oy = GUARD_Y - p["origin"][1]
            ang = math.radians(-(p["rz"] if p["rz"] else p["ry"]))
            pose = (f"PartPose.offsetAndRotation({fnum(ox)}F, {fnum(oy)}F, 0F, "
                    f"0F, {ang:.4f}F, 0F)")
        else:
            pose = "PartPose.ZERO"
        lines.append(f'      root.addOrReplaceChild("{p["name"]}", {cube}, {pose});')
    lines.append("      return mesh;")
    lines.append("   }")
    lines.append("}")
    return "\n".join(lines) + "\n"

# ---------------------------------------------------------------- main
def main():
    # display: reusar do arquivo atual (validado in-game)
    with open(ITEMS + "/trident_percy.json", encoding="utf-8") as fh:
        display = json.load(fh)["display"]

    item_json = build_item_json(display)
    payload = json.dumps(item_json, indent=2, ensure_ascii=False)
    for fname in ("trident_percy.json", "trident_percy_throwing.json"):
        with open(ITEMS + "/" + fname, "w", encoding="utf-8") as fh:
            fh.write(payload + "\n")

    draw_texture()
    with open(JAVA, "w", encoding="utf-8") as fh:
        fh.write(build_java())

    print(f"partes: {len(P)} | glow: {len(GLOW)} | glow={GLOW}")
    print("OK: trident_percy.json + throwing + PercyTridentModel.java + trident_percy.png")

if __name__ == "__main__":
    main()
