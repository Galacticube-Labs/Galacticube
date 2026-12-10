package ru.galacticube.worldgen.structure.dungeon;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;

/**
 * Shared helpers for all dungeon structure pieces.
 */
public final class DungeonHelper {
	private DungeonHelper() {}

	public static void set(StructureWorldAccess w, BlockBox bb, BlockPos origin, int x, int y, int z, BlockState st) {
		BlockPos.Mutable m = new BlockPos.Mutable(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
		if (bb.contains(m)) w.setBlockState(m, st, 2);
	}

	/**
	 * Re-snap a planned origin onto the real surface when the piece generates.
	 * Fixes floating bases when heightmap at planning time was wrong / clamped.
	 * <p>
	 * Never force-loads the origin chunk: reading heightmaps of an unloaded chunk
	 * during structure gen can deadlock the server (classic TP-to-structure freeze).
	 */
	public static BlockPos snapToSurface(StructureWorldAccess world, BlockPos planned) {
		int cx = planned.getX() >> 4;
		int cz = planned.getZ() >> 4;
		if (!world.isChunkLoaded(cx, cz)) {
			return planned;
		}
		int y = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, planned.getX(), planned.getZ()) - 1;
		y = MathHelper.clamp(y, world.getBottomY() + 8, world.getTopY() - 24);
		BlockPos.Mutable m = new BlockPos.Mutable(planned.getX(), y, planned.getZ());
		// Sink through leftover air / plants so the pad sits on solid.
		for (int i = 0; i < 24 && m.getY() > world.getBottomY() + 5; i++) {
			BlockState s = world.getBlockState(m);
			if (!s.isAir() && !s.getCollisionShape(world, m).isEmpty()) break;
			m.setY(m.getY() - 1);
		}
		return m.toImmutable();
	}

	/** Pillars under a floor cell so the structure never hangs in open air. */
	public static void fillSupport(StructureWorldAccess w, BlockBox bb, BlockPos origin,
								   int x, int floorY, int z, BlockState fill, int maxDepth) {
		for (int dy = 1; dy <= maxDepth; dy++) {
			BlockPos.Mutable m = new BlockPos.Mutable(
					origin.getX() + x, origin.getY() + floorY - dy, origin.getZ() + z);
			if (!bb.contains(m)) continue;
			BlockState s = w.getBlockState(m);
			if (!s.isAir() && !s.getCollisionShape(w, m).isEmpty()) break;
			w.setBlockState(m, fill, 2);
		}
	}

