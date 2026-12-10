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
 * Callisto Deep Survey — isolated research station studying ancient crust,
 * with lab modules, antenna, instruments, and sample chests.
 */
public class CallistoDeepSurveyStructure extends Structure {
	public static final Codec<CallistoDeepSurveyStructure> CODEC = createCodec(CallistoDeepSurveyStructure::new);

	public CallistoDeepSurveyStructure(Config config) {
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
		return GCStructures.CALLISTO_DEEP_SURVEY_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			// Wide Y so snapToSurface / antenna mast stay inside the piece BB
			super(GCStructurePieces.CALLISTO_DEEP_SURVEY_PIECE, 0,
					BlockBox.create(o.add(-16, -48, -16), o.add(16, 28, 16)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.CALLISTO_DEEP_SURVEY_PIECE, n);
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
			var ice = GCBlocks.CALLISTO_ICE.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var glass = GCBlocks.SPACE_GLASS.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();
			var tomb = GCBlocks.CALLISTO_TOMB_BRICKS.getDefaultState();

			// Pad
			for (int x = -8; x <= 8; x++) {
				for (int z = -8; z <= 8; z++) {
					if (x * x + z * z > 72) continue;
					set(w, bb, o, x, -1, z, crust);
					fillSupport(w, bb, o, x, -1, z, GCBlocks.CALLISTO_STONE.getDefaultState(), 12);
					set(w, bb, o, x, 0, z, r.nextFloat() < 0.15f ? ice : crust);
				}
			}

			buildLab(w, bb, o, -7, 0, -6, panel, glass, console, metal);
			buildLab(w, bb, o, 3, 0, -6, panel, glass, console, metal);
			buildLab(w, bb, o, -3, 0, 3, panel, glass, console, metal);

			// Central geology instrument rack
			fillBox(w, bb, o, -1, 0, -1, 1, 0, 1, metal);
			set(w, bb, o, 0, 1, 0, console);
			set(w, bb, o, -1, 1, 0, metal);
			set(w, bb, o, 1, 1, 0, metal);
			set(w, bb, o, 0, 1, -1, GCBlocks.CALLISTO_TOMB_CHISELED.getDefaultState());
			set(w, bb, o, 0, 2, 0, Blocks.GLOWSTONE.getDefaultState());

			// Antenna mast (shorter — fewer lighting updates when the chunk loads)
			for (int y = 1; y <= 8; y++) set(w, bb, o, 6, y, 6, metal);
			set(w, bb, o, 6, 9, 6, Blocks.LIGHTNING_ROD.getDefaultState());
			fillBox(w, bb, o, 5, 0, 5, 7, 0, 7, tomb);

			// Cable runs (panel strips — avoid iron-bar lighting cascades)
			for (int i = -5; i <= 5; i++) {
				set(w, bb, o, i, 1, -2, metal);
				set(w, bb, o, 2, 1, i, metal);
			}

			var loot = GalacticubeMod.id("chests/callisto_deep_survey");
			placeChest(w, bb, o, r, -6, 1, -5, loot);
			placeChest(w, bb, o, r, 4, 1, -5, loot);
			placeChest(w, bb, o, r, -2, 1, 4, loot);
			placeChest(w, bb, o, r, 0, 1, 1, loot);
		}

		private static void buildLab(StructureWorldAccess w, BlockBox bb, BlockPos o,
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
			set(w, bb, o, ox + 1, oy + 1, oz + 1, GCBlocks.CALLISTO_ICE.getDefaultState());
		}
	}
}
