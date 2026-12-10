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
 * Ganymede Furrow Complex — research modules nestled in parallel sulci
 * between twin ice ridges, with cable bridges across the groove.
 */
public class GanymedeFurrowComplexStructure extends Structure {
	public static final Codec<GanymedeFurrowComplexStructure> CODEC = createCodec(GanymedeFurrowComplexStructure::new);

	public GanymedeFurrowComplexStructure(Config config) {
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
		return GCStructures.GANYMEDE_FURROW_COMPLEX_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.GANYMEDE_FURROW_COMPLEX_PIECE, 0,
					BlockBox.create(o.add(-18, -12, -18), o.add(18, 16, 18)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.GANYMEDE_FURROW_COMPLEX_PIECE, n);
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
			var groove = GCBlocks.GANYMEDE_GROOVE.getDefaultState();
			var ridge = GCBlocks.GANYMEDE_RIDGE.getDefaultState();
			var bright = GCBlocks.GANYMEDE_BRIGHT_ICE.getDefaultState();
			var frost = GCBlocks.GANYMEDE_FROST.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var glass = GCBlocks.SPACE_GLASS.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();

			// Parallel groove trough along Z
			for (int z = -12; z <= 12; z++) {
				for (int x = -2; x <= 2; x++) {
					set(w, bb, o, x, -1, z, groove);
					set(w, bb, o, x, 0, z, Blocks.AIR.getDefaultState());
					set(w, bb, o, x, 1, z, Blocks.AIR.getDefaultState());
					fillSupport(w, bb, o, x, -1, z, GCBlocks.GANYMEDE_ICE.getDefaultState(), 10);
				}
			}

			// Twin ridges flanking the furrow
			for (int z = -12; z <= 12; z++) {
				for (int side = -1; side <= 1; side += 2) {
					int rx = side * 4;
					set(w, bb, o, rx, 0, z, ridge);
					set(w, bb, o, rx, 1, z, ridge);
					set(w, bb, o, rx, 2, z, frost);
					fillSupport(w, bb, o, rx, 0, z, bright, 8);
					set(w, bb, o, rx + side, 0, z, bright);
				}
			}

			// Modules on opposite banks
			buildBankModule(w, bb, o, -9, 0, -6, panel, glass, console, metal);
			buildBankModule(w, bb, o, 6, 0, 2, panel, glass, console, metal);

			// Cable / ice bridges across the groove
			for (int z : new int[]{-4, 4}) {
				fillBox(w, bb, o, -4, 2, z, 4, 2, z, metal);
				for (int x = -3; x <= 3; x++) {
					set(w, bb, o, x, 1, z, Blocks.IRON_BARS.getDefaultState());
				}
				set(w, bb, o, 0, 3, z, Blocks.LANTERN.getDefaultState());
			}

			// Survey mast in the trough
			for (int y = 0; y <= 8; y++) set(w, bb, o, 0, y, 0, metal);
			set(w, bb, o, 0, 9, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, 0, 5, -1, glass);
			set(w, bb, o, 0, 5, 1, glass);

			var loot = GalacticubeMod.id("chests/ganymede_furrow_complex");
			placeChest(w, bb, o, r, -8, 1, -5, loot);
			placeChest(w, bb, o, r, -7, 1, -4, loot);
			placeChest(w, bb, o, r, 7, 1, 3, loot);
			placeChest(w, bb, o, r, 8, 1, 4, loot);
		}

		private static void buildBankModule(StructureWorldAccess w, BlockBox bb, BlockPos o,
											int ox, int oy, int oz,
											net.minecraft.block.BlockState panel,
											net.minecraft.block.BlockState glass,
											net.minecraft.block.BlockState console,
											net.minecraft.block.BlockState metal) {
			int x2 = ox + 3, z2 = oz + 3;
			fillBox(w, bb, o, ox, oy - 1, oz, x2, oy - 1, z2, GCBlocks.GANYMEDE_BRIGHT_ICE.getDefaultState());
			for (int x = ox; x <= x2; x++) {
				for (int z = oz; z <= z2; z++) fillSupport(w, bb, o, x, oy - 1, z, GCBlocks.GANYMEDE_ICE.getDefaultState(), 8);
			}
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
