import json
import re
from pathlib import Path

src = Path(r"d:\Galacticube\src\main\java\ru\galacticube\worldgen\GCWorldgen.java").read_text(encoding="utf-8")

biomes = {}
for m in re.finditer(
    r'public static final RegistryKey<Biome>\s+(\w+)\s*=\s*RegistryKey\.of\(RegistryKeys\.BIOME,\s*GalacticubeMod\.id\("([^"]+)"\)\)',
    src,
):
    biomes[m.group(1)] = "galacticube:" + m.group(2)

features = {}
for m in re.finditer(
    r'public static final RegistryKey<PlacedFeature>\s+(\w+)\s*=\s*RegistryKey\.of\(RegistryKeys\.PLACED_FEATURE,\s*GalacticubeMod\.id\("([^"]+)"\)\)',
    src,
):
    features[m.group(1)] = "galacticube:" + m.group(2)

reg_match = re.search(r"public static void register\(\)\s*\{([\s\S]*?)\n\t\}", src)
assert reg_match is not None
reg_body = reg_match.group(1)

step_map = {
    "RAW_GENERATION": "raw_generation",
    "LAKES": "lakes",
    "LOCAL_MODIFICATIONS": "local_modifications",
    "UNDERGROUND_STRUCTURES": "underground_structures",
    "SURFACE_STRUCTURES": "surface_structures",
    "STRONGHOLDS": "strongholds",
    "UNDERGROUND_ORES": "underground_ores",
    "UNDERGROUND_DECORATION": "underground_decoration",
    "FLUID_SPRINGS": "fluid_springs",
    "VEGETAL_DECORATION": "vegetal_decoration",
    "TOP_LAYER_MODIFICATION": "top_layer_modification",
}

groups: dict[tuple[str, str], list[str]] = {}


def add_feat(biome_spec: str, step: str, feat_name: str) -> None:
    fid = features[feat_name]
    groups.setdefault((biome_spec, step), [])
    if fid not in groups[(biome_spec, step)]:
        groups[(biome_spec, step)].append(fid)


clean = re.sub(r"//.*", "", reg_body)

for m in re.finditer(
    r"BiomeModifications\.addFeature\(\s*BiomeSelectors\.(\w+)\(([^)]*)\)\s*,\s*GenerationStep\.Feature\.(\w+)\s*,\s*(\w+)\s*\)",
    clean,
):
    sel, args, step, feat = m.group(1), m.group(2).strip(), step_map[m.group(3)], m.group(4)
    if sel == "foundInOverworld":
        add_feat("#minecraft:is_overworld", step, feat)
    elif sel == "includeByKey":
        for b in [a.strip() for a in args.split(",") if a.strip()]:
            add_feat(biomes[b], step, feat)

for m in re.finditer(r"addGlobalOres\((\w+)\)", clean):
    b = biomes[m.group(1)]
    for f in ("PLANET_IRON_ORE", "PLANET_NICKEL_ORE", "PLANET_TITANIUM_ORE", "PLANET_URANIUM_ORE"):
        add_feat(b, "underground_ores", f)

for m in re.finditer(r"addWorld\((\w+),\s*(\w+),\s*(\w+)\)", clean):
    b = biomes[m.group(1)]
    add_feat(b, "local_modifications", m.group(2))
    add_feat(b, "underground_ores", m.group(3))
    for f in ("PLANET_IRON_ORE", "PLANET_NICKEL_ORE", "PLANET_TITANIUM_ORE", "PLANET_URANIUM_ORE"):
        add_feat(b, "underground_ores", f)

for m in re.finditer(r"addUnderground\((\w+),\s*(\w+)\)", clean):
    add_feat(biomes[m.group(1)], "underground_ores", m.group(2))

out_dir = Path(r"d:\Galacticube\forge\src\main\resources\data\galacticube\forge\biome_modifier")
out_dir.mkdir(parents=True, exist_ok=True)
for old in out_dir.glob("*.json"):
    old.unlink()

count = 0
for (biome_spec, step), fids in sorted(groups.items()):
    name = biome_spec.replace("#minecraft:", "overworld_").replace("galacticube:", "") + "_" + step
    data = {
        "type": "forge:add_features",
        "biomes": biome_spec,
        "features": fids if len(fids) > 1 else fids[0],
        "step": step,
    }
    (out_dir / f"{name}.json").write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    count += 1

print(f"Generated {count} Forge biome_modifier JSON files (biomes={len(biomes)}, features={len(features)}).")

forge_wg = src
forge_wg = forge_wg.replace("import net.fabricmc.fabric.api.biome.v1.BiomeModifications;\n", "")
forge_wg = forge_wg.replace("import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;\n", "")
forge_wg = forge_wg.replace("import net.minecraft.registry.Registry;\n", "import ru.galacticube.forge.ForgeRegistryCollector;\n")
forge_wg = forge_wg.replace("Registry.register(", "ForgeRegistryCollector.register(")
idx = forge_wg.find("\t\t// Overworld cave crude-oil deposits")
assert idx != -1
forge_wg = forge_wg[:idx] + "\t}\n}\n"
out_java = Path(r"d:\Galacticube\forge\src\main\java\ru\galacticube\worldgen\GCWorldgen.java")
out_java.parent.mkdir(parents=True, exist_ok=True)
out_java.write_text(forge_wg, encoding="utf-8")
print("Generated forge GCWorldgen.java")
