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
 * Mars Dust Arena — ruined coliseum of pyramid bricks housing the Dust Titan.
 */
public class MarsDustArenaStructure extends Structure {
	public static final Codec<MarsDustArenaStructure> CODEC = createCodec(MarsDustArenaStructure::new);

	public MarsDustArenaStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		int x = chunkPos.getStartX() + 8;
		int z = chunkPos.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 20) return Optional.empty();
		y = MathHelper.clamp(y, 20, 220);
		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new MarsDustArenaPiece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MARS_DUST_ARENA_TYPE;
	}

	public static class MarsDustArenaPiece extends StructurePiece {
		private final BlockPos origin;

		public MarsDustArenaPiece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.MARS_DUST_ARENA_PIECE, 0,
					BlockBox.create(origin.add(-18, -40, -18), origin.add(18, 20, 18)));
			this.origin = origin;
		}

		public MarsDustArenaPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.MARS_DUST_ARENA_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		private BlockState brick(Random r) {
			float f = r.nextFloat();
			if (f < 0.22f) return GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState();
			if (f < 0.35f) return GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState();
			if (f < 0.45f) return GCBlocks.MARS_PYRAMID_SANDSTONE.getDefaultState();
			return GCBlocks.MARS_PYRAMID_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);
			int rOuter = 14;
			int rInner = 10;
			int wallH = 7;

			// Arena floor + support
			for (int x = -rOuter; x <= rOuter; x++) {
				for (int z = -rOuter; z <= rOuter; z++) {
					int d2 = x * x + z * z;
					if (d2 > rOuter * rOuter) continue;
					BlockState floor = d2 <= rInner * rInner
							? GCBlocks.MARS_DUST.getDefaultState()
							: brick(random);
					set(world, chunkBox, origin, x, 0, z, floor);
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MARS_STONE.getDefaultState(), 24);
					// Clear interior air
					if (d2 <= rInner * rInner) {
						for (int y = 1; y <= wallH + 2; y++) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						}
					}
				}
			}

			// Ring walls
			for (int x = -rOuter; x <= rOuter; x++) {
				for (int z = -rOuter; z <= rOuter; z++) {
					int d2 = x * x + z * z;
					if (d2 > rOuter * rOuter || d2 < (rInner + 1) * (rInner + 1)) continue;
					for (int y = 1; y <= wallH; y++) {
						if (random.nextFloat() < 0.08f && y > 4) continue; // ruined battlements
						set(world, chunkBox, origin, x, y, z, brick(random));
					}
					if (random.nextFloat() < 0.35f) {
						set(world, chunkBox, origin, x, wallH + 1, z, brick(random));
					}
				}
			}

			// Gate openings (N/S)
			for (int x = -2; x <= 2; x++) {
				for (int y = 1; y <= 4; y++) {
					set(world, chunkBox, origin, x, y, rOuter, Blocks.AIR.getDefaultState());
					set(world, chunkBox, origin, x, y, -rOuter, Blocks.AIR.getDefaultState());
					set(world, chunkBox, origin, x, y, rOuter - 1, Blocks.AIR.getDefaultState());
					set(world, chunkBox, origin, x, y, -(rOuter - 1), Blocks.AIR.getDefaultState());
				}
			}

			// Pillars + chiseled markers
			int[][] pillars = {{-6, -6}, {-6, 6}, {6, -6}, {6, 6}, {0, -8}, {0, 8}, {-8, 0}, {8, 0}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 5; y++) {
					set(world, chunkBox, origin, p[0], y, p[1], GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				}
				set(world, chunkBox, origin, p[0], 6, p[1], GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			}

			// Central altar
			fillBox(world, chunkBox, origin, -2, 0, -2, 2, 0, 2, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			set(world, chunkBox, origin, 0, 1, 0, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
			set(world, chunkBox, origin, 0, 2, 0, Blocks.REDSTONE_LAMP.getDefaultState());
			set(world, chunkBox, origin, 1, 1, 0, Blocks.TORCH.getDefaultState());
			set(world, chunkBox, origin, -1, 1, 0, Blocks.TORCH.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/mars_dust_arena");
			Identifier bossLoot = GalacticubeMod.id("chests/mars_dust_arena_boss");
			placeChest(world, chunkBox, origin, random, -9, 1, -3, loot);
			placeChest(world, chunkBox, origin, random, 9, 1, 3, loot);
			placeChest(world, chunkBox, origin, random, -3, 1, 9, loot);
			placeChest(world, chunkBox, origin, random, 2, 1, -1, bossLoot);
			placeChest(world, chunkBox, origin, random, -2, 1, 1, bossLoot);

			// Boss + mummy guards (direct spawn — no underground spawner scatter)
			spawnEntity(world, chunkBox, origin, random, 0, 1, 3, GCEntities.DUST_TITAN);
			spawnEntity(world, chunkBox, origin, random, -7, 1, 0, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 7, 1, 0, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 0, 1, -7, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 5, 1, 5, GCEntities.MUMMY);
		}
	}
}
