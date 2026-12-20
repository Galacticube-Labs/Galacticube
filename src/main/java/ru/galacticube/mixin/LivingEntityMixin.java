package ru.galacticube.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.content.items.AnimalSpaceSuitItem;
import ru.galacticube.gameplay.AnimalSuitAccess;
import ru.galacticube.gameplay.PlanetGravity;

/**
 * Low-g fall scaling + animal space-suit sync (NBT + DataTracker).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements AnimalSuitAccess {
	@Unique
	private static final TrackedData<Boolean> GC_ANIMAL_SUIT =
			DataTracker.registerData(LivingEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	@Unique
	private static final TrackedData<Integer> GC_ANIMAL_OXYGEN =
			DataTracker.registerData(LivingEntity.class, TrackedDataHandlerRegistry.INTEGER);
	@Unique
	private static final TrackedData<Integer> GC_ANIMAL_OXYGEN_MAX =
			DataTracker.registerData(LivingEntity.class, TrackedDataHandlerRegistry.INTEGER);

	@Unique
	private static final String NBT_SUIT = "GalacticubeAnimalSuit";
	@Unique
	private static final String NBT_OXYGEN = "GalacticubeAnimalSuitOxygen";
	@Unique
	private static final String NBT_MAX = "GalacticubeAnimalSuitMax";

	@ModifyVariable(method = "computeFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float galacticube$scaleFallByGravity(float fallDistance) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.getWorld() == null) return fallDistance;
		Double g = PlanetGravity.factorFor(self.getWorld().getRegistryKey());
		if (g == null || g >= 0.99) return fallDistance;
		return fallDistance * (float) Math.max(0.05, g);
	}

	@Inject(method = "initDataTracker", at = @At("TAIL"))
	private void galacticube$initAnimalSuitTracker(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		self.getDataTracker().startTracking(GC_ANIMAL_SUIT, false);
		self.getDataTracker().startTracking(GC_ANIMAL_OXYGEN, 0);
		self.getDataTracker().startTracking(GC_ANIMAL_OXYGEN_MAX, AnimalSpaceSuitItem.DEFAULT_MAX_OXYGEN_SECONDS);
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	private void galacticube$writeAnimalSuit(NbtCompound nbt, CallbackInfo ci) {
		nbt.putBoolean(NBT_SUIT, galacticube$hasAnimalSuit());
		nbt.putInt(NBT_OXYGEN, galacticube$getAnimalSuitOxygen());
		nbt.putInt(NBT_MAX, galacticube$getAnimalSuitMaxOxygen());
	}

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	private void galacticube$readAnimalSuit(NbtCompound nbt, CallbackInfo ci) {
		boolean suit = nbt.getBoolean(NBT_SUIT);
		int max = nbt.contains(NBT_MAX) ? Math.max(1, nbt.getInt(NBT_MAX))
				: AnimalSpaceSuitItem.DEFAULT_MAX_OXYGEN_SECONDS;
		int oxygen = suit ? Math.max(0, nbt.getInt(NBT_OXYGEN)) : 0;
		galacticube$setAnimalSuit(suit, oxygen, max);
	}

	@Override
	public boolean galacticube$hasAnimalSuit() {
		return ((LivingEntity) (Object) this).getDataTracker().get(GC_ANIMAL_SUIT);
	}

	@Override
	public int galacticube$getAnimalSuitOxygen() {
		return ((LivingEntity) (Object) this).getDataTracker().get(GC_ANIMAL_OXYGEN);
	}

	@Override
	public int galacticube$getAnimalSuitMaxOxygen() {
		return ((LivingEntity) (Object) this).getDataTracker().get(GC_ANIMAL_OXYGEN_MAX);
	}

	@Override
	public void galacticube$setAnimalSuit(boolean equipped, int oxygen, int maxOxygen) {
		LivingEntity self = (LivingEntity) (Object) this;
		self.getDataTracker().set(GC_ANIMAL_SUIT, equipped);
		self.getDataTracker().set(GC_ANIMAL_OXYGEN_MAX, Math.max(1, maxOxygen));
		self.getDataTracker().set(GC_ANIMAL_OXYGEN, equipped ? Math.max(0, oxygen) : 0);
	}

	@Override
	public void galacticube$setAnimalSuitOxygen(int oxygen) {
		LivingEntity self = (LivingEntity) (Object) this;
		int max = galacticube$getAnimalSuitMaxOxygen();
		self.getDataTracker().set(GC_ANIMAL_OXYGEN, Math.max(0, Math.min(max, oxygen)));
	}
}
