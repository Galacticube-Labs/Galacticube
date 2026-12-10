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
import ru.galacticube.content.GCEntities;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Заброшенный марсианский форпост — полузасыпанный пылью хабитат с лутом и спавнерами мумий.
 */
public class AbandonedMarsOutpostStructure extends Structure {
	public static final Codec<AbandonedMarsOutpostStructure> CODEC = createCodec(AbandonedMarsOutpostStructure::new);

	public AbandonedMarsOutpostStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		int x = chunkPos.getStartX() + 8;
		int z = chunkPos.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		// Do not force a high minimum — that caused floating bases on low terrain.
		if (y < 16) return Optional.empty();
		y = MathHelper.clamp(y, 16, 240);
		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new AbandonedMarsOutpostPiece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.ABANDONED_MARS_OUTPOST_TYPE;
	}

	public static class AbandonedMarsOutpostPiece extends StructurePiece {
		private final BlockPos origin;

		public AbandonedMarsOutpostPiece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.ABANDONED_MARS_OUTPOST_PIECE, 0,
					BlockBox.create(origin.add(-16, -36, -16), origin.add(16, 16, 16)));
			this.origin = origin;
		}

		public AbandonedMarsOutpostPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.ABANDONED_MARS_OUTPOST_PIECE, nbt);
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
			if (f < 0.20f) return GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState();
			if (f < 0.40f) return GCBlocks.MARS_BRICKS.getDefaultState();
			if (f < 0.55f) return GCBlocks.MARS_PYRAMID_SANDSTONE.getDefaultState();
			return GCBlocks.MARS_PYRAMID_BRICKS.getDefaultState();
		}

		private boolean ruined(Random r, float chance) {
			return r.nextFloat() < chance;
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			int R = 11;
			int H = 5;
			BlockPos origin = snapToSurface(world, this.origin);

			// Dust apron + pad + foundation pillars (no floating)
			for (int x = -R - 3; x <= R + 3; x++) {
				for (int z = -R - 3; z <= R + 3; z++) {
					BlockState pad;
					if (Math.abs(x) <= R && Math.abs(z) <= R) {
						pad = ruined(random, 0.35f)
								? GCBlocks.MARS_DUST.getDefaultState()
								: GCBlocks.MARS_PYRAMID_SANDSTONE.getDefaultState();
					} else {
						pad = GCBlocks.MARS_DUST.getDefaultState();
					}
					set(world, chunkBox, origin, x, 0, z, pad);
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MARS_STONE.getDefaultState(), 20);
					if (ruined(random, 0.18f) && (Math.abs(x) > R - 2 || Math.abs(z) > R - 2)) {
						set(world, chunkBox, origin, x, 1, z, GCBlocks.MARS_DUST.getDefaultState());
					}
				}
			}

			// Habitat walls
			for (int y = 1; y <= H; y++) {
				for (int x = -R; x <= R; x++) {
					for (int z = -R; z <= R; z++) {
						boolean edge = x == -R || x == R || z == -R || z == R;
						boolean door = z == R && Math.abs(x) <= 1 && y <= 2;
						boolean window = y == 3 && (
								(Math.abs(x) == R && z % 4 == 0) ||
								(Math.abs(z) == R && x % 4 == 0 && !(z == R && Math.abs(x) <= 1)));
						if (!edge) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
							continue;
						}
						if (door) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (window && !ruined(random, 0.4f)) {
							set(world, chunkBox, origin, x, y, z, GCBlocks.SPACE_GLASS.getDefaultState());
						} else if (ruined(random, y >= 4 ? 0.4f : 0.15f)) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else {
							set(world, chunkBox, origin, x, y, z, wall(random));
						}
					}
				}
			}

			// Roof — half buried / collapsed NE
			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					if ((x > 2 && z < -2 && ruined(random, 0.65f)) || ruined(random, 0.22f)) {
						set(world, chunkBox, origin, x, H + 1, z, GCBlocks.MARS_DUST.getDefaultState());
					} else {
						set(world, chunkBox, origin, x, H + 1, z, wall(random));
					}
				}
			}

			// Inner lab wing
			clearBox(world, chunkBox, origin, -R + 1, 1, -R + 1, -2, 3, -2);
			for (int y = 1; y <= 3; y++) {
				for (int z = -R + 1; z <= -2; z++) {
					if (z == -6 && y <= 2) continue;
					if (!ruined(random, 0.25f)) {
						set(world, chunkBox, origin, -1, y, z, wall(random));
					}
				}
			}

			// Pillars at entrance
			for (int y = 1; y <= 4; y++) {
				set(world, chunkBox, origin, -3, y, R + 1, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				if (y <= 3 || !ruined(random, 0.5f)) {
					set(world, chunkBox, origin, 3, y, R + 1, GCBlocks.MARS_PYRAMID_PILLAR.getDefaultState());
				}
			}
			set(world, chunkBox, origin, -2, 4, R + 1, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());
			set(world, chunkBox, origin, 0, 4, R + 1, GCBlocks.MARS_PYRAMID_CHISELED.getDefaultState());

			scatterDebris(world, chunkBox, origin, random, R);

			set(world, chunkBox, origin, -7, 1, -7, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, -8, 1, -5, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 7, 1, -6, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 6, 1, 6, Blocks.BLAST_FURNACE.getDefaultState());
			set(world, chunkBox, origin, 4, 1, 7, Blocks.SMITHING_TABLE.getDefaultState());

			if (!ruined(random, 0.35f)) set(world, chunkBox, origin, -8, 4, 8, Blocks.SEA_LANTERN.getDefaultState());
			if (!ruined(random, 0.35f)) set(world, chunkBox, origin, 8, 4, 8, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, 0, 4, 0, Blocks.SOUL_LANTERN.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/abandoned_mars_outpost");
			Identifier rare = GalacticubeMod.id("chests/abandoned_mars_outpost_rare");
			placeChest(world, chunkBox, origin, random, -8, 1, -8, loot);
			placeChest(world, chunkBox, origin, random, 8, 1, -7, loot);
			placeChest(world, chunkBox, origin, random, 7, 1, 8, loot);
			placeChest(world, chunkBox, origin, random, -4, 1, 8, rare);
			placeChest(world, chunkBox, origin, random, 0, 1, -8, rare);

			spawnEntity(world, chunkBox, origin, random, -5, 1, 0, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 5, 1, 2, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 0, 1, -5, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 3, 1, -3, GCEntities.MUMMY);
		}

		private void scatterDebris(StructureWorldAccess world, BlockBox chunkBox, BlockPos origin, Random random, int R) {
			for (int i = 0; i < 60; i++) {
				int x = random.nextBetween(-R + 1, R - 1);
				int z = random.nextBetween(-R + 1, R - 1);
				float roll = random.nextFloat();
				if (roll < 0.35f) {
					set(world, chunkBox, origin, x, 1, z, Blocks.COBWEB.getDefaultState());
				} else if (roll < 0.55f) {
					set(world, chunkBox, origin, x, 1, z, Blocks.BONE_BLOCK.getDefaultState());
				} else if (roll < 0.70f) {
					BlockState skull = Blocks.SKELETON_SKULL.getDefaultState()
							.with(SkullBlock.ROTATION, random.nextInt(16));
					set(world, chunkBox, origin, x, 1, z, skull);
				} else if (roll < 0.88f) {
					set(world, chunkBox, origin, x, 1, z, GCBlocks.MARS_DUST.getDefaultState());
				} else {
					set(world, chunkBox, origin, x, 1, z, Blocks.RED_SAND.getDefaultState());
				}
			}
			for (int i = 0; i < 16; i++) {
				int x = random.nextBetween(-R + 1, R - 1);
				int z = random.nextBetween(-R + 1, R - 1);
				set(world, chunkBox, origin, x, 4, z, Blocks.COBWEB.getDefaultState());
			}
		}
	}
}
