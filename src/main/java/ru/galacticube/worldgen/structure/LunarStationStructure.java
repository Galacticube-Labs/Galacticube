package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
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
 * Гигантская рабочая лунная станция 100x100 блоков с множеством комнат,
 * сундуками с заданиями и лутом, и спавном Рабочих.
 */
public class LunarStationStructure extends Structure {
	public static final Codec<LunarStationStructure> CODEC = createCodec(LunarStationStructure::new);

	public LunarStationStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		Random random = context.random();
		int x = chunkPos.getStartX() + random.nextInt(16);
		int z = chunkPos.getStartZ() + random.nextInt(16);
		BlockPos pos = new BlockPos(x, 0, z);
		return Optional.of(new StructurePosition(pos, (collector) -> collector.addPiece(new LunarStationPiece(pos, random))));
	}

	public static class LunarStationPiece extends StructurePiece {
		private final BlockPos originXZ;

		public LunarStationPiece(BlockPos originXZ, Random random) {
			super(GCStructurePieces.LUNAR_STATION_PIECE, 0, BlockBox.create(
					new BlockPos(originXZ.getX() - 50, 0, originXZ.getZ() - 50),
					new BlockPos(originXZ.getX() + 50, 255, originXZ.getZ() + 50)
			));
			this.originXZ = originXZ;
		}

		public LunarStationPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.LUNAR_STATION_PIECE, nbt);
			this.originXZ = new BlockPos(nbt.getInt("OX"), 0, nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", originXZ.getX());
			nbt.putInt("OZ", originXZ.getZ());
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor, ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
			int baseY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, originXZ.getX(), originXZ.getZ());
			BlockPos base = new BlockPos(originXZ.getX(), baseY, originXZ.getZ());

			BlockState floor = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState wall = GCBlocks.ROCKET_PANEL.getDefaultState();
			BlockState roof = GCBlocks.ROCKET_DARK.getDefaultState();
			BlockState window = GCBlocks.SPACE_GLASS.getDefaultState();
			BlockState red = GCBlocks.ROCKET_RED.getDefaultState();

			BlockPos.Mutable m = new BlockPos.Mutable();

			// ========== FOUNDATION (100x100 platform) ==========
			int platformR = 50;
			for (int dx = -platformR; dx <= platformR; dx++) {
				for (int dz = -platformR; dz <= platformR; dz++) {
					m.set(base.getX() + dx, base.getY(), base.getZ() + dz);
					if (chunkBox.contains(m)) {
						world.setBlockState(m, floor, 2);
					}
				}
			}

			// ========== MAIN BUILDING (96x96 footprint, 6 blocks tall) ==========
			int buildingR = 48;
			
			// Walls with windows
			for (int dy = 1; dy <= 6; dy++) {
				for (int dx = -buildingR; dx <= buildingR; dx++) {
					for (int dz = -buildingR; dz <= buildingR; dz++) {
						boolean isEdge = dx == -buildingR || dx == buildingR || dz == -buildingR || dz == buildingR;
						m.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
						if (!chunkBox.contains(m)) continue;
						
						if (isEdge) {
							// Doors on all sides (centers and quarter points)
							if ((dz == buildingR && dy <= 3 && (dx == 0 || dx == -buildingR/2 || dx == buildingR/2)) ||
								(dz == -buildingR && dy <= 3 && (dx == 0 || dx == -buildingR/2 || dx == buildingR/2)) ||
								(dx == buildingR && dy <= 3 && (dz == 0 || dz == -buildingR/2 || dz == buildingR/2)) ||
								(dx == -buildingR && dy <= 3 && (dz == 0 || dz == -buildingR/2 || dz == buildingR/2))) {
								world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
							}
							// Windows (at height 3-5)
							else if (dy >= 3 && dy <= 5) {
								if ((Math.abs(dx) % 4 == 0 && (dz == -buildingR || dz == buildingR)) ||
									(Math.abs(dz) % 4 == 0 && (dx == -buildingR || dx == buildingR))) {
									world.setBlockState(m, window, 2);
								} else {
									world.setBlockState(m, wall, 2);
								}
							}
							else {
								world.setBlockState(m, wall, 2);
							}
						} else {
							world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						}
					}
				}
			}

			// Roof
			for (int dx = -buildingR - 1; dx <= buildingR + 1; dx++) {
				for (int dz = -buildingR - 1; dz <= buildingR + 1; dz++) {
					m.set(base.getX() + dx, base.getY() + 7, base.getZ() + dz);
					if (chunkBox.contains(m)) {
						if (Math.abs(dx) == buildingR + 1 || Math.abs(dz) == buildingR + 1) {
							world.setBlockState(m, red, 2);
						} else {
							world.setBlockState(m, roof, 2);
						}
					}
				}
			}

			// ========== INTERIOR ROOMS ==========
			// Central command room (15x15)
			buildRoom(world, chunkBox, base, 0, 0, 15, 5, floor, wall, roof, window, true, random);
			
			// Storage rooms (4 rooms, 11x11 each)
			buildRoom(world, chunkBox, base, -30, -30, 11, 4, floor, wall, roof, window, false, random);
			buildRoom(world, chunkBox, base, 30, -30, 11, 4, floor, wall, roof, window, false, random);
			buildRoom(world, chunkBox, base, -30, 30, 11, 4, floor, wall, roof, window, false, random);
			buildRoom(world, chunkBox, base, 30, 30, 11, 4, floor, wall, roof, window, false, random);
			
			// Workshop rooms (4 rooms, 9x9 each)
			buildRoom(world, chunkBox, base, -20, 0, 9, 4, floor, wall, roof, window, false, random);
			buildRoom(world, chunkBox, base, 20, 0, 9, 4, floor, wall, roof, window, false, random);
			buildRoom(world, chunkBox, base, 0, -20, 9, 4, floor, wall, roof, window, false, random);
			buildRoom(world, chunkBox, base, 0, 20, 9, 4, floor, wall, roof, window, false, random);
			
			// Small utility rooms (8 rooms, 7x7 each)
			for (int[] offset : new int[][]{{-15, -15}, {15, -15}, {-15, 15}, {15, 15}, {-10, -10}, {10, -10}, {-10, 10}, {10, 10}}) {
				buildRoom(world, chunkBox, base, offset[0], offset[1], 7, 3, floor, wall, roof, window, false, random);
			}

			// ========== CHESTS WITH LOOT AND QUESTS ==========
			if (world instanceof ServerWorldAccess) {
				ServerWorld serverWorld = ((ServerWorldAccess) world).toServerWorld();
				
				// Central command room - quest chests (3 chests)
				placeChest(world, chunkBox, base, 0, 1, -5, "chests/lunar_station_quest", random);
				placeChest(world, chunkBox, base, -5, 1, 0, "chests/lunar_station_quest", random);
				placeChest(world, chunkBox, base, 5, 1, 0, "chests/lunar_station_quest", random);
				
				// Storage rooms - loot chests (2 chests per room = 8 total)
				for (int[] offset : new int[][]{{-30, -30}, {30, -30}, {-30, 30}, {30, 30}}) {
					placeChest(world, chunkBox, base, offset[0] - 3, 1, offset[1] - 3, "chests/lunar_station_loot", random);
					placeChest(world, chunkBox, base, offset[0] + 3, 1, offset[1] + 3, "chests/lunar_station_loot", random);
				}
				
				// Workshop rooms - equipment chests (1 chest per room = 4 total)
				for (int[] offset : new int[][]{{-20, 0}, {20, 0}, {0, -20}, {0, 20}}) {
					placeChest(world, chunkBox, base, offset[0], 1, offset[1], "chests/lunar_station_equipment", random);
				}
				
				// Utility rooms - small chests (1 chest per room = 8 total)
				for (int[] offset : new int[][]{{-15, -15}, {15, -15}, {-15, 15}, {15, 15}, {-10, -10}, {10, -10}, {-10, 10}, {10, 10}}) {
					placeChest(world, chunkBox, base, offset[0], 1, offset[1], "chests/lunar_station_small", random);
				}
				
				// Additional chests in corridors (10 chests)
				for (int i = 0; i < 10; i++) {
					int dx = random.nextInt(80) - 40;
					int dz = random.nextInt(80) - 40;
					// Avoid placing in rooms
					if (Math.abs(dx) < 25 && Math.abs(dz) < 25) continue;
					placeChest(world, chunkBox, base, dx, 1, dz, "chests/lunar_station_loot", random);
				}

				// ========== SPAWN SPACE WORKERS ==========
				// Workers in central command room
				for (int i = 0; i < 2 + random.nextInt(3); i++) {
					spawnWorker(world, chunkBox, base, random.nextInt(13) - 6, random.nextInt(13) - 6, serverWorld);
				}
				
				// Workers in storage rooms
				for (int[] offset : new int[][]{{-30, -30}, {30, -30}, {-30, 30}, {30, 30}}) {
					for (int i = 0; i < 1 + random.nextInt(2); i++) {
						spawnWorker(world, chunkBox, base, offset[0] + random.nextInt(9) - 4, offset[1] + random.nextInt(9) - 4, serverWorld);
					}
				}
				
				// Workers in workshop rooms
				for (int[] offset : new int[][]{{-20, 0}, {20, 0}, {0, -20}, {0, 20}}) {
					if (random.nextBoolean()) {
						spawnWorker(world, chunkBox, base, offset[0] + random.nextInt(7) - 3, offset[1] + random.nextInt(7) - 3, serverWorld);
					}
				}
				
				// Workers in corridors (random spawns)
				for (int i = 0; i < 5 + random.nextInt(5); i++) {
					int dx = random.nextInt(90) - 45;
					int dz = random.nextInt(90) - 45;
					// Avoid rooms
					if (Math.abs(dx) < 30 && Math.abs(dz) < 30) continue;
					spawnWorker(world, chunkBox, base, dx, dz, serverWorld);
				}
			}

			// ========== LIGHTING ==========
			// Sea lanterns in central room
			for (int x : new int[]{-5, 0, 5}) {
				for (int z : new int[]{-5, 0, 5}) {
					m.set(base.getX() + x, base.getY() + 6, base.getZ() + z);
					if (chunkBox.contains(m)) {
						world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
					}
				}
			}
			
			// Lighting in storage rooms
			for (int[] offset : new int[][]{{-30, -30}, {30, -30}, {-30, 30}, {30, 30}}) {
				m.set(base.getX() + offset[0], base.getY() + 4, base.getZ() + offset[1]);
				if (chunkBox.contains(m)) {
					world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
				}
			}
		}

		private void buildRoom(StructureWorldAccess world, BlockBox chunkBox, BlockPos base, int offsetX, int offsetZ, int size, int height, BlockState floor, BlockState wall, BlockState roof, BlockState window, boolean isCommand, Random random) {
			BlockPos.Mutable m = new BlockPos.Mutable();
			int r = size / 2;
			
			// Floor
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					m.set(base.getX() + offsetX + dx, base.getY(), base.getZ() + offsetZ + dz);
					if (chunkBox.contains(m)) {
						world.setBlockState(m, floor, 2);
					}
				}
			}
			
			// Walls
			for (int dy = 1; dy <= height; dy++) {
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						boolean isEdge = dx == -r || dx == r || dz == -r || dz == r;
						m.set(base.getX() + offsetX + dx, base.getY() + dy, base.getZ() + offsetZ + dz);
						if (!chunkBox.contains(m)) continue;
						
						if (isEdge) {
							// Door
							if ((dz == r && dy <= 2 && dx == 0) || (dz == -r && dy <= 2 && dx == 0) ||
								(dx == r && dy <= 2 && dz == 0) || (dx == -r && dy <= 2 && dz == 0)) {
								world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
							}
							// Windows
							else if (dy >= 2 && dy <= height - 1 && (Math.abs(dx) % 2 == 0 || Math.abs(dz) % 2 == 0)) {
								world.setBlockState(m, window, 2);
							}
							else {
								world.setBlockState(m, wall, 2);
							}
						} else {
							world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						}
					}
				}
			}
			
			// Roof
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					m.set(base.getX() + offsetX + dx, base.getY() + height + 1, base.getZ() + offsetZ + dz);
					if (chunkBox.contains(m)) {
						world.setBlockState(m, roof, 2);
					}
				}
			}
			
			// Command room special - console in center
			if (isCommand) {
				m.set(base.getX() + offsetX, base.getY() + 1, base.getZ() + offsetZ);
				if (chunkBox.contains(m)) {
					world.setBlockState(m, GCBlocks.WORKER_CONSOLE.getDefaultState(), 2);
				}
			}
			
			// Storage rooms - add crates
			if (size == 11) {
				for (int i = 0; i < 3; i++) {
					int dx = random.nextInt(9) - 4;
					int dz = random.nextInt(9) - 4;
					m.set(base.getX() + offsetX + dx, base.getY() + 1, base.getZ() + offsetZ + dz);
					if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
						world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
					}
				}
			}
		}

		private void placeChest(StructureWorldAccess world, BlockBox chunkBox, BlockPos base, int dx, int dy, int dz, String lootTable, Random random) {
			BlockPos.Mutable m = new BlockPos.Mutable();
			m.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
			if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
				world.setBlockState(m, Blocks.CHEST.getDefaultState(), 2);
				BlockEntity be = world.getBlockEntity(m);
				if (be instanceof LootableContainerBlockEntity lootable) {
					lootable.setLootTable(GalacticubeMod.id(lootTable), random.nextLong());
				}
			}
		}

		private void spawnWorker(StructureWorldAccess world, BlockBox chunkBox, BlockPos base, int dx, int dz, ServerWorld serverWorld) {
			BlockPos.Mutable m = new BlockPos.Mutable();
			m.set(base.getX() + dx, base.getY() + 1, base.getZ() + dz);
			if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
				GCEntities.SPACE_WORKER.spawn(serverWorld, m, net.minecraft.entity.SpawnReason.STRUCTURE);
			}
		}
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.LUNAR_STATION_TYPE;
	}
}

