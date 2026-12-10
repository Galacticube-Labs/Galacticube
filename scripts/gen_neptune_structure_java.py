#!/usr/bin/env python3
"""Generate compact Neptunian structure Java classes."""
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "src/main/java/ru/galacticube/worldgen/structure"

TEMPLATE = '''package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

public class {CLASS} extends Structure {{
	public static final Codec<{CLASS}> CODEC = createCodec({CLASS}::new);

	public {CLASS}(Config config) {{
		super(config);
	}}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {{
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 25) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 25, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}}

	@Override
	public StructureType<?> getType() {{
		return GCStructures.{TYPE};
	}}

	public static class Piece extends StructurePiece {{
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {{
			super(GCStructurePieces.{PIECE}, 0,
					BlockBox.create(o.add({BOX_MIN}), o.add({BOX_MAX})));
			this.origin = o;
		}}

		public Piece(StructureTemplateManager m, NbtCompound n) {{
			super(GCStructurePieces.{PIECE}, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {{
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {{
			BlockPos o = snapToSurface(w, this.origin);
{BODY}
		}}
	}}
}}
'''

SPECS = [
	(
		"TritonResearchStationStructure",
		"TRITON_RESEARCH_STATION_TYPE",
		"TRITON_RESEARCH_STATION_PIECE",
		"-8, -2, -8",
		"8, 8, 8",
		'''
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			BlockState ice = GCBlocks.TRITON_ICE.getDefaultState();
			BlockState brick = GCBlocks.TRITON_BRICKS.getDefaultState();
			fillBox(w, bb, o, -6, -1, -6, 6, -1, 6, ice);
			fillBox(w, bb, o, -5, 0, -5, 5, 0, 5, metal);
			fillBox(w, bb, o, -4, 1, -3, 4, 4, 3, brick);
			fillBox(w, bb, o, -3, 1, -2, 3, 3, 2, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 5, 0, panel);
			set(w, bb, o, 0, 6, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, -4, 2, 0, GCBlocks.SPACE_GLASS.getDefaultState());
			set(w, bb, o, 4, 2, 0, GCBlocks.SPACE_GLASS.getDefaultState());
			placeChest(w, bb, o, r, -2, 1, -1, GalacticubeMod.id("chests/triton_research_station"));
			placeChest(w, bb, o, r, 2, 1, 1, GalacticubeMod.id("chests/triton_research_station"));
'''
	),
	(
		"TritonCryovolcanicSiteStructure",
		"TRITON_CRYOVOLCANIC_SITE_TYPE",
		"TRITON_CRYOVOLCANIC_SITE_PIECE",
		"-6, -2, -6",
		"6, 8, 6",
		'''
			BlockState ice = GCBlocks.TRITON_ICE.getDefaultState();
			BlockState frost = GCBlocks.TRITON_FROST.getDefaultState();
			BlockState dark = GCBlocks.TRITON_DARK_DEPOSIT.getDefaultState();
			BlockState geyser = GCBlocks.TRITON_GEYSER.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			fillBox(w, bb, o, -4, -1, -4, 4, -1, 4, ice);
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					if (dx * dx + dz * dz <= 10) set(w, bb, o, dx, 0, dz, dark);
				}
			}
			set(w, bb, o, 0, 1, 0, geyser);
			set(w, bb, o, 0, 2, 0, frost);
			set(w, bb, o, -3, 1, -3, metal);
			set(w, bb, o, 3, 1, 3, metal);
			placeChest(w, bb, o, r, -2, 1, 2, GalacticubeMod.id("chests/triton_cryovolcanic_site"));
'''
	),
	(
		"TritonAbandonedProbeStructure",
		"TRITON_ABANDONED_PROBE_TYPE",
		"TRITON_ABANDONED_PROBE_PIECE",
		"-5, -2, -5",
		"5, 8, 5",
		'''
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
			BlockState ice = GCBlocks.TRITON_ICE.getDefaultState();
			fillBox(w, bb, o, -3, -1, -3, 3, -1, 3, ice);
			fillBox(w, bb, o, -2, 0, -1, 2, 2, 1, metal);
			set(w, bb, o, 0, 3, 0, metal);
			set(w, bb, o, 0, 4, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, -3, 1, 0, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 3, 0, 1, dark);
			placeChest(w, bb, o, r, -1, 1, 2, GalacticubeMod.id("chests/triton_abandoned_probe"));
'''
	),
	(
		"TritonGeologicalArchiveStructure",
		"TRITON_GEOLOGICAL_ARCHIVE_TYPE",
		"TRITON_GEOLOGICAL_ARCHIVE_PIECE",
		"-5, -3, -5",
		"5, 6, 5",
		'''
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState ice = GCBlocks.TRITON_ICE.getDefaultState();
			BlockState stone = GCBlocks.TRITON_STONE.getDefaultState();
			BlockState frost = GCBlocks.TRITON_FROST.getDefaultState();
			fillBox(w, bb, o, -4, -2, -4, 4, -2, 4, stone);
			fillBox(w, bb, o, -3, -1, -3, 3, -1, 3, ice);
			fillBox(w, bb, o, -2, 0, -2, 2, 0, 2, frost);
			fillBox(w, bb, o, -2, 1, -1, 2, 3, 1, metal);
			set(w, bb, o, -2, 1, 0, Blocks.AIR.getDefaultState());
			set(w, bb, o, -2, 2, 0, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 4, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			placeChest(w, bb, o, r, 0, 1, 0, GalacticubeMod.id("chests/triton_geological_archive"));
			placeChest(w, bb, o, r, 1, 1, 0, GalacticubeMod.id("chests/triton_geological_archive"));
'''
	),
	(
		"NereidSurveyStationStructure",
		"NEREID_SURVEY_STATION_TYPE",
		"NEREID_SURVEY_STATION_PIECE",
		"-6, -2, -6",
		"6, 7, 6",
		'''
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
			BlockState dust = GCBlocks.NEREID_DUST.getDefaultState();
			BlockState brick = GCBlocks.NEREID_BRICKS.getDefaultState();
			fillBox(w, bb, o, -4, -1, -4, 4, -1, 4, dust);
			fillBox(w, bb, o, -3, 0, -3, 3, 0, 3, dark);
			fillBox(w, bb, o, -2, 1, -2, 2, 3, 2, brick);
			fillBox(w, bb, o, -1, 1, -1, 1, 2, 1, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 4, 0, metal);
			set(w, bb, o, 0, 5, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			placeChest(w, bb, o, r, 0, 1, -1, GalacticubeMod.id("chests/nereid_survey_station"));
'''
	),
	(
		"NereidImpactSiteStructure",
		"NEREID_IMPACT_SITE_TYPE",
		"NEREID_IMPACT_SITE_PIECE",
		"-7, -3, -7",
		"7, 5, 7",
		'''
			BlockState stone = GCBlocks.NEREID_STONE.getDefaultState();
			BlockState dust = GCBlocks.NEREID_DUST.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
			for (int dx = -5; dx <= 5; dx++) {
				for (int dz = -5; dz <= 5; dz++) {
					int d2 = dx * dx + dz * dz;
					if (d2 <= 25) set(w, bb, o, dx, -1, dz, stone);
					if (d2 <= 9) set(w, bb, o, dx, 0, dz, dust);
				}
			}
			set(w, bb, o, -2, 1, 1, metal);
			set(w, bb, o, -1, 1, 2, dark);
			set(w, bb, o, 2, 1, -1, metal);
			placeChest(w, bb, o, r, 0, 1, 0, GalacticubeMod.id("chests/nereid_impact_site"));
			placeChest(w, bb, o, r, 1, 1, 1, GalacticubeMod.id("chests/nereid_impact_site"));
'''
	),
	(
		"NereidResearchProbeStructure",
		"NEREID_RESEARCH_PROBE_TYPE",
		"NEREID_RESEARCH_PROBE_PIECE",
		"-5, -2, -5",
		"5, 8, 5",
		'''
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState dust = GCBlocks.NEREID_DUST.getDefaultState();
			BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
			fillBox(w, bb, o, -3, -1, -3, 3, -1, 3, dust);
			fillBox(w, bb, o, -1, 0, -1, 1, 2, 1, metal);
			set(w, bb, o, 0, 3, 0, metal);
			set(w, bb, o, 0, 4, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, 2, 1, 0, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, -2, 0, 2, dark);
			placeChest(w, bb, o, r, -1, 1, 2, GalacticubeMod.id("chests/nereid_research_probe"));
'''
	),
	(
		"NereidGeologicalArchiveStructure",
		"NEREID_GEOLOGICAL_ARCHIVE_TYPE",
		"NEREID_GEOLOGICAL_ARCHIVE_PIECE",
		"-5, -3, -5",
		"5, 6, 5",
		'''
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState stone = GCBlocks.NEREID_STONE.getDefaultState();
			BlockState dust = GCBlocks.NEREID_DUST.getDefaultState();
			BlockState brick = GCBlocks.NEREID_BRICKS.getDefaultState();
			fillBox(w, bb, o, -3, -2, -3, 3, -2, 3, stone);
			fillBox(w, bb, o, -2, -1, -2, 2, -1, 2, dust);
			fillBox(w, bb, o, -2, 0, -1, 2, 2, 1, brick);
			set(w, bb, o, -2, 0, 0, Blocks.AIR.getDefaultState());
			set(w, bb, o, -2, 1, 0, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 3, 0, metal);
			placeChest(w, bb, o, r, 0, 0, 0, GalacticubeMod.id("chests/nereid_geological_archive"));
'''
	),
]


def main():
	for cls, typ, piece, bmin, bmax, body in SPECS:
		text = TEMPLATE.format(CLASS=cls, TYPE=typ, PIECE=piece, BOX_MIN=bmin, BOX_MAX=bmax, BODY=body)
		path = OUT / f"{cls}.java"
		path.write_text(text, encoding="utf-8")
		print("wrote", path.name)


if __name__ == "__main__":
	main()
