package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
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

/** Ruined mining outpost on Mercury with ancient alloy loot. */
public class AbandonedMercuryOutpostStructure extends Structure {
	public static final Codec<AbandonedMercuryOutpostStructure> CODEC = createCodec(AbandonedMercuryOutpostStructure::new);

	public AbandonedMercuryOutpostStructure(Config config) {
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
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 16, 240), z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.ABANDONED_MERCURY_OUTPOST_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.ABANDONED_MERCURY_OUTPOST_PIECE, 0,
					BlockBox.create(origin.add(-12, -20, -12), origin.add(12, 10, 12)));
			this.origin = origin;
		}

		public Piece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.ABANDONED_MERCURY_OUTPOST_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);
			int R = 9;
			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					if (x * x + z * z > R * R) continue;
					set(world, chunkBox, origin, x, 0, z,
							random.nextFloat() < 0.4f ? GCBlocks.MERCURY_DUST.getDefaultState()
									: GCBlocks.MERCURY_BRICKS.getDefaultState());
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MERCURY_STONE.getDefaultState(), 16);
				}
			}
			for (int y = 1; y <= 3; y++) {
				for (int x = -4; x <= 4; x++) {
					for (int z = -4; z <= 4; z++) {
						boolean wall = Math.abs(x) == 4 || Math.abs(z) == 4;
						boolean door = z == 4 && Math.abs(x) <= 1 && y <= 2;
						if (!wall) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (door || random.nextFloat() < 0.25f) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else {
							set(world, chunkBox, origin, x, y, z,
									random.nextFloat() < 0.3f ? GCBlocks.MERCURY_CRYPT_CRACKED.getDefaultState()
											: GCBlocks.MERCURY_BRICKS.getDefaultState());
						}
					}
				}
			}
			set(world, chunkBox, origin, 0, 1, 0, Blocks.BLAST_FURNACE.getDefaultState());
			set(world, chunkBox, origin, -2, 1, -2, GCBlocks.WORKER_CRATE.getDefaultState());
			Identifier loot = GalacticubeMod.id("chests/abandoned_mercury_outpost");
			placeChest(world, chunkBox, origin, random, 2, 1, -2, loot);
			placeChest(world, chunkBox, origin, random, -2, 1, 2, loot);
			spawnEntity(world, chunkBox, origin, random, 1, 1, 1, GCEntities.CRYSTAL_DRONE);
		}
	}
}
