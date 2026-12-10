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
 * Ceres Geological Research Station — ice/dust apron, habitat lab, salt core drill wing,
 * solar panels, antenna mast, sample lockers.
 */
public class CeresGeologicalStationStructure extends Structure {
	public static final Codec<CeresGeologicalStationStructure> CODEC = createCodec(CeresGeologicalStationStructure::new);

	public CeresGeologicalStationStructure(Config config) {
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
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 20, 240), z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.CERES_GEOLOGICAL_STATION_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.CERES_GEOLOGICAL_STATION_PIECE, 0,
					BlockBox.create(origin.add(-16, -24, -16), origin.add(16, 22, 16)));
			this.origin = origin;
		}

		public Piece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.CERES_GEOLOGICAL_STATION_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		private BlockState metal(Random r) {
			float f = r.nextFloat();
			if (f < 0.22f) return GCBlocks.ROCKET_PANEL.getDefaultState();
			if (f < 0.38f) return GCBlocks.ROCKET_DARK.getDefaultState();
			return GCBlocks.ROCKET_METAL.getDefaultState();
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.12f
					? GCBlocks.ROCKET_PANEL.getDefaultState()
					: GCBlocks.CERES_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);
			BlockState dust = GCBlocks.CERES_DUST.getDefaultState();
			BlockState ice = GCBlocks.CERES_ICE.getDefaultState();
			BlockState salt = GCBlocks.CERES_SALT.getDefaultState();
			BlockState stone = GCBlocks.CERES_STONE.getDefaultState();

			// Apron: dust / ice mosaic + metal pad
			for (int x = -12; x <= 12; x++) {
				for (int z = -12; z <= 12; z++) {
					double d = Math.sqrt(x * x + z * z);
					boolean pad = Math.abs(x) <= 9 && Math.abs(z) <= 9;
					BlockState floor;
					if (pad) {
						floor = ((Math.abs(x) + Math.abs(z)) % 3 == 0)
								? GCBlocks.ROCKET_DARK.getDefaultState()
								: GCBlocks.ROCKET_METAL.getDefaultState();
					} else if (d < 13 && (x + z) % 5 == 0) {
						floor = ice;
					} else {
						floor = dust;
					}
					set(world, chunkBox, origin, x, 0, z, floor);
					fillSupport(world, chunkBox, origin, x, 0, z, stone, 20);
					if (!pad && d < 13 && random.nextFloat() < 0.06f) {
						set(world, chunkBox, origin, x, 1, z, salt);
					}
				}
			}

			// ===== Habitat lab (west) =====
			int hx0 = -9, hx1 = -1, hz0 = -6, hz1 = 5;
			for (int y = 1; y <= 5; y++) {
				for (int x = hx0; x <= hx1; x++) {
					for (int z = hz0; z <= hz1; z++) {
						boolean edge = x == hx0 || x == hx1 || z == hz0 || z == hz1;
						boolean door = x == hx1 && z >= -1 && z <= 1 && y <= 2;
						boolean winS = z == hz0 && x >= -7 && x <= -3 && y >= 2 && y <= 3;
						boolean winN = z == hz1 && x >= -7 && x <= -3 && y >= 2 && y <= 3;
						if (!edge || door) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (winS || winN) {
							set(world, chunkBox, origin, x, y, z, GCBlocks.SPACE_GLASS.getDefaultState());
						} else {
							set(world, chunkBox, origin, x, y, z, wall(random));
						}
					}
				}
			}
			for (int x = hx0 - 1; x <= hx1 + 1; x++) {
				for (int z = hz0 - 1; z <= hz1 + 1; z++) {
					set(world, chunkBox, origin, x, 6, z, metal(random));
				}
			}
			set(world, chunkBox, origin, -7, 1, -4, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, -6, 1, -4, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
			set(world, chunkBox, origin, -5, 1, -4, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -7, 1, 3, Blocks.BLAST_FURNACE.getDefaultState());
			set(world, chunkBox, origin, -4, 1, 3, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -6, 1, 1, salt);
			set(world, chunkBox, origin, -5, 1, 1, ice);
			set(world, chunkBox, origin, -5, 4, -1, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, -6, 4, 2, Blocks.SEA_LANTERN.getDefaultState());

			// Airlock corridor to pad center
			for (int x = -1; x <= 2; x++) {
				for (int y = 1; y <= 3; y++) {
					set(world, chunkBox, origin, x, y, -1, metal(random));
					set(world, chunkBox, origin, x, y, 1, metal(random));
					set(world, chunkBox, origin, x, y, 0, Blocks.AIR.getDefaultState());
				}
				set(world, chunkBox, origin, x, 4, -1, metal(random));
				set(world, chunkBox, origin, x, 4, 0, metal(random));
				set(world, chunkBox, origin, x, 4, 1, metal(random));
			}

			// ===== Salt-core drill wing (east) =====
			for (int x = 3; x <= 10; x++) {
				for (int z = -4; z <= 4; z++) {
					set(world, chunkBox, origin, x, 1, z, GCBlocks.ROCKET_DARK.getDefaultState());
					boolean edge = x == 3 || x == 10 || z == -4 || z == 4;
					if (edge) {
						set(world, chunkBox, origin, x, 2, z, wall(random));
						set(world, chunkBox, origin, x, 3, z, metal(random));
					} else {
						set(world, chunkBox, origin, x, 2, z, Blocks.AIR.getDefaultState());
						set(world, chunkBox, origin, x, 3, z, GCBlocks.ROCKET_PANEL.getDefaultState());
					}
				}
			}
			// Drill shaft into ice/salt
			clearBox(world, chunkBox, origin, 6, -6, -1, 8, 1, 1);
			for (int y = -6; y <= 0; y++) {
				set(world, chunkBox, origin, 5, y, -1, stone);
				set(world, chunkBox, origin, 5, y, 1, stone);
				set(world, chunkBox, origin, 9, y, -1, stone);
				set(world, chunkBox, origin, 9, y, 1, stone);
				set(world, chunkBox, origin, 6, y, -2, stone);
				set(world, chunkBox, origin, 8, y, -2, stone);
				set(world, chunkBox, origin, 6, y, 2, stone);
				set(world, chunkBox, origin, 8, y, 2, stone);
			}
			set(world, chunkBox, origin, 7, 1, 0, Blocks.IRON_BLOCK.getDefaultState());
			set(world, chunkBox, origin, 7, 2, 0, GCBlocks.ROCKET_RED.getDefaultState());
			set(world, chunkBox, origin, 6, -5, 0, GCBlocks.CERES_SALT_ORE.getDefaultState());
			set(world, chunkBox, origin, 8, -4, 0, GCBlocks.CERES_SALT_ORE.getDefaultState());
			set(world, chunkBox, origin, 7, -3, 0, salt);

			// Solar wing (north)
			for (int x = -4; x <= 4; x++) {
				for (int z = 7; z <= 11; z++) {
					set(world, chunkBox, origin, x, 1, z, GCBlocks.ROCKET_DARK.getDefaultState());
					if ((x + z) % 2 == 0) {
						set(world, chunkBox, origin, x, 2, z, GCBlocks.SPACE_GLASS.getDefaultState());
					} else {
						set(world, chunkBox, origin, x, 2, z, GCBlocks.ROCKET_PANEL.getDefaultState());
					}
					set(world, chunkBox, origin, x, 3, z, GCBlocks.ROCKET_PANEL.getDefaultState());
				}
			}

			// Antenna mast (south)
			int mastH = 13;
			for (int y = 1; y <= mastH; y++) {
				set(world, chunkBox, origin, 0, y, -9, GCBlocks.ROCKET_RED.getDefaultState());
				if (y % 3 == 0) {
					set(world, chunkBox, origin, -1, y, -9, metal(random));
					set(world, chunkBox, origin, 1, y, -9, metal(random));
					set(world, chunkBox, origin, 0, y, -10, metal(random));
					set(world, chunkBox, origin, 0, y, -8, metal(random));
				}
			}
			set(world, chunkBox, origin, 0, mastH + 1, -9, Blocks.LIGHTNING_ROD.getDefaultState());
			set(world, chunkBox, origin, -1, mastH, -9, GCBlocks.ROCKET_PANEL.getDefaultState());
			set(world, chunkBox, origin, 1, mastH, -9, GCBlocks.ROCKET_PANEL.getDefaultState());

			// Sample lockers
			set(world, chunkBox, origin, 4, 1, -8, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 5, 1, -8, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -8, 1, 6, salt);

			Identifier loot = GalacticubeMod.id("chests/ceres_geological_station");
			placeChest(world, chunkBox, origin, random, -7, 1, -2, loot);
			placeChest(world, chunkBox, origin, random, -3, 1, 2, loot);
			placeChest(world, chunkBox, origin, random, 7, 1, -2, loot);

			spawnEntity(world, chunkBox, origin, random, -5, 1, 0, GCEntities.SPACE_WORKER);
			spawnEntity(world, chunkBox, origin, random, -4, 1, -2, GCEntities.SPACE_WORKER);
		}
	}
}
