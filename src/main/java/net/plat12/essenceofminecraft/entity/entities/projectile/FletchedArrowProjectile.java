package net.plat12.essenceofminecraft.entity.entities.projectile;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPart;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class FletchedArrowProjectile extends Arrow implements ModUtils.ArrowWithDisplayItem {

    private static final EntityDataAccessor<ItemStack> DISPLAY_ITEM =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Float> WATER_INERTIA =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> GRAVITY =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> HAS_INITIALIZED =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOUNCES =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WATER_SKIPS =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PASSES_THROUGH_BLOCKS =
            SynchedEntityData.defineId(FletchedArrowProjectile.class, EntityDataSerializers.BOOLEAN);
    private List<ArrowPartRegistry.Effect> effects;
    private double distanceTravelled = 0;
    private @Nullable Vec3 lastPosition = null;

    public FletchedArrowProjectile(Level level, double x, double y, double z, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        this(ModEntities.FLETCHED_ARROW.get(), level);
        this.snapTo(x, y, z);
        initFromAmmo(pickupItemStack, firedFromWeapon);
    }

    public FletchedArrowProjectile(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        this(ModEntities.FLETCHED_ARROW.get(), level);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        initFromAmmo(pickupItemStack, firedFromWeapon);
        this.setOwner(owner);
    }


    public FletchedArrowProjectile(EntityType<? extends Arrow> entityType, Level level) {
        super(entityType, level);
        setEffects();
    }

    private void initFromAmmo(ItemStack ammo, @Nullable ItemStack weapon) {
        this.applyComponentsFromItemStack(ammo);
        if (ammo.remove(DataComponents.INTANGIBLE_PROJECTILE) != null) {
            this.pickup = Pickup.CREATIVE_ONLY;
        }
        this.setPickupItemStack(ammo);
        this.entityData.set(DISPLAY_ITEM, ammo.copy());
        if (weapon != null && weapon.getItem() instanceof ProjectileWeaponItem) {
            this.firedFromWeapon = weapon.copy();
            if (this.level() instanceof ServerLevel serverLevel) {
                int pierceLevel = EnchantmentHelper.getPiercingCount(serverLevel, weapon, ammo);
                if (pierceLevel > 0) {
                    this.setPierceLevel((byte) pierceLevel);
                }
            }
        }
        setEffects();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DISPLAY_ITEM, ItemStack.EMPTY);
        builder.define(WATER_INERTIA, 0.6f);
        builder.define(GRAVITY, 0.05f);
        builder.define(HAS_INITIALIZED, false);
        builder.define(BOUNCES, 0);
        builder.define(WATER_SKIPS, 0);
        builder.define(PASSES_THROUGH_BLOCKS, false);
    }


    public void setEffects() {
        ArrowParts parts = getPickupItemStackOrigin().getOrDefault(ModDataComponents.ARROW_PARTS, ArrowParts.getDefault());
        this.effects = new ArrayList<>();
        this.effects.add(parts.getFin().effect());
        this.effects.add(parts.getShaft().effect());
        this.effects.add(parts.getHead().effect());
    }

    public void runEffects(ArrowPartRegistry.EffectContext context) {
        effects.forEach(e -> e.accept(context));
    }

    @Override
    public void tick() {
        if (!this.entityData.get(HAS_INITIALIZED)) {
            runEffects(new ArrowPartRegistry.InitializationContext(this));
            this.entityData.set(HAS_INITIALIZED, true);
        }
        this.lastPosition = this.position();
        skipOffWater();
        boolean willDecay = !this.level().isClientSide()
                && this.isInGround()
                && this.inGroundTime != 0
                && !this.getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).equals(PotionContents.EMPTY)
                && this.inGroundTime >= 600;

        ItemStack savedStack = null;
        if (willDecay) {
            savedStack = this.getPickupItemStackOrigin().copy();
        }

        super.tick();
        this.distanceTravelled = getDistanceTravelled();
        this.lastPosition = this.position();

        if (willDecay) {
            savedStack.remove(DataComponents.POTION_CONTENTS);
            savedStack.remove(DataComponents.POTION_DURATION_SCALE);
            this.setPickupItemStack(savedStack);
        }
        runEffects(this.isInGround() ? new ArrowPartRegistry.InGroundContext(this) : new ArrowPartRegistry.MovingContext(this));
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        boolean broke = this.isRemoved() && this.getDeltaMovement().lengthSqr() >= 1.0E-7;
        runEffects(new ArrowPartRegistry.HitEntityContext(this, result));
        if (broke) {
            runEffects(new ArrowPartRegistry.BreakContext(this));
        }
    }

    @Override
    protected ProjectileDeflection hitTargetOrDeflectSelf(HitResult result) {
        if (result instanceof BlockHitResult blockHit && this.entityData.get(BOUNCES) > 0
                && !blockHit.isWorldBorderHit() && !blockHit.isInside()) {
            bounce(blockHit);
            return ProjectileDeflection.NONE;
        }
        return super.hitTargetOrDeflectSelf(result);
    }

    private void bounce(BlockHitResult result) {
        this.entityData.set(BOUNCES, this.entityData.get(BOUNCES) - 1);
        BlockState state = this.level().getBlockState(result.getBlockPos());
        state.onProjectileHit(this.level(), state, result, this);
        reflect(result, 0.7);
        if (!this.level().isClientSide() && !this.isSilent()) {
            SoundHelper.sound(ModSounds.ARROW_BOUNCE).playFrom(this);
        }
    }

    private void skipOffWater() {
        Vec3 movement = this.getDeltaMovement();
        if (this.entityData.get(WATER_SKIPS) <= 0 || movement.y >= 0 || this.isInGround() || this.isNoPhysics()
                || this.isInWater())
            return;
        double angle = Math.toDegrees(Math.atan2(-movement.y, movement.horizontalDistance()));
        if (angle > 30) return;

        Vec3 start = this.position();
        BlockHitResult result = this.level().clip(new ClipContext(start, start.add(movement),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, this));
        if (result.getType() == HitResult.Type.MISS || result.getDirection() != Direction.UP || result.isInside())
            return;
        BlockPos pos = result.getBlockPos();
        FluidState fluid = this.level().getFluidState(pos);
        if (!fluid.is(FluidTags.WATER)
                || result.getLocation().y < pos.getY() + fluid.getHeight(this.level(), pos) - 1.0E-3
                || !this.findHitEntities(start, result.getLocation()).isEmpty()) return;

        this.entityData.set(WATER_SKIPS, this.entityData.get(WATER_SKIPS) - 1);
        reflect(result, 0.85);
        this.doWaterSplashEffect();
    }

    private void reflect(BlockHitResult result, double speedKept) {
        Direction.Axis axis = result.getDirection().getAxis();
        Vec3 movement = this.getDeltaMovement();
        Vec3 reflected = movement.with(axis, -movement.get(axis)).scale(speedKept);
        this.setPos(result.getLocation().add(result.getDirection().getUnitVec3().scale(0.05)));
        this.setDeltaMovement(reflected);
        this.setYRot((float) Math.toDegrees(Mth.atan2(reflected.x, reflected.z)));
        this.setXRot((float) Math.toDegrees(Mth.atan2(reflected.y, reflected.horizontalDistance())));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.needsSync = true;
    }

    @Override
    public boolean dampensVibrations() {
        return this.isSilent() || super.dampensVibrations();
    }

    @Override
    public void gameEvent(Holder<GameEvent> event, @Nullable Entity sourceEntity) {
        if (this.isSilent() && event.is(GameEvent.PROJECTILE_SHOOT.key())) return;
        super.gameEvent(event, sourceEntity);
    }

    public void setBounces(int bounces) {
        this.entityData.set(BOUNCES, bounces);
    }

    public void setWaterSkips(int skips) {
        this.entityData.set(WATER_SKIPS, skips);
    }

    public boolean passesThroughBlocks() {
        return this.entityData.get(PASSES_THROUGH_BLOCKS);
    }

    public void setPassesThroughBlocks(boolean passesThroughBlocks) {
        this.entityData.set(PASSES_THROUGH_BLOCKS, passesThroughBlocks);
    }

    public double getDistanceTravelled() {
        return this.lastPosition == null ? this.distanceTravelled
                : this.distanceTravelled + this.position().distanceTo(this.lastPosition);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        runEffects(new ArrowPartRegistry.HitBlockContext(this, result));
    }

    @Override
    public float getWaterInertia() {
        return this.entityData.get(WATER_INERTIA);
    }

    public void setWaterInertia(float waterInertia) {
        this.entityData.set(WATER_INERTIA, waterInertia);
    }

    @Override
    public double getDefaultGravity() {
        return this.entityData.get(GRAVITY);
    }

    public void setGravity(float gravity) {
        this.entityData.set(GRAVITY, gravity);
    }

    public void setPart(ArrowPartRegistry.Part part, Item item) {
        Holder<ArrowPart> newPart = ArrowPartRegistry.findArrowPartForItem(item, part);
        ArrowParts existing = this.getPickupItemStackOrigin().getOrDefault(ModDataComponents.ARROW_PARTS, ArrowParts.getDefault());
        if (newPart.value().equals(existing.get(part))) return;
        ArrowParts newParts = switch (part) {
            case FIN -> new ArrowParts(newPart, existing.shaft(), existing.head());
            case SHAFT -> new ArrowParts(existing.fin(), newPart, existing.head());
            case HEAD -> new ArrowParts(existing.fin(), existing.shaft(), newPart);
        };
        ItemStack origin = this.getPickupItemStackOrigin();
        if (!origin.has(DataComponents.POTION_CONTENTS) && newParts.equals(ArrowParts.getDefault())) {
            origin = new ItemStack(Items.ARROW);
        } else {
            origin.set(ModDataComponents.ARROW_PARTS, newParts);
        }
        this.setPickupItemStack(origin);
        this.entityData.set(DISPLAY_ITEM, origin.copy());
        setEffects();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        ItemStack displayItem = this.entityData.get(DISPLAY_ITEM);
        if (!displayItem.isEmpty()) {
            output.store("DisplayItem", ItemStack.CODEC, displayItem);
        }
        output.store("WaterInertia", Codec.FLOAT, this.entityData.get(WATER_INERTIA));
        output.store("Gravity", Codec.FLOAT, this.entityData.get(GRAVITY));
        output.store("HasInitialized", Codec.BOOL, this.entityData.get(HAS_INITIALIZED));
        output.putInt("Bounces", this.entityData.get(BOUNCES));
        output.putInt("WaterSkips", this.entityData.get(WATER_SKIPS));
        output.putBoolean("PassesThroughBlocks", passesThroughBlocks());
        output.putDouble("DistanceTravelled", this.distanceTravelled);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("DisplayItem", ItemStack.CODEC).ifPresent(displayItem -> {
            this.entityData.set(DISPLAY_ITEM, displayItem);
            if (this.getPickupItemStackOrigin().is(getDefaultPickupItem().getItem()) && !displayItem.isEmpty()) {
                this.setPickupItemStack(displayItem);
            }
        });

        input.read("WaterInertia", Codec.FLOAT).ifPresent(waterInertia -> {
            this.entityData.set(WATER_INERTIA, waterInertia);
        });

        input.read("Gravity", Codec.FLOAT).ifPresent(value -> {
            this.entityData.set(GRAVITY, value);
        });

        input.read("HasInitialized", Codec.BOOL).ifPresent(value -> {
            this.entityData.set(HAS_INITIALIZED, value);
        });

        setBounces(input.getIntOr("Bounces", 0));
        setWaterSkips(input.getIntOr("WaterSkips", 0));
        setPassesThroughBlocks(input.getBooleanOr("PassesThroughBlocks", false));
        this.distanceTravelled = input.getDoubleOr("DistanceTravelled", 0);

        setEffects();
    }

    public double getBaseDamage() {
        return baseDamage;
    }


    @Override
    public ItemStack getDisplayItemStack() {
        ItemStack synced = this.entityData.get(DISPLAY_ITEM);
        if (!synced.isEmpty()) {
            ItemStack copy = synced.copy();
            copy.remove(DataComponents.POTION_CONTENTS);
            return copy;
        }

        ItemStack stack = this.getPickupItemStackOrigin().copy();
        stack.remove(DataComponents.POTION_CONTENTS);
        return stack;
    }
}
