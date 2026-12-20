"""Placeholder art + models for Create More Hearts. Writes into the mod's resources (argv[1])."""
import json, os, sys
from PIL import Image, ImageDraw

ROOT = sys.argv[1]
A = os.path.join(ROOT, 'assets', 'createmorehearts')
TIERS = [('copper_heart', 0xE07B4F), ('iron_heart', 0xD8D8D8), ('golden_heart', 0xFAD64A), ('brass_heart', 0xE8B86C),
         ('emerald_heart', 0x41F384), ('diamond_heart', 0x5DECF5), ('blaze_heart', 0xFF9A1F), ('netherite_heart', 0x5A4A4E),
         ('echo_heart', 0x0F8F9A), ('stellar_heart', 0xC9A6FF)]

def rgb(c): return ((c >> 16) & 255, (c >> 8) & 255, c & 255)
def shade(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)
def w(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f: json.dump(data, f, indent=2); f.write('\n')

# 9x9 heart mask (vanilla-like)
HEART9 = ["..##.##..", ".#######.", "#########", "#########", "#########", ".#######.", "..#####..", "...###...", "....#...."]

def heart_img(size, col, broken=False):
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    s = size // 9 if size >= 9 else 1
    off = (size - 9 * s) // 2
    d = ImageDraw.Draw(img)
    for y, row in enumerate(HEART9):
        for x, ch in enumerate(row):
            if ch != '#': continue
            c = col
            if y <= 2 and x <= 3: c = shade(col, 1.35)
            if y >= 5: c = shade(col, 0.75)
            d.rectangle([off + x * s, off + y * s, off + x * s + s - 1, off + y * s + s - 1], fill=c + (255,))
    # outline
    px = img.load()
    out = img.copy(); po = out.load()
    for y in range(size):
        for x in range(size):
            if px[x, y][3] == 0 and any(0 <= x + dx < size and 0 <= y + dy < size and px[x + dx, y + dy][3] > 0
                                         for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                po[x, y] = shade(col, 0.35) + (255,)
    if broken:
        d = ImageDraw.Draw(out)
        pts = [(size // 2, size // 8), (size // 2 - 3, size // 2 - 2), (size // 2 + 2, size // 2 + 2), (size // 2 - 1, size - 6)]
        d.line(pts, fill=(20, 0, 0, 0), width=max(1, size // 16))
    return out

for name, c in TIERS:
    p = os.path.join(A, 'textures', 'item', name + '.png'); os.makedirs(os.path.dirname(p), exist_ok=True)
    heart_img(32, rgb(c)).save(p)
    w(os.path.join(A, 'models', 'item', name + '.json'), {"parent": "item/generated", "textures": {"layer0": "createmorehearts:item/" + name}})
heart_img(32, (110, 40, 50), broken=True).save(os.path.join(A, 'textures', 'item', 'broken_heart.png'))
w(os.path.join(A, 'models', 'item', 'broken_heart.json'), {"parent": "item/generated", "textures": {"layer0": "createmorehearts:item/broken_heart"}})

# GUI sheet 18x90: row = tier, full at x=0, half at x=9. Fill only the interior so the
# vanilla container outline drawn underneath stays visible (same footprint as vanilla's heart sprites).
INNER = [".........", "..##.##..", ".#######.", ".#######.", ".#######.", "..#####..", "...###...", "....#....", "........."]
sheet = Image.new('RGBA', (18, 90), (0, 0, 0, 0))
for i, (_, c) in enumerate(TIERS):
    for half in (0, 1):
        for y, row in enumerate(INNER):
            for x, ch in enumerate(row):
                if ch != '#' or (half and x > 4): continue
                col = rgb(c)
                if (y == 2 and x == 2) or (y == 1 and x in (2, 5)): col = tuple(min(255, v + 90) for v in col)
                elif x == 1 or x == 7 or y >= 5: col = shade(col, 0.72)
                sheet.putpixel((half * 9 + x, i * 9 + y), col + (255,))
os.makedirs(os.path.join(A, 'textures', 'gui'), exist_ok=True)
sheet.save(os.path.join(A, 'textures', 'gui', 'hearts.png'))

icon = Image.new('RGBA', (128, 128), (40, 30, 34, 255))
big = heart_img(108, rgb(0xE8B86C))
icon.alpha_composite(big, (10, 12))
icon.save(os.path.join(A, 'icon.png'))

# ---- block models ----
def cube(name, frm, to, tex):
    x1, y1, z1 = frm; x2, y2, z2 = to
    faces = {
        "north": {"uv": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "texture": tex},
        "south": {"uv": [x1, 16 - y2, x2, 16 - y1], "texture": tex},
        "west": {"uv": [z1, 16 - y2, z2, 16 - y1], "texture": tex},
        "east": {"uv": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "texture": tex},
        "up": {"uv": [x1, z1, x2, z2], "texture": tex},
        "down": {"uv": [x1, 16 - z2, x2, 16 - z1], "texture": tex},
    }
    return {"name": name, "from": list(frm), "to": list(to), "faces": faces}

def model(textures, elements):
    t = dict(textures); t.setdefault("particle", next(iter(textures.values())))
    return {"parent": "minecraft:block/block", "textures": t, "elements": elements}

def pillars(lo, hi, w_, tex):
    out = []
    for i, (x, z) in enumerate(((0, 0), (16 - w_, 0), (0, 16 - w_), (16 - w_, 16 - w_))):
        out.append(cube("pillar_%d" % i, (x, lo, z), (x + w_, hi, z + w_), tex))
    return out

FORGES = {
    'heart_forge': {
        'tex': {"casing": "create:block/andesite_casing", "metal": "minecraft:block/iron_block", "bed": "minecraft:block/anvil"},
        'block': [cube("base", (0, 0, 0), (16, 4, 16), "#casing"), cube("bed", (5, 4, 5), (11, 6, 11), "#bed")]
                 + pillars(4, 13, 3, "#casing") + [cube("top", (0, 13, 0), (16, 16, 16), "#casing")],
        'parts': {'press': [cube("press_head", (4, 8, 4), (12, 11, 12), "#metal"), cube("press_rod", (7, 11, 7), (9, 13, 9), "#metal")]},
    },
    'sanguine_forge': {
        'tex': {"casing": "create:block/brass_casing", "mold": "create:block/brass_block", "heart": "minecraft:block/redstone_block"},
        'block': [cube("base", (0, 0, 0), (16, 5, 16), "#casing")] + pillars(5, 14, 2, "#casing")
                 + [cube("lintel_n", (0, 14, 0), (16, 16, 2), "#casing"), cube("lintel_s", (0, 14, 14), (16, 16, 16), "#casing")],
        'parts': {'mold': [cube("mold_x", (3, 5, 6), (13, 7, 10), "#mold"), cube("mold_z", (6, 5, 3), (10, 7, 13), "#mold")],
                  'heart': [cube("heart", (6, 8, 6), (10, 12, 10), "#heart")]},
    },
    'stellar_forge': {
        'tex': {"casing": "minecraft:block/netherite_block", "ring": "minecraft:block/crying_obsidian",
                "inner": "minecraft:block/gold_block", "heart": "minecraft:block/amethyst_block"},
        'block': [cube("base", (0, 0, 0), (16, 4, 16), "#casing"), cube("plinth", (5, 4, 5), (11, 6, 11), "#casing")],
        'parts': {'ring_outer': [cube("ro_n", (1, 8, 1), (15, 9, 2), "#ring"), cube("ro_s", (1, 8, 14), (15, 9, 15), "#ring"),
                                 cube("ro_w", (1, 8, 2), (2, 9, 14), "#ring"), cube("ro_e", (14, 8, 2), (15, 9, 14), "#ring")],
                  'ring_inner': [cube("ri_n", (4, 13, 4), (12, 14, 5), "#inner"), cube("ri_s", (4, 13, 11), (12, 14, 12), "#inner"),
                                 cube("ri_w", (4, 13, 5), (5, 14, 11), "#inner"), cube("ri_e", (11, 13, 5), (12, 14, 11), "#inner")],
                  'heart': [cube("heart", (6.5, 9.5, 6.5), (9.5, 12.5, 9.5), "#heart")]},
    },
}
for f, d in FORGES.items():
    base = os.path.join(A, 'models', 'block', f)
    w(os.path.join(base, 'block.json'), model({k: v for k, v in d['tex'].items()}, d['block']))
    allparts = []
    for part, els in d['parts'].items():
        w(os.path.join(base, part + '.json'), model(d['tex'], els))
        allparts += els
    w(os.path.join(base, 'item.json'), model(d['tex'], d['block'] + allparts))
    w(os.path.join(A, 'models', 'item', f + '.json'), {"parent": "createmorehearts:block/%s/item" % f})
    w(os.path.join(A, 'blockstates', f + '.json'), {"variants": {"": {"model": "createmorehearts:block/%s/block" % f}}})
print("ok")
