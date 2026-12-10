package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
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
import ru.galacticube.worldgen.feature.MirandaSurfaceReplaceFeature;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Geothermal Corona station — glass/iron research module suspended over a Miranda canyon,
 * anchored by foundation pillars to scarp rims.
 */
public class MirandaCoronaStationStructure extends Structure {
	public static final Codec<MirandaCoronaStationStructure> CODEC = createCodec(MirandaCoronaStationStructure::new);

	public MirandaCoronaStationStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		// Prefer canyon-adjacent chunks so pillars can bite into scarps
		if (!MirandaSurfaceReplaceFeature.isNearCanyon(x, z, 24)) {
			return Optional.empty();
		}
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 40) return Optional.empty();
		// Hang the module above the canyon floor / mid-air
		int hangY = MathHelper.clamp(y + 28, 70, 220);
		BlockPos pos = new BlockPos(x, hangY, z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MIRANDA_CORONA_STATION_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.MIRANDA_CORONA_STATION_PIECE, 0,
					BlockBox.create(o.add(-16, -40, -16), o.add(16, 12, 16)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.MIRANDA_CORONA_STATION_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = this.origin;
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var glass = GCBlocks.SPACE_GLASS.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();
			var crate = GCBlocks.WORKER_CRATE.getDefaultState();
			var ice = GCBlocks.MIRANDA_ICE.getDefaultState();
			var stone = GCBlocks.MIRANDA_STONE.getDefaultState();

			// Suspended hollow module (7×5×7)
			fillBox(w, bb, o, -3, 0, -3, 3, 0, 3, metal);
			for (int y = 1; y <= 4; y++) {
				for (int x = -3; x <= 3; x++) {
					set(w, bb, o, x, y, -3, (Math.abs(x) <= 1 && y <= 3) ? glass : panel);
					set(w, bb, o, x, y, 3, (Math.abs(x) <= 1 && y <= 3) ? glass : panel);
				}
				for (int z = -3; z <= 3; z++) {
					set(w, bb, o, -3, y, z, (Math.abs(z) <= 1 && y <= 3) ? glass : panel);
					set(w, bb, o, 3, y, z, (Math.abs(z) <= 1 && y <= 3) ? glass : panel);
				}
			}
			fillBox(w, bb, o, -3, 5, -3, 3, 5, 3, metal);
			clearBox(w, bb, o, -2, 1, -2, 2, 4, 2);

			// Doorways
			set(w, bb, o, 0, 1, -3, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, -3, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 1, 3, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, 3, Blocks.AIR.getDefaultState());

			// Abandoned drill rig hanging below module
			for (int y = -1; y >= -10; y--) {
				set(w, bb, o, 0, y, 0, Blocks.IRON_BARS.getDefaultState());
			}
			set(w, bb, o, 0, -11, 0, metal);
			set(w, bb, o, 1, -11, 0, Blocks.IRON_BLOCK.getDefaultState());
			set(w, bb, o, -1, -11, 0, Blocks.IRON_BLOCK.getDefaultState());
			set(w, bb, o, 0, -12, 0, Blocks.ANVIL.getDefaultState());

			// Interior props
			set(w, bb, o, -2, 1, -1, console);
			set(w, bb, o, -2, 1, 1, crate);
			set(w, bb, o, 2, 1, 0, Blocks.REDSTONE_LAMP.getDefaultState());
			set(w, bb, o, 0, 1, 0, Blocks.IRON_BARS.getDefaultState()); // hatch to drill

			// Foundation pillars toward scarp rims (N/E/S/W offsets)
			anchorPillar(w, bb, o, -10, -2, ice, stone, metal);
			anchorPillar(w, bb, o, 10, -2, ice, stone, metal);
			anchorPillar(w, bb, o, -2, -10, ice, stone, metal);
			anchorPillar(w, bb, o, 2, 10, ice, stone, metal);
			// Chain/cable runs from module corners to pillars
			for (int i = 1; i <= 8; i++) {
				set(w, bb, o, -3 - i / 2, 2, -3, Blocks.IRON_BARS.getDefaultState());
				set(w, bb, o, 3 + i / 2, 2, -3, Blocks.IRON_BARS.getDefaultState());
				set(w, bb, o, -3, 2, -3 - i / 2, Blocks.IRON_BARS.getDefaultState());
				set(w, bb, o, 3, 2, 3 + i / 2, Blocks.IRON_BARS.getDefaultState());
			}

			var loot = GalacticubeMod.id("chests/miranda_corona");
			placeChest(w, bb, o, r, -1, 1, 2, loot);
			placeChest(w, bb, o, r, 1, 1, -2, loot);
			placeChest(w, bb, o, r, 2, 1, 1, loot);
		}

		/** Pillar from module deck down until solid ground (or max depth). */
		private static void anchorPillar(StructureWorldAccess w, BlockBox bb, BlockPos o,
										int px, int pz, BlockState ice, BlockState stone, BlockState metal) {
			set(w, bb, o, px, 0, pz, metal);
			set(w, bb, o, px, 1, pz, metal);
			for (int dy = 0; dy <= 36; dy++) {
				BlockPos.Mutable m = new BlockPos.Mutable(o.getX() + px, o.getY() - dy, o.getZ() + pz);
				if (!bb.contains(m)) continue;
				BlockState s = w.getBlockState(m);
				if (dy > 2 && !s.isAir() && !s.getCollisionShape(w, m).isEmpty()) break;
				BlockState fill = (dy % 4 == 0) ? metal : (((o.getY() - dy) / 3 & 1) == 0 ? ice : stone);
				w.setBlockState(m, fill, 2);
			}
		}
	}
}
