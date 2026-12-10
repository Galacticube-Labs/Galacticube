package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCEntities;

import java.util.Optional;

/**
 * Венерианская Цитадель Пламени.
 * Вулканическая крепость из обсидиана и базальта, с лавовыми реками внутри.
 * Босс: Инферний. Стражи: Пепельные Скитальцы.
 */
public class VenusCitadelStructure extends Structure {
	public static final Codec<VenusCitadelStructure> CODEC = createCodec(VenusCitadelStructure::new);

	public VenusCitadelStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		Random random = context.random();
		int x = chunkPos.getStartX() + random.nextInt(16);
		int z = chunkPos.getStartZ() + random.nextInt(16);
		int y = 45 + random.nextInt(8);
		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new VenusCitadelPiece(context.structureTemplateManager(), pos, random))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.VENUS_CITADEL_TYPE;
	}

	// ═══════════════════════════════════════════════════════
	// STRUCTURE PIECE
	// ═══════════════════════════════════════════════════════
	public static class VenusCitadelPiece extends StructurePiece {
		private final BlockPos origin;

		public VenusCitadelPiece(StructureTemplateManager mgr, BlockPos origin, Random random) {
			super(GCStructurePieces.VENUS_CITADEL_PIECE, 0,
					BlockBox.create(origin.add(-28, -5, -28), origin.add(28, 22, 28)));
			this.origin = origin;
		}

		public VenusCitadelPiece(StructureTemplateManager mgr, NbtCompound nbt) {
			super(GCStructurePieces.VENUS_CITADEL_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext ctx, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		// ─── helpers ───
		private void set(StructureWorldAccess w, BlockBox bb, int x, int y, int z, BlockState s) {
			BlockPos.Mutable m = new BlockPos.Mutable(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
			if (bb.contains(m)) w.setBlockState(m, s, 2);
		}

		private void fill(StructureWorldAccess w, BlockBox bb,
						  int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
			for (int x = x1; x <= x2; x++)
				for (int y = y1; y <= y2; y++)
					for (int z = z1; z <= z2; z++)
						set(w, bb, x, y, z, s);
		}

		private void clear(StructureWorldAccess w, BlockBox bb,
						   int x1, int y1, int z1, int x2, int y2, int z2) {
			fill(w, bb, x1, y1, z1, x2, y2, z2, Blocks.AIR.getDefaultState());
		}

		private BlockState rndWall(Random r) {
			float f = r.nextFloat();
			if (f < 0.15f) return GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState();
			if (f < 0.30f) return GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState();
			return GCBlocks.VENUS_CITADEL_BRICKS.getDefaultState();
		}

		private boolean shouldDamage(Random r, int x, int y, int z) {
			float h = Math.max(0, y - 10) * 0.05f;
			float corner = (x > 8 && z > 8) ? 0.2f : 0;
			return r.nextFloat() < (h + corner);
		}

		private void placeChest(StructureWorldAccess w, BlockBox bb, BlockPos.Mutable m, Random r,
								int x, int y, int z, Identifier loot) {
			m.set(x, y, z);
			if (bb.contains(m)) {
				w.setBlockState(m, Blocks.CHEST.getDefaultState(), 2);
				BlockEntity be = w.getBlockEntity(m);
				if (be instanceof LootableContainerBlockEntity lootable) {
					lootable.setLootTable(loot, r.nextLong());
				}
			}
		}

		// ─── GENERATE ───
		@Override
		public void generate(StructureWorldAccess world, StructureAccessor sa,
							 ChunkGenerator cg, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {

			BlockPos.Mutable m = new BlockPos.Mutable();

			// ═══════════════════════════════════════
			// 1. ФУНДАМЕНТ — базальтовая платформа
			// ═══════════════════════════════════════
			fill(world, chunkBox, -24, -3, -24, 24, 0, 24, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());

			// ═══════════════════════════════════════
			// 2. ВНЕШНИЕ СТЕНЫ (квадратная крепость 44x44, высота 14)
			// ═══════════════════════════════════════
			int wh = 22; // half-width
			int wallH = 14;
			for (int y = 1; y <= wallH; y++) {
				for (int i = -wh; i <= wh; i++) {
					if (!shouldDamage(random, i, y, -wh)) set(world, chunkBox, i, y, -wh, rndWall(random));
					if (!shouldDamage(random, i, y, wh)) set(world, chunkBox, i, y, wh, rndWall(random));
					if (!shouldDamage(random, -wh, y, i)) set(world, chunkBox, -wh, y, i, rndWall(random));
					if (!shouldDamage(random, wh, y, i)) set(world, chunkBox, wh, y, i, rndWall(random));
				}
			}

			// Зубцы на стенах
			for (int i = -wh; i <= wh; i += 2) {
				if (!shouldDamage(random, i, wallH + 1, -wh)) set(world, chunkBox, i, wallH + 1, -wh, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
				if (!shouldDamage(random, i, wallH + 1, wh)) set(world, chunkBox, i, wallH + 1, wh, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
				if (!shouldDamage(random, -wh, wallH + 1, i)) set(world, chunkBox, -wh, wallH + 1, i, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
				if (!shouldDamage(random, wh, wallH + 1, i)) set(world, chunkBox, wh, wallH + 1, i, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			}

			// ═══════════════════════════════════════
			// 3. УГЛОВЫЕ БАШНИ (4 штуки)
			// ═══════════════════════════════════════
			int[][] towers = {{-wh, -wh}, {-wh, wh}, {wh, -wh}, {wh, wh}};
			for (int[] t : towers) {
				int tx = t[0], tz = t[1];
				int dx = tx > 0 ? -1 : 1;
				int dz = tz > 0 ? -1 : 1;
				for (int y = 1; y <= wallH + 4; y++) {
					for (int ox = 0; ox <= 3; ox++) {
						for (int oz = 0; oz <= 3; oz++) {
							int bx = tx + dx * ox, bz = tz + dz * oz;
							boolean shell = ox == 0 || ox == 3 || oz == 0 || oz == 3 || y == wallH + 4;
							if (shell && !shouldDamage(random, bx, y, bz)) {
								BlockState towerBlock = y > wallH ? GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState() : rndWall(random);
								set(world, chunkBox, bx, y, bz, towerBlock);
							}
						}
					}
				}
				// Башенный свет
				set(world, chunkBox, tx + dx * 1, wallH + 3, tz + dz * 1, Blocks.LAVA.getDefaultState());
			}

			// ═══════════════════════════════════════
			// 4. ВХОД — разрушенный сверху вниз (юг)
			// ═══════════════════════════════════════
			// Проём в южной стене (основной)
			clear(world, chunkBox, -3, 1, -wh, 3, 5, -wh);

			// Разлом сверху вниз — трещина расширяется к полу
			// Верх стены (y=wallH..wallH-3) — узкая щель
			for (int y = wallH; y >= wallH - 3; y--) {
				int hw = (wallH - y); // 0,1,2,3 — расширяется вниз
				for (int x = -hw; x <= hw; x++) {
					set(world, chunkBox, x, y, -wh, Blocks.AIR.getDefaultState());
				}
			}
			// Средняя часть (y=wallH-4..6) — шире, с обломками
			for (int y = wallH - 4; y >= 6; y--) {
				int hw = 3 + (int)((wallH - 4 - y) * 0.3f);
				for (int x = -hw; x <= hw; x++) {
					set(world, chunkBox, x, y, -wh, Blocks.AIR.getDefaultState());
				}
				// Потрескавшиеся края разлома
				if (hw + 1 <= wh) {
					set(world, chunkBox, -hw - 1, y, -wh, GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState());
					set(world, chunkBox, hw + 1, y, -wh, GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState());
				}
			}

			// Обломки рассыпаны снаружи и внутри входа
			// Снаружи — куча обломков
			for (int x = -4; x <= 4; x++) {
				for (int z = -wh - 3; z <= -wh - 1; z++) {
					int debrisH = (int) (3.0f * (1.0f - Math.abs(x) / 5.0f)) + (random.nextInt(2));
					for (int y = 0; y < debrisH; y++) {
						BlockState rubble = random.nextFloat() < 0.4f
								? GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState()
								: GCBlocks.VENUS_CITADEL_BASALT.getDefaultState();
						set(world, chunkBox, x, y, z, rubble);
					}
				}
			}
			// Внутри — обломки на полу у входа
			for (int x = -2; x <= 2; x++) {
				if (random.nextFloat() < 0.5f)
					set(world, chunkBox, x, 1, -wh + 1, GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState());
			}
			// Лужа лавы у входа (от разрушения)
			set(world, chunkBox, 3, 0, -wh + 1, Blocks.LAVA.getDefaultState());
			set(world, chunkBox, -2, 0, -wh + 2, Blocks.LAVA.getDefaultState());

			// ═══════════════════════════════════════
			// 4b. ЗАСЫПАННАЯ КОМНАТА (рядом с входом, восточная сторона)
			// Комната есть, но полностью завалена обломками — можно раскопать
			// ═══════════════════════════════════════
			int crX1 = 5, crX2 = 12, crZ1 = -wh + 1, crZ2 = -wh + 7;
			int crH = 5;
			// Стены комнаты
			for (int y = 0; y <= crH; y++) {
				for (int x = crX1; x <= crX2; x++) {
					set(world, chunkBox, x, y, crZ1, rndWall(random));
					set(world, chunkBox, x, y, crZ2, rndWall(random));
				}
				for (int z = crZ1; z <= crZ2; z++) {
					set(world, chunkBox, crX1, y, z, rndWall(random));
					set(world, chunkBox, crX2, y, z, rndWall(random));
				}
			}
			// Потолок
			fill(world, chunkBox, crX1, crH, crZ1, crX2, crH, crZ2, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			// Внутреннее пространство — засыпано обломками!
			for (int x = crX1 + 1; x < crX2; x++) {
				for (int z = crZ1 + 1; z < crZ2; z++) {
					// Высота завала — случайная, от 2 до 4
					int rubbleH = 2 + random.nextInt(3);
					for (int y = 1; y <= rubbleH; y++) {
						BlockState rubble;
						float f = random.nextFloat();
						if (f < 0.3f) rubble = GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState();
						else if (f < 0.5f) rubble = GCBlocks.VENUS_CITADEL_BASALT.getDefaultState();
						else if (f < 0.55f) rubble = Blocks.LAVA.getDefaultState();
						else rubble = GCBlocks.VENUS_CITADEL_BRICKS.getDefaultState();
						set(world, chunkBox, x, y, z, rubble);
					}
					// Воздух над завалом
					for (int y = rubbleH + 1; y < crH; y++) {
						set(world, chunkBox, x, y, z, Blocks.AIR.getDefaultState());
					}
				}
			}
			// Проход из основного входа (пробит в стене, но завален)
			set(world, chunkBox, crX1, 1, crZ1 + 2, GCBlocks.VENUS_CITADEL_BRICKS_CRACKED.getDefaultState());
			set(world, chunkBox, crX1, 2, crZ1 + 2, Blocks.AIR.getDefaultState());
			set(world, chunkBox, crX1, 3, crZ1 + 2, Blocks.AIR.getDefaultState());

			// ═══════════════════════════════════════
			// 5. ВНУТРЕННИЙ ДВОР + ЛАВОВЫЙ РОВ
			// ═══════════════════════════════════════
			// Пол
			fill(world, chunkBox, -wh + 1, 0, -wh + 1, wh - 1, 0, wh - 1, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
			// Лавовый ров (кольцо)
			for (int i = -16; i <= 16; i++) {
				for (int w2 = 0; w2 < 2; w2++) {
					set(world, chunkBox, i, 0, -16 - w2, Blocks.LAVA.getDefaultState());
					set(world, chunkBox, i, 0, 16 + w2, Blocks.LAVA.getDefaultState());
					set(world, chunkBox, -16 - w2, 0, i, Blocks.LAVA.getDefaultState());
					set(world, chunkBox, 16 + w2, 0, i, Blocks.LAVA.getDefaultState());
				}
			}
			// Мосты через ров (юг, север, восток, запад)
			for (int b = -1; b <= 1; b++) {
				fill(world, chunkBox, b, 0, -17, b, 0, -16, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
				fill(world, chunkBox, b, 0, 16, b, 0, 17, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
				fill(world, chunkBox, -17, 0, b, -16, 0, b, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
				fill(world, chunkBox, 16, 0, b, 17, 0, b, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
			}

			// ═══════════════════════════════════════
			// 6. ГЛАВНЫЙ ЗАЛ (центральное здание 20x20, высота 10)
			// ═══════════════════════════════════════
			int hh = 10; // hall half
			int hallH = 10;
			// Стены зала
			for (int y = 1; y <= hallH; y++) {
				for (int i = -hh; i <= hh; i++) {
					set(world, chunkBox, i, y, -hh, rndWall(random));
					set(world, chunkBox, i, y, hh, rndWall(random));
					set(world, chunkBox, -hh, y, i, rndWall(random));
					set(world, chunkBox, hh, y, i, rndWall(random));
				}
			}
			// Крыша
			fill(world, chunkBox, -hh, hallH + 1, -hh, hh, hallH + 1, hh, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			// Внутренняя полость
			clear(world, chunkBox, -hh + 1, 1, -hh + 1, hh - 1, hallH, hh - 1);

			// Вход в зал (юг)
			clear(world, chunkBox, -2, 1, -hh, 2, 4, -hh);
			// Вход (север — к босс-комнате)
			clear(world, chunkBox, -2, 1, hh, 2, 4, hh);
			// Входы по бокам
			clear(world, chunkBox, -hh, 1, -2, -hh, 4, 2);
			clear(world, chunkBox, hh, 1, -2, hh, 4, 2);

			// Колонны главного зала
			int[][] hallPillars = {{-7, -7}, {-7, 7}, {7, -7}, {7, 7}, {-7, 0}, {7, 0}, {0, -7}, {0, 7}};
			for (int[] p : hallPillars) {
				for (int y = 1; y <= hallH; y++) {
					set(world, chunkBox, p[0], y, p[1], GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
				}
				set(world, chunkBox, p[0], hallH, p[1], GCBlocks.VENUS_CITADEL_CHISELED.getDefaultState());
			}

			// Центральный лавовый бассейн в зале
			fill(world, chunkBox, -2, 0, -2, 2, 0, 2, Blocks.LAVA.getDefaultState());

			// Освещение зала
			set(world, chunkBox, -7, hallH, -7, Blocks.SHROOMLIGHT.getDefaultState());
			set(world, chunkBox, 7, hallH, -7, Blocks.SHROOMLIGHT.getDefaultState());
			set(world, chunkBox, -7, hallH, 7, Blocks.SHROOMLIGHT.getDefaultState());
			set(world, chunkBox, 7, hallH, 7, Blocks.SHROOMLIGHT.getDefaultState());

			// ═══════════════════════════════════════
			// 7. БОКОВЫЕ ЗАЛЫ СОКРОВИЩ (восток + запад)
			// ═══════════════════════════════════════
			// Западный зал
			fill(world, chunkBox, -20, 1, -6, -12, 5, 6, Blocks.AIR.getDefaultState());
			for (int y = 0; y <= 6; y++) {
				for (int i = -6; i <= 6; i++) {
					set(world, chunkBox, -20, y, i, rndWall(random));
					set(world, chunkBox, -12, y, i, rndWall(random));
				}
				for (int i = -20; i <= -12; i++) {
					set(world, chunkBox, i, y, -6, rndWall(random));
					set(world, chunkBox, i, y, 6, rndWall(random));
				}
			}
			fill(world, chunkBox, -20, 6, -6, -12, 6, 6, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			clear(world, chunkBox, -19, 1, -5, -13, 5, 5);
			// Соединить с залом
			clear(world, chunkBox, -12, 1, -1, -hh, 3, 1);

			// Восточный зал
			fill(world, chunkBox, 12, 1, -6, 20, 5, 6, Blocks.AIR.getDefaultState());
			for (int y = 0; y <= 6; y++) {
				for (int i = -6; i <= 6; i++) {
					set(world, chunkBox, 12, y, i, rndWall(random));
					set(world, chunkBox, 20, y, i, rndWall(random));
				}
				for (int i = 12; i <= 20; i++) {
					set(world, chunkBox, i, y, -6, rndWall(random));
					set(world, chunkBox, i, y, 6, rndWall(random));
				}
			}
			fill(world, chunkBox, 12, 6, -6, 20, 6, 6, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			clear(world, chunkBox, 13, 1, -5, 19, 5, 5);
			clear(world, chunkBox, hh, 1, -1, 12, 3, 1);

			// ═══════════════════════════════════════
			// 8. БОСС-КОМНАТА (север, 18x18, высота 12)
			// ═══════════════════════════════════════
			int bMinX = -9, bMaxX = 9;
			int bMinZ = 12, bMaxZ = 26;
			int bH = 12;

			// Стены босс-комнаты
			for (int y = 0; y <= bH; y++) {
				for (int x = bMinX; x <= bMaxX; x++) {
					set(world, chunkBox, x, y, bMinZ, rndWall(random));
					set(world, chunkBox, x, y, bMaxZ, rndWall(random));
				}
				for (int z = bMinZ; z <= bMaxZ; z++) {
					set(world, chunkBox, bMinX, y, z, rndWall(random));
					set(world, chunkBox, bMaxX, y, z, rndWall(random));
				}
			}
			// Потолок
			fill(world, chunkBox, bMinX, bH, bMinZ, bMaxX, bH, bMaxZ, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			// Внутренняя полость
			clear(world, chunkBox, bMinX + 1, 1, bMinZ + 1, bMaxX - 1, bH - 1, bMaxZ - 1);
			// Пол босс-комнаты
			fill(world, chunkBox, bMinX + 1, 0, bMinZ + 1, bMaxX - 1, 0, bMaxZ - 1, GCBlocks.VENUS_CITADEL_CHISELED.getDefaultState());

			// Вход в босс-комнату
			clear(world, chunkBox, -2, 1, bMinZ, 2, 5, bMinZ);
			// Коридор от зала к боссу
			clear(world, chunkBox, -2, 1, hh + 1, 2, 4, bMinZ - 1);

			// Лавовые полосы в босс-комнате
			for (int z = bMinZ + 3; z <= bMaxZ - 3; z += 4) {
				set(world, chunkBox, bMinX + 2, 0, z, Blocks.LAVA.getDefaultState());
				set(world, chunkBox, bMaxX - 2, 0, z, Blocks.LAVA.getDefaultState());
			}

			// Колонны босс-комнаты
			int[][] bossPillars = {{-6, 15}, {-6, 23}, {6, 15}, {6, 23}};
			for (int[] p : bossPillars) {
				for (int y = 1; y < bH; y++) {
					set(world, chunkBox, p[0], y, p[1], GCBlocks.VENUS_CITADEL_BASALT.getDefaultState());
				}
				set(world, chunkBox, p[0], bH - 1, p[1], Blocks.SHROOMLIGHT.getDefaultState());
			}

			// Алтарь босса (центр)
			fill(world, chunkBox, -2, 1, 18, 2, 1, 22, GCBlocks.VENUS_CITADEL_CHISELED.getDefaultState());
			fill(world, chunkBox, -1, 2, 19, 1, 2, 21, GCBlocks.VENUS_CITADEL_OBSIDIAN.getDefaultState());
			set(world, chunkBox, 0, 2, 20, Blocks.LAVA.getDefaultState());

			// ═══════════════════════════════════════
			// 9. СПАВН МОБОВ
			// ═══════════════════════════════════════
			// Инферний на алтаре
			m.set(origin.getX(), origin.getY() + 3, origin.getZ() + 20);
			if (chunkBox.contains(m)) {
				var boss = GCEntities.INFERNIUM.create(world.toServerWorld());
				if (boss != null) {
					boss.refreshPositionAndAngles(m.getX() + 0.5, m.getY(), m.getZ() + 0.5, 180f, 0f);
					boss.setPersistent();
					world.spawnEntity(boss);
				}
			}

			// Пепельные Скитальцы
			int[][] ashSpawns = {
					{0, 1, -8},   // вход
					{-5, 1, 0},   // зал
					{5, 1, 0},
					{-16, 1, 0},  // западный зал
					{-15, 1, 4},
					{16, 1, 0},   // восточный зал
					{15, 1, -4},
					{-6, 1, 15},  // босс-комната
					{6, 1, 15},
					{-6, 1, 23},
					{6, 1, 23},
					{0, 1, 14},
					{-8, 1, -6},  // двор
					{8, 1, -6},
			};
			for (int[] pos : ashSpawns) {
				m.set(origin.getX() + pos[0], origin.getY() + pos[1], origin.getZ() + pos[2]);
				if (chunkBox.contains(m)) {
					var ash = GCEntities.ASH_WANDERER.create(world.toServerWorld());
					if (ash != null) {
						ash.refreshPositionAndAngles(m.getX() + 0.5, m.getY(), m.getZ() + 0.5,
								random.nextFloat() * 360f, 0f);
						ash.setPersistent();
						world.spawnEntity(ash);
					}
				}
			}

			// ═══════════════════════════════════════
			// 10. СУНДУКИ С ЛУТОМ
			// ═══════════════════════════════════════
			if (world instanceof ServerWorldAccess) {
				Identifier normalLoot = GalacticubeMod.id("chests/venus_citadel");
				Identifier bossLoot = GalacticubeMod.id("chests/venus_citadel_boss");

				// Западный зал
				placeChest(world, chunkBox, m, random, origin.getX() - 18, origin.getY() + 1, origin.getZ() - 4, normalLoot);
				placeChest(world, chunkBox, m, random, origin.getX() - 14, origin.getY() + 1, origin.getZ() + 4, normalLoot);
				// Восточный зал
				placeChest(world, chunkBox, m, random, origin.getX() + 18, origin.getY() + 1, origin.getZ() - 4, normalLoot);
				placeChest(world, chunkBox, m, random, origin.getX() + 14, origin.getY() + 1, origin.getZ() + 4, normalLoot);
				// Главный зал (скрытый)
				placeChest(world, chunkBox, m, random, origin.getX() - 8, origin.getY() + 1, origin.getZ() - 8, normalLoot);
				// Босс-комната (2 за алтарём)
				placeChest(world, chunkBox, m, random, origin.getX() - 4, origin.getY() + 1, origin.getZ() + 25, bossLoot);
				placeChest(world, chunkBox, m, random, origin.getX() + 4, origin.getY() + 1, origin.getZ() + 25, bossLoot);
			}

			// ═══════════════════════════════════════
			// 11. СПАВНЕРЫ
			// ═══════════════════════════════════════
			// Западный зал сокровищ
			placeSpawner(world, chunkBox, m, origin.getX() - 16, origin.getY() + 1, origin.getZ(), GCEntities.ASH_WANDERER);
			// Восточный зал сокровищ
			placeSpawner(world, chunkBox, m, origin.getX() + 16, origin.getY() + 1, origin.getZ(), GCEntities.ASH_WANDERER);
			// Главный зал
			placeSpawner(world, chunkBox, m, origin.getX(), origin.getY() + 1, origin.getZ() - 5, GCEntities.ASH_WANDERER);
			// Босс-комната (2 спавнера по бокам)
			placeSpawner(world, chunkBox, m, origin.getX() - 7, origin.getY() + 1, origin.getZ() + 19, GCEntities.ASH_WANDERER);
			placeSpawner(world, chunkBox, m, origin.getX() + 7, origin.getY() + 1, origin.getZ() + 19, GCEntities.ASH_WANDERER);
		}

		private void placeSpawner(StructureWorldAccess w, BlockBox bb, BlockPos.Mutable m,
								  int x, int y, int z, EntityType<?> entityType) {
			m.set(x, y, z);
			if (bb.contains(m)) {
				w.setBlockState(m, Blocks.SPAWNER.getDefaultState(), 2);
				BlockEntity be = w.getBlockEntity(m);
				if (be instanceof MobSpawnerBlockEntity spawner) {
					spawner.getLogic().setEntityId(entityType, w.toServerWorld(), w.getRandom(), m);
				}
			}
		}
	}
}
