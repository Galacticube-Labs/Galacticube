"""Build no-ocean / no-river noise settings for Galacticube rocky worlds."""
from __future__ import annotations

import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAR = ROOT / (
	".gradle/loom-cache/minecraftMaven/net/minecraft/"
	"minecraft-common-7787b014d4/1.20.1-net.fabricmc.yarn.1_20_1.1.20.1+build.10-v2/"
	"minecraft-common-7787b014d4-1.20.1-net.fabricmc.yarn.1_20_1.1.20.1+build.10-v2.jar"
)
TMP = ROOT / "build" / "tmp_ow"
OUT_DF = ROOT / "src/main/resources/data/galacticube/worldgen/density_function/rocky"
OUT_DF_AMP = ROOT / "src/main/resources/data/galacticube/worldgen/density_function/rocky_amplified"
OUT_NS = ROOT / "src/main/resources/data/galacticube/worldgen/noise_settings"


def ensure_vanilla() -> None:
	TMP.mkdir(parents=True, exist_ok=True)
	with zipfile.ZipFile(JAR) as z:
		for name in z.namelist():
			if name.endswith("/"):
				continue
			if not (
				name.startswith("data/minecraft/worldgen/density_function/overworld/")
				or name.startswith("data/minecraft/worldgen/density_function/overworld_amplified/")
				or name
				in (
					"data/minecraft/worldgen/noise_settings/overworld.json",
					"data/minecraft/worldgen/noise_settings/amplified.json",
				)
			):
				continue
			dest = TMP / name
			dest.parent.mkdir(parents=True, exist_ok=True)
			dest.write_bytes(z.read(name))


def write_json(path: Path, obj: object) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def remap_rocky(text: str) -> str:
	reps = [
		("minecraft:overworld/ridges_folded", "galacticube:rocky/ridges_folded"),
		("minecraft:overworld/sloped_cheese", "galacticube:rocky/sloped_cheese"),
		("minecraft:overworld/jaggedness", "galacticube:rocky/jaggedness"),
		("minecraft:overworld/continents", "galacticube:rocky/continents"),
		("minecraft:overworld/ridges", "galacticube:rocky/ridges"),
		("minecraft:overworld/factor", "galacticube:rocky/factor"),
		("minecraft:overworld/offset", "galacticube:rocky/offset"),
		("minecraft:overworld/depth", "galacticube:rocky/depth"),
		("minecraft:overworld/erosion", "galacticube:rocky/erosion"),
		("minecraft:overworld/base_3d_noise", "galacticube:rocky/base_3d_noise"),
	]
	for a, b in reps:
		text = text.replace(a, b)
	return text


def remap_amp(text: str) -> str:
	reps = [
		("minecraft:overworld_amplified/sloped_cheese", "galacticube:rocky_amplified/sloped_cheese"),
		("minecraft:overworld_amplified/jaggedness", "galacticube:rocky_amplified/jaggedness"),
		("minecraft:overworld_amplified/factor", "galacticube:rocky_amplified/factor"),
		("minecraft:overworld_amplified/offset", "galacticube:rocky_amplified/offset"),
		("minecraft:overworld_amplified/depth", "galacticube:rocky_amplified/depth"),
		("minecraft:overworld/ridges_folded", "galacticube:rocky/ridges_folded"),
		("minecraft:overworld/continents", "galacticube:rocky/continents"),
		("minecraft:overworld/ridges", "galacticube:rocky/ridges"),
		("minecraft:overworld/erosion", "galacticube:rocky/erosion"),
		("minecraft:overworld/base_3d_noise", "galacticube:rocky/base_3d_noise"),
	]
	for a, b in reps:
		text = text.replace(a, b)
	return text


def dry_noise_router(nr: dict, amp: bool) -> None:
	nr["barrier"] = 0.0
	nr["fluid_level_floodedness"] = 0.0
	nr["fluid_level_spread"] = 0.0
	nr["lava"] = 0.0
	nr["continents"] = "galacticube:rocky/continents"
	nr["ridges"] = "galacticube:rocky/ridges"
	nr["erosion"] = "galacticube:rocky/erosion"
	nr["depth"] = "galacticube:rocky_amplified/depth" if amp else "galacticube:rocky/depth"


