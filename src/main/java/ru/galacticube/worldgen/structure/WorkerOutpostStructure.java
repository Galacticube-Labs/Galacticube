package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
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

/**
 * Worker outpost structure that can spawn on any Galacticube planet/moon biomes.
 * Features a main building with windows, interior console and crates, a storage shed,
 * and a chest with loot. Spawns 1-2 Space Workers.
 */
public class WorkerOutpostStructure extends Structure {
	public static final Codec<WorkerOutpostStructure> CODEC = createCodec(WorkerOutpostStructure::new);

	public WorkerOutpostStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		Random random = context.random();
		int x = chunkPos.getStartX() + random.nextInt(16);
		int z = chunkPos.getStartZ() + random.nextInt(16);
		BlockPos pos = new BlockPos(x, 0, z); // y is resolved from heightmap inside piece.generate()
		return Optional.of(new StructurePosition(pos, (collector) -> collector.addPiece(new WorkerOutpostPiece(pos))));
	}

	public static class WorkerOutpostPiece extends StructurePiece {
		private final BlockPos originXZ;

		public WorkerOutpostPiece(BlockPos originXZ) {
			super(GCStructurePieces.WORKER_OUTPOST_PIECE, 0, BlockBox.create(
					new BlockPos(originXZ.getX() - 15, 0, originXZ.getZ() - 15),
					new BlockPos(originXZ.getX() + 15, 255, originXZ.getZ() + 15)
			));
			this.originXZ = originXZ;
		}

		public WorkerOutpostPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.WORKER_OUTPOST_PIECE, nbt);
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

		BlockPos.Mutable m = new BlockPos.Mutable();

		// ========== FOUNDATION (11x11 platform) ==========
		int platformR = 5;
		for (int dx = -platformR; dx <= platformR; dx++) {
			for (int dz = -platformR; dz <= platformR; dz++) {
				m.set(base.getX() + dx, base.getY(), base.getZ() + dz);
				if (chunkBox.contains(m)) {
					world.setBlockState(m, floor, 2);
				}
			}
		}

		// ========== MAIN BUILDING (9x9 footprint, 4 blocks tall) ==========
		int buildingR = 4;
		
		// Walls with windows
		for (int dy = 1; dy <= 4; dy++) {
			for (int dx = -buildingR; dx <= buildingR; dx++) {
				for (int dz = -buildingR; dz <= buildingR; dz++) {
					boolean isEdge = dx == -buildingR || dx == buildingR || dz == -buildingR || dz == buildingR;
					m.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
					if (!chunkBox.contains(m)) continue;
					
					if (isEdge) {
						// Door opening at south side (center)
						if (dz == buildingR && dy <= 2 && dx == 0) {
							world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						}
						// Windows on sides (at height 2-3)
						else if (dy >= 2 && dy <= 3) {
							// North wall windows
							if (dz == -buildingR && (dx == -2 || dx == 0 || dx == 2)) {
								world.setBlockState(m, window, 2);
							}
							// East wall windows
							else if (dx == buildingR && (dz == -2 || dz == 0 || dz == 2)) {
								world.setBlockState(m, window, 2);
							}
							// West wall windows
							else if (dx == -buildingR && (dz == -2 || dz == 0 || dz == 2)) {
								world.setBlockState(m, window, 2);
							}
							// South wall windows (besides door)
							else if (dz == buildingR && (dx == -2 || dx == 2)) {
								world.setBlockState(m, window, 2);
							}
							else {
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

		// Roof with overhang
		for (int dx = -buildingR - 1; dx <= buildingR + 1; dx++) {
			for (int dz = -buildingR - 1; dz <= buildingR + 1; dz++) {
				m.set(base.getX() + dx, base.getY() + 5, base.getZ() + dz);
				if (chunkBox.contains(m)) {
					world.setBlockState(m, roof, 2);
				}
			}
		}

		// ========== INTERIOR: MAIN ROOM ==========
		// Console at north wall
		m.set(base.getX(), base.getY() + 1, base.getZ() - buildingR + 1);
		if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CONSOLE.getDefaultState(), 2);

		// Crates (storage area)
		m.set(base.getX() - 2, base.getY() + 1, base.getZ() - 2);
		if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
		m.set(base.getX() - 2, base.getY() + 1, base.getZ() - 1);
		if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
		m.set(base.getX() + 2, base.getY() + 1, base.getZ() - 2);
		if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);

		// Chest with loot
		m.set(base.getX() + 2, base.getY() + 1, base.getZ() + 2);
		if (chunkBox.contains(m)) {
			world.setBlockState(m, Blocks.CHEST.getDefaultState(), 2);
			// Set loot table
			BlockEntity be = world.getBlockEntity(m);
			if (be instanceof LootableContainerBlockEntity lootable) {
				lootable.setLootTable(GalacticubeMod.id("chests/worker_outpost"), random.nextLong());
			}
		}

		// Lighting - sea lanterns in corners
		m.set(base.getX() - buildingR + 1, base.getY() + 4, base.getZ() - buildingR + 1);
		if (chunkBox.contains(m)) world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
		m.set(base.getX() + buildingR - 1, base.getY() + 4, base.getZ() - buildingR + 1);
		if (chunkBox.contains(m)) world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
		m.set(base.getX() - buildingR + 1, base.getY() + 4, base.getZ() + buildingR - 1);
		if (chunkBox.contains(m)) world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);
		m.set(base.getX() + buildingR - 1, base.getY() + 4, base.getZ() + buildingR - 1);
		if (chunkBox.contains(m)) world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);

		// Central light
		m.set(base.getX(), base.getY() + 4, base.getZ());
		if (chunkBox.contains(m)) world.setBlockState(m, Blocks.SEA_LANTERN.getDefaultState(), 2);

		// ========== EXTERIOR: SMALL SIDE STRUCTURE (storage shed) ==========
		// Small 3x3 structure to the east
		int shedOffset = buildingR + 2;
		for (int dx = 0; dx <= 2; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				// Floor
				m.set(base.getX() + shedOffset + dx, base.getY(), base.getZ() + dz);
				if (chunkBox.contains(m)) world.setBlockState(m, floor, 2);
				
				// Walls (1 block tall)
				if (dx == 0 || dx == 2 || dz == -1 || dz == 1) {
					m.set(base.getX() + shedOffset + dx, base.getY() + 1, base.getZ() + dz);
					if (chunkBox.contains(m)) {
						if (dx == 1 && dz == 0) {
							// Door opening
							world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						} else {
							world.setBlockState(m, wall, 2);
						}
					}
				}
				
				// Roof
				m.set(base.getX() + shedOffset + dx, base.getY() + 2, base.getZ() + dz);
				if (chunkBox.contains(m)) world.setBlockState(m, roof, 2);
			}
		}
		
		// Crate in shed
		m.set(base.getX() + shedOffset + 1, base.getY() + 1, base.getZ());
		if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CRATE.getDefaultState(), 2);
		}
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.WORKER_OUTPOST_TYPE;
	}
}


