"""Lang, recipes, tags, loot tables and ponder structures for Create More Hearts. argv[1] = src/main/resources."""
import json, os, sys
import nbtlib
from nbtlib import Compound, List, Int, String

R = sys.argv[1]
A = os.path.join(R, 'assets', 'createmorehearts')
D = os.path.join(R, 'data')
def w(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f: json.dump(data, f, indent=2, ensure_ascii=False); f.write('\n')

HEARTS = ['copper_heart', 'iron_heart', 'golden_heart', 'brass_heart', 'emerald_heart', 'diamond_heart', 'blaze_heart',
          'netherite_heart', 'echo_heart', 'stellar_heart']
EN_NAMES = ['Copper Heart', 'Iron Heart', 'Golden Heart', 'Brass Heart', 'Emerald Heart', 'Diamond Heart', 'Blaze Heart',
            'Netherite Heart', 'Echo Heart', 'Stellar Heart']
FR_NAMES = ['Cœur de cuivre', 'Cœur de fer', 'Cœur doré', 'Cœur de laiton', "Cœur d'émeraude", 'Cœur de diamant',
            'Cœur de blaze', 'Cœur de netherite', "Cœur d'écho", 'Cœur stellaire']

OUT_EN = "Use it with an empty hand to take the heart. With nothing finished, an empty hand takes the last input back"
OUT_FR = "Utilisez-la main vide pour prendre le cœur. Si rien n'est terminé, la main vide reprend le dernier ingrédient"
PONDER = {
    'heart_forge': (
        ("Forging Hearts with the Heart Forge", "Forger des cœurs avec la Forge à cœurs"),
        [("The Heart Forge presses common materials into the first three hearts: Copper, Iron and Golden",
          "La Forge à cœurs presse des matériaux communs pour obtenir les trois premiers cœurs : cuivre, fer et or"),
         ("Power it with a shaft from below at 32 RPM or more. Faster shafts work faster",
          "Alimentez-la par un arbre en dessous, à 32 RPM ou plus. Plus l'arbre tourne vite, plus elle travaille vite"),
         ("Insert ingredients by hand, funnel, hopper or belt. A Copper Heart takes 4 Copper Ingots, an Apple and 2 Redstone",
          "Insérez les ingrédients à la main, par entonnoir, trémie ou tapis. Un Cœur de cuivre demande 4 lingots de cuivre, une pomme et 2 redstone"),
         ("The press hammers while it works", "La presse martèle pendant le travail"),
         (OUT_EN, OUT_FR)]),
    'sanguine_forge': (
        ("Forging Hearts with the Sanguine Forge", "Forger des cœurs avec la Forge sanguine"),
        [("The Sanguine Forge forges hearts up to the Blaze Heart, and makes the first three 1.5x faster",
          "La Forge sanguine forge les cœurs jusqu'au Cœur de blaze, et fabrique les trois premiers 1,5 fois plus vite"),
         ("Power it with a shaft from below at 64 RPM or more", "Alimentez-la par un arbre en dessous, à 64 RPM ou plus"),
         ("It needs a lit Blaze Burner on any side, at least Kindled",
          "Elle a besoin d'un brûleur à blaze allumé sur un côté, au moins attisé"),
         ("A Brass Heart takes a Golden Heart, 4 Brass Sheets and a Precision Mechanism",
          "Un Cœur de laiton demande un Cœur doré, 4 plaques de laiton et un mécanisme de précision"),
         ("The mold turns with the shaft and the heart pulses while it works",
          "Le moule tourne avec l'arbre et le cœur palpite pendant le travail"),
         (OUT_EN, OUT_FR)]),
    'stellar_forge': (
        ("Forging Hearts with the Stellar Forge", "Forger des cœurs avec la Forge stellaire"),
        [("The Stellar Forge forges every heart up to the Stellar Heart, and runs lower recipes twice as fast",
          "La Forge stellaire forge tous les cœurs jusqu'au Cœur stellaire, et exécute les recettes inférieures deux fois plus vite"),
         ("Power it with a shaft from below at 128 RPM or more", "Alimentez-la par un arbre en dessous, à 128 RPM ou plus"),
         ("It needs a Seething Blaze Burner on any side: feed it a Blaze Cake",
          "Elle a besoin d'un brûleur à blaze bouillonnant sur un côté : donnez-lui un gâteau de blaze"),
         ("Netherite, Echo and Stellar Hearts also need 500 mB of Liquid Experience, piped in from any side. Without Create Enchantment Industry, 8 Experience Nuggets are used instead",
          "Les cœurs de netherite, d'écho et stellaire demandent aussi 500 mB d'expérience liquide, injectée par n'importe quel côté. Sans Create Enchantment Industry, 8 pépites d'expérience la remplacent"),
         ("A Stellar Heart takes an Echo Heart, a Nether Star and Dragon's Breath",
          "Un Cœur stellaire demande un Cœur d'écho, une étoile du Nether et du souffle de dragon"),
         ("The rings counter-rotate and the heart floats while it works",
          "Les anneaux tournent en sens inverse et le cœur flotte pendant le travail"),
         (OUT_EN, OUT_FR)]),
}

en = {
    "itemGroup.createmorehearts": "Create More Hearts",
    "block.createmorehearts.heart_forge": "Heart Forge",
    "block.createmorehearts.sanguine_forge": "Sanguine Forge",
    "block.createmorehearts.stellar_forge": "Stellar Forge",
    "item.createmorehearts.broken_heart": "Broken Heart",
    "tooltip.createmorehearts.heart_tier": "Tier %s heart",
    "tooltip.createmorehearts.heart_effect": "Eat for +1 permanent max heart",
    "tooltip.createmorehearts.heart_requires": "Requires %s %ss eaten first",
    "tooltip.createmorehearts.heart_progress": "Eaten: %s / %s",
    "tooltip.createmorehearts.broken_heart": "Eat to lose your most recently eaten heart. Nothing is refunded",
    "message.createmorehearts.needs_tier": "Requires all %3$s %1$ss eaten first (%2$s / %3$s)",
    "message.createmorehearts.tier_full": "You have eaten all %2$s %1$ss you can",
    "message.createmorehearts.max_total": "You already have the maximum of %s bonus hearts",
    "message.createmorehearts.ate": "%1$s eaten (%2$s / %3$s)",
    "message.createmorehearts.broke": "You lost a %s",
    "message.createmorehearts.nothing_to_break": "You have no eaten heart to lose",
    "command.createmorehearts.get": "%s has %s bonus hearts (max health %s):",
    "command.createmorehearts.get_line": "Tier %s, %s: %s / %s",
    "command.createmorehearts.set": "Set %s's %ss to %s (max health %s)",
    "command.createmorehearts.reset": "Reset all bonus hearts of %s",
    "goggles.createmorehearts.heart_forge": "Heart Forge:",
    "goggles.createmorehearts.sanguine_forge": "Sanguine Forge:",
    "goggles.createmorehearts.stellar_forge": "Stellar Forge:",
    "goggles.createmorehearts.progress": "Forging: %s%%",
    "goggles.createmorehearts.needs_rpm": "Needs %s RPM",
    "goggles.createmorehearts.needs_heat": "Needs an adjacent Blaze Burner: %s",
    "goggles.createmorehearts.heat.kindled": "Kindled or hotter",
    "goggles.createmorehearts.heat.seething": "Seething",
    "goggles.createmorehearts.tank_empty": "Liquid Experience",
    "emi.category.createmorehearts.heart_forging": "Heart Forging",
    "tag.item.createmorehearts.hearts": "Hearts",
    "emi.createmorehearts.forging_info": "%s or better, %s s",
}
fr = {
    "itemGroup.createmorehearts": "Create More Hearts",
    "block.createmorehearts.heart_forge": "Forge à cœurs",
    "block.createmorehearts.sanguine_forge": "Forge sanguine",
    "block.createmorehearts.stellar_forge": "Forge stellaire",
    "item.createmorehearts.broken_heart": "Cœur brisé",
    "tooltip.createmorehearts.heart_tier": "Cœur de rang %s",
    "tooltip.createmorehearts.heart_effect": "À manger : +1 cœur maximum permanent",
    "tooltip.createmorehearts.heart_requires": "Il faut d'abord manger %s × %s",
    "tooltip.createmorehearts.heart_progress": "Mangés : %s / %s",
    "tooltip.createmorehearts.broken_heart": "À manger pour perdre le dernier cœur mangé. Rien n'est rendu",
    "message.createmorehearts.needs_tier": "Il faut d'abord manger les %3$s × %1$s (%2$s / %3$s)",
    "message.createmorehearts.tier_full": "Vous avez déjà mangé les %2$s × %1$s possibles",
    "message.createmorehearts.max_total": "Vous avez déjà le maximum de %s cœurs bonus",
    "message.createmorehearts.ate": "%1$s mangé (%2$s / %3$s)",
    "message.createmorehearts.broke": "Vous avez perdu un %s",
    "message.createmorehearts.nothing_to_break": "Vous n'avez aucun cœur mangé à perdre",
    "command.createmorehearts.get": "%s a %s cœurs bonus (santé max %s) :",
    "command.createmorehearts.get_line": "Rang %s, %s : %s / %s",
    "command.createmorehearts.set": "%s : %s réglé à %s (santé max %s)",
    "command.createmorehearts.reset": "Cœurs bonus de %s remis à zéro",
    "goggles.createmorehearts.heart_forge": "Forge à cœurs :",
    "goggles.createmorehearts.sanguine_forge": "Forge sanguine :",
    "goggles.createmorehearts.stellar_forge": "Forge stellaire :",
    "goggles.createmorehearts.progress": "Forgeage : %s %%",
    "goggles.createmorehearts.needs_rpm": "Requiert %s RPM",
    "goggles.createmorehearts.needs_heat": "Requiert un brûleur à blaze adjacent : %s",
    "goggles.createmorehearts.heat.kindled": "attisé ou plus chaud",
    "goggles.createmorehearts.heat.seething": "bouillonnant",
    "goggles.createmorehearts.tank_empty": "Expérience liquide",
    "emi.category.createmorehearts.heart_forging": "Forgeage de cœurs",
    "tag.item.createmorehearts.hearts": "Cœurs",
    "emi.createmorehearts.forging_info": "%s ou mieux, %s s",
}
for h, e, f in zip(HEARTS, EN_NAMES, FR_NAMES):
    en["item.createmorehearts." + h] = e
    fr["item.createmorehearts." + h] = f
for scene, ((he, hf), texts) in PONDER.items():
    en["createmorehearts.ponder.%s.header" % scene] = he
    fr["createmorehearts.ponder.%s.header" % scene] = hf
    for i, (te, tf) in enumerate(texts, 1):
        en["createmorehearts.ponder.%s.text_%d" % (scene, i)] = te
        fr["createmorehearts.ponder.%s.text_%d" % (scene, i)] = tf
w(os.path.join(A, 'lang', 'en_us.json'), en)
w(os.path.join(A, 'lang', 'fr_fr.json'), fr)

# ---- forging recipes ----
def ing(item, count=1):
    key = 'tag' if item.startswith('#') else 'item'
    return {"ingredient": {key: item.lstrip('#')}, "count": count}
CEI = "create_enchantment_industry"
RECIPES = [  # heart, forge, seconds, ingredients
    ('copper_heart', 1, 5, [ing('minecraft:copper_ingot', 4), ing('minecraft:apple'), ing('minecraft:redstone', 2)]),
    ('iron_heart', 1, 8, [ing('createmorehearts:copper_heart'), ing('minecraft:iron_ingot', 4), ing('minecraft:golden_carrot')]),
    ('golden_heart', 1, 10, [ing('createmorehearts:iron_heart'), ing('minecraft:golden_apple'), ing('create:golden_sheet', 2)]),
    ('brass_heart', 2, 15, [ing('createmorehearts:golden_heart'), ing('create:brass_sheet', 4), ing('create:precision_mechanism')]),
    ('emerald_heart', 2, 20, [ing('createmorehearts:brass_heart'), ing('minecraft:emerald', 2), ing('minecraft:honey_bottle')]),
    ('diamond_heart', 2, 25, [ing('createmorehearts:emerald_heart'), ing('minecraft:diamond', 2), ing('minecraft:ghast_tear')]),
    ('blaze_heart', 2, 30, [ing('createmorehearts:diamond_heart'), ing('minecraft:blaze_rod', 4), ing('minecraft:magma_cream')]),
    ('netherite_heart', 3, 40, [ing('createmorehearts:blaze_heart'), ing('minecraft:netherite_ingot'), ing('minecraft:enchanted_golden_apple')]),
    ('echo_heart', 3, 50, [ing('createmorehearts:netherite_heart'), ing('minecraft:echo_shard', 4), ing('minecraft:shulker_shell')]),
    ('stellar_heart', 3, 60, [ing('createmorehearts:echo_heart'), ing('minecraft:nether_star'), ing('minecraft:dragon_breath')]),
]
RD = os.path.join(D, 'createmorehearts', 'recipes')
for heart, forge, secs, ings in RECIPES:
    base = {"type": "createmorehearts:heart_forging", "min_forge": forge, "ingredients": ings,
            "processing_time": secs * 20, "result": {"item": "createmorehearts:" + heart}}
    if forge < 3:
        w(os.path.join(RD, 'forging', heart + '.json'), base)
        continue
    with_fluid = {"fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": [CEI]}]}
    with_fluid.update(base); with_fluid["fluid"] = {"fluid": CEI + ":experience", "amount": 500}
    w(os.path.join(RD, 'forging', heart + '.json'), with_fluid)
    nug = {"fabric:load_conditions": [{"condition": "fabric:not", "value": {"condition": "fabric:all_mods_loaded", "values": [CEI]}}]}
    nug.update(base); nug["ingredients"] = ings + [ing('create:experience_nugget', 8)]
    w(os.path.join(RD, 'forging', heart + '_nuggets.json'), nug)

