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
import ru.galacticube.content.GCEntities;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * DeeDee Expedition Camp — remote landing pad, pressurized hab, ice survey tent, beacon.
 * Surface gateway for the Abyss of Oblivion expedition.
 */
public class DeedeeExpeditionCampStructure extends Structure {
	public static final Codec<DeedeeExpeditionCampStructure> CODEC = createCodec(DeedeeExpeditionCampStructure::new);

	public DeedeeExpeditionCampStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 18) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 18, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.DEEDEE_EXPEDITION_CAMP_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.DEEDEE_EXPEDITION_CAMP_PIECE, 0,
					BlockBox.create(o.add(-14, -20, -14), o.add(14, 18, 14)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.DEEDEE_EXPEDITION_CAMP_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		private BlockState metal(Random r) {
			return r.nextFloat() < 0.3f
					? GCBlocks.ROCKET_DARK.getDefaultState()
					: GCBlocks.ROCKET_METAL.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			BlockState dust = GCBlocks.DEEDEE_DUST.getDefaultState();
			BlockState stone = GCBlocks.DEEDEE_STONE.getDefaultState();
			BlockState ice = GCBlocks.DEEDEE_ICE.getDefaultState();
			BlockState ridge = GCBlocks.DEEDEE_RIDGE.getDefaultState();
			BlockState abyss = GCBlocks.DEEDEE_ABYSS_BRICKS.getDefaultState();

			// Landing apron
			for (int x = -10; x <= 10; x++) {
				for (int z = -10; z <= 10; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > 10.5) continue;
					boolean pad = Math.abs(x) <= 6 && Math.abs(z) <= 6;
					BlockState floor = pad
							? ((Math.abs(x) + Math.abs(z)) % 4 == 0
							? GCBlocks.ROCKET_DARK.getDefaultState()
							: GCBlocks.ROCKET_METAL.getDefaultState())
							: (d > 8 && (x + z) % 3 == 0 ? ice : dust);
					set(w, bb, o, x, 0, z, floor);
					fillSupport(w, bb, o, x, 0, z, stone, 18);
				}
			}

			// Pressurized hab (west)
			int hx0 = -8, hx1 = -2, hz0 = -4, hz1 = 4;
			for (int y = 1; y <= 4; y++) {
				for (int x = hx0; x <= hx1; x++) {
					for (int z = hz0; z <= hz1; z++) {
						boolean edge = x == hx0 || x == hx1 || z == hz0 || z == hz1;
						boolean door = x == hx1 && z >= -1 && z <= 1 && y <= 2;
						boolean win = (z == hz0 || z == hz1) && x >= -6 && x <= -4 && y >= 2 && y <= 3;
						if (!edge || door) {
							set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
						} else if (win) {
							set(w, bb, o, x, y, z, GCBlocks.SPACE_GLASS.getDefaultState());
						} else {
							set(w, bb, o, x, y, z, y == 4 ? metal(r) : abyss);
						}
					}
				}
			}
			for (int x = hx0 - 1; x <= hx1 + 1; x++) {
				for (int z = hz0 - 1; z <= hz1 + 1; z++) {
					set(w, bb, o, x, 5, z, metal(r));
				}
			}
			set(w, bb, o, -6, 1, -2, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(w, bb, o, -5, 1, -2, GCBlocks.WORKER_CRATE.getDefaultState());
			set(w, bb, o, -6, 1, 2, Blocks.BLAST_FURNACE.getDefaultState());
			set(w, bb, o, -4, 1, 2, ice);
			set(w, bb, o, -5, 3, 0, Blocks.SEA_LANTERN.getDefaultState());
			set(w, bb, o, -5, 3, 2, GCBlocks.DEEDEE_ABYSS_CHISELED.getDefaultState());

			// Ice survey shelter (east)
			fillBox(w, bb, o, 3, 1, -3, 8, 3, 3, GCBlocks.ROCKET_PANEL.getDefaultState());
			clearBox(w, bb, o, 4, 1, -2, 7, 2, 2);
			set(w, bb, o, 3, 2, 0, Blocks.AIR.getDefaultState());
			set(w, bb, o, 3, 1, 0, Blocks.AIR.getDefaultState());
			set(w, bb, o, 5, 1, -1, ice);
			set(w, bb, o, 6, 1, -1, GCBlocks.DEEDEE_CRATER_ICE.getDefaultState());
			set(w, bb, o, 5, 1, 1, GCBlocks.WORKER_CRATE.getDefaultState());
			set(w, bb, o, 6, 1, 1, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(w, bb, o, 5, 3, 0, Blocks.SEA_LANTERN.getDefaultState());

			// Beacon tower (south)
			for (int y = 1; y <= 11; y++) {
				set(w, bb, o, 0, y, 8, GCBlocks.ROCKET_RED.getDefaultState());
				if (y % 3 == 0) {
					set(w, bb, o, -1, y, 8, metal(r));
					set(w, bb, o, 1, y, 8, metal(r));
					set(w, bb, o, 0, y, 7, metal(r));
					set(w, bb, o, 0, y, 9, metal(r));
				}
			}
			set(w, bb, o, 0, 12, 8, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, 0, 11, 7, GCBlocks.DEEDEE_ABYSS_CHISELED.getDefaultState());

			// Ridge markers around camp
			for (int[] p : new int[][]{{-9, -8}, {9, -8}, {-9, 8}, {9, 7}}) {
				set(w, bb, o, p[0], 1, p[1], ridge);
				set(w, bb, o, p[0], 2, p[1], ridge);
			}

			Identifier loot = GalacticubeMod.id("chests/deedee_expedition_camp");
			placeChest(w, bb, o, r, -6, 1, 0, loot);
			placeChest(w, bb, o, r, -4, 1, -2, loot);
			placeChest(w, bb, o, r, 6, 1, 0, loot);

			spawnEntity(w, bb, o, r, -5, 1, 1, GCEntities.SPACE_WORKER);
		}
	}
}
