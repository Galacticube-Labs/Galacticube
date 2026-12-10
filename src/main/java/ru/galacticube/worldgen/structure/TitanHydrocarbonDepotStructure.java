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
import ru.galacticube.content.GCEntities;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/** Titan hydrocarbon depot with living Space Workers. */
public class TitanHydrocarbonDepotStructure extends Structure {
	public static final Codec<TitanHydrocarbonDepotStructure> CODEC = createCodec(TitanHydrocarbonDepotStructure::new);

	public TitanHydrocarbonDepotStructure(Config config) {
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
		return GCStructures.TITAN_HYDROCARBON_DEPOT_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.TITAN_HYDROCARBON_DEPOT_PIECE, 0,
					BlockBox.create(o.add(-12, -6, -12), o.add(12, 12, 12)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.TITAN_HYDROCARBON_DEPOT_PIECE, n);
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
			BlockState brick = GCBlocks.TITAN_CITADEL_BRICKS.getDefaultState();
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState tholins = GCBlocks.TITAN_THOLINS.getDefaultState();

			fillBox(w, bb, o, -8, -1, -8, 8, -1, 8, tholins);
			fillBox(w, bb, o, -7, 0, -7, 7, 0, 7, metal);
			// Warehouse
			fillBox(w, bb, o, -5, 1, -4, 5, 5, 4, brick);
			fillBox(w, bb, o, -4, 1, -3, 4, 4, 3, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 1, -4, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, -4, Blocks.AIR.getDefaultState());
			for (int x = -3; x <= 3; x += 2) {
				set(w, bb, o, x, 2, 4, GCBlocks.SPACE_GLASS.getDefaultState());
			}
			// Glass methane tanks (liquid inside)
			fillBox(w, bb, o, 6, 1, -2, 7, 4, 2, GCBlocks.SPACE_GLASS.getDefaultState());
			fillBox(w, bb, o, 6, 1, -1, 7, 3, 1, GCBlocks.METHANE_LAKE.getDefaultState());
			fillBox(w, bb, o, -7, 1, -2, -6, 4, 2, GCBlocks.SPACE_GLASS.getDefaultState());
			fillBox(w, bb, o, -7, 1, -1, -6, 3, 1, GCBlocks.METHANE_LAKE.getDefaultState());

			placeChest(w, bb, o, r, -2, 1, 0, GalacticubeMod.id("chests/titan_hydrocarbon_depot"));
			placeChest(w, bb, o, r, 2, 1, 0, GalacticubeMod.id("chests/titan_hydrocarbon_depot"));
			set(w, bb, o, 0, 1, 2, GCBlocks.WORKER_CRATE.getDefaultState());
			set(w, bb, o, 1, 1, 2, GCBlocks.WORKER_CONSOLE.getDefaultState());
			spawnEntity(w, bb, o, r, -1, 1, -1, GCEntities.SPACE_WORKER);
			spawnEntity(w, bb, o, r, 1, 1, -1, GCEntities.SPACE_WORKER);
		}
	}
}
