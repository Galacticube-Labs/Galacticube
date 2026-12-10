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
 * Europa Borehole Complex — drill tower over a deep ice shaft,
 * hollow tech modules with loot, cable runs, and a lower equipment deck.
 */
public class EuropaBoreholeComplexStructure extends Structure {
	public static final Codec<EuropaBoreholeComplexStructure> CODEC = createCodec(EuropaBoreholeComplexStructure::new);

	public EuropaBoreholeComplexStructure(Config config) {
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
		return GCStructures.EUROPA_BOREHOLE_COMPLEX_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			// Wide Y range so snapToSurface never pushes chests outside the piece BB
			super(GCStructurePieces.EUROPA_BOREHOLE_COMPLEX_PIECE, 0,
					BlockBox.create(o.add(-18, -48, -18), o.add(18, 28, 18)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.EUROPA_BOREHOLE_COMPLEX_PIECE, n);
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
			var packed = GCBlocks.EUROPA_PACKED_ICE.getDefaultState();
			var ice = GCBlocks.EUROPA_ICE.getDefaultState();
			var frost = GCBlocks.EUROPA_FROST.getDefaultState();
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var glass = GCBlocks.SPACE_GLASS.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();
			var crate = GCBlocks.WORKER_CRATE.getDefaultState();

			// Raised ice pad
			for (int x = -10; x <= 10; x++) {
				for (int z = -10; z <= 10; z++) {
					if (x * x + z * z > 110) continue;
					set(w, bb, o, x, -1, z, packed);
					fillSupport(w, bb, o, x, -1, z, ice, 14);
					set(w, bb, o, x, 0, z, frost);
				}
			}

			// Borehole shaft
			for (int y = 1; y >= -24; y--) {
				for (int x = -2; x <= 2; x++) {
					for (int z = -2; z <= 2; z++) {
						if (x * x + z * z > 5) continue;
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
				}
			}
			// Reinforced rim
			for (int x = -4; x <= 4; x++) {
				for (int z = -4; z <= 4; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d >= 2.4 && d <= 4.2) {
						set(w, bb, o, x, 0, z, ice);
						set(w, bb, o, x, 1, z, packed);
						if (d >= 3.5) set(w, bb, o, x, 2, z, metal);
					}
				}
			}

			// Drill gantry (four legs + crown + hanging bit)
			for (int y = 2; y <= 14; y++) {
				set(w, bb, o, -4, y, -4, metal);
				set(w, bb, o, 4, y, -4, metal);
				set(w, bb, o, -4, y, 4, metal);
				set(w, bb, o, 4, y, 4, metal);
				if (y % 3 == 0) {
					fillBox(w, bb, o, -4, y, -4, 4, y, -4, Blocks.IRON_BARS.getDefaultState());
					fillBox(w, bb, o, -4, y, 4, 4, y, 4, Blocks.IRON_BARS.getDefaultState());
					fillBox(w, bb, o, -4, y, -4, -4, y, 4, Blocks.IRON_BARS.getDefaultState());
					fillBox(w, bb, o, 4, y, -4, 4, y, 4, Blocks.IRON_BARS.getDefaultState());
				}
			}
			fillBox(w, bb, o, -4, 15, -4, 4, 15, 4, metal);
			fillBox(w, bb, o, -2, 16, -2, 2, 16, 2, panel);
			set(w, bb, o, 0, 17, 0, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 0, 18, 0, Blocks.LANTERN.getDefaultState());
			for (int y = 14; y >= -10; y--) {
				set(w, bb, o, 0, y, 0, Blocks.IRON_BARS.getDefaultState());
			}
			set(w, bb, o, 0, -11, 0, metal);

			// Hollow tech modules (chests placed last inside)
			buildHollowModule(w, bb, o, -9, 0, -8, panel, glass, console, crate);
			buildHollowModule(w, bb, o, 6, 0, -8, panel, glass, console, crate);
			buildHollowModule(w, bb, o, -9, 0, 6, panel, glass, console, crate);

			// Cable trays
			for (int i = -7; i <= 7; i++) {
				if (Math.abs(i) <= 2) continue;
				set(w, bb, o, i, 1, -5, Blocks.IRON_BARS.getDefaultState());
				set(w, bb, o, -5, 1, i, Blocks.IRON_BARS.getDefaultState());
				set(w, bb, o, 5, 1, i, Blocks.IRON_BARS.getDefaultState());
			}

			// Lower technical deck
			int deck = -16;
			fillBox(w, bb, o, -6, deck, -6, 6, deck, 6, metal);
			for (int x = -6; x <= 6; x++) {
				for (int z = -6; z <= 6; z++) {
					fillSupport(w, bb, o, x, deck, z, packed, 10);
				}
			}
			clearBox(w, bb, o, -5, deck + 1, -5, 5, deck + 4, 5);
			for (int y = deck + 1; y <= deck + 4; y++) {
				for (int x = -6; x <= 6; x++) {
					set(w, bb, o, x, y, -6, panel);
					set(w, bb, o, x, y, 6, panel);
				}
				for (int z = -6; z <= 6; z++) {
					set(w, bb, o, -6, y, z, panel);
					set(w, bb, o, 6, y, z, panel);
				}
			}
			fillBox(w, bb, o, -6, deck + 5, -6, 6, deck + 5, 6, metal);
			// Shaft through deck
			for (int y = deck; y <= deck + 5; y++) {
				for (int x = -2; x <= 2; x++) {
					for (int z = -2; z <= 2; z++) {
						if (x * x + z * z <= 5) set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
				}
			}
			// Ladder from surface rim into shaft (bars already hang)
			set(w, bb, o, -4, deck + 1, -4, console);
			set(w, bb, o, 4, deck + 1, -4, Blocks.REDSTONE_LAMP.getDefaultState());
			set(w, bb, o, -4, deck + 1, 4, crate);
			set(w, bb, o, 4, deck + 1, 4, Blocks.IRON_BLOCK.getDefaultState());
			set(w, bb, o, 0, deck + 1, 5, glass);

			var loot = GalacticubeMod.id("chests/europa_borehole");
			// Surface module interiors (after all builds)
			placeChest(w, bb, o, r, -8, 1, -7, loot);
			placeChest(w, bb, o, r, 7, 1, -7, loot);
			placeChest(w, bb, o, r, -8, 1, 7, loot);
			// Lower deck
			placeChest(w, bb, o, r, -4, deck + 1, 0, loot);
			placeChest(w, bb, o, r, 4, deck + 1, 0, loot);
			placeChest(w, bb, o, r, 0, deck + 1, -4, loot);
		}

		private static void buildHollowModule(StructureWorldAccess w, BlockBox bb, BlockPos o,
											  int ox, int oy, int oz,
											  net.minecraft.block.BlockState panel,
											  net.minecraft.block.BlockState glass,
											  net.minecraft.block.BlockState console,
											  net.minecraft.block.BlockState crate) {
			int x2 = ox + 3, z2 = oz + 3;
			fillBox(w, bb, o, ox, oy, oz, x2, oy, z2, panel);
			// Walls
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
			fillBox(w, bb, o, ox, oy + 4, oz, x2, oy + 4, z2, panel);
			clearBox(w, bb, o, ox + 1, oy + 1, oz + 1, x2 - 1, oy + 3, z2 - 1);
			// Door toward pad center
			int doorX = ox + 2;
			int doorZ = oz < 0 ? z2 : oz;
			set(w, bb, o, doorX, oy + 1, doorZ, Blocks.AIR.getDefaultState());
			set(w, bb, o, doorX, oy + 2, doorZ, Blocks.AIR.getDefaultState());
			set(w, bb, o, ox + 1, oy + 2, oz, glass);
			set(w, bb, o, ox + 2, oy + 2, oz, glass);
			set(w, bb, o, ox + 1, oy + 1, oz + 2, console);
			set(w, bb, o, ox + 2, oy + 1, oz + 2, crate);
		}
	}
}