# ---- crafting ----
w(os.path.join(RD, 'heart_forge.json'), {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["IBI", "SCS", "III"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "B": {"item": "minecraft:iron_block"},
            "S": {"item": "create:shaft"}, "C": {"item": "create:andesite_casing"}},
    "result": {"item": "createmorehearts:heart_forge"}})
w(os.path.join(RD, 'sanguine_forge.json'), {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["BPB", "PFP", "BPB"],
    "key": {"B": {"item": "create:brass_casing"}, "P": {"item": "create:precision_mechanism"},
            "F": {"item": "createmorehearts:heart_forge"}},
    "result": {"item": "createmorehearts:sanguine_forge"}})
w(os.path.join(RD, 'stellar_forge.json'), {
    "type": "create:mechanical_crafting", "acceptMirrored": False,
    "pattern": [" ENE ", "ONONO", "NOFON", "ONONO", " ENE "],
    "key": {"E": {"item": "minecraft:echo_shard"}, "N": {"item": "minecraft:netherite_ingot"},
            "O": {"item": "minecraft:crying_obsidian"}, "F": {"item": "createmorehearts:sanguine_forge"}},
    "result": {"item": "createmorehearts:stellar_forge"}})
w(os.path.join(RD, 'broken_heart.json'), {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"tag": "createmorehearts:hearts"}, {"item": "minecraft:wither_rose"}, {"item": "minecraft:flint"}],
    "result": {"item": "createmorehearts:broken_heart"}})

