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
 * Ganymede Ancient Crater — excavation camp in a dark cratered basin,
 * with a rim observatory and buried archive vault.
 */
public class GanymedeAncientCraterStructure extends Structure {
	public static final Codec<GanymedeAncientCraterStructure> CODEC = createCodec(GanymedeAncientCraterStructure::new);

	public GanymedeAncientCraterStructure(Config config) {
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
		return GCStructures.GANYMEDE_ANCIENT_CRATER_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.GANYMEDE_ANCIENT_CRATER_PIECE, 0,
					BlockBox.create(o.add(-20, -14, -20), o.add(20, 14, 20)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.GANYMEDE_ANCIENT_CRATER_PIECE, n);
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
			var dark = GCBlocks.GANYMEDE_DARK.getDefaultState();
			var ice = GCBlocks.GANYMEDE_ICE.getDefaultState();
			var stone = GCBlocks.GANYMEDE_STONE.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var fort = GCBlocks.GANYMEDE_FORT_BRICKS.getDefaultState();
			var chisel = GCBlocks.GANYMEDE_FORT_CHISELED.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();

			int R = 14;
			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > R) continue;
					double t = 1.0 - d / R;
					int dig = MathHelper.floor(t * t * 6);
					for (int y = 2; y >= -dig; y--) {
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
					int floor = -dig;
					if (d < R * 0.4) {
						set(w, bb, o, x, floor, z, ice);
					} else if (d < R * 0.75) {
						set(w, bb, o, x, floor, z, dark);
					} else {
						set(w, bb, o, x, floor, z, dark);
						int rim = d > R * 0.9 ? 2 : 1;
						for (int i = 1; i <= rim; i++) {
							set(w, bb, o, x, floor + i, z, stone);
						}
					}
					fillSupport(w, bb, o, x, floor, z, stone, 10);
				}
			}

			// Rim observatory (south)
			fillBox(w, bb, o, -3, 0, 12, 3, 0, 16, dark);
			for (int x = -3; x <= 3; x++) {
				for (int z = 12; z <= 16; z++) fillSupport(w, bb, o, x, 0, z, stone, 8);
			}
			fillBox(w, bb, o, -3, 1, 12, 3, 3, 16, fort);
			clearBox(w, bb, o, -2, 1, 13, 2, 2, 15);
			set(w, bb, o, 0, 1, 12, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, 12, Blocks.AIR.getDefaultState());
			set(w, bb, o, -2, 2, 14, GCBlocks.SPACE_GLASS.getDefaultState());
			set(w, bb, o, 2, 2, 14, GCBlocks.SPACE_GLASS.getDefaultState());
			set(w, bb, o, -1, 1, 15, console);
			set(w, bb, o, 1, 1, 15, Blocks.BOOKSHELF.getDefaultState());
			fillBox(w, bb, o, -3, 4, 12, 3, 4, 16, metal);
			set(w, bb, o, 0, 5, 14, Blocks.LANTERN.getDefaultState());

			// Excavation shaft to buried archive
			for (int y = -1; y >= -8; y--) {
				for (int x = -1; x <= 1; x++) {
					for (int z = -1; z <= 1; z++) {
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
				}
				set(w, bb, o, -2, y, 0, fort);
				set(w, bb, o, 2, y, 0, fort);
			}
			for (int y = 0; y >= -8; y--) {
				set(w, bb, o, 0, y, -2, Blocks.IRON_BARS.getDefaultState());
			}

			// Archive vault
			int vault = -9;
			fillBox(w, bb, o, -4, vault, -4, 4, vault, 4, fort);
			clearBox(w, bb, o, -3, vault + 1, -3, 3, vault + 3, 3);
			for (int y = vault + 1; y <= vault + 3; y++) {
				for (int x = -4; x <= 4; x++) {
					set(w, bb, o, x, y, -4, fort);
					set(w, bb, o, x, y, 4, fort);
				}
				for (int z = -4; z <= 4; z++) {
					set(w, bb, o, -4, y, z, fort);
					set(w, bb, o, 4, y, z, fort);
				}
			}
			fillBox(w, bb, o, -4, vault + 4, -4, 4, vault + 4, 4, metal);
			set(w, bb, o, 0, vault + 1, 0, chisel);
			set(w, bb, o, -2, vault + 1, -2, Blocks.BOOKSHELF.getDefaultState());
			set(w, bb, o, 2, vault + 1, -2, Blocks.BOOKSHELF.getDefaultState());
			set(w, bb, o, -2, vault + 1, 2, console);
			set(w, bb, o, 2, vault + 1, 2, Blocks.IRON_BLOCK.getDefaultState());
			// Keep shaft open through vault roof
			for (int y = vault; y <= vault + 4; y++) {
				set(w, bb, o, 0, y, 0, Blocks.AIR.getDefaultState());
				set(w, bb, o, 0, y, -1, Blocks.AIR.getDefaultState());
			}
			set(w, bb, o, 0, vault + 1, 0, chisel);

			var surfaceLoot = GalacticubeMod.id("chests/ganymede_ancient_crater");
			var vaultLoot = GalacticubeMod.id("chests/ganymede_crater_vault");
			placeChest(w, bb, o, r, -1, 1, 14, surfaceLoot);
			placeChest(w, bb, o, r, 1, 1, 14, surfaceLoot);
			placeChest(w, bb, o, r, -2, vault + 1, 0, vaultLoot);
			placeChest(w, bb, o, r, 2, vault + 1, 0, vaultLoot);
			placeChest(w, bb, o, r, 0, vault + 1, 2, vaultLoot);
		}
	}
}
