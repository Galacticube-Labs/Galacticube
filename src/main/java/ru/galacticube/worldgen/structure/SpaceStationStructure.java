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
 * Гигантская космическая станция, генерирующаяся на всех планетах Galacticube.
 * Должна находиться минимум в 50 блоках от спавна игрока.
 */
public class SpaceStationStructure extends Structure {
	public static final Codec<SpaceStationStructure> CODEC = createCodec(SpaceStationStructure::new);

	public SpaceStationStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		Random random = context.random();
		
		// Генерируем только в чанках, которые находятся далеко от спавна (минимум 50 блоков)
		// Спавн обычно в чанке (0, 0), так что проверяем расстояние
		int chunkDistance = Math.max(Math.abs(chunkPos.x), Math.abs(chunkPos.z));
		if (chunkDistance < 3) { // 3 чанка = 48 блоков, так что 4+ чанка = 64+ блоков
			return Optional.empty();
		}
		
		int x = chunkPos.getStartX() + random.nextInt(16);
		int z = chunkPos.getStartZ() + random.nextInt(16);
		BlockPos pos = new BlockPos(x, 0, z); // y is resolved from heightmap inside piece.generate()
		return Optional.of(new StructurePosition(pos, (collector) -> collector.addPiece(new SpaceStationPiece(pos, random))));
	}

	public static class SpaceStationPiece extends StructurePiece {
		private final BlockPos originXZ;

		public SpaceStationPiece(BlockPos originXZ, Random random) {
			super(GCStructurePieces.SPACE_STATION_PIECE, 0, BlockBox.create(
					new BlockPos(originXZ.getX() - 40, 0, originXZ.getZ() - 40),
					new BlockPos(originXZ.getX() + 40, 255, originXZ.getZ() + 40)
			));
			this.originXZ = originXZ;
		}

		public SpaceStationPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.SPACE_STATION_PIECE, nbt);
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

			// ========== FOUNDATION (35x35 platform) ==========
			int platformR = 17;
			for (int dx = -platformR; dx <= platformR; dx++) {
				for (int dz = -platformR; dz <= platformR; dz++) {
					m.set(base.getX() + dx, base.getY(), base.getZ() + dz);
					if (chunkBox.contains(m)) {
						world.setBlockState(m, floor, 2);
					}
				}
			}

			// ========== MAIN BUILDING (31x31 footprint, 8 blocks tall) ==========
			int buildingR = 15;
			
			// Walls with windows
			for (int dy = 1; dy <= 8; dy++) {
				for (int dx = -buildingR; dx <= buildingR; dx++) {
					for (int dz = -buildingR; dz <= buildingR; dz++) {
						boolean isEdge = dx == -buildingR || dx == buildingR || dz == -buildingR || dz == buildingR;
						m.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
						if (!chunkBox.contains(m)) continue;
						
						if (isEdge) {
							// Doors on all sides (centers)
							if ((dz == buildingR && dy <= 3 && dx == 0) || // South
								(dz == -buildingR && dy <= 3 && dx == 0) || // North
								(dx == buildingR && dy <= 3 && dz == 0) || // East
								(dx == -buildingR && dy <= 3 && dz == 0)) { // West
								world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
							}
							// Windows (at height 4-6)
							else if (dy >= 4 && dy <= 6) {
								// Windows every 3 blocks
								if ((Math.abs(dx) % 3 == 0 && (dz == -buildingR || dz == buildingR)) ||
									(Math.abs(dz) % 3 == 0 && (dx == -buildingR || dx == buildingR))) {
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

			// Roof with overhang and red accents
			for (int dx = -buildingR - 2; dx <= buildingR + 2; dx++) {
				for (int dz = -buildingR - 2; dz <= buildingR + 2; dz++) {
					m.set(base.getX() + dx, base.getY() + 9, base.getZ() + dz);
					if (chunkBox.contains(m)) {
						// Red accents on edges
						if (Math.abs(dx) == buildingR + 2 || Math.abs(dz) == buildingR + 2) {
							world.setBlockState(m, red, 2);
						} else {
							world.setBlockState(m, roof, 2);
						}
					}
				}
			}

			// ========== INTERIOR: CENTRAL HALL ==========
			// Central console
			m.set(base.getX(), base.getY() + 1, base.getZ());
			if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CONSOLE.getDefaultState(), 2);

			// Storage areas with crates (organized in rows)
			for (int row = -2; row <= 2; row++) {
				for (int col = -2; col <= 2; col++) {
					if (row == 0 && col == 0) continue; // Skip center (console)
					int dx = row * 5;
					int dz = col * 5;
					m.set(base.getX() + dx, base.getY() + 1, base.getZ() + dz);
					if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
						if (random.nextFloat() < 0.7f) {
							world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
						}
					}
				}
			}

			// ========== INTERIOR ROOMS ==========
			// North room (storage)
			buildInteriorRoom(world, chunkBox, base, 0, -10, 7, 4, floor, wall, roof, window, random);
			// South room (workshop)
			buildInteriorRoom(world, chunkBox, base, 0, 10, 7, 4, floor, wall, roof, window, random);
			// East room (lab)
			buildInteriorRoom(world, chunkBox, base, 10, 0, 7, 4, floor, wall, roof, window, random);
			// West room (quarters)
			buildInteriorRoom(world, chunkBox, base, -10, 0, 7, 4, floor, wall, roof, window, random);
			
			// Corner rooms (smaller)
			buildInteriorRoom(world, chunkBox, base, -8, -8, 5, 3, floor, wall, roof, window, random);
			buildInteriorRoom(world, chunkBox, base, 8, -8, 5, 3, floor, wall, roof, window, random);
			buildInteriorRoom(world, chunkBox, base, -8, 8, 5, 3, floor, wall, roof, window, random);
			buildInteriorRoom(world, chunkBox, base, 8, 8, 5, 3, floor, wall, roof, window, random);

			// ========== SIDE BUILDINGS (4 smaller structures) ==========
			int sideOffset = buildingR + 3;
			// North building
			buildSideBuilding(world, chunkBox, base, 0, -sideOffset, 7, 5, floor, wall, roof, window);
			// South building
			buildSideBuilding(world, chunkBox, base, 0, sideOffset, 7, 5, floor, wall, roof, window);
			// East building
			buildSideBuilding(world, chunkBox, base, sideOffset, 0, 7, 5, floor, wall, roof, window);
			// West building
			buildSideBuilding(world, chunkBox, base, -sideOffset, 0, 7, 5, floor, wall, roof, window);

			// ========== CHESTS WITH LOOT ==========
			if (world instanceof ServerWorldAccess) {
				ServerWorld serverWorld = ((ServerWorldAccess) world).toServerWorld();
				
				// Main building chests (8 chests)
				int[] mainChestPositions = {
					-10, 0, -10,  // NW
					10, 0, -10,   // NE
					-10, 0, 10,    // SW
					10, 0, 10,     // SE
					-10, 0, 0,     // West
					10, 0, 0,      // East
					0, 0, -10,     // North
					0, 0, 10       // South
				};
				for (int i = 0; i < mainChestPositions.length; i += 3) {
					m.set(base.getX() + mainChestPositions[i], base.getY() + 1, base.getZ() + mainChestPositions[i + 2]);
					if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
						world.setBlockState(m, Blocks.CHEST.getDefaultState(), 2);
						BlockEntity be = world.getBlockEntity(m);
						if (be instanceof LootableContainerBlockEntity lootable) {
							lootable.setLootTable(GalacticubeMod.id("chests/space_station"), random.nextLong());
						}
					}
				}
				
				// Side building chests (4 chests)
				for (int[] offset : new int[][]{{0, -sideOffset}, {0, sideOffset}, {sideOffset, 0}, {-sideOffset, 0}}) {
					m.set(base.getX() + offset[0], base.getY() + 1, base.getZ() + offset[1]);
					if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
						world.setBlockState(m, Blocks.CHEST.getDefaultState(), 2);
						BlockEntity be = world.getBlockEntity(m);
						if (be instanceof LootableContainerBlockEntity lootable) {
							lootable.setLootTable(GalacticubeMod.id("chests/space_station"), random.nextLong());
						}
					}
				}

				// Interior room chests (8 chests in interior rooms)
				for (int[] offset : new int[][]{{0, -10}, {0, 10}, {10, 0}, {-10, 0}, {-8, -8}, {8, -8}, {-8, 8}, {8, 8}}) {
					m.set(base.getX() + offset[0], base.getY() + 1, base.getZ() + offset[1]);
					if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
						world.setBlockState(m, Blocks.CHEST.getDefaultState(), 2);
						BlockEntity be = world.getBlockEntity(m);
						if (be instanceof LootableContainerBlockEntity lootable) {
							lootable.setLootTable(GalacticubeMod.id("chests/space_station"), random.nextLong());
						}
					}
				}

				// ========== SPAWN MOBS ==========
				// Space Workers in main building (more workers)
				for (int i = 0; i < 5 + random.nextInt(6); i++) {
					int workerX = base.getX() + random.nextInt(29) - 14;
					int workerZ = base.getZ() + random.nextInt(29) - 14;
					m.set(workerX, base.getY() + 1, workerZ);
					if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
						GCEntities.SPACE_WORKER.spawn(serverWorld, m, net.minecraft.entity.SpawnReason.STRUCTURE);
					}
				}
				
				// Workers in interior rooms
				for (int[] offset : new int[][]{{0, -10}, {0, 10}, {10, 0}, {-10, 0}}) {
					for (int i = 0; i < 1 + random.nextInt(2); i++) {
						int workerX = base.getX() + offset[0] + random.nextInt(5) - 2;
						int workerZ = base.getZ() + offset[1] + random.nextInt(5) - 2;
						m.set(workerX, base.getY() + 1, workerZ);
						if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
							GCEntities.SPACE_WORKER.spawn(serverWorld, m, net.minecraft.entity.SpawnReason.STRUCTURE);
						}
					}
				}
			}

			// ========== LIGHTING ==========
			// Sea lanterns in corners and center
			for (int x : new int[]{-buildingR + 2, 0, buildingR - 2}) {
				for (int z : new int[]{-buildingR + 2, 0, buildingR - 2}) {
					m.set(base.getX() + x, base.getY() + 8, base.getZ() + z);
					if (chunkBox.contains(m)) {
						world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
					}
				}
			}
			
			// Additional lighting in corridors
			for (int x : new int[]{-10, -5, 5, 10}) {
				for (int z : new int[]{-10, -5, 5, 10}) {
					m.set(base.getX() + x, base.getY() + 8, base.getZ() + z);
					if (chunkBox.contains(m) && random.nextFloat() < 0.6f) {
						world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
					}
				}
			}
		}

		private void buildInteriorRoom(StructureWorldAccess world, BlockBox chunkBox, BlockPos base, int offsetX, int offsetZ, int size, int height, BlockState floor, BlockState wall, BlockState roof, BlockState window, Random random) {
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
			
			// Interior decorations
			// Console or crate in center
			m.set(base.getX() + offsetX, base.getY() + 1, base.getZ() + offsetZ);
			if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
				if (random.nextBoolean()) {
					world.setBlockState(m, GCBlocks.WORKER_CONSOLE.getDefaultState(), 2);
				} else {
					world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
				}
			}
			
			// Additional crates
			for (int i = 0; i < 2 + random.nextInt(3); i++) {
				int dx = offsetX + random.nextInt(size) - r;
				int dz = offsetZ + random.nextInt(size) - r;
				m.set(base.getX() + dx, base.getY() + 1, base.getZ() + dz);
				if (chunkBox.contains(m) && world.getBlockState(m).isAir()) {
					world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
				}
			}
			
			// Lighting
			m.set(base.getX() + offsetX, base.getY() + height + 1, base.getZ() + offsetZ);
			if (chunkBox.contains(m)) {
				world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
			}
		}

		private void buildSideBuilding(StructureWorldAccess world, BlockBox chunkBox, BlockPos base, int offsetX, int offsetZ, int size, int height, BlockState floor, BlockState wall, BlockState roof, BlockState window) {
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
							else if (dy >= 3 && dy <= 4 && (Math.abs(dx) % 2 == 0 || Math.abs(dz) % 2 == 0)) {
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
		}
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.SPACE_STATION_TYPE;
	}
}

