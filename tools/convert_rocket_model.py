#!/usr/bin/env python3
"""Convert Ad Astra RocketModel (Mojang mappings, MIT Code) createTier*Layer to Yarn Java."""
from __future__ import annotations

import re
from pathlib import Path

SRC = Path(r"C:\Users\Admin\.cursor\projects\d-Galacticube\agent-tools\5b8d81c3-b886-4230-8d1f-2501a93d35a6.txt")
OUT = Path(__file__).resolve().parents[1] / "src/client/java/ru/galacticube/content/rocket/client/GalacticubeRocketModel.java"


def convert_body(body: str) -> str:
	repls = [
		(r"MeshDefinition modelData = new MeshDefinition\(\);", "ModelData modelData = new ModelData();"),
		(r"PartDefinition modelPartData = modelData\.getRoot\(\);", "ModelPartData modelPartData = modelData.getRoot();"),
		(r"PartDefinition ", "ModelPartData "),
		(r"CubeListBuilder\.create\(\)", "ModelPartBuilder.create()"),
		(r"\.texOffs\(", ".uv("),
		(r"\.addBox\(", ".cuboid("),
		(r", new CubeDeformation\(([^)]+)\)", r", new Dilation(\1)"),
		(r"PartPose\.offset\(", "ModelTransform.pivot("),
		(r"PartPose\.offsetAndRotation\(", "ModelTransform.of("),
		(r"addOrReplaceChild\(", "addChild("),
		(r"return LayerDefinition\.create\(modelData, 128, 128\);", "return TexturedModelData.of(modelData, 128, 128);"),
		(r"\.mirror\(false\)", ".mirrored(false)"),
		(r"\.mirror\(\)", ".mirrored()"),
	]
	for a, b in repls:
		body = re.sub(a, b, body)
	# Ensure every .mirrored().cuboid(...) is followed by .mirrored(false)
	body = re.sub(
		r"\.mirrored\(\)\.cuboid\((?:[^()]|\([^()]*\))*\)(?!\.mirrored\(false\))",
		lambda m: m.group(0) + ".mirrored(false)",
		body,
	)
	# indent method body with one tab
	lines = body.strip().splitlines()
	return "\n".join("\t\t" + ln.strip() if ln.strip() else "" for ln in lines)


def extract_method(src: str, name: str) -> str:
	pat = rf"public static LayerDefinition {name}\(\)\s*\{{"
	m = re.search(pat, src)
	if not m:
		raise SystemExit(f"missing {name}")
	# brace match from opening {
	i = m.end() - 1
	depth = 0
	for j in range(i, len(src)):
		if src[j] == "{":
			depth += 1
		elif src[j] == "}":
			depth -= 1
			if depth == 0:
				return src[m.end() : j]
	raise SystemExit(f"unclosed {name}")


def main():
	src = SRC.read_text(encoding="utf-8")
	methods = []
	for tier, mn in [
		(1, "createTier1Layer"),
		(2, "createTier2Layer"),
		(3, "createTier3Layer"),
		(4, "createTier4Layer"),
	]:
		body = extract_method(src, mn)
		converted = convert_body(body)
		methods.append(
			f"\tpublic static TexturedModelData getTier{tier}TexturedModelData() {{\n{converted}\n\t}}\n"
		)
		print("converted", mn, "body chars", len(body))

	java = '''package ru.galacticube.content.rocket.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import ru.galacticube.GalacticubeMod;

/**
 * Rocket entity model ported from Ad Astra {@code RocketModel}
 * (Terrarium License: Code = MIT). Textures are original Galacticube art
 * (Ad Astra textures are All Rights Reserved — not copied).
 */
public class GalacticubeRocketModel {
	public static final EntityModelLayer TIER_1 = new EntityModelLayer(GalacticubeMod.id("tier_1_rocket"), "main");
	public static final EntityModelLayer TIER_2 = new EntityModelLayer(GalacticubeMod.id("tier_2_rocket"), "main");
	public static final EntityModelLayer TIER_3 = new EntityModelLayer(GalacticubeMod.id("tier_3_rocket"), "main");
	public static final EntityModelLayer TIER_4 = new EntityModelLayer(GalacticubeMod.id("tier_4_rocket"), "main");

	private final ModelPart root;

	public GalacticubeRocketModel(ModelPart root) {
		this.root = root.getChild("main");
	}

	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
		this.root.render(matrices, vertices, light, overlay);
	}

''' + "\n".join(methods) + "}\n"

	OUT.parent.mkdir(parents=True, exist_ok=True)
	OUT.write_text(java, encoding="utf-8")
	print("wrote", OUT, "lines", java.count(chr(10)) + 1)


if __name__ == "__main__":
	main()