def make_noise_settings(src: Path, out_name: str, amp: bool) -> None:
	data = json.loads(src.read_text(encoding="utf-8"))
	data["aquifers_enabled"] = False
	data["default_fluid"] = {"Name": "minecraft:air"}
	data["sea_level"] = -64
	dry_noise_router(data["noise_router"], amp)
	blob = json.dumps(data)
	if amp:
		blob = blob.replace(
			"minecraft:overworld_amplified/sloped_cheese",
			"galacticube:rocky_amplified/sloped_cheese",
		)
		blob = blob.replace(
			"minecraft:overworld_amplified/depth",
			"galacticube:rocky_amplified/depth",
		)
	else:
		blob = blob.replace("minecraft:overworld/sloped_cheese", "galacticube:rocky/sloped_cheese")
		blob = blob.replace("minecraft:overworld/depth", "galacticube:rocky/depth")
	blob = blob.replace("minecraft:overworld/continents", "galacticube:rocky/continents")
	blob = blob.replace("minecraft:overworld/ridges", "galacticube:rocky/ridges")
	data = json.loads(blob)
	dry_noise_router(data["noise_router"], amp)
	out = OUT_NS / out_name
	write_json(out, data)
	print(f"wrote {out} ({out.stat().st_size} bytes)")


def patch_venus() -> None:
	path = OUT_NS / "venus.json"
	text = path.read_text(encoding="utf-8")
	for a, b in [
		("minecraft:overworld/continents", "galacticube:rocky/continents"),
		("minecraft:overworld/ridges", "galacticube:rocky/ridges"),
		("minecraft:overworld/erosion", "galacticube:rocky/erosion"),
		("minecraft:overworld_amplified/sloped_cheese", "galacticube:rocky_amplified/sloped_cheese"),
		("minecraft:overworld_amplified/depth", "galacticube:rocky_amplified/depth"),
	]:
		text = text.replace(a, b)
	data = json.loads(text)
	data["aquifers_enabled"] = False
	data["sea_level"] = -64
	data["default_fluid"] = {"Name": "minecraft:air"}
	dry_noise_router(data["noise_router"], amp=True)
	write_json(path, data)
	print(f"patched {path}")


def retarget_dimensions() -> None:
	dirs = [
		ROOT / "src/main/resources/data/galacticube/dimension",
		ROOT / "addons/galacticube-galacticson/src/main/resources/data/galacticube_galacticson/dimension",
		ROOT / "addons/galacticube-valpha/src/main/resources/data/galacticube_valpha/dimension",
	]
	n_ow = n_amp = 0
	for d in dirs:
		if not d.exists():
			continue
		for f in d.glob("*.json"):
			t = f.read_text(encoding="utf-8")
			nt = t.replace('"settings": "minecraft:overworld"', '"settings": "galacticube:rocky_planet"')
			nt = nt.replace(
				'"settings": "minecraft:amplified"',
				'"settings": "galacticube:rocky_planet_amplified"',
			)
			if nt != t:
				f.write_text(nt, encoding="utf-8")
				if "rocky_planet_amplified" in nt and "minecraft:amplified" in t:
					n_amp += 1
				else:
					n_ow += 1
	print(f"retargeted dimensions: overworld->{n_ow}, amplified->{n_amp}")


def main() -> None:
	ensure_vanilla()
	OUT_DF.mkdir(parents=True, exist_ok=True)
	OUT_DF_AMP.mkdir(parents=True, exist_ok=True)

	# No oceanic continentalness; ridges shifted off river channel zero.
	write_json(
		OUT_DF / "continents.json",
		{
			"type": "minecraft:max",
			"argument1": 0.28,
			"argument2": "minecraft:overworld/continents",
		},
	)
	write_json(
		OUT_DF / "ridges.json",
		{
			"type": "minecraft:add",
			"argument1": "minecraft:overworld/ridges",
			"argument2": 0.55,
		},
	)

	src_ow = TMP / "data/minecraft/worldgen/density_function/overworld"
	for fn in [
		"base_3d_noise.json",
		"erosion.json",
		"ridges_folded.json",
		"factor.json",
		"offset.json",
		"jaggedness.json",
		"depth.json",
		"sloped_cheese.json",
	]:
		(OUT_DF / fn).write_text(remap_rocky((src_ow / fn).read_text(encoding="utf-8")), encoding="utf-8")

	src_amp = TMP / "data/minecraft/worldgen/density_function/overworld_amplified"
	for fn in ["factor.json", "offset.json", "jaggedness.json", "depth.json", "sloped_cheese.json"]:
		(OUT_DF_AMP / fn).write_text(remap_amp((src_amp / fn).read_text(encoding="utf-8")), encoding="utf-8")

	make_noise_settings(
		TMP / "data/minecraft/worldgen/noise_settings/overworld.json",
		"rocky_planet.json",
		False,
	)
	make_noise_settings(
		TMP / "data/minecraft/worldgen/noise_settings/amplified.json",
		"rocky_planet_amplified.json",
		True,
	)
	patch_venus()
	retarget_dimensions()
	print("done", len(list(OUT_DF.glob("*.json"))), "rocky +", len(list(OUT_DF_AMP.glob("*.json"))), "amp funcs")


if __name__ == "__main__":
	main()
