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
 * Solar Crypt — crater shaft into a connected radial vault (3-wide spokes into every chamber).
 */
public class MercuryCryptStructure extends Structure {
	public static final Codec<MercuryCryptStructure> CODEC = createCodec(MercuryCryptStructure::new);

	public MercuryCryptStructure(Config c) {
		super(c);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = ctx.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, ctx.world(), ctx.noiseConfig());
		if (y < 40) return Optional.empty();
		y = MathHelper.clamp(y, 48, 200);
		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, c ->
				c.addPiece(new Piece(ctx.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MERCURY_CRYPT_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.MERCURY_CRYPT_PIECE, 0,
					BlockBox.create(o.add(-22, -30, -22), o.add(22, 10, 22)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.MERCURY_CRYPT_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			float f = r.nextFloat();
			if (f < 0.18f) return GCBlocks.MERCURY_CRYPT_CRACKED.getDefaultState();
			if (f < 0.28f) return GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState();
			return GCBlocks.MERCURY_CRYPT_BRICKS.getDefaultState();
		}

		private void ring(StructureWorldAccess w, BlockBox bb, BlockPos o, int y, int rMin, int rMax, BlockState st) {
			for (int x = -rMax; x <= rMax; x++) {
				for (int z = -rMax; z <= rMax; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d >= rMin && d <= rMax + 0.55) set(w, bb, o, x, y, z, st);
				}
			}
		}

		private void disk(StructureWorldAccess w, BlockBox bb, BlockPos o, int y, int r, BlockState st) {
			for (int x = -r; x <= r; x++) {
				for (int z = -r; z <= r; z++) {
					if (x * x + z * z <= r * r) set(w, bb, o, x, y, z, st);
				}
			}
		}

		private void clearCylinder(StructureWorldAccess w, BlockBox bb, BlockPos o, int y0, int y1, int r) {
			for (int y = y0; y <= y1; y++) {
				for (int x = -r; x <= r; x++) {
					for (int z = -r; z <= r; z++) {
						if (x * x + z * z <= r * r) set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
				}
			}
		}

		/** Carve a 3-wide tunnel along a ray so chambers stay connected. */
		private void carveSpoke(StructureWorldAccess w, BlockBox bb, BlockPos o, double ang,
								int d0, int d1, int y0, int y1, Random r) {
			double cos = Math.cos(ang);
			double sin = Math.sin(ang);
			double px = -sin; // perpendicular
			double pz = cos;
			for (int d = d0; d <= d1; d++) {
				int cx = (int) Math.round(cos * d);
				int cz = (int) Math.round(sin * d);
				for (int s = -1; s <= 1; s++) {
					int x = cx + (int) Math.round(px * s);
					int z = cz + (int) Math.round(pz * s);
					set(w, bb, o, x, y0 - 1, z, GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState());
					for (int y = y0; y <= y1; y++) {
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
					// side walls outside the 3-wide path
					int wx = cx + (int) Math.round(px * 2);
					int wz = cz + (int) Math.round(pz * 2);
					int wx2 = cx - (int) Math.round(px * 2);
					int wz2 = cz - (int) Math.round(pz * 2);
					for (int y = y0; y <= y1; y++) {
						set(w, bb, o, wx, y, wz, wall(r));
						set(w, bb, o, wx2, y, wz2, wall(r));
					}
				}
			}
		}

		private void chamber(StructureWorldAccess w, BlockBox bb, BlockPos o, int cx, int cz,
							 int vaultY, Random r, boolean loot) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					set(w, bb, o, cx + dx, vaultY, cz + dz, GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState());
					for (int y = vaultY + 1; y <= vaultY + 4; y++) {
						boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
						if (edge && !(dx == 0 || dz == 0)) {
							set(w, bb, o, cx + dx, y, cz + dz, wall(r));
						} else {
							set(w, bb, o, cx + dx, y, cz + dz, Blocks.AIR.getDefaultState());
						}
					}
					set(w, bb, o, cx + dx, vaultY + 5, cz + dz, wall(r));
				}
			}
			// Open doorway toward center (already cleared by spoke); ensure opening on inner face
			double ang = Math.atan2(cz, cx);
			int ix = cx - (int) Math.round(Math.cos(ang) * 2);
			int iz = cz - (int) Math.round(Math.sin(ang) * 2);
			for (int y = vaultY + 1; y <= vaultY + 3; y++) {
				set(w, bb, o, ix, y, iz, Blocks.AIR.getDefaultState());
			}
			if (loot) {
				placeChest(w, bb, o, r, cx, vaultY + 1, cz, GalacticubeMod.id("chests/mercury_crypt"));
			} else {
				placeSpawner(w, bb, o, cx, vaultY + 1, cz, GCEntities.CRYSTAL_DRONE);
			}
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			int vaultY = -14;
			int R = 15;

			// Surface crater
			for (int rad = 4; rad <= 10; rad++) {
				ring(w, bb, o, 0, rad, rad, GCBlocks.MERCURY_DUST.getDefaultState());
				ring(w, bb, o, 1, rad, rad, GCBlocks.MERCURY_STONE.getDefaultState());
			}
			clearCylinder(w, bb, o, -1, 2, 3);
			disk(w, bb, o, -1, 4, GCBlocks.MERCURY_STONE.getDefaultState());

			// Shaft: continuous 3-radius clear into vault
			for (int y = -1; y >= vaultY; y--) {
				ring(w, bb, o, y, 3, 3, wall(r));
			}
			clearCylinder(w, bb, o, vaultY, 2, 2);

			// Vault shell
			disk(w, bb, o, vaultY, R + 1, GCBlocks.MERCURY_STONE.getDefaultState());
			disk(w, bb, o, vaultY, R, GCBlocks.MERCURY_CRYPT_BRICKS.getDefaultState());
			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					if (x * x + z * z <= R * R && (((x + z) & 3) == 0)) {
						set(w, bb, o, x, vaultY, z, GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState());
					}
				}
			}
			for (int y = vaultY + 1; y <= vaultY + 8; y++) {
				ring(w, bb, o, y, R, R, wall(r));
			}
			for (int rad = 0; rad <= R; rad++) {
				ring(w, bb, o, vaultY + 9 - rad / 3, rad, rad, wall(r));
			}
			// Open interior first
			clearCylinder(w, bb, o, vaultY + 1, vaultY + 7, R - 1);

			// Central hub (open, connects all spokes)
			clearCylinder(w, bb, o, vaultY + 1, vaultY + 6, 4);
			disk(w, bb, o, vaultY, 4, GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState());
			set(w, bb, o, 0, vaultY + 1, 0, Blocks.GLOWSTONE.getDefaultState());
			set(w, bb, o, 0, vaultY + 2, 0, GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState());
			set(w, bb, o, 0, vaultY + 3, 0, Blocks.GLOWSTONE.getDefaultState());
			set(w, bb, o, 0, vaultY + 4, 0, Blocks.SHROOMLIGHT.getDefaultState());

			// Pillars OUTSIDE spoke paths (offset so corridors stay open)
			for (int i = 0; i < 6; i++) {
				double ang = i * Math.PI / 3.0 + Math.PI / 12.0;
				int px = (int) Math.round(Math.cos(ang) * 6);
				int pz = (int) Math.round(Math.sin(ang) * 6);
				for (int y = vaultY + 1; y <= vaultY + 6; y++) {
					set(w, bb, o, px, y, pz, GCBlocks.MERCURY_CRYPT_CHISELED.getDefaultState());
				}
			}

			// Eight connected spokes + tip chambers
			for (int i = 0; i < 8; i++) {
				double ang = i * Math.PI / 4.0;
				carveSpoke(w, bb, o, ang, 3, R - 3, vaultY + 1, vaultY + 4, r);
				int ex = (int) Math.round(Math.cos(ang) * (R - 3));
				int ez = (int) Math.round(Math.sin(ang) * (R - 3));
				chamber(w, bb, o, ex, ez, vaultY, r, i % 2 == 0);
			}

			// Boss room on north spoke — open into corridor
			for (int x = -4; x <= 4; x++) {
				for (int z = 7; z <= 13; z++) {
					set(w, bb, o, x, vaultY, z, GCBlocks.MERCURY_CRYPT_BRICKS.getDefaultState());
					for (int y = vaultY + 1; y <= vaultY + 5; y++) {
						boolean wallEdge = Math.abs(x) == 4 || z == 13;
						boolean door = z == 7 && Math.abs(x) <= 1;
						if (wallEdge && !door) {
							set(w, bb, o, x, y, z, wall(r));
						} else {
							set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
						}
					}
					set(w, bb, o, x, vaultY + 6, z, wall(r));
				}
			}
			// Force open doorway into north spoke
			for (int z = 5; z <= 8; z++) {
				for (int x = -1; x <= 1; x++) {
					for (int y = vaultY + 1; y <= vaultY + 4; y++) {
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
				}
			}
			set(w, bb, o, 0, vaultY + 1, 11, Blocks.GLOWSTONE.getDefaultState());
			placeSpawner(w, bb, o, 0, vaultY + 1, 10, GCEntities.SOLAR_WARDEN);
			Identifier bossLoot = GalacticubeMod.id("chests/mercury_crypt_boss");
			placeChest(w, bb, o, r, -2, vaultY + 1, 12, bossLoot);
			placeChest(w, bb, o, r, 2, vaultY + 1, 12, bossLoot);

			// Re-open shaft into vault after dome build
			clearCylinder(w, bb, o, vaultY + 1, 2, 2);
		}
	}
}
