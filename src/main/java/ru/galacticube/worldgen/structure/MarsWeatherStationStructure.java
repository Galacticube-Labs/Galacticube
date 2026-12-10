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
 * Abandoned Mars weather station — lattice tower, instrument deck, dust drifts, mummy spawners.
 */
public class MarsWeatherStationStructure extends Structure {
	public static final Codec<MarsWeatherStationStructure> CODEC = createCodec(MarsWeatherStationStructure::new);

	public MarsWeatherStationStructure(Config config) {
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
				collector.addPiece(new MarsWeatherStationPiece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MARS_WEATHER_STATION_TYPE;
	}

	public static class MarsWeatherStationPiece extends StructurePiece {
		private final BlockPos origin;

		public MarsWeatherStationPiece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.MARS_WEATHER_STATION_PIECE, 0,
					BlockBox.create(origin.add(-10, -36, -10), origin.add(10, 28, 10)));
			this.origin = origin;
		}

		public MarsWeatherStationPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.MARS_WEATHER_STATION_PIECE, nbt);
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
			if (f < 0.25f) return GCBlocks.ROCKET_DARK.getDefaultState();
			if (f < 0.45f) return GCBlocks.MARS_PYRAMID_BRICKS_CRACKED.getDefaultState();
			if (f < 0.65f) return GCBlocks.ROCKET_PANEL.getDefaultState();
			return GCBlocks.ROCKET_METAL.getDefaultState();
		}

		private boolean ruined(Random r, float chance) {
			return r.nextFloat() < chance;
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);
			int pad = 7;
			int towerH = 14;

			// Dust apron + pad
			for (int x = -pad - 2; x <= pad + 2; x++) {
				for (int z = -pad - 2; z <= pad + 2; z++) {
					boolean inner = Math.abs(x) <= pad && Math.abs(z) <= pad;
					BlockState floor = inner
							? (ruined(random, 0.3f) ? GCBlocks.MARS_DUST.getDefaultState() : GCBlocks.ROCKET_METAL.getDefaultState())
							: GCBlocks.MARS_DUST.getDefaultState();
					set(world, chunkBox, origin, x, 0, z, floor);
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MARS_STONE.getDefaultState(), 20);
					if (!inner && ruined(random, 0.2f)) {
						set(world, chunkBox, origin, x, 1, z, GCBlocks.MARS_DUST.getDefaultState());
					}
				}
			}

			// Lattice tower corners
			int[][] corners = {{-3, -3}, {-3, 3}, {3, -3}, {3, 3}};
			for (int[] c : corners) {
				for (int y = 1; y <= towerH; y++) {
					if (ruined(random, y > 10 ? 0.25f : 0.08f)) continue;
					set(world, chunkBox, origin, c[0], y, c[1], metal(random));
				}
			}

			// Cross braces every 3 levels
			for (int y = 3; y <= towerH; y += 3) {
				for (int t = -2; t <= 2; t++) {
					if (!ruined(random, 0.2f)) set(world, chunkBox, origin, t, y, -3, metal(random));
					if (!ruined(random, 0.2f)) set(world, chunkBox, origin, t, y, 3, metal(random));
					if (!ruined(random, 0.2f)) set(world, chunkBox, origin, -3, y, t, metal(random));
					if (!ruined(random, 0.2f)) set(world, chunkBox, origin, 3, y, t, metal(random));
				}
			}

			// Instrument deck (y = towerH)
			for (int x = -4; x <= 4; x++) {
				for (int z = -4; z <= 4; z++) {
					if (Math.abs(x) == 4 || Math.abs(z) == 4 || (Math.abs(x) <= 1 && Math.abs(z) <= 1)) {
						if (!ruined(random, 0.15f)) {
							set(world, chunkBox, origin, x, towerH, z, metal(random));
						}
					}
				}
			}

			// Solar / sensor panels
			for (int i = -2; i <= 2; i++) {
				if (!ruined(random, 0.25f)) {
					set(world, chunkBox, origin, i, towerH + 1, -5, GCBlocks.SPACE_GLASS.getDefaultState());
					set(world, chunkBox, origin, i, towerH + 2, -5, GCBlocks.SPACE_GLASS.getDefaultState());
				}
				if (!ruined(random, 0.25f)) {
					set(world, chunkBox, origin, 5, towerH + 1, i, GCBlocks.SPACE_GLASS.getDefaultState());
				}
			}

			// Antenna mast
			for (int y = towerH + 1; y <= towerH + 6; y++) {
				if (!ruined(random, 0.1f)) {
					set(world, chunkBox, origin, 0, y, 0, GCBlocks.ROCKET_RED.getDefaultState());
				}
			}
			set(world, chunkBox, origin, 0, towerH + 7, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(world, chunkBox, origin, 1, towerH + 5, 0, GCBlocks.ROCKET_PANEL.getDefaultState());
			set(world, chunkBox, origin, -1, towerH + 5, 0, GCBlocks.ROCKET_PANEL.getDefaultState());

			// Ground shack
			for (int y = 1; y <= 3; y++) {
				for (int x = -6; x <= -2; x++) {
					for (int z = -6; z <= -2; z++) {
						boolean edge = x == -6 || x == -2 || z == -6 || z == -2;
						boolean door = z == -2 && x >= -4 && x <= -3 && y <= 2;
						if (!edge) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (door) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else if (ruined(random, 0.2f)) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						} else {
							set(world, chunkBox, origin, x, y, z, metal(random));
						}
					}
				}
			}
			for (int x = -6; x <= -2; x++) {
				for (int z = -6; z <= -2; z++) {
					if (!ruined(random, 0.35f)) {
						set(world, chunkBox, origin, x, 4, z, metal(random));
					} else {
						set(world, chunkBox, origin, x, 4, z, GCBlocks.MARS_DUST.getDefaultState());
					}
				}
			}

			set(world, chunkBox, origin, -5, 1, -5, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, -4, 1, -5, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -3, 1, -4, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
			if (!ruined(random, 0.4f)) {
				set(world, chunkBox, origin, -5, 3, -5, Blocks.SEA_LANTERN.getDefaultState());
			}

			// Equipment crates around tower
			set(world, chunkBox, origin, 5, 1, 5, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, 6, 1, -4, GCBlocks.WORKER_CRATE.getDefaultState());
			set(world, chunkBox, origin, -1, 1, 6, Blocks.BLAST_FURNACE.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/mars_weather_station");
			Identifier rare = GalacticubeMod.id("chests/mars_weather_station_rare");
			placeChest(world, chunkBox, origin, random, -5, 1, -4, loot);
			placeChest(world, chunkBox, origin, random, 5, 1, 4, loot);
			placeChest(world, chunkBox, origin, random, 0, towerH, 2, rare);

			// Direct spawn in the shack / pad — spawners + piece spawn_overrides were placing under the surface
			spawnEntity(world, chunkBox, origin, random, -4, 1, -3, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, 2, 1, -2, GCEntities.MUMMY);
			spawnEntity(world, chunkBox, origin, random, -3, 1, -4, GCEntities.MUMMY);
		}
	}
}
