package ru.galacticube.worldgen.structure;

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

public class NereidSurveyStationStructure extends Structure {
	public static final Codec<NereidSurveyStationStructure> CODEC = createCodec(NereidSurveyStationStructure::new);

	public NereidSurveyStationStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 25) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 25, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.NEREID_SURVEY_STATION_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.NEREID_SURVEY_STATION_PIECE, 0,
					BlockBox.create(o.add(-6, -2, -6), o.add(6, 7, 6)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.NEREID_SURVEY_STATION_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);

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

		}
	}
}