# ---- tags & loot ----
w(os.path.join(D, 'createmorehearts', 'tags', 'items', 'hearts.json'), {"replace": False, "values": ["createmorehearts:" + h for h in HEARTS]})
FORGES = ['heart_forge', 'sanguine_forge', 'stellar_forge']
w(os.path.join(D, 'minecraft', 'tags', 'blocks', 'mineable', 'pickaxe.json'), {"replace": False, "values": ["createmorehearts:" + f for f in FORGES]})
w(os.path.join(D, 'minecraft', 'tags', 'blocks', 'needs_iron_tool.json'), {"replace": False, "values": ["createmorehearts:stellar_forge"]})
for f in FORGES:
    w(os.path.join(D, 'createmorehearts', 'loot_tables', 'blocks', f + '.json'), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "createmorehearts:" + f}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

# ---- ponder structures 5x3x5 ----
def structure(forge, burner_state):
    palette = [Compound({'Name': String('minecraft:white_concrete')}), Compound({'Name': String('minecraft:snow_block')}),
               Compound({'Name': String('create:creative_motor'), 'Properties': Compound({'facing': String('up')})}),
               Compound({'Name': String('createmorehearts:' + forge)})]
    if burner_state:
        palette.append(Compound({'Name': String('create:blaze_burner'),
                                 'Properties': Compound({'blaze': String(burner_state), 'facing': String('east')})}))
    blocks = []
    for x in range(5):
        for z in range(5):
            blocks.append(Compound({'pos': List[Int]([Int(x), Int(0), Int(z)]), 'state': Int((x + z) % 2)}))
    blocks.append(Compound({'pos': List[Int]([Int(2), Int(1), Int(2)]), 'state': Int(2)}))
    blocks.append(Compound({'pos': List[Int]([Int(2), Int(2), Int(2)]), 'state': Int(3)}))
    if burner_state:
        blocks.append(Compound({'pos': List[Int]([Int(1), Int(2), Int(2)]), 'state': Int(4)}))
    root = Compound({'size': List[Int]([Int(5), Int(3), Int(5)]), 'palette': List[Compound](palette),
                     'blocks': List[Compound](blocks), 'entities': List[Compound]([]), 'DataVersion': Int(3465)})
    p = os.path.join(A, 'ponder', forge + '.nbt'); os.makedirs(os.path.dirname(p), exist_ok=True)
    nbtlib.File(root, gzipped=True).save(p)
structure('heart_forge', None)
structure('sanguine_forge', 'kindled')
structure('stellar_forge', 'seething')
print('ok', len(en), len(fr))
