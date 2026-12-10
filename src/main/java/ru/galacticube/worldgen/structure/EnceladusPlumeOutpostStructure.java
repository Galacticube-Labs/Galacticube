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
import ru.galacticube.content.GCEntities;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Cryovolcano monitoring station: ice pad, sealed lab, airlock walkway to plume gantry.
 */
public class EnceladusPlumeOutpostStructure extends Structure {
	public static final Codec<EnceladusPlumeOutpostStructure> CODEC = createCodec(EnceladusPlumeOutpostStructure::new);

	public EnceladusPlumeOutpostStructure(Config config) {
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
		return GCStructures.ENCELADUS_PLUME_OUTPOST_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.ENCELADUS_PLUME_OUTPOST_PIECE, 0,
					BlockBox.create(o.add(-14, -10, -14), o.add(14, 16, 14)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.ENCELADUS_PLUME_OUTPOST_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.18f
					? GCBlocks.ENCELADUS_LAB_CRACKED.getDefaultState()
					: GCBlocks.ENCELADUS_LAB_BRICKS.getDefaultState();
		}

		private BlockState metal(Random r) {
			float f = r.nextFloat();
			if (f < 0.3f) return GCBlocks.ROCKET_PANEL.getDefaultState();
			if (f < 0.5f) return GCBlocks.ROCKET_DARK.getDefaultState();
			return GCBlocks.ROCKET_METAL.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			BlockState ice = GCBlocks.ENCELADUS_ICE.getDefaultState();
			BlockState packed = GCBlocks.ENCELADUS_PACKED_ICE.getDefaultState();
			BlockState frost = GCBlocks.ENCELADUS_FROST.getDefaultState();
			BlockState glass = GCBlocks.SPACE_GLASS.getDefaultState();
			BlockState plume = GCBlocks.ENCELADUS_PLUME.getDefaultState();

			// Frost apron + packed pad
			for (int x = -11; x <= 11; x++) {
				for (int z = -11; z <= 11; z++) {
					boolean pad = Math.abs(x) <= 8 && Math.abs(z) <= 8;
					set(w, bb, o, x, 0, z, pad
							? ((Math.abs(x) + Math.abs(z)) % 3 == 0 ? GCBlocks.ROCKET_DARK.getDefaultState() : GCBlocks.ROCKET_METAL.getDefaultState())
							: frost);
					fillSupport(w, bb, o, x, 0, z, packed, 18);
					if (!pad && r.nextFloat() < 0.06f) set(w, bb, o, x, 1, z, ice);
				}
			}

			// ===== Lab habitat (west) =====
			int hx0 = -8, hx1 = -1, hz0 = -5, hz1 = 4;
			for (int y = 1; y <= 5; y++) {
				for (int x = hx0; x <= hx1; x++) {
					for (int z = hz0; z <= hz1; z++) {
						boolean edge = x == hx0 || x == hx1 || z == hz0 || z == hz1;
						boolean door = x == hx1 && z >= -1 && z <= 1 && y <= 2;
						boolean win = (z == hz0 || z == hz1) && x >= -6 && x <= -3 && y >= 2 && y <= 3;
						if (!edge || door) {
							set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
						} else if (win) {
							set(w, bb, o, x, y, z, glass);
						} else {
							set(w, bb, o, x, y, z, wall(r));
						}
					}
				}
			}
			for (int x = hx0 - 1; x <= hx1 + 1; x++) {
				for (int z = hz0 - 1; z <= hz1 + 1; z++) {
					set(w, bb, o, x, 6, z, metal(r));
				}
			}
			set(w, bb, o, -6, 1, -3, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(w, bb, o, -5, 1, -3, GCBlocks.WORKER_CRATE.getDefaultState());
			set(w, bb, o, -6, 1, 2, Blocks.BLAST_FURNACE.getDefaultState());
			set(w, bb, o, -4, 1, 2, GCBlocks.PLUME_SALT_ORE.getDefaultState());
			set(w, bb, o, -5, 4, 0, Blocks.SEA_LANTERN.getDefaultState());
			set(w, bb, o, -3, 4, -2, Blocks.SEA_LANTERN.getDefaultState());
			placeChest(w, bb, o, r, -6, 1, 0, GalacticubeMod.id("chests/enceladus_plume_outpost"));
			placeChest(w, bb, o, r, -3, 1, 2, GalacticubeMod.id("chests/enceladus_plume_outpost"));

			// Airlock corridor lab → gantry
			for (int x = -1; x <= 3; x++) {
				for (int y = 1; y <= 3; y++) {
					set(w, bb, o, x, y, -1, metal(r));
					set(w, bb, o, x, y, 1, metal(r));
					set(w, bb, o, x, y, 0, Blocks.AIR.getDefaultState());
				}
				set(w, bb, o, x, 4, -1, metal(r));
				set(w, bb, o, x, 4, 0, metal(r));
				set(w, bb, o, x, 4, 1, metal(r));
			}

			// ===== Plume gantry (east) =====
			for (int x = 4; x <= 9; x++) {
				for (int z = -3; z <= 3; z++) {
					set(w, bb, o, x, 1, z, GCBlocks.ROCKET_DARK.getDefaultState());
					if (z == -3 || z == 3 || x == 4 || x == 9) {
						set(w, bb, o, x, 2, z, metal(r));
						set(w, bb, o, x, 3, z, metal(r));
					} else {
						set(w, bb, o, x, 2, z, Blocks.AIR.getDefaultState());
						set(w, bb, o, x, 3, z, Blocks.AIR.getDefaultState());
					}
				}
			}
			// Vent well + short plume
			set(w, bb, o, 7, 0, 0, GCBlocks.ENCELADUS_FISSURE.getDefaultState());
			set(w, bb, o, 7, 1, 0, Blocks.AIR.getDefaultState());
			for (int y = 2; y <= 5; y++) set(w, bb, o, 7, y, 0, plume);
			set(w, bb, o, 6, 1, 0, GCBlocks.PLUME_SALT_ORE.getDefaultState());
			set(w, bb, o, 8, 1, 0, GCBlocks.ORGANIC_ICE.getDefaultState());

			// Sample mast
			for (int y = 1; y <= 8; y++) set(w, bb, o, 9, y, -5, metal(r));
			set(w, bb, o, 9, 9, -5, GCBlocks.ENCELADUS_LAB_CHISELED.getDefaultState());
			set(w, bb, o, 8, 8, -5, glass);
			set(w, bb, o, 10, 8, -5, glass);

			placeSpawner(w, bb, o, 5, 1, -6, GCEntities.PLUME_CRAWLER);
			if (r.nextFloat() < 0.7f) spawnEntity(w, bb, o, r, -4, 1, 0, GCEntities.ICE_PARASITE);
		}
	}
}
