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

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/** Tall solar observatory tower for watching the Sun. */
public class SolarObservatoryStructure extends Structure {
	public static final Codec<SolarObservatoryStructure> CODEC = createCodec(SolarObservatoryStructure::new);

	public SolarObservatoryStructure(Config config) {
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
		return GCStructures.SOLAR_OBSERVATORY_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.SOLAR_OBSERVATORY_PIECE, 0,
					BlockBox.create(origin.add(-10, -16, -10), origin.add(10, 28, 10)));
			this.origin = origin;
		}

		public Piece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.SOLAR_OBSERVATORY_PIECE, nbt);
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
			int H = 18;
			for (int x = -3; x <= 3; x++) {
				for (int z = -3; z <= 3; z++) {
					set(world, chunkBox, origin, x, 0, z, GCBlocks.ROCKET_METAL.getDefaultState());
					fillSupport(world, chunkBox, origin, x, 0, z, GCBlocks.MERCURY_STONE.getDefaultState(), 14);
				}
			}
			int[][] legs = {{-2, -2}, {-2, 2}, {2, -2}, {2, 2}};
			for (int[] leg : legs) {
				for (int y = 1; y <= H; y++) {
					set(world, chunkBox, origin, leg[0], y, leg[1], GCBlocks.ROCKET_METAL.getDefaultState());
				}
			}
			for (int y = 3; y <= H; y += 3) {
				for (int t = -2; t <= 2; t++) {
					set(world, chunkBox, origin, t, y, -2, GCBlocks.ROCKET_PANEL.getDefaultState());
					set(world, chunkBox, origin, t, y, 2, GCBlocks.ROCKET_PANEL.getDefaultState());
					set(world, chunkBox, origin, -2, y, t, GCBlocks.ROCKET_PANEL.getDefaultState());
					set(world, chunkBox, origin, 2, y, t, GCBlocks.ROCKET_PANEL.getDefaultState());
				}
			}
			for (int x = -4; x <= 4; x++) {
				for (int z = -4; z <= 4; z++) {
					if (Math.abs(x) == 4 || Math.abs(z) == 4 || (Math.abs(x) <= 1 && Math.abs(z) <= 1)) {
						set(world, chunkBox, origin, x, H, z, GCBlocks.ROCKET_METAL.getDefaultState());
					}
				}
			}
			for (int i = -3; i <= 3; i++) {
				set(world, chunkBox, origin, i, H + 1, -5, GCBlocks.SPACE_GLASS.getDefaultState());
				set(world, chunkBox, origin, i, H + 2, -5, GCBlocks.SPACE_GLASS.getDefaultState());
			}
			set(world, chunkBox, origin, 0, H + 1, 0, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
			set(world, chunkBox, origin, 0, H + 3, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(world, chunkBox, origin, 1, H + 1, 1, GCBlocks.WORKER_CONSOLE.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/solar_observatory");
			placeChest(world, chunkBox, origin, random, 0, H, 2, loot);
			placeChest(world, chunkBox, origin, random, -1, 1, -1, loot);
		}
	}
}
