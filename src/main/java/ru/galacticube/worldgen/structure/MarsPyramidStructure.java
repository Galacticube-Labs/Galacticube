package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.*;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCEntities;

import java.util.Optional;

/**
 * Марсианская заброшенная пирамида Янинов.
 * Полу-разрушенная, полу-заметённая марсианской пылью.
 * Содержит коридоры, ловушки, комнату босса с Песчаным Големом и мумий.
 */
public class MarsPyramidStructure extends Structure {
	public static final Codec<MarsPyramidStructure> CODEC = createCodec(MarsPyramidStructure::new);

	public MarsPyramidStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		Random random = context.random();

		int x = chunkPos.getStartX() + random.nextInt(16);
		int z = chunkPos.getStartZ() + random.nextInt(16);
		// Pyramid partially above/below ground. Mars surface ~Y=64, base at ~Y=50
		int y = 50 + random.nextInt(5);

		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, (collector) -> {
			collector.addPiece(new MarsPyramidPiece(context.structureTemplateManager(), pos, random));
		}));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MARS_PYRAMID_TYPE;
	}

	// ─────────────────────────────────────────────────────────────
	// STRUCTURE PIECE
	// ─────────────────────────────────────────────────────────────
	public static class MarsPyramidPiece extends StructurePiece {
		private final BlockPos origin;
		private final Random random;

		public MarsPyramidPiece(StructureTemplateManager manager, BlockPos origin, Random random) {
			super(GCStructurePieces.MARS_PYRAMID_PIECE, 0,
					BlockBox.create(origin.add(-30, -8, -30), origin.add(30, 28, 32)));
			this.origin = origin;
			this.random = random;
		}

		public MarsPyramidPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.MARS_PYRAMID_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OriginX"), nbt.getInt("OriginY"), nbt.getInt("OriginZ"));
			this.random = Random.create();
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OriginX", this.origin.getX());
			nbt.putInt("OriginY", this.origin.getY());
			nbt.putInt("OriginZ", this.origin.getZ());
		}

		private BlockState getRandomPyramidBlock(Random rand) {
			float f = rand.nextFloat();
			if (f < 0.15f) return GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState();
			if (f < 0.30f) return GCBlocks.MARS_PYRAMID_SANDSTONE.getDefaultState();
			return GCBlocks.MARS_PYRAMID_BRICKS.getDefaultState();
		}

		private void setBlock(StructureWorldAccess world, BlockBox chunkBox, int x, int y, int z, BlockState state) {
			BlockPos.Mutable mutable = new BlockPos.Mutable();
			mutable.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
			if (chunkBox.contains(mutable)) {
				world.setBlockState(mutable, state, 2);
			}
		}

		private void fillBox(StructureWorldAccess world, BlockBox chunkBox,
							 int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
			BlockPos.Mutable mutable = new BlockPos.Mutable();
			for (int x = x1; x <= x2; x++) {
				for (int y = y1; y <= y2; y++) {
					for (int z = z1; z <= z2; z++) {
						mutable.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
						if (chunkBox.contains(mutable)) {
							world.setBlockState(mutable, state, 2);
						}
					}
				}
			}
		}

		private void clearBox(StructureWorldAccess world, BlockBox chunkBox,
							  int x1, int y1, int z1, int x2, int y2, int z2) {
			fillBox(world, chunkBox, x1, y1, z1, x2, y2, z2, Blocks.AIR.getDefaultState());
		}

		/**
		 * Проверяет, нужно ли "разрушить" этот блок (для эффекта полу-разрушения).
		 * Чем выше блок, тем больше шанс разрушения. Угол пирамиды «обрушен» сильнее.
		 */
		private boolean shouldDestroy(Random rand, int x, int y, int z) {
			// Destruction chance increases with height and proximity to NE corner
			float heightFactor = Math.max(0, y - 8) * 0.04f; // Above layer 8, increasingly destroyed
			float cornerFactor = 0;
			if (x > 5 && z < -5) {
				cornerFactor = 0.25f; // NE corner is more damaged
			}
			return rand.nextFloat() < (heightFactor + cornerFactor);
		}

		/**
		 * Проверяет, нужно ли "заметить" этот блок марсианской пылью.
		 * Нижние уровни и наружные блоки засыпаны.
		 */
		private boolean shouldBuryWithDust(Random rand, int y, int distFromCenter) {
			if (y > 3) return false;
			float chance = (3 - y) * 0.15f + distFromCenter * 0.01f;
			return rand.nextFloat() < chance;
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos.Mutable mutable = new BlockPos.Mutable();

			// ═══════════════════════════════════════════
			// 1. PYRAMID EXTERIOR — stepped pyramid shape
			// Base: 40x40 at y=0, each level shrinks by 2 on each side, 4 blocks tall per step
			// Total: 5 steps → height ~20 blocks
			// ═══════════════════════════════════════════
			int baseHalf = 20; // Half of 40
			int numSteps = 5;
			int stepHeight = 4;

			for (int step = 0; step < numSteps; step++) {
				int half = baseHalf - step * 4; // 20, 16, 12, 8, 4
				int yStart = step * stepHeight;
				int yEnd = yStart + stepHeight - 1;

				for (int x = -half; x <= half; x++) {
					for (int z = -half; z <= half; z++) {
						for (int y = yStart; y <= yEnd; y++) {
							// Only build the shell (outer layer) except for the first step (solid base)
							boolean isShell = (step == 0 && y == yStart) ||
									Math.abs(x) == half || Math.abs(z) == half ||
									y == yEnd;

							if (isShell || (step == 0 && y <= yStart + 1)) {
								// Check destruction
								if (!shouldDestroy(random, x, y, z)) {
									setBlock(world, chunkBox, x, y, z, getRandomPyramidBlock(random));
								}
							}
						}
					}
				}
			}

			// Top cap (flat top with chiseled block)
			int topY = numSteps * stepHeight;
			for (int x = -2; x <= 2; x++) {
				for (int z = -2; z <= 2; z++) {
					if (!shouldDestroy(random, x, topY, z)) {
						setBlock(world, chunkBox, x, topY, z, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
					}
				}
			}

			// ═══════════════════════════════════════════
			// 2. RUINED ENTRANCE + INTERNAL CORRIDORS
			// ═══════════════════════════════════════════

			// ---- Разрушенный вход (южная сторона) ----
			// Входной портал: два массивных столба + перекладина сверху
			// Часть обрушена, засыпана пылью
			// Внешний портал перед пирамидой (z от -24 до -20)
			// Левый столб (частично цел)
			for (int y = 0; y <= 5; y++) {
				setBlock(world, chunkBox, -3, y, -23, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				setBlock(world, chunkBox, -3, y, -22, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
			}
			// Правый столб (обрушен наполовину)
			for (int y = 0; y <= 3; y++) {
				setBlock(world, chunkBox, 3, y, -23, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				setBlock(world, chunkBox, 3, y, -22, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
			}
			// Обломки правого столба на земле
			setBlock(world, chunkBox, 4, 0, -23, GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState());
			setBlock(world, chunkBox, 4, 0, -22, GCBlocks.MARS_PYRAMID_SANDSTONE.getDefaultState());
			setBlock(world, chunkBox, 5, 0, -23, GCBlocks.MARS_DUST.getDefaultState());
			setBlock(world, chunkBox, 3, 0, -24, GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState());

			// Перекладина над входом (частично обрушена)
			setBlock(world, chunkBox, -2, 5, -23, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			setBlock(world, chunkBox, -1, 5, -23, GCBlocks.MARS_PYRAMID_BRICKS.getDefaultState());
			setBlock(world, chunkBox, 0, 5, -23, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			// Правая часть перекладины обрушена — обломки на полу
			setBlock(world, chunkBox, 1, 0, -23, GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState());
			setBlock(world, chunkBox, 2, 0, -24, GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState());
			setBlock(world, chunkBox, 1, 1, -23, GCBlocks.MARS_DUST.getDefaultState());

			// Пандус-лестница из пыли перед входом (засыпано)
			for (int z = -26; z <= -23; z++) {
				for (int x = -2; x <= 2; x++) {
					int driftH = (-26 - z) < 0 ? 0 : Math.abs(-26 - z);
					if (driftH > 0) {
						for (int dy = 0; dy < driftH && dy < 3; dy++) {
							setBlock(world, chunkBox, x, dy, z, GCBlocks.MARS_DUST.getDefaultState());
						}
					}
				}
			}
			// Немного песка у порога входа
			for (int x = -1; x <= 1; x++) {
				setBlock(world, chunkBox, x, 0, -22, GCBlocks.MARS_DUST.getDefaultState());
				if (random.nextFloat() < 0.5f) {
					setBlock(world, chunkBox, x, 0, -21, GCBlocks.MARS_DUST.getDefaultState());
				}
			}

			// Декоративные резные блоки у входа (остатки облицовки)
			setBlock(world, chunkBox, -3, 0, -24, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			setBlock(world, chunkBox, -3, 1, -24, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());

			// ---- Основной коридор (от входа внутрь) ----
			// Main entrance corridor (south side, y=1 to y=3, z from -21 to 0)
			clearBox(world, chunkBox, -2, 1, -21, 2, 3, 0);

			// Entrance pillars (некоторые разрушены)
			for (int z = -20; z <= -2; z += 4) {
				// Левые столбы — целы
				setBlock(world, chunkBox, -2, 1, z, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				setBlock(world, chunkBox, -2, 2, z, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				setBlock(world, chunkBox, -2, 3, z, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				// Правые столбы — часть обрушены
				if (random.nextFloat() < 0.7f) {
					setBlock(world, chunkBox, 2, 1, z, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
					setBlock(world, chunkBox, 2, 2, z, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
					if (random.nextFloat() < 0.5f) {
						setBlock(world, chunkBox, 2, 3, z, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
					}
				} else {
					// Разрушенный столб — обломок
					setBlock(world, chunkBox, 2, 1, z, GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState());
				}
			}

			// Cross corridor (east-west at z=0)
			clearBox(world, chunkBox, -16, 1, -2, 16, 3, 2);

			// North corridor to boss room
			clearBox(world, chunkBox, -2, 1, 0, 2, 3, 14);

			// ═══════════════════════════════════════════
			// 3. TREASURE ROOMS (east and west)
			// ═══════════════════════════════════════════
			// West treasure room
			clearBox(world, chunkBox, -16, 1, -5, -10, 4, 5);
			// Floor decoration
			for (int x = -15; x <= -11; x++) {
				for (int z = -4; z <= 4; z++) {
					if ((x + z) % 3 == 0) {
						setBlock(world, chunkBox, x, 0, z, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
					}
				}
			}

			// East treasure room
			clearBox(world, chunkBox, 10, 1, -5, 16, 4, 5);
			for (int x = 11; x <= 15; x++) {
				for (int z = -4; z <= 4; z++) {
					if ((x + z) % 3 == 0) {
						setBlock(world, chunkBox, x, 0, z, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
					}
				}
			}

			// ═══════════════════════════════════════════
			// 4. BOSS ROOM (center-north, larger)
			// ═══════════════════════════════════════════
			int bossMinX = -8, bossMaxX = 8;
			int bossMinZ = 6, bossMaxZ = 18;
			int bossFloorY = 0, bossCeilY = 7;

			// Clear boss room interior
			clearBox(world, chunkBox, bossMinX + 1, bossFloorY + 1, bossMinZ + 1,
					bossMaxX - 1, bossCeilY - 1, bossMaxZ - 1);

			// Boss room floor
			for (int x = bossMinX; x <= bossMaxX; x++) {
				for (int z = bossMinZ; z <= bossMaxZ; z++) {
					setBlock(world, chunkBox, x, bossFloorY, z, GCBlocks.MARS_PYRAMID_BRICKS.getDefaultState());
				}
			}

			// Boss room walls
			for (int y = bossFloorY; y <= bossCeilY; y++) {
				for (int x = bossMinX; x <= bossMaxX; x++) {
					setBlock(world, chunkBox, x, y, bossMinZ, getRandomPyramidBlock(random));
					setBlock(world, chunkBox, x, y, bossMaxZ, getRandomPyramidBlock(random));
				}
				for (int z = bossMinZ; z <= bossMaxZ; z++) {
					setBlock(world, chunkBox, bossMinX, y, z, getRandomPyramidBlock(random));
					setBlock(world, chunkBox, bossMaxX, y, z, getRandomPyramidBlock(random));
				}
			}

			// Boss room ceiling
			for (int x = bossMinX; x <= bossMaxX; x++) {
				for (int z = bossMinZ; z <= bossMaxZ; z++) {
					setBlock(world, chunkBox, x, bossCeilY, z, getRandomPyramidBlock(random));
				}
			}

			// Boss room entrance (clear wall at z=bossMinZ, center)
			clearBox(world, chunkBox, -2, 1, bossMinZ, 2, 4, bossMinZ);

			// Boss room pillars with chiseled tops
			int[][] bossPillars = {{-6, 8}, {-6, 16}, {6, 8}, {6, 16}};
			for (int[] p : bossPillars) {
				for (int y = 1; y <= 6; y++) {
					setBlock(world, chunkBox, p[0], y, p[1], GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				}
				setBlock(world, chunkBox, p[0], 6, p[1], GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			}

			// Central altar platform in boss room
			for (int x = -2; x <= 2; x++) {
				for (int z = 10; z <= 14; z++) {
					setBlock(world, chunkBox, x, 1, z, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
				}
			}
			// Raised center of altar
			for (int x = -1; x <= 1; x++) {
				for (int z = 11; z <= 13; z++) {
					setBlock(world, chunkBox, x, 2, z, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
				}
			}

			// ═══════════════════════════════════════════
			// 5. SAND BURIAL — lower edges covered in Mars dust
			// ═══════════════════════════════════════════
			for (int x = -baseHalf; x <= baseHalf; x++) {
				for (int z = -baseHalf; z <= baseHalf; z++) {
					int dist = Math.max(Math.abs(x), Math.abs(z));
					// Outer 5 blocks get sand dunes
					if (dist >= baseHalf - 5) {
						int driftHeight = (int) ((baseHalf + 1 - dist) * 0.8f) + random.nextInt(2);
						for (int y = 0; y <= driftHeight; y++) {
							mutable.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
							if (chunkBox.contains(mutable)) {
								BlockState current = world.getBlockState(mutable);
								// Only bury air or existing structure blocks
								if (current.isAir() || current.isOf(GCBlocks.MARS_PYRAMID_BRICKS)
										|| current.isOf(GCBlocks.MARS_PYRAMID_SANDSTONE)) {
									world.setBlockState(mutable, GCBlocks.MARS_DUST.getDefaultState(), 2);
								}
							}
						}
					}
					// Random sand patches inside too
					if (dist < baseHalf - 5 && random.nextFloat() < 0.05f) {
						mutable.set(origin.getX() + x, origin.getY() + 1, origin.getZ() + z);
						if (chunkBox.contains(mutable)) {
							BlockState above = world.getBlockState(mutable);
							if (above.isAir()) {
								world.setBlockState(mutable, GCBlocks.MARS_DUST.getDefaultState(), 2);
							}
						}
					}
				}
			}

			// Partial sand inside corridors (half-buried feeling)
			// Entrance corridor sand
			for (int z = -21; z <= -10; z++) {
				for (int x = -1; x <= 1; x++) {
					if (random.nextFloat() < 0.3f) {
						setBlock(world, chunkBox, x, 1, z, GCBlocks.MARS_DUST.getDefaultState());
					}
				}
			}

			// ═══════════════════════════════════════════
			// 6. LIGHTING — sparse sea lanterns + soul torches
			// ═══════════════════════════════════════════
			// Boss room lighting
			setBlock(world, chunkBox, -6, bossCeilY - 1, 8, Blocks.SEA_LANTERN.getDefaultState());
			setBlock(world, chunkBox, 6, bossCeilY - 1, 8, Blocks.SEA_LANTERN.getDefaultState());
			setBlock(world, chunkBox, -6, bossCeilY - 1, 16, Blocks.SEA_LANTERN.getDefaultState());
			setBlock(world, chunkBox, 6, bossCeilY - 1, 16, Blocks.SEA_LANTERN.getDefaultState());

			// Corridor lighting (sparse soul fire torches equivalent — use soul lanterns)
			for (int z = -18; z <= -4; z += 6) {
				setBlock(world, chunkBox, -2, 3, z, Blocks.SOUL_LANTERN.getDefaultState());
				setBlock(world, chunkBox, 2, 3, z, Blocks.SOUL_LANTERN.getDefaultState());
			}
			// Cross corridor
			for (int x = -14; x <= 14; x += 6) {
				setBlock(world, chunkBox, x, 3, -2, Blocks.SOUL_LANTERN.getDefaultState());
				setBlock(world, chunkBox, x, 3, 2, Blocks.SOUL_LANTERN.getDefaultState());
			}

			// ═══════════════════════════════════════════
			// 7. SPAWN ENTITIES — Boss + Mummies
			// ═══════════════════════════════════════════
			// Spawn Sand Golem boss on the altar
			mutable.set(origin.getX(), origin.getY() + 3, origin.getZ() + 12);
			if (chunkBox.contains(mutable)) {
				var golem = GCEntities.SAND_GOLEM.create(world.toServerWorld());
				if (golem != null) {
					golem.refreshPositionAndAngles(mutable.getX() + 0.5, mutable.getY(), mutable.getZ() + 0.5, 180.0f, 0.0f);
					golem.setPersistent();
					world.spawnEntity(golem);
				}
			}

			// Spawn mummies in corridors and rooms
			int[][] mummySpawns = {
					{0, 1, -8},     // Entrance corridor
					{0, 1, -14},    // Entrance corridor
					{-13, 1, 0},    // West treasure room
					{-12, 1, 3},    // West treasure room
					{13, 1, 0},     // East treasure room
					{12, 1, -3},    // East treasure room
					{-5, 1, 10},    // Boss room
					{5, 1, 10},     // Boss room
					{-5, 1, 16},    // Boss room
					{5, 1, 16},     // Boss room
					{8, 1, 0},      // Cross corridor
					{-8, 1, 0},     // Cross corridor
			};

			for (int[] pos : mummySpawns) {
				mutable.set(origin.getX() + pos[0], origin.getY() + pos[1], origin.getZ() + pos[2]);
				if (chunkBox.contains(mutable)) {
					var mummy = GCEntities.MUMMY.create(world.toServerWorld());
					if (mummy != null) {
						mummy.refreshPositionAndAngles(
								mutable.getX() + 0.5, mutable.getY(), mutable.getZ() + 0.5,
								random.nextFloat() * 360.0f, 0.0f);
						mummy.setPersistent();
						world.spawnEntity(mummy);
					}
				}
			}

			// ═══════════════════════════════════════════
			// 8. LOOT CHESTS with loot tables
			// ═══════════════════════════════════════════
			if (world instanceof ServerWorldAccess) {
				// --- West treasure room chests (2) ---
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() - 13, origin.getY() + 1, origin.getZ() - 2,
						GalacticubeMod.id("chests/mars_pyramid"));
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() - 11, origin.getY() + 1, origin.getZ() + 3,
						GalacticubeMod.id("chests/mars_pyramid"));

				// --- East treasure room chests (2) ---
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() + 13, origin.getY() + 1, origin.getZ() - 2,
						GalacticubeMod.id("chests/mars_pyramid"));
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() + 11, origin.getY() + 1, origin.getZ() + 3,
						GalacticubeMod.id("chests/mars_pyramid"));

				// --- Entrance corridor hidden chest (behind rubble) ---
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() - 1, origin.getY() + 1, origin.getZ() - 18,
						GalacticubeMod.id("chests/mars_pyramid"));

				// --- Boss room chests (2, behind altar — boss loot!) ---
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() - 3, origin.getY() + 1, origin.getZ() + 17,
						GalacticubeMod.id("chests/mars_pyramid_boss"));
				placeChestWithLoot(world, chunkBox, mutable, random,
						origin.getX() + 3, origin.getY() + 1, origin.getZ() + 17,
						GalacticubeMod.id("chests/mars_pyramid_boss"));
			}

			// ═══════════════════════════════════════════
			// 9. СПАВНЕРЫ
			// ═══════════════════════════════════════════
			// Входной коридор
			placeSpawner(world, chunkBox, mutable, origin.getX(), origin.getY() + 1, origin.getZ() - 12, GCEntities.MUMMY);
			// Западная сокровищница
			placeSpawner(world, chunkBox, mutable, origin.getX() - 13, origin.getY() + 1, origin.getZ() + 2, GCEntities.MUMMY);
			// Восточная сокровищница
			placeSpawner(world, chunkBox, mutable, origin.getX() + 13, origin.getY() + 1, origin.getZ() + 2, GCEntities.MUMMY);
			// Босс-комната (по бокам от алтаря)
			placeSpawner(world, chunkBox, mutable, origin.getX() - 6, origin.getY() + 1, origin.getZ() + 12, GCEntities.MUMMY);
			placeSpawner(world, chunkBox, mutable, origin.getX() + 6, origin.getY() + 1, origin.getZ() + 12, GCEntities.MUMMY);
		}

		private void placeChestWithLoot(StructureWorldAccess world, BlockBox chunkBox,
										BlockPos.Mutable mutable, Random random,
										int x, int y, int z,
										net.minecraft.util.Identifier lootTable) {
			mutable.set(x, y, z);
			if (chunkBox.contains(mutable)) {
				world.setBlockState(mutable, Blocks.CHEST.getDefaultState(), 2);
				BlockEntity be = world.getBlockEntity(mutable);
				if (be instanceof LootableContainerBlockEntity lootable) {
					lootable.setLootTable(lootTable, random.nextLong());
				}
			}
		}

		private void placeSpawner(StructureWorldAccess world, BlockBox chunkBox,
								  BlockPos.Mutable mutable, int x, int y, int z, EntityType<?> entityType) {
			mutable.set(x, y, z);
			if (chunkBox.contains(mutable)) {
				world.setBlockState(mutable, Blocks.SPAWNER.getDefaultState(), 2);
				BlockEntity be = world.getBlockEntity(mutable);
				if (be instanceof MobSpawnerBlockEntity spawner) {
					spawner.getLogic().setEntityId(entityType, world.toServerWorld(), world.getRandom(), mutable);
				}
			}
		}
	}
}
