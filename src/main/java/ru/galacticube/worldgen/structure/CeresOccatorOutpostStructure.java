package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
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

/**
 * Occator Salt Survey Outpost — salt-ring pad, sample shelter, spectrometer mast.
 */
public class CeresOccatorOutpostStructure extends Structure {
	public static final Codec<CeresOccatorOutpostStructure> CODEC = createCodec(CeresOccatorOutpostStructure::new);

	public CeresOccatorOutpostStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 20) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 20, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.CERES_OCCATOR_OUTPOST_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.CERES_OCCATOR_OUTPOST_PIECE, 0,
					BlockBox.create(o.add(-10, -8, -10), o.add(10, 12, 10)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.CERES_OCCATOR_OUTPOST_PIECE, n);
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
			BlockState salt = GCBlocks.CERES_SALT.getDefaultState();
			BlockState ice = GCBlocks.CERES_ICE.getDefaultState();
			BlockState stone = GCBlocks.CERES_STONE.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			BlockState brick = GCBlocks.CERES_BRICKS.getDefaultState();

			// Salt ring floor
			for (int x = -7; x <= 7; x++) {
				for (int z = -7; z <= 7; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > 7.4) continue;
					BlockState floor = d > 5.2 ? salt : (d < 2.2 ? metal : ice);
					set(w, bb, o, x, 0, z, floor);
					fillSupport(w, bb, o, x, 0, z, stone, 14);
					if (d > 5.5 && d < 6.8 && r.nextFloat() < 0.35f) {
						set(w, bb, o, x, 1, z, salt);
					}
				}
			}

			// Sample shelter (south-west)
			fillBox(w, bb, o, -5, 1, -5, -1, 3, -1, brick);
			clearBox(w, bb, o, -4, 1, -4, -2, 2, -2);
			set(w, bb, o, -3, 3, -3, panel);
			set(w, bb, o, -5, 2, -3, GCBlocks.SPACE_GLASS.getDefaultState());
			set(w, bb, o, -3, 1, -5, Blocks.AIR.getDefaultState());
			set(w, bb, o, -3, 2, -5, Blocks.AIR.getDefaultState());
			set(w, bb, o, -4, 1, -3, GCBlocks.WORKER_CRATE.getDefaultState());
			set(w, bb, o, -2, 1, -3, salt);
			set(w, bb, o, -3, 1, -2, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(w, bb, o, -3, 2, -2, Blocks.SEA_LANTERN.getDefaultState());

			// Spectrometer mast (north)
			for (int y = 1; y <= 8; y++) {
				set(w, bb, o, 2, y, 3, GCBlocks.ROCKET_RED.getDefaultState());
			}
			set(w, bb, o, 2, 9, 3, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, 1, 7, 3, panel);
			set(w, bb, o, 3, 7, 3, panel);
			set(w, bb, o, 2, 7, 2, panel);
			set(w, bb, o, 2, 7, 4, GCBlocks.SPACE_GLASS.getDefaultState());
			set(w, bb, o, 2, 1, 2, metal);
			set(w, bb, o, 2, 1, 4, metal);

			// Salt sample piles
			set(w, bb, o, 4, 1, -2, salt);
			set(w, bb, o, 5, 1, -1, salt);
			set(w, bb, o, 4, 1, -1, GCBlocks.CERES_SALT_ORE.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/ceres_occator_outpost");
			placeChest(w, bb, o, r, -4, 1, -2, loot);
			placeChest(w, bb, o, r, 0, 1, 1, loot);
		}
	}
}
