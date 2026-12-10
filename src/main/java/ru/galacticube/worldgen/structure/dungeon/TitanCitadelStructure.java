package ru.galacticube.worldgen.structure.dungeon;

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
import ru.galacticube.worldgen.structure.GCStructures;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Titan Hydrocarbon Citadel — surface fortress around a methane canal.
 * Layout (all rooms connected):
 *   Gatehouse (S) → Courtyard → West barracks / East refinery
 *                              → North canal bridge → Leviathan arena
 */
public class TitanCitadelStructure extends Structure {
	public static final Codec<TitanCitadelStructure> CODEC = createCodec(TitanCitadelStructure::new);

	public TitanCitadelStructure(Config c) {
		super(c);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = ctx.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, ctx.world(), ctx.noiseConfig());
		if (y < 20) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 20, 200), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.TITAN_CITADEL_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.TITAN_CITADEL_PIECE, 0,
					BlockBox.create(o.add(-24, -8, -28), o.add(24, 22, 28)));
			origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.TITAN_CITADEL_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		private BlockState brick(Random r) {
			return r.nextFloat() < 0.12f
					? GCBlocks.TITAN_CITADEL_CRACKED.getDefaultState()
					: GCBlocks.TITAN_CITADEL_BRICKS.getDefaultState();
		}

		private BlockState chisel() {
			return GCBlocks.TITAN_CITADEL_CHISELED.getDefaultState();
		}

		private BlockState methane() {
			return GCBlocks.METHANE_LAKE.getDefaultState();
		}

		/** Floor+walls+ceiling shell; interior cleared. */
		private void room(StructureWorldAccess w, BlockBox bb, BlockPos o, Random r,
						  int x1, int y1, int z1, int x2, int y2, int z2) {
			for (int x = x1; x <= x2; x++) {
				for (int y = y1; y <= y2; y++) {
					for (int z = z1; z <= z2; z++) {
						boolean edge = x == x1 || x == x2 || y == y1 || y == y2 || z == z1 || z == z2;
						if (edge) {
							if (!(y == y1 && r.nextFloat() < 0.05f)) {
								set(w, bb, o, x, y, z, y == y2 ? chisel() : brick(r));
							}
						} else {
							set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
						}
					}
				}
			}
			// Floor fill
			fillBox(w, bb, o, x1 + 1, y1, z1 + 1, x2 - 1, y1, z2 - 1, GCBlocks.TITAN_STONE.getDefaultState());
		}

		private void door(StructureWorldAccess w, BlockBox bb, BlockPos o,
						  int x1, int y1, int z1, int x2, int y2, int z2) {
			clearBox(w, bb, o, x1, y1, z1, x2, y2, z2);
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			Identifier loot = GalacticubeMod.id("chests/titan_citadel");
			Identifier bossLoot = GalacticubeMod.id("chests/titan_citadel_boss");

			// Tholin apron
			for (int x = -20; x <= 20; x++) {
				for (int z = -22; z <= 22; z++) {
					set(w, bb, o, x, 0, z, r.nextFloat() < 0.2f
							? GCBlocks.TITAN_THOLINS.getDefaultState()
							: GCBlocks.TITAN_DUST.getDefaultState());
					fillSupport(w, bb, o, x, 0, z, GCBlocks.TITAN_STONE.getDefaultState(), 20);
				}
			}

			// ===== Gatehouse (south) =====
			room(w, bb, o, r, -5, 0, -20, 5, 7, -14);
			door(w, bb, o, -2, 1, -20, 2, 4, -20); // outer gate
			door(w, bb, o, -2, 1, -14, 2, 4, -14); // into courtyard
			set(w, bb, o, -3, 3, -17, GCBlocks.SPACE_GLASS.getDefaultState());
			set(w, bb, o, 3, 3, -17, GCBlocks.SPACE_GLASS.getDefaultState());
			placeSpawner(w, bb, o, 0, 1, -17, GCEntities.FOG_WANDERER);

			// ===== Courtyard (open, methane canal down the middle) =====
			fillBox(w, bb, o, -12, 0, -13, 12, 0, 2, GCBlocks.TITAN_STONE.getDefaultState());
			// Outer courtyard walls (low)
			for (int x = -12; x <= 12; x++) {
				set(w, bb, o, x, 1, -13, brick(r));
				set(w, bb, o, x, 2, -13, brick(r));
				set(w, bb, o, x, 1, 2, brick(r));
				set(w, bb, o, x, 2, 2, brick(r));
			}
			for (int z = -13; z <= 2; z++) {
				set(w, bb, o, -12, 1, z, brick(r));
				set(w, bb, o, -12, 2, z, brick(r));
				set(w, bb, o, 12, 1, z, brick(r));
				set(w, bb, o, 12, 2, z, brick(r));
			}
			door(w, bb, o, -2, 1, -13, 2, 3, -13);
			door(w, bb, o, -2, 1, 2, 2, 3, 2);
			// Methane canal through courtyard
			for (int z = -12; z <= 1; z++) {
				set(w, bb, o, -1, 0, z, methane());
				set(w, bb, o, 0, 0, z, methane());
				set(w, bb, o, 1, 0, z, methane());
				set(w, bb, o, -1, -1, z, GCBlocks.METHANE_ICE.getDefaultState());
				set(w, bb, o, 0, -1, z, GCBlocks.METHANE_ICE.getDefaultState());
				set(w, bb, o, 1, -1, z, GCBlocks.METHANE_ICE.getDefaultState());
			}
			// Bridge across canal
			fillBox(w, bb, o, -2, 1, -6, 2, 1, -4, GCBlocks.ROCKET_METAL.getDefaultState());

			// ===== West barracks =====
			room(w, bb, o, r, -18, 0, -10, -13, 6, 0);
			door(w, bb, o, -13, 1, -6, -13, 4, -3); // to courtyard
			placeChest(w, bb, o, r, -16, 1, -8, loot);
			placeChest(w, bb, o, r, -15, 1, -2, loot);
			placeSpawner(w, bb, o, -16, 1, -5, GCEntities.FOG_WANDERER);
			if (r.nextFloat() < 0.8f) spawnEntity(w, bb, o, r, -15, 1, -7, GCEntities.FOG_WANDERER);

			// ===== East refinery =====
			room(w, bb, o, r, 13, 0, -10, 18, 6, 0);
			door(w, bb, o, 13, 1, -6, 13, 4, -3);
			// Glass methane tanks
			fillBox(w, bb, o, 15, 1, -8, 17, 4, -7, GCBlocks.SPACE_GLASS.getDefaultState());
			fillBox(w, bb, o, 16, 1, -8, 16, 3, -7, methane());
			fillBox(w, bb, o, 15, 1, -3, 17, 4, -2, GCBlocks.SPACE_GLASS.getDefaultState());
			fillBox(w, bb, o, 16, 1, -3, 16, 3, -2, methane());
			set(w, bb, o, 14, 1, -5, GCBlocks.WORKER_CONSOLE.getDefaultState());
			placeChest(w, bb, o, r, 17, 1, -5, loot);

			// ===== Hollow corner towers with spiral stairs (enterable) =====
			int[][] towers = {{-18, -20}, {16, -20}, {-18, 18}, {16, 18}};
			for (int[] t : towers) {
				int tx = t[0], tz = t[1];
				room(w, bb, o, r, tx, 0, tz, tx + 4, 12, tz + 4);
				// Spiral stairs up
				for (int y = 1; y <= 10; y++) {
					int sx = (y % 4 == 1) ? 1 : (y % 4 == 2) ? 2 : (y % 4 == 3) ? 2 : 1;
					int sz = (y % 4 == 1) ? 1 : (y % 4 == 2) ? 1 : (y % 4 == 3) ? 2 : 2;
					set(w, bb, o, tx + sx, y, tz + sz, GCBlocks.ROCKET_METAL.getDefaultState());
				}
				set(w, bb, o, tx + 2, 11, tz + 2, Blocks.SEA_LANTERN.getDefaultState());
			}
			// Connect SW tower to gatehouse
			door(w, bb, o, -14, 1, -18, -6, 4, -18);
			fillBox(w, bb, o, -14, 0, -19, -6, 0, -17, GCBlocks.TITAN_STONE.getDefaultState());
			fillBox(w, bb, o, -14, 1, -19, -14, 4, -17, brick(r));
			fillBox(w, bb, o, -6, 1, -19, -6, 4, -17, brick(r));
			fillBox(w, bb, o, -14, 5, -19, -6, 5, -17, chisel());
			clearBox(w, bb, o, -13, 1, -18, -7, 4, -18);
			door(w, bb, o, -18, 1, -18, -18, 4, -16); // into SW tower
			door(w, bb, o, -5, 1, -18, -5, 4, -16); // into gatehouse west

			// ===== North canal gallery → arena =====
			room(w, bb, o, r, -4, 0, 2, 4, 6, 8);
			door(w, bb, o, -2, 1, 2, 2, 4, 2); // from courtyard
			door(w, bb, o, -2, 1, 8, 2, 4, 8); // to arena
			for (int z = 3; z <= 7; z++) {
				set(w, bb, o, 0, 0, z, methane());
				set(w, bb, o, 0, -1, z, GCBlocks.METHANE_ICE.getDefaultState());
			}
			fillBox(w, bb, o, -1, 1, 5, 1, 1, 5, GCBlocks.ROCKET_METAL.getDefaultState()); // small bridge

			// ===== Leviathan arena (north) — methane pool with island =====
			room(w, bb, o, r, -10, 0, 8, 10, 9, 22);
			door(w, bb, o, -2, 1, 8, 2, 4, 8);
			// Pool floor
			fillBox(w, bb, o, -8, 0, 10, 8, 0, 20, methane());
			fillBox(w, bb, o, -8, -1, 10, 8, -1, 20, GCBlocks.METHANE_ICE.getDefaultState());
			// Island
			fillBox(w, bb, o, -3, 0, 14, 3, 0, 18, GCBlocks.TITAN_CITADEL_CHISELED.getDefaultState());
			fillBox(w, bb, o, -2, 1, 15, 2, 1, 17, chisel());
			// Bridges to island
			fillBox(w, bb, o, -1, 1, 9, 1, 1, 14, GCBlocks.ROCKET_METAL.getDefaultState());
			fillBox(w, bb, o, -1, 1, 18, 1, 1, 21, GCBlocks.ROCKET_METAL.getDefaultState());
			spawnEntity(w, bb, o, r, 0, 2, 16, GCEntities.METHANE_LEVIATHAN);
			placeChest(w, bb, o, r, -2, 2, 16, bossLoot);
			placeChest(w, bb, o, r, 2, 2, 16, bossLoot);
			placeSpawner(w, bb, o, -7, 1, 12, GCEntities.FOG_WANDERER);
			placeSpawner(w, bb, o, 7, 1, 12, GCEntities.FOG_WANDERER);

			// Connect NW/NE towers into arena sides
			door(w, bb, o, -10, 1, 18, -10, 4, 20);
			door(w, bb, o, 10, 1, 18, 10, 4, 20);
			// Short corridors tower ↔ arena
			fillBox(w, bb, o, -14, 0, 18, -10, 0, 20, GCBlocks.TITAN_STONE.getDefaultState());
			fillBox(w, bb, o, -14, 1, 18, -14, 4, 20, brick(r));
			fillBox(w, bb, o, -14, 1, 18, -11, 4, 18, brick(r));
			fillBox(w, bb, o, -14, 1, 20, -11, 4, 20, brick(r));
			fillBox(w, bb, o, -14, 5, 18, -11, 5, 20, chisel());
			clearBox(w, bb, o, -13, 1, 19, -11, 4, 19);
			door(w, bb, o, -14, 1, 18, -14, 4, 20); // into NW tower east wall... tower is -18..-14
			door(w, bb, o, -14, 1, 19, -14, 4, 21);

			fillBox(w, bb, o, 10, 0, 18, 14, 0, 20, GCBlocks.TITAN_STONE.getDefaultState());
			fillBox(w, bb, o, 14, 1, 18, 14, 4, 20, brick(r));
			fillBox(w, bb, o, 11, 1, 18, 14, 4, 18, brick(r));
			fillBox(w, bb, o, 11, 1, 20, 14, 4, 20, brick(r));
			fillBox(w, bb, o, 11, 5, 18, 14, 5, 20, chisel());
			clearBox(w, bb, o, 11, 1, 19, 13, 4, 19);

			// Courtyard ↔ barracks/refinery doors already set; open courtyard wall slots
			door(w, bb, o, -12, 1, -6, -12, 3, -3);
			door(w, bb, o, 12, 1, -6, 12, 3, -3);
		}
	}
}
