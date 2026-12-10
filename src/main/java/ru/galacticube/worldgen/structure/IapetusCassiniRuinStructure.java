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

/**
 * Cassini dichotomy ruin: dark-west / bright-east observatory with a shared hall and sample vault.
 */
public class IapetusCassiniRuinStructure extends Structure {
	public static final Codec<IapetusCassiniRuinStructure> CODEC = createCodec(IapetusCassiniRuinStructure::new);

	public IapetusCassiniRuinStructure(Config config) {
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
		return GCStructures.IAPETUS_CASSINI_RUIN_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.IAPETUS_CASSINI_RUIN_PIECE, 0,
					BlockBox.create(o.add(-14, -8, -12), o.add(14, 12, 12)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.IAPETUS_CASSINI_RUIN_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		private BlockState tone(int x, Random r) {
			if (x < 0) {
				return r.nextFloat() < 0.15f
						? GCBlocks.IAPETUS_RIDGE_ROCK.getDefaultState()
						: GCBlocks.IAPETUS_DARK_REGOLITH.getDefaultState();
			}
			return r.nextFloat() < 0.15f
					? GCBlocks.IAPETUS_STONE.getDefaultState()
					: GCBlocks.IAPETUS_BRIGHT_ICE.getDefaultState();
		}

		/** Hollow room shell; door openings cleared after. */
		private void shell(StructureWorldAccess w, BlockBox bb, BlockPos o, Random r,
						   int x1, int y1, int z1, int x2, int y2, int z2) {
			for (int x = x1; x <= x2; x++) {
				for (int y = y1; y <= y2; y++) {
					for (int z = z1; z <= z2; z++) {
						boolean edge = x == x1 || x == x2 || y == y1 || y == y2 || z == z1 || z == z2;
						if (edge) {
							if (r.nextFloat() > 0.08f) set(w, bb, o, x, y, z, tone(x, r));
						} else {
							set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
						}
					}
				}
			}
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			BlockState ridge = GCBlocks.IAPETUS_RIDGE_ROCK.getDefaultState();
			BlockState glass = GCBlocks.SPACE_GLASS.getDefaultState();

			// Ridge foundation spanning the dichotomy
			for (int x = -11; x <= 11; x++) {
				for (int z = -9; z <= 9; z++) {
					set(w, bb, o, x, 0, z, ridge);
					fillSupport(w, bb, o, x, 0, z, GCBlocks.IAPETUS_STONE.getDefaultState(), 16);
				}
			}
			// Painted dichotomy stripe on floor
			for (int z = -8; z <= 8; z++) {
				for (int x = -10; x < 0; x++) set(w, bb, o, x, 0, z, GCBlocks.IAPETUS_DARK_REGOLITH.getDefaultState());
				for (int x = 1; x <= 10; x++) set(w, bb, o, x, 0, z, GCBlocks.IAPETUS_BRIGHT_ICE.getDefaultState());
				set(w, bb, o, 0, 0, z, ridge);
			}

			// West dark observatory
			shell(w, bb, o, r, -10, 1, -6, -2, 6, 5);
			clearBox(w, bb, o, -2, 2, -1, -2, 4, 1); // door to hall
			set(w, bb, o, -9, 3, -6, glass);
			set(w, bb, o, -8, 3, -6, glass);
			set(w, bb, o, -7, 3, -6, glass);
			set(w, bb, o, -6, 1, 0, GCBlocks.CASSINI_REGOLITH_ORE.getDefaultState());
			set(w, bb, o, -5, 1, 3, GCBlocks.CASSINI_REGOLITH_ORE.getDefaultState());
			placeChest(w, bb, o, r, -8, 1, 2, GalacticubeMod.id("chests/iapetus_cassini_ruin"));
			set(w, bb, o, -7, 5, 0, Blocks.SEA_LANTERN.getDefaultState());

			// East bright archive
			shell(w, bb, o, r, 2, 1, -6, 10, 6, 5);
			clearBox(w, bb, o, 2, 2, -1, 2, 4, 1); // door to hall
			set(w, bb, o, 7, 3, 5, glass);
			set(w, bb, o, 8, 3, 5, glass);
			set(w, bb, o, 9, 3, 5, glass);
			set(w, bb, o, 6, 1, -3, GCBlocks.IAPETUS_BRIGHT_ICE.getDefaultState());
			placeChest(w, bb, o, r, 8, 1, -2, GalacticubeMod.id("chests/iapetus_cassini_ruin"));
			set(w, bb, o, 7, 5, 0, Blocks.SEA_LANTERN.getDefaultState());

			// Central connecting hall (ridge spine)
			shell(w, bb, o, r, -2, 1, -3, 2, 5, 3);
			clearBox(w, bb, o, -2, 2, -1, -2, 4, 1);
			clearBox(w, bb, o, 2, 2, -1, 2, 4, 1);
			clearBox(w, bb, o, -1, 2, -3, 1, 4, -3); // south entrance
			set(w, bb, o, 0, 1, 0, GCBlocks.CASSINI_REGOLITH_ORE.getDefaultState());
			set(w, bb, o, 0, 4, 0, Blocks.SEA_LANTERN.getDefaultState());

			// Collapsed dome ring above hall
			for (int a = 0; a < 8; a++) {
				double ang = a * Math.PI / 4.0;
				int dx = (int) Math.round(Math.cos(ang) * 3);
				int dz = (int) Math.round(Math.sin(ang) * 2);
				if (r.nextFloat() < 0.7f) set(w, bb, o, dx, 6, dz, ridge);
			}

			// North sample vault attached to hall
			shell(w, bb, o, r, -3, 1, 3, 3, 5, 8);
			clearBox(w, bb, o, -1, 2, 3, 1, 4, 3); // door from hall
			set(w, bb, o, -2, 1, 6, GCBlocks.CASSINI_REGOLITH_ORE.getDefaultState());
			set(w, bb, o, 2, 1, 6, GCBlocks.CASSINI_REGOLITH_ORE.getDefaultState());
			placeChest(w, bb, o, r, 0, 1, 7, GalacticubeMod.id("chests/iapetus_cassini_ruin"));
		}
	}
}
