package ru.galacticube.content.entities;

import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCItems;

/**
 * Peaceful EVA technician — white body, always wears cosmic (tier-1) suit.
 */
public class SpaceWorkerEntity extends PathAwareEntity {
	public SpaceWorkerEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createSpaceWorkerAttributes() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0)
				.add(EntityAttributes.GENERIC_ARMOR, 4.0);
	}

	@Override
	@Nullable
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
								 SpawnReason spawnReason, @Nullable EntityData entityData,
								 @Nullable NbtCompound entityNbt) {
		EntityData data = super.initialize(world, difficulty, spawnReason, entityData, entityNbt);
		equipCosmicSuit();
		return data;
	}

	@Override
	public void tick() {
		super.tick();
		// Keep suit equipped if somehow stripped
		if (!getWorld().isClient && age % 40 == 0) {
			if (getEquippedStack(EquipmentSlot.CHEST).isEmpty()) {
				equipCosmicSuit();
			}
		}
	}

	private void equipCosmicSuit() {
		equipStack(EquipmentSlot.HEAD, new ItemStack(GCItems.SPACE_HELMET));
		equipStack(EquipmentSlot.CHEST, new ItemStack(GCItems.SPACE_PLATE));
		equipStack(EquipmentSlot.LEGS, new ItemStack(GCItems.SPACE_LEGS));
		equipStack(EquipmentSlot.FEET, new ItemStack(GCItems.SPACE_BOOTS));
		setEquipmentDropChance(EquipmentSlot.HEAD, 0.0f);
		setEquipmentDropChance(EquipmentSlot.CHEST, 0.0f);
		setEquipmentDropChance(EquipmentSlot.LEGS, 0.0f);
		setEquipmentDropChance(EquipmentSlot.FEET, 0.0f);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new EscapeDangerGoal(this, 1.25));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(7, new LookAroundGoal(this));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_VILLAGER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource damageSource) {
		return SoundEvents.ENTITY_VILLAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_VILLAGER_DEATH;
	}

	@Override
	public boolean canBeLeashedBy(PlayerEntity player) {
		return false;
	}

	@Override
	public float getSoundPitch() {
		return 1.05f;
	}
}
