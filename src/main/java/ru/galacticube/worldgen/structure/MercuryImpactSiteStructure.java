package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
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

/** Crashed research probe impact site with rare loot. */
public class MercuryImpactSiteStructure extends Structure {
	public static final Codec<MercuryImpactSiteStructure> CODEC = createCodec(MercuryImpactSiteStructure::new);

	public MercuryImpactSiteStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		int x = chunkPos.getStartX() + 8;
		int z = chunkPos.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 16) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 16, 240), z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.MERCURY_IMPACT_SITE_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.MERCURY_IMPACT_SITE_PIECE, 0,
					BlockBox.create(origin.add(-10, -12, -10), origin.add(10, 8, 10)));
			this.origin = origin;
		}

		public Piece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.MERCURY_IMPACT_SITE_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			BlockPos origin = snapToSurface(world, this.origin);
			// Shallow crater scar
			for (int x = -6; x <= 6; x++) {
				for (int z = -6; z <= 6; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > 6) continue;
					int dig = d < 3 ? 2 : 1;
					for (int y = 0; y <= dig; y++) {
						set(world, chunkBox, origin, x, -y, z, Blocks.AIR.getDefaultState());
					}
					set(world, chunkBox, origin, x, -dig, z, GCBlocks.MERCURY_STONE.getDefaultState());
					fillSupport(world, chunkBox, origin, x, -dig, z, GCBlocks.MERCURY_STONE.getDefaultState(), 10);
				}
			}
			// Probe wreckage
			set(world, chunkBox, origin, 0, 0, 0, GCBlocks.ROCKET_METAL.getDefaultState());
			set(world, chunkBox, origin, 1, 0, 0, GCBlocks.ROCKET_PANEL.getDefaultState());
			set(world, chunkBox, origin, -1, 0, 1, GCBlocks.ROCKET_RED.getDefaultState());
			set(world, chunkBox, origin, 0, 1, 0, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(world, chunkBox, origin, 2, 0, -1, GCBlocks.SPACE_GLASS.getDefaultState());
			set(world, chunkBox, origin, -2, 0, 0, Blocks.IRON_BLOCK.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/mercury_impact_site");
			placeChest(world, chunkBox, origin, random, 1, 0, 1, loot);
			placeChest(world, chunkBox, origin, random, -1, 0, -1, loot);
		}
	}
}
