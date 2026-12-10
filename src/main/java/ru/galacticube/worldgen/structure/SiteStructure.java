package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

import java.util.Optional;

/**
 * Data-driven 2.1 structure: the JSON carries a {@code "site"} id and {@link SiteBuilders} holds the blueprint.
 * <p>
 * The origin is computed once from the generator's ocean-floor heightmap (and stored in NBT), then the
 * blueprint levels its own pad — it never re-snaps, so multi-chunk pieces stay consistent.
 */
public class SiteStructure extends Structure {
	public static final Codec<SiteStructure> CODEC = RecordCodecBuilder.<SiteStructure>mapCodec(instance ->
			instance.group(
					configCodecBuilder(instance),
					Codec.STRING.fieldOf("site").forGetter(s -> s.site)
			).apply(instance, SiteStructure::new)).codec();

	private final String site;

	public SiteStructure(Config config, String site) {
		super(config);
		this.site = site;
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		if (!SiteBuilders.isKnown(site)) return Optional.empty();
		ChunkPos chunkPos = context.chunkPos();
		int x = chunkPos.getStartX() + 8;
		int z = chunkPos.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.OCEAN_FLOOR_WG, context.world(), context.noiseConfig());
		if (y < -10) return Optional.empty();
		BlockPos origin = new BlockPos(x, MathHelper.clamp(y - 1, 0, 200), z);
		return Optional.of(new StructurePosition(origin, collector ->
				collector.addPiece(new Piece(site, origin))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.SITE_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final String site;
		private final BlockPos origin;

		public Piece(String site, BlockPos origin) {
			super(GCStructurePieces.SITE_PIECE, 0, box(site, origin));
			this.site = site;
			this.origin = origin;
		}

		public Piece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.SITE_PIECE, nbt);
			this.site = nbt.getString("Site");
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		private static BlockBox box(String site, BlockPos origin) {
			int r = SiteBuilders.radius(site);
			int h = SiteBuilders.height(site);
			return BlockBox.create(origin.add(-r, -42, -r), origin.add(r, h, r));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putString("Site", site);
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {
			if (!SiteBuilders.isKnown(site)) return;
			SiteKit kit = new SiteKit(world, chunkBox, origin, random, SiteBuilders.styleFor(site));
			SiteBuilders.build(site, kit);
		}
	}
}
