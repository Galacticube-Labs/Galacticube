package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;

public class MoonRuinFeature extends Feature<DefaultFeatureConfig> {
	public MoonRuinFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();

		int y = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		BlockPos base = new BlockPos(origin.getX(), y, origin.getZ());

		// Ensure we're on moon blocks
		BlockState under = world.getBlockState(base.down());
		if (!(under.isOf(GCBlocks.LUNAR_DUST) || under.isOf(GCBlocks.LUNAR_STONE))) return false;

		// Larger ruined platform 15x15 with proper foundation
		BlockPos.Mutable m = new BlockPos.Mutable();
		int platformR = 7;
		
		// Find the lowest point in the area for foundation
		int minY = y;
		for (int dx = -platformR; dx <= platformR; dx++) {
			for (int dz = -platformR; dz <= platformR; dz++) {
				int checkY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, base.getX() + dx, base.getZ() + dz);
				if (checkY < minY) minY = checkY;
			}
		}
		
		// Build foundation platform at the lowest point
		for (int dx = -platformR; dx <= platformR; dx++) {
			for (int dz = -platformR; dz <= platformR; dz++) {
				if (context.getRandom().nextInt(12) == 0) continue; // hole
				m.set(base.getX() + dx, minY - 1, base.getZ() + dz);
				world.setBlockState(m, GCBlocks.LUNAR_STONE.getDefaultState(), 2);
			}
		}
		
		// Main structure - ruined building 11x11
		int buildingR = 5;
		BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
		BlockState panel = GCBlocks.ROCKET_PANEL.getDefaultState();
		BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
		
		// Floor
		for (int dx = -buildingR; dx <= buildingR; dx++) {
			for (int dz = -buildingR; dz <= buildingR; dz++) {
				if (context.getRandom().nextInt(8) == 0) continue; // hole
				m.set(base.getX() + dx, minY, base.getZ() + dz);
				world.setBlockState(m, metal, 2);
			}
		}
		
		// Walls (partially destroyed)
		for (int dy = 1; dy <= 3; dy++) {
			for (int dx = -buildingR; dx <= buildingR; dx++) {
				for (int dz = -buildingR; dz <= buildingR; dz++) {
					boolean isEdge = dx == -buildingR || dx == buildingR || dz == -buildingR || dz == buildingR;
					if (!isEdge) continue;
					if (context.getRandom().nextInt(3) == 0) continue; // missing wall blocks
					m.set(base.getX() + dx, minY + dy, base.getZ() + dz);
					world.setBlockState(m, panel, 2);
				}
			}
		}
		
		// Roof (partially destroyed)
		for (int dx = -buildingR; dx <= buildingR; dx++) {
			for (int dz = -buildingR; dz <= buildingR; dz++) {
				if (context.getRandom().nextInt(4) == 0) continue; // hole in roof
				m.set(base.getX() + dx, minY + 4, base.getZ() + dz);
				world.setBlockState(m, dark, 2);
			}
		}
		
		// Interior - broken machinery and containers
		world.setBlockState(base, Blocks.IRON_BLOCK.getDefaultState(), 2);
		world.setBlockState(base.up(), Blocks.IRON_BARS.getDefaultState(), 2);
		world.setBlockState(base.offset(Direction.EAST), Blocks.FURNACE.getDefaultState(), 2);
		world.setBlockState(base.offset(Direction.WEST), GCBlocks.WORKER_CRATE.getDefaultState(), 2);
		world.setBlockState(base.offset(Direction.NORTH), Blocks.CAULDRON.getDefaultState(), 2);
		world.setBlockState(base.offset(Direction.SOUTH), GCBlocks.WORKER_CONSOLE.getDefaultState(), 2);
		
		// Additional debris
		for (int i = 0; i < 5; i++) {
			int dx = context.getRandom().nextInt(9) - 4;
			int dz = context.getRandom().nextInt(9) - 4;
			m.set(base.getX() + dx, minY + 1, base.getZ() + dz);
			if (world.getBlockState(m).isAir()) {
				BlockState[] debris = {metal, panel, Blocks.IRON_BARS.getDefaultState()};
				world.setBlockState(m, debris[context.getRandom().nextInt(debris.length)], 2);
			}
		}

		// Loot chests (2 chests)
		BlockPos chestPos1 = base.offset(Direction.SOUTH, 2);
		world.setBlockState(chestPos1, Blocks.CHEST.getDefaultState(), 2);
		BlockEntity be1 = world.getBlockEntity(chestPos1);
		if (be1 instanceof LootableContainerBlockEntity lootable1) {
			lootable1.setLootTable(new net.minecraft.util.Identifier("minecraft", "chests/simple_dungeon"), context.getRandom().nextLong());
		}
		
		BlockPos chestPos2 = base.offset(Direction.NORTH, 2);
		world.setBlockState(chestPos2, Blocks.CHEST.getDefaultState(), 2);
		BlockEntity be2 = world.getBlockEntity(chestPos2);
		if (be2 instanceof LootableContainerBlockEntity lootable2) {
			lootable2.setLootTable(new net.minecraft.util.Identifier("minecraft", "chests/simple_dungeon"), context.getRandom().nextLong());
		}

		// Rare moon_rock blocks as "resource"
		for (int i = 0; i < 2; i++) {
			int dx = context.getRandom().nextInt(11) - 5;
			int dz = context.getRandom().nextInt(11) - 5;
			m.set(base.getX() + dx, minY, base.getZ() + dz);
			if (world.getBlockState(m).isOf(GCBlocks.ROCKET_METAL)) {
				world.setBlockState(m, GCBlocks.MOON_ROCK.getDefaultState(), 2);
			}
		}

		return true;
	}
}



