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
import ru.galacticube.worldgen.feature.ArielSurfaceReplaceFeature;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Small research outpost on an Ariel chasma rim — science lockers + antenna.
 */
public class ArielFaultOutpostStructure extends Structure {
	public static final Codec<ArielFaultOutpostStructure> CODEC = createCodec(ArielFaultOutpostStructure::new);

	public ArielFaultOutpostStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		if (!ArielSurfaceReplaceFeature.isNearFault(x, z, 20)) {
			return Optional.empty();
		}
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 30) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 30, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.ARIEL_FAULT_OUTPOST_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.ARIEL_FAULT_OUTPOST_PIECE, 0,
					BlockBox.create(o.add(-8, -4, -8), o.add(8, 10, 8)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.ARIEL_FAULT_OUTPOST_PIECE, n);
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
			BlockState pad = GCBlocks.ARIEL_BRIGHT_ICE.getDefaultState();
			BlockState wall = GCBlocks.ARIEL_BASTION_BRICKS.getDefaultState();
			BlockState panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			BlockState glass = GCBlocks.SPACE_GLASS.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();

			fillBox(w, bb, o, -5, -1, -5, 5, -1, 5, pad);
			fillBox(w, bb, o, -4, 0, -4, 4, 0, 4, metal);
			for (int y = 1; y <= 3; y++) {
				for (int x = -4; x <= 4; x++) {
					set(w, bb, o, x, y, -4, (Math.abs(x) <= 1 && y <= 2) ? Blocks.AIR.getDefaultState() : wall);
					set(w, bb, o, x, y, 4, wall);
				}
				for (int z = -3; z <= 3; z++) {
					set(w, bb, o, -4, y, z, wall);
					set(w, bb, o, 4, y, z, y == 2 ? glass : wall);
				}
			}
			fillBox(w, bb, o, -4, 4, -4, 4, 4, 4, panel);
			// Antenna
			set(w, bb, o, 0, 5, 0, metal);
			set(w, bb, o, 0, 6, 0, metal);
			set(w, bb, o, 0, 7, 0, GCBlocks.ARIEL_BASTION_CHISELED.getDefaultState());
			set(w, bb, o, 0, 1, 0, GCBlocks.WORKER_CONSOLE.getDefaultState());
			placeChest(w, bb, o, r, -2, 1, 2, GalacticubeMod.id("chests/ariel_fault_outpost"));
			placeChest(w, bb, o, r, 2, 1, 2, GalacticubeMod.id("chests/ariel_fault_outpost"));
			set(w, bb, o, 3, 1, -2, GCBlocks.WORKER_CRATE.getDefaultState());
		}
	}
}
