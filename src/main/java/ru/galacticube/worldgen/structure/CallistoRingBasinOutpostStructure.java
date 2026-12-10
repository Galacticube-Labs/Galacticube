package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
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

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Callisto Ring Basin Outpost — modules on stepped rim terrain,
 * a bridge to a geology pad, and rare expedition loot.
 */
public class CallistoRingBasinOutpostStructure extends Structure {
	public static final Codec<CallistoRingBasinOutpostStructure> CODEC = createCodec(CallistoRingBasinOutpostStructure::new);

	public CallistoRingBasinOutpostStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 40) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 40, 220), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.CALLISTO_RING_BASIN_OUTPOST_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.CALLISTO_RING_BASIN_OUTPOST_PIECE, 0,
					BlockBox.create(o.add(-18, -48, -18), o.add(18, 28, 18)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.CALLISTO_RING_BASIN_OUTPOST_PIECE, n);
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
			BlockPos o = snapToSurface(w, this.origin);
			var crust = GCBlocks.CALLISTO_DARK_CRUST.getDefaultState();
			var rim = GCBlocks.CALLISTO_RIM.getDefaultState();
			var ejecta = GCBlocks.CALLISTO_EJECTA.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var glass = GCBlocks.SPACE_GLASS.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();

			// Stepped rim terrace (simulates basin edge)
			for (int x = -10; x <= 10; x++) {
				for (int z = -4; z <= 12; z++) {
					int step = z < 2 ? 0 : (z < 6 ? 1 : (z < 10 ? 2 : 1));
					int y = -step;
					set(w, bb, o, x, y - 1, z, rim);
					set(w, bb, o, x, y, z, z > 8 ? ejecta : crust);
					fillSupport(w, bb, o, x, y - 1, z, GCBlocks.CALLISTO_STONE.getDefaultState(), 10);
				}
			}

			// Lower module (outer shelf)
			buildModule(w, bb, o, -8, 0, -2, panel, glass, console, metal);
			// Mid module on higher step
			buildModule(w, bb, o, 3, -1, 3, panel, glass, console, metal);

			// Bridge toward geology pad (into basin / +Z)
			for (int z = 6; z <= 11; z++) {
				fillBox(w, bb, o, -1, 0, z, 1, 0, z, metal);
				set(w, bb, o, -1, 1, z, Blocks.IRON_BARS.getDefaultState());
				set(w, bb, o, 1, 1, z, Blocks.IRON_BARS.getDefaultState());
			}
			set(w, bb, o, 0, 1, 8, Blocks.LANTERN.getDefaultState());

			// Geology measuring pad
			fillBox(w, bb, o, -3, -1, 12, 3, -1, 16, rim);
			fillBox(w, bb, o, -3, 0, 12, 3, 0, 16, ejecta);
			for (int x = -3; x <= 3; x++) {
				for (int z = 12; z <= 16; z++) {
					fillSupport(w, bb, o, x, -1, z, GCBlocks.CALLISTO_STONE.getDefaultState(), 8);
				}
			}
			set(w, bb, o, 0, 1, 14, console);
			set(w, bb, o, -2, 1, 14, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 2, 1, 14, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 0, 1, 13, GCBlocks.CALLISTO_TOMB_CHISELED.getDefaultState());
			set(w, bb, o, 0, 2, 14, Blocks.LIGHTNING_ROD.getDefaultState());

			// Rare materials locker
			fillBox(w, bb, o, -2, 0, 15, 2, 2, 16, metal);
			clearBox(w, bb, o, -1, 1, 15, 1, 1, 15);
			set(w, bb, o, 0, 1, 16, Blocks.AIR.getDefaultState());

			var loot = GalacticubeMod.id("chests/callisto_ring_basin_outpost");
			var rare = GalacticubeMod.id("chests/callisto_ring_basin_rare");
			placeChest(w, bb, o, r, -7, 1, -1, loot);
			placeChest(w, bb, o, r, 4, 0, 4, loot);
			placeChest(w, bb, o, r, -1, 1, 15, rare);
			placeChest(w, bb, o, r, 1, 1, 15, rare);
		}

		private static void buildModule(StructureWorldAccess w, BlockBox bb, BlockPos o,
										int ox, int oy, int oz,
										net.minecraft.block.BlockState panel,
										net.minecraft.block.BlockState glass,
										net.minecraft.block.BlockState console,
										net.minecraft.block.BlockState metal) {
			int x2 = ox + 3, z2 = oz + 3;
			fillBox(w, bb, o, ox, oy, oz, x2, oy, z2, panel);
			for (int y = oy + 1; y <= oy + 3; y++) {
				for (int x = ox; x <= x2; x++) {
					set(w, bb, o, x, y, oz, panel);
					set(w, bb, o, x, y, z2, panel);
				}
				for (int z = oz; z <= z2; z++) {
					set(w, bb, o, ox, y, z, panel);
					set(w, bb, o, x2, y, z, panel);
				}
			}
			fillBox(w, bb, o, ox, oy + 4, oz, x2, oy + 4, z2, metal);
			clearBox(w, bb, o, ox + 1, oy + 1, oz + 1, x2 - 1, oy + 3, z2 - 1);
			set(w, bb, o, ox + 2, oy + 1, oz, Blocks.AIR.getDefaultState());
			set(w, bb, o, ox + 2, oy + 2, oz, Blocks.AIR.getDefaultState());
			set(w, bb, o, ox + 1, oy + 2, oz, glass);
			set(w, bb, o, ox + 1, oy + 1, oz + 2, console);
			set(w, bb, o, ox + 2, oy + 1, oz + 2, GCBlocks.WORKER_CRATE.getDefaultState());
		}
	}
}