	public static void fillBox(StructureWorldAccess w, BlockBox bb, BlockPos o,
							int x1, int y1, int z1, int x2, int y2, int z2, BlockState st) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int xa = Math.min(x1, x2), xb = Math.max(x1, x2);
		int ya = Math.min(y1, y2), yb = Math.max(y1, y2);
		int za = Math.min(z1, z2), zb = Math.max(z1, z2);
		for (int x = xa; x <= xb; x++)
			for (int y = ya; y <= yb; y++)
				for (int z = za; z <= zb; z++) {
					m.set(o.getX() + x, o.getY() + y, o.getZ() + z);
					if (bb.contains(m)) w.setBlockState(m, st, 2);
				}
	}

	public static void clearBox(StructureWorldAccess w, BlockBox bb, BlockPos o,
							 int x1, int y1, int z1, int x2, int y2, int z2) {
		fillBox(w, bb, o, x1, y1, z1, x2, y2, z2, Blocks.AIR.getDefaultState());
	}

	public static void placeChest(StructureWorldAccess w, BlockBox bb, BlockPos o, Random r,
								  int x, int y, int z, Identifier loot) {
		BlockPos.Mutable m = new BlockPos.Mutable(o.getX() + x, o.getY() + y, o.getZ() + z);
		if (!bb.contains(m)) return;
		// Clear first so walls/floors cannot leave a solid block with no chest BE
		w.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
		w.setBlockState(m, Blocks.CHEST.getDefaultState(), 3);
		BlockEntity be = w.getBlockEntity(m);
		if (be instanceof LootableContainerBlockEntity lootable) {
			lootable.setLootTable(loot, r.nextLong());
			lootable.markDirty();
		}
	}

	public static void placeSpawner(StructureWorldAccess w, BlockBox bb, BlockPos o,
									int x, int y, int z, EntityType<?> type) {
		BlockPos.Mutable m = new BlockPos.Mutable(o.getX() + x, o.getY() + y, o.getZ() + z);
		if (!bb.contains(m)) return;
		BlockPos pos = m.toImmutable();
		w.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
		w.setBlockState(pos, Blocks.SPAWNER.getDefaultState(), 3);
		BlockEntity be = w.getBlockEntity(pos);
		if (!(be instanceof MobSpawnerBlockEntity spawner)) return;

		Identifier id = Registries.ENTITY_TYPE.getId(type);
		if (Registries.ENTITY_TYPE.getDefaultId().equals(id)) return;

		// Prefer API when a server world is available (fills SpawnData + SpawnPotentials).
		try {
			ServerWorld sw = w.toServerWorld();
			if (sw != null) {
				spawner.getLogic().setEntityId(type, sw, w.getRandom(), pos);
				spawner.markDirty();
				return;
			}
		} catch (Exception ignored) {
			// Fall through to NBT write during pure chunk-gen contexts.
		}

		// 1.20.1 needs both SpawnData and SpawnPotentials or the cage stays empty.
		NbtCompound entity = new NbtCompound();
		entity.putString("id", id.toString());
		NbtCompound spawnData = new NbtCompound();
		spawnData.put("entity", entity.copy());
		NbtCompound potential = new NbtCompound();
		NbtCompound potentialData = new NbtCompound();
		potentialData.put("entity", entity.copy());
		potential.put("data", potentialData);
		potential.putInt("weight", 1);
		NbtList potentials = new NbtList();
		potentials.add(potential);

		NbtCompound full = spawner.createNbt();
		full.put("SpawnData", spawnData);
		full.put("SpawnPotentials", potentials);
		full.putShort("SpawnCount", (short) 2);
		full.putShort("SpawnRange", (short) 4);
		full.putShort("MinSpawnDelay", (short) 100);
		full.putShort("MaxSpawnDelay", (short) 400);
		full.putShort("MaxNearbyEntities", (short) 4);
		full.putShort("RequiredPlayerRange", (short) 24);
		spawner.readNbt(full);
		spawner.markDirty();
	}

	/**
	 * Spawn a mob after chunk generation finishes (main-thread execute).
	 * Never call {@link EntityType#spawn} synchronously during structure gen.
	 */
	public static void spawnEntity(StructureWorldAccess w, BlockBox bb, BlockPos o, Random r,
								   int x, int y, int z, EntityType<?> type) {
		BlockPos spawnPos = o.add(x, y, z);
		if (!bb.contains(spawnPos)) return;
		ServerWorld serverWorld;
		try {
			serverWorld = w.toServerWorld();
		} catch (Exception e) {
			return;
		}
		if (serverWorld == null || serverWorld.isClient) return;

		BlockPos pos = spawnPos.toImmutable();
		float yaw = r.nextFloat() * 360f;
		serverWorld.getServer().execute(() -> {
			if (!serverWorld.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) return;
			var entity = type.create(serverWorld);
			if (entity == null) return;
			entity.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0);
			if (entity instanceof MobEntity mob) {
				mob.initialize(serverWorld, serverWorld.getLocalDifficulty(pos), SpawnReason.STRUCTURE, null, null);
				mob.setPersistent();
			}
			serverWorld.spawnEntity(entity);
		});
	}

	public static boolean shouldDamage(Random r, int x, int y, int z, float base) {
		float hFactor = Math.max(0, y - 6) * 0.025f;
		float cornerFactor = (Math.abs(x) > 12 && Math.abs(z) > 12) ? 0.15f : 0;
		return r.nextFloat() < (base + hFactor + cornerFactor);
	}
}
