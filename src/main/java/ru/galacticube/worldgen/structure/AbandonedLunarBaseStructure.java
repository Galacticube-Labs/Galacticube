package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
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
 * Старая заброшенная лунная база — обветшавший хабитат с паутиной, костями, черепами и лутом
 * для апгрейда ракеты.
 */
public class AbandonedLunarBaseStructure extends Structure {
	public static final Codec<AbandonedLunarBaseStructure> CODEC = createCodec(AbandonedLunarBaseStructure::new);

	public AbandonedLunarBaseStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		int x = chunkPos.getStartX() + 8;
		int z = chunkPos.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 16) return Optional.empty();
		y = MathHelper.clamp(y, 16, 240);
		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new AbandonedLunarBasePiece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.ABANDONED_LUNAR_BASE_TYPE;
	}

	public static class AbandonedLunarBasePiece extends StructurePiece {
		private final BlockPos origin;

		public AbandonedLunarBasePiece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.ABANDONED_LUNAR_BASE_PIECE, 0,
					BlockBox.create(origin.add(-14, -36, -14), origin.add(14, 14, 14)));
			this.origin = origin;
		}

		public AbandonedLunarBasePiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.ABANDONED_LUNAR_BASE_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			float f = r.nextFloat();
			if (f < 0.25f) return GCBlocks.ROCKET_PANEL.getDefaultState();
			if (f < 0.40f) return GCBlocks.ROCKET_DARK.getDefaultState();
			if (f < 0.55f) return GCBlocks.LUNAR_BRICKS_CRACKED.getDefaultState();
			return GCBlocks.ROCKET_METAL.getDefaultState();
		}

		private boolean ruined(Random r, float chance) {
			return r.nextFloat() < chance;
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			int R = 10;
			int H = 5;
			BlockPos origin = snapToSurface(world, this.origin);

			// Platform / pad + foundation (no floating)
			for (int x = -R - 2; x <= R + 2; x++) {
				for (int z = -R - 2; z <= R + 2; z++) {
					BlockState pad = (Math.abs(x) <= R && Math.abs(z) <= R)
							? GCBlocks.ROCKET_METAL.getDefaultState()
							: GCBlocks.LUNAR_DUST.getDefaultState();
					if (ruined(random, 0.12f)) pad = GCBlocks.LUNAR_DUST.getDefaultState();
					set(world, chunkBox, origin, x, 0, z, pad);
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.LUNAR_STONE.getDefaultState(), 20);
				}
			}

			// Habitat shell
			for (int y = 1; y <= H; y++) {
				for (int x = -R; x <= R; x++) {
					for (int z = -R; z <= R; z++) {
						boolean edge = x == -R || x == R || z == -R || z == R;
						boolean door = z == R && Math.abs(x) <= 1 && y <= 2;
						boolean window = y == 3 && (
								(z == -R && (x == -5 || x == 0 || x == 5)) ||
								(z == R && (x == -5 || x == 5)) ||
								(x == -R && (z == -5 || z == 0 || z == 5)) ||
								(x == R && (z == -5 || z == 0 || z == 5)));
						if (!edge) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
							continue;
						}
						if (door) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (window && !ruined(random, 0.35f)) {
							set(world, chunkBox, origin, x, y, z, GCBlocks.SPACE_GLASS.getDefaultState());
						} else if (ruined(random, y >= 4 ? 0.35f : 0.12f)) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else {
							set(world, chunkBox, origin, x, y, z, wall(random));
						}
					}
				}
			}

			// Roof (partially collapsed)
			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					if (ruined(random, 0.28f) || (x > 3 && z < -3 && ruined(random, 0.55f))) {
						set(world, chunkBox, origin, x, H + 1, z, Blocks.AIR.getDefaultState());
					} else {
						set(world, chunkBox, origin, x, H + 1, z,
								random.nextFloat() < 0.3f
										? GCBlocks.ROCKET_DARK.getDefaultState()
										: GCBlocks.ROCKET_PANEL.getDefaultState());
					}
				}
			}

			// Interior partition (storage vs habitat)
			for (int y = 1; y <= 3; y++) {
				for (int z = -R + 1; z <= -2; z++) {
					if (z == -6 && y <= 2) continue; // doorway
					if (!ruined(random, 0.2f)) {
						set(world, chunkBox, origin, 0, y, z, wall(random));
					}
				}
			}

			// Debris / atmosphere
			scatterDebris(world, chunkBox, origin, random, R);

			// Furniture remnants
			set(world, chunkBox, origin, -6, 1, -6, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, -7, 1, -5, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -5, 1, -7, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 6, 1, -7, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 7, 1, 4, Blocks.CRAFTING_TABLE.getDefaultState());
			set(world, chunkBox, origin, 5, 1, 6, Blocks.FURNACE.getDefaultState());

			// Sparse lights (some broken → air)
			if (!ruined(random, 0.4f)) set(world, chunkBox, origin, -8, 4, -8, Blocks.SEA_LANTERN.getDefaultState());
			if (!ruined(random, 0.4f)) set(world, chunkBox, origin, 8, 4, -8, Blocks.SEA_LANTERN.getDefaultState());
			if (!ruined(random, 0.5f)) set(world, chunkBox, origin, -8, 4, 8, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, 0, 4, 0, Blocks.SOUL_LANTERN.getDefaultState());

			// External landing pad marker / wrecked strut
			for (int y = 1; y <= 3; y++) {
				if (!ruined(random, 0.3f)) {
					set(world, chunkBox, origin, R + 3, y, 0, GCBlocks.ROCKET_RED.getDefaultState());
				}
			}
			set(world, chunkBox, origin, R + 2, 1, 1, GCBlocks.ROCKET_METAL.getDefaultState());
			set(world, chunkBox, origin, R + 2, 1, -1, GCBlocks.ROCKET_METAL.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/abandoned_lunar_base");
			Identifier rare = GalacticubeMod.id("chests/abandoned_lunar_base_rare");
			placeChest(world, chunkBox, origin, random, -7, 1, -7, loot);
			placeChest(world, chunkBox, origin, random, 7, 1, -6, loot);
			placeChest(world, chunkBox, origin, random, 6, 1, 7, loot);
			placeChest(world, chunkBox, origin, random, -3, 1, 7, rare);
			placeChest(world, chunkBox, origin, random, 3, 1, -3, rare);
		}

		private void scatterDebris(StructureWorldAccess world, BlockBox chunkBox, BlockPos origin, Random random, int R) {
			for (int i = 0; i < 55; i++) {
				int x = random.nextBetween(-R + 1, R - 1);
				int z = random.nextBetween(-R + 1, R - 1);
				int y = 1;
				float roll = random.nextFloat();
				if (roll < 0.45f) {
					set(world, chunkBox, origin, x, y, z, Blocks.COBWEB.getDefaultState());
					if (random.nextFloat() < 0.25f) {
						set(world, chunkBox, origin, x, y + 1, z, Blocks.COBWEB.getDefaultState());
					}
				} else if (roll < 0.70f) {
					set(world, chunkBox, origin, x, y, z, Blocks.BONE_BLOCK.getDefaultState());
				} else if (roll < 0.85f) {
					BlockState skull = Blocks.SKELETON_SKULL.getDefaultState()
							.with(SkullBlock.ROTATION, random.nextInt(16));
					set(world, chunkBox, origin, x, y, z, skull);
				} else if (roll < 0.92f) {
					set(world, chunkBox, origin, x, y, z, Blocks.SOUL_SAND.getDefaultState());
				} else {
					set(world, chunkBox, origin, x, y, z, GCBlocks.LUNAR_DUST.getDefaultState());
				}
			}
			for (int i = 0; i < 18; i++) {
				int x = random.nextBetween(-R + 1, R - 1);
				int z = random.nextBetween(-R + 1, R - 1);
				set(world, chunkBox, origin, x, 4, z, Blocks.COBWEB.getDefaultState());
			}
		}
	}
}
