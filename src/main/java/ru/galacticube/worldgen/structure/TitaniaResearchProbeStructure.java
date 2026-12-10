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

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Abandoned research probe / science station with Titania terrain data.
 */
public class TitaniaResearchProbeStructure extends Structure {
	public static final Codec<TitaniaResearchProbeStructure> CODEC = createCodec(TitaniaResearchProbeStructure::new);

	public TitaniaResearchProbeStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 25) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 25, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.TITANIA_RESEARCH_PROBE_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.TITANIA_RESEARCH_PROBE_PIECE, 0,
					BlockBox.create(o.add(-6, -2, -6), o.add(6, 10, 6)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.TITANIA_RESEARCH_PROBE_PIECE, n);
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
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState pad = GCBlocks.TITANIA_URIEL_ICE.getDefaultState();
			BlockState ice = GCBlocks.TITANIA_ICE.getDefaultState();

			fillBox(w, bb, o, -4, -1, -4, 4, -1, 4, pad);
			fillBox(w, bb, o, -3, 0, -2, 3, 0, 2, metal);
			fillBox(w, bb, o, -2, 1, -1, 2, 3, 1, metal);
			set(w, bb, o, 0, 4, 0, metal);
			set(w, bb, o, 0, 5, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, -3, 2, 0, metal);
			set(w, bb, o, -4, 2, 0, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 3, 2, 0, metal);
			set(w, bb, o, 4, 1, 0, ice);
			set(w, bb, o, 0, 2, -2, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 0, 2, 2, Blocks.IRON_BARS.getDefaultState());
			placeChest(w, bb, o, r, -2, 1, 2, GalacticubeMod.id("chests/titania_research_probe"));
			placeChest(w, bb, o, r, 2, 1, 2, GalacticubeMod.id("chests/titania_research_probe"));
		}
	}
}
