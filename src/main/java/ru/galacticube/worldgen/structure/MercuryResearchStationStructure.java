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
 * Mercury Research Station — paved pad, airlock lab, solar wing, antenna mast, sample lockers.
 */
public class MercuryResearchStationStructure extends Structure {
	public static final Codec<MercuryResearchStationStructure> CODEC = createCodec(MercuryResearchStationStructure::new);

	public MercuryResearchStationStructure(Config config) {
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
		return GCStructures.MERCURY_RESEARCH_STATION_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.MERCURY_RESEARCH_STATION_PIECE, 0,
					BlockBox.create(origin.add(-16, -28, -16), origin.add(16, 22, 16)));
			this.origin = origin;
		}

		public Piece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.MERCURY_RESEARCH_STATION_PIECE, nbt);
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
			if (f < 0.25f) return GCBlocks.ROCKET_PANEL.getDefaultState();
			if (f < 0.40f) return GCBlocks.ROCKET_DARK.getDefaultState();
			return GCBlocks.ROCKET_METAL.getDefaultState();
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.15f
					? GCBlocks.MERCURY_CRYPT_CRACKED.getDefaultState()
					: GCBlocks.MERCURY_BRICKS.getDefaultState();
		}

		private void glassWindow(StructureWorldAccess world, BlockBox box, BlockPos o, int x, int y, int z) {
			set(world, box, o, x, y, z, GCBlocks.SPACE_GLASS.getDefaultState());
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);

			// Dust apron + metal pad
			for (int x = -12; x <= 12; x++) {
				for (int z = -12; z <= 12; z++) {
					double d = Math.sqrt(x * x + z * z);
					boolean pad = Math.abs(x) <= 9 && Math.abs(z) <= 9;
					BlockState floor = pad
							? ((Math.abs(x) + Math.abs(z)) % 3 == 0
							? GCBlocks.ROCKET_DARK.getDefaultState()
							: GCBlocks.ROCKET_METAL.getDefaultState())
							: GCBlocks.MERCURY_DUST.getDefaultState();
					set(world, chunkBox, origin, x, 0, z, floor);
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MERCURY_STONE.getDefaultState(), 22);
					if (!pad && d < 13 && random.nextFloat() < 0.08f) {
						set(world, chunkBox, origin, x, 1, z, GCBlocks.MERCURY_DUST.getDefaultState());
					}
				}
			}

			// ===== Main habitat (west) =====
			int hx0 = -8, hx1 = -1, hz0 = -6, hz1 = 4;
			for (int y = 1; y <= 5; y++) {
				for (int x = hx0; x <= hx1; x++) {
					for (int z = hz0; z <= hz1; z++) {
						boolean edge = x == hx0 || x == hx1 || z == hz0 || z == hz1;
						boolean door = x == hx1 && z >= -1 && z <= 1 && y <= 2;
						boolean winS = z == hz0 && x >= -6 && x <= -3 && y >= 2 && y <= 3;
						boolean winN = z == hz1 && x >= -6 && x <= -3 && y >= 2 && y <= 3;
						if (!edge) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (door) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (winS || winN) {
							glassWindow(world, chunkBox, origin, x, y, z);
						} else {
							set(world, chunkBox, origin, x, y, z, wall(random));
						}
					}
				}
			}
			// Roof + overhang
			for (int x = hx0 - 1; x <= hx1 + 1; x++) {
				for (int z = hz0 - 1; z <= hz1 + 1; z++) {
					set(world, chunkBox, origin, x, 6, z, metal(random));
				}
			}
			// Interior props
			set(world, chunkBox, origin, -6, 1, -4, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, -5, 1, -4, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
			set(world, chunkBox, origin, -4, 1, -4, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -6, 1, 2, Blocks.BLAST_FURNACE.getDefaultState());
			set(world, chunkBox, origin, -3, 1, 2, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -4, 4, -1, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, -5, 4, 1, Blocks.SEA_LANTERN.getDefaultState());

			// Airlock corridor toward pad center
			for (int x = -1; x <= 2; x++) {
				for (int y = 1; y <= 3; y++) {
					set(world, chunkBox, origin, x, y, -1, metal(random));
					set(world, chunkBox, origin, x, y, 1, metal(random));
					set(world, chunkBox, origin, x, y, 0, Blocks.AIR.getDefaultState());
				}
				set(world, chunkBox, origin, x, 4, 0, metal(random));
				set(world, chunkBox, origin, x, 4, -1, metal(random));
				set(world, chunkBox, origin, x, 4, 1, metal(random));
			}

			// ===== Solar wing (east) =====
			for (int x = 3; x <= 9; x++) {
				for (int z = -5; z <= 5; z++) {
					set(world, chunkBox, origin, x, 1, z, GCBlocks.ROCKET_DARK.getDefaultState());
					if ((x + z) % 2 == 0) {
						glassWindow(world, chunkBox, origin, x, 2, z);
					} else {
						set(world, chunkBox, origin, x, 2, z, GCBlocks.ROCKET_PANEL.getDefaultState());
					}
					set(world, chunkBox, origin, x, 3, z, GCBlocks.ROCKET_PANEL.getDefaultState());
				}
			}
			// Support struts under solar wing
			for (int z = -4; z <= 4; z += 4) {
				for (int y = 1; y <= 1; y++) {
					set(world, chunkBox, origin, 4, y, z, GCBlocks.ROCKET_METAL.getDefaultState());
					set(world, chunkBox, origin, 8, y, z, GCBlocks.ROCKET_METAL.getDefaultState());
				}
			}

			// ===== Antenna / sensor tower (south) =====
			int mastH = 14;
			for (int y = 1; y <= mastH; y++) {
				set(world, chunkBox, origin, 0, y, 7, GCBlocks.ROCKET_RED.getDefaultState());
				if (y % 3 == 0) {
					set(world, chunkBox, origin, -1, y, 7, metal(random));
					set(world, chunkBox, origin, 1, y, 7, metal(random));
					set(world, chunkBox, origin, 0, y, 6, metal(random));
					set(world, chunkBox, origin, 0, y, 8, metal(random));
				}
			}
			set(world, chunkBox, origin, 0, mastH + 1, 7, Blocks.LIGHTNING_ROD.getDefaultState());
			set(world, chunkBox, origin, -1, mastH, 7, GCBlocks.ROCKET_PANEL.getDefaultState());
			set(world, chunkBox, origin, 1, mastH, 7, GCBlocks.ROCKET_PANEL.getDefaultState());
			glassWindow(world, chunkBox, origin, 0, mastH, 6);

			// Sample lockers / crates on pad
			set(world, chunkBox, origin, 4, 1, -8, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 5, 1, -8, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -7, 1, 6, Blocks.IRON_BLOCK.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/mercury_research_station");
			placeChest(world, chunkBox, origin, random, -6, 1, -3, loot);
			placeChest(world, chunkBox, origin, random, -3, 1, 1, loot);
			placeChest(world, chunkBox, origin, random, 6, 1, 0, loot);

			spawnEntity(world, chunkBox, origin, random, -5, 1, 0, GCEntities.SPACE_WORKER);
			spawnEntity(world, chunkBox, origin, random, -4, 1, -2, GCEntities.SPACE_WORKER);
		}
	}
}
