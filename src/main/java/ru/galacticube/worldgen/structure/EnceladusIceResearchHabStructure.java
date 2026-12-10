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

/** Domed ice research habitat with sample lockers. */
public class EnceladusIceResearchHabStructure extends Structure {
	public static final Codec<EnceladusIceResearchHabStructure> CODEC = createCodec(EnceladusIceResearchHabStructure::new);

	public EnceladusIceResearchHabStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 20) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 20, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.ENCELADUS_ICE_RESEARCH_HAB_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.ENCELADUS_ICE_RESEARCH_HAB_PIECE, 0,
					BlockBox.create(o.add(-12, -6, -12), o.add(12, 14, 12)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.ENCELADUS_ICE_RESEARCH_HAB_PIECE, n);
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
			BlockState packed = GCBlocks.ENCELADUS_PACKED_ICE.getDefaultState();
			BlockState lab = GCBlocks.ENCELADUS_LAB_CHISELED.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_PANEL.getDefaultState();

			fillBox(w, bb, o, -7, -1, -7, 7, -1, 7, packed);
			// Dome shell
			for (int y = 0; y <= 6; y++) {
				int rad = 6 - y / 2;
				for (int x = -rad; x <= rad; x++) {
					for (int z = -rad; z <= rad; z++) {
						double d = Math.sqrt(x * x + z * z);
						if (d >= rad - 0.6 && d <= rad + 0.4) {
							set(w, bb, o, x, y, z, y > 3 ? GCBlocks.SPACE_GLASS.getDefaultState() : lab);
						} else if (d < rad - 0.6 && y > 0 && y < 5) {
							set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
						}
					}
				}
			}
			fillBox(w, bb, o, -5, 0, -5, 5, 0, 5, metal);
			set(w, bb, o, 0, 1, -6, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, -6, Blocks.AIR.getDefaultState());
			placeChest(w, bb, o, r, -3, 1, 0, GalacticubeMod.id("chests/enceladus_ice_hab"));
			placeChest(w, bb, o, r, 3, 1, 0, GalacticubeMod.id("chests/enceladus_ice_hab"));
			set(w, bb, o, 0, 1, 2, GCBlocks.ORGANIC_ICE.getDefaultState());
			set(w, bb, o, 0, 1, 3, GCBlocks.PLUME_SALT_ORE.getDefaultState());
		}
	}
}
