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

public class NereidImpactSiteStructure extends Structure {
	public static final Codec<NereidImpactSiteStructure> CODEC = createCodec(NereidImpactSiteStructure::new);

	public NereidImpactSiteStructure(Config config) {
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
		return GCStructures.NEREID_IMPACT_SITE_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.NEREID_IMPACT_SITE_PIECE, 0,
					BlockBox.create(o.add(-7, -3, -7), o.add(7, 5, 7)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.NEREID_IMPACT_SITE_PIECE, n);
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

			BlockState stone = GCBlocks.NEREID_STONE.getDefaultState();
			BlockState dust = GCBlocks.NEREID_DUST.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
			for (int dx = -5; dx <= 5; dx++) {
				for (int dz = -5; dz <= 5; dz++) {
					int d2 = dx * dx + dz * dz;
					if (d2 <= 25) set(w, bb, o, dx, -1, dz, stone);
					if (d2 <= 9) set(w, bb, o, dx, 0, dz, dust);
				}
			}
			set(w, bb, o, -2, 1, 1, metal);
			set(w, bb, o, -1, 1, 2, dark);
			set(w, bb, o, 2, 1, -1, metal);
			placeChest(w, bb, o, r, 0, 1, 0, GalacticubeMod.id("chests/nereid_impact_site"));
			placeChest(w, bb, o, r, 1, 1, 1, GalacticubeMod.id("chests/nereid_impact_site"));

		}
	}
}
