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
 * Operational Mars weather station — intact tower, lit shack, living Space Workers.
 */
public class MarsMannedWeatherStationStructure extends Structure {
	public static final Codec<MarsMannedWeatherStationStructure> CODEC = createCodec(MarsMannedWeatherStationStructure::new);

	public MarsMannedWeatherStationStructure(Config config) {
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
				collector.addPiece(new MarsMannedWeatherStationPiece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MARS_MANNED_WEATHER_STATION_TYPE;
	}

	public static class MarsMannedWeatherStationPiece extends StructurePiece {
		private final BlockPos origin;

		public MarsMannedWeatherStationPiece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.MARS_MANNED_WEATHER_STATION_PIECE, 0,
					BlockBox.create(origin.add(-12, -36, -12), origin.add(12, 30, 12)));
			this.origin = origin;
		}

		public MarsMannedWeatherStationPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.MARS_MANNED_WEATHER_STATION_PIECE, nbt);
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
			if (f < 0.35f) return GCBlocks.ROCKET_PANEL.getDefaultState();
			if (f < 0.55f) return GCBlocks.ROCKET_DARK.getDefaultState();
			return GCBlocks.ROCKET_METAL.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);
			int pad = 8;
			int towerH = 14;

			// Clean metal pad
			for (int x = -pad - 1; x <= pad + 1; x++) {
				for (int z = -pad - 1; z <= pad + 1; z++) {
					boolean inner = Math.abs(x) <= pad && Math.abs(z) <= pad;
					BlockState floor = inner
							? GCBlocks.ROCKET_METAL.getDefaultState()
							: GCBlocks.MARS_DUST.getDefaultState();
					set(world, chunkBox, origin, x, 0, z, floor);
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MARS_STONE.getDefaultState(), 20);
				}
			}

			// Intact lattice tower
			int[][] corners = {{-3, -3}, {-3, 3}, {3, -3}, {3, 3}};
			for (int[] c : corners) {
				for (int y = 1; y <= towerH; y++) {
					set(world, chunkBox, origin, c[0], y, c[1], metal(random));
				}
			}
			for (int y = 3; y <= towerH; y += 3) {
				for (int t = -2; t <= 2; t++) {
					set(world, chunkBox, origin, t, y, -3, metal(random));
					set(world, chunkBox, origin, t, y, 3, metal(random));
					set(world, chunkBox, origin, -3, y, t, metal(random));
					set(world, chunkBox, origin, 3, y, t, metal(random));
				}
			}

			// Instrument deck
			for (int x = -4; x <= 4; x++) {
				for (int z = -4; z <= 4; z++) {
					if (Math.abs(x) == 4 || Math.abs(z) == 4 || (Math.abs(x) <= 1 && Math.abs(z) <= 1)) {
						set(world, chunkBox, origin, x, towerH, z, metal(random));
					}
				}
			}
			for (int i = -2; i <= 2; i++) {
				set(world, chunkBox, origin, i, towerH + 1, -5, GCBlocks.SPACE_GLASS.getDefaultState());
				set(world, chunkBox, origin, i, towerH + 2, -5, GCBlocks.SPACE_GLASS.getDefaultState());
				set(world, chunkBox, origin, 5, towerH + 1, i, GCBlocks.SPACE_GLASS.getDefaultState());
			}

			// Antenna
			for (int y = towerH + 1; y <= towerH + 6; y++) {
				set(world, chunkBox, origin, 0, y, 0, GCBlocks.ROCKET_RED.getDefaultState());
			}
			set(world, chunkBox, origin, 0, towerH + 7, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(world, chunkBox, origin, 1, towerH + 5, 0, GCBlocks.ROCKET_PANEL.getDefaultState());
			set(world, chunkBox, origin, -1, towerH + 5, 0, GCBlocks.ROCKET_PANEL.getDefaultState());
			set(world, chunkBox, origin, 0, towerH, 0, Blocks.SEA_LANTERN.getDefaultState());

			// Habitable shack (intact walls + glass)
			for (int y = 1; y <= 3; y++) {
				for (int x = -7; x <= -2; x++) {
					for (int z = -7; z <= -2; z++) {
						boolean edge = x == -7 || x == -2 || z == -7 || z == -2;
						boolean door = z == -2 && x >= -5 && x <= -4 && y <= 2;
						boolean window = y == 2 && edge && !door
								&& ((x == -7 && (z == -5 || z == -4))
								|| (z == -7 && (x == -5 || x == -4))
								|| (x == -2 && z == -5));
						if (!edge) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (door) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (window) {
							set(world, chunkBox, origin, x, y, z, GCBlocks.SPACE_GLASS.getDefaultState());
						} else {
							set(world, chunkBox, origin, x, y, z, metal(random));
						}
					}
				}
			}
			for (int x = -7; x <= -2; x++) {
				for (int z = -7; z <= -2; z++) {
					set(world, chunkBox, origin, x, 4, z, GCBlocks.ROCKET_DARK.getDefaultState());
				}
			}

			set(world, chunkBox, origin, -6, 1, -6, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, -5, 1, -6, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -4, 1, -6, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -3, 1, -5, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
			set(world, chunkBox, origin, -6, 3, -6, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, -3, 3, -3, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, -6, 1, -3, Blocks.CRAFTING_TABLE.getDefaultState());
			set(world, chunkBox, origin, -5, 1, -3, Blocks.FURNACE.getDefaultState());

			// Outdoor gear
			set(world, chunkBox, origin, 5, 1, 5, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 6, 1, -4, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -1, 1, 6, Blocks.BLAST_FURNACE.getDefaultState());
			set(world, chunkBox, origin, 4, 1, -6, Blocks.SEA_LANTERN.getDefaultState());
			set(world, chunkBox, origin, -6, 1, 4, Blocks.SEA_LANTERN.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/mars_manned_weather_station");
			Identifier rare = GalacticubeMod.id("chests/mars_manned_weather_station_rare");
			placeChest(world, chunkBox, origin, random, -6, 1, -5, loot);
			placeChest(world, chunkBox, origin, random, 5, 1, 4, loot);
			placeChest(world, chunkBox, origin, random, 0, towerH, 2, rare);

			// Living crew
			spawnEntity(world, chunkBox, origin, random, -5, 1, -4, GCEntities.SPACE_WORKER);
			spawnEntity(world, chunkBox, origin, random, -4, 1, -5, GCEntities.SPACE_WORKER);
			spawnEntity(world, chunkBox, origin, random, 2, 1, 2, GCEntities.SPACE_WORKER);
			if (random.nextBoolean()) {
				spawnEntity(world, chunkBox, origin, random, 0, towerH + 1, -1, GCEntities.SPACE_WORKER);
			}
		}
	}
}
