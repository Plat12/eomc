package net.plat12.essenceofminecraft.entity.entities.raiser;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.entity.entities.raiser.goal.FollowDeathCandidateGoal;
import net.plat12.essenceofminecraft.entity.entities.raiser.goal.HideBehindThrallGoal;
import net.plat12.essenceofminecraft.entity.entities.raiser.goal.ReviveDeathGoal;
import net.plat12.essenceofminecraft.entity.entities.raiser.goal.StaggerGoal;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.Death;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathChangeType;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathQueue;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.HeadOpener;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.particle.particles.options.SplineParticleOption;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.spline.generators.SplineGeneratorType;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class RaiserEntity extends Monster {

    public static final double OPEN_AMOUNT_ON_DEATH_CHANGE = 0.75;

    private static final double DEATH_CAPACITY_PER_DIFFICULTY = 8D / 3D;


    private static final byte THROB_EVENT = 100;
    private static final int THRALL_COLLAPSE_DURATION = 400;
    private static final double CORPSE_PLAYER_RANGE = 10;

    private static final EntityDataAccessor<Integer> DEATH_COUNT =
            SynchedEntityData.defineId(RaiserEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DEATH_CAPACITY =
            SynchedEntityData.defineId(RaiserEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> REVIVING =
            SynchedEntityData.defineId(RaiserEntity.class, EntityDataSerializers.BOOLEAN);

    // client stuff
    private final HeadOpener opener = new HeadOpener();
    private int knownDeathCount;

    private DeathQueue deaths = new DeathQueue(-1);
    private int staggerTicks;

    private @Nullable Mob followedCandidate;

    public RaiserEntity(EntityType<? extends Monster> p_33002_, Level p_33003_) {
        super(p_33002_, p_33003_);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 64)
                .add(Attributes.MOVEMENT_SPEED, 0.23F)
                .add(Attributes.ATTACK_DAMAGE, 0.0F);
    }

    public static boolean isDeathCandidate(LivingEntity entity) {
        return !(entity instanceof RaiserEntity) && !entity.isEyeInFluid(FluidTags.WATER)
                && entity instanceof Enemy
                && !entity.is(ModTags.Entities.CANNOT_BE_REVIVED);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new StaggerGoal(this));

        this.goalSelector.addGoal(1, new ReviveDeathGoal(this, 1.1));

        this.goalSelector.addGoal(2, new RestrictSunGoal(this));

        this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.4));
        this.goalSelector.addGoal(3, new HideBehindThrallGoal(this, 1.3));

        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 10.0F, 1.2, 1.5));

        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, IronGolem.class, 12.0F, 1.1, 1.4));

        this.goalSelector.addGoal(5, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(5, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0, 1.2));


        this.goalSelector.addGoal(6, new FollowDeathCandidateGoal(this, 1.0, 4.0F, 48f));

        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));

        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        SoundHelper.sound(ModSounds.RAISER_STEP).withVolume(0.15f).withPitch(0.7f, 1.2f).playFrom(this);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isSunBurnTick()) {
            this.igniteForSeconds(8.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            tickHeadOpener();
            return;
        }
        if (this.staggerTicks > 0) {
            this.staggerTicks--;
        }
        validateDeaths();
        addDeathParticles();
        tickThrob();
    }

    private void tickThrob() {
        if (getDeathCount() == 0) return;
        int interval = this.tickCount % 30;
        if (interval == 20) {
            this.level().broadcastEntityEvent(this, THROB_EVENT);
        } else if (interval == 0) {
            SoundHelper.sound(ModSounds.RAISER_THROB).withVolume(0.5f).withPitch(this.getVoicePitch())
                    .playFrom(this);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == THROB_EVENT) {
            this.openHead(0.35);
        } else {
            super.handleEntityEvent(id);
        }
    }

    private void addDeathParticles() {
        if (tickCount % 3 != 0) return;
        getDeaths().forEach(d -> {
            this.undeadPuff(d.location().add(
                    doubleInRange(-0.5, 0.5, random),
                    doubleInRange(0.5, 2, random),
                    doubleInRange(-0.5, 0.5, random)));
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DEATH_COUNT, 0);
        builder.define(DEATH_CAPACITY, -1);
        builder.define(REVIVING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (!this.level().isClientSide()) return;
        if (DEATH_COUNT.equals(accessor)) {
            int count = getDeathCount();
            if (count != this.knownDeathCount) {
                openHead(count > this.knownDeathCount ? OPEN_AMOUNT_ON_DEATH_CHANGE : -OPEN_AMOUNT_ON_DEATH_CHANGE);
                this.knownDeathCount = count;
            }
        } else if (REVIVING.equals(accessor)) {
            if (!isReviving()) {
                this.opener.close(OPEN_AMOUNT_ON_DEATH_CHANGE);
            }
        }
    }

    public boolean isReviving() {
        return this.entityData.get(REVIVING);
    }

    public void setReviving(boolean reviving) {
        this.entityData.set(REVIVING, reviving);
    }

    public boolean isStaggered() {
        return this.staggerTicks > 0;
    }

    @Override
    public void onDamageTaken(DamageContainer container) {
        super.onDamageTaken(container);
        if (!isReviving() || !this.isAlive() || container.getInflictedDamage() < 4) return;
        this.staggerTicks = 40;
        setReviving(false);
        undeadPuff(getBrainTop(), 0.15, 20);
        SoundHelper.sound(ModSounds.RAISER_REMOVE_DEATH.get()).playVoice(this);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.dead || !(this.level() instanceof ServerLevel level)) return;
        setReviving(false);
        DeathQueue heldDeaths = getDeaths();
        setDeaths(new DeathQueue(heldDeaths.capacity()));
        heldDeaths.forEach(death -> {
            undeadSpline(death.location().add(0, 1.5, 0), getBrainTop());
            death.dropLoot(level, this.position(), source);
        });
        getThralls(64).forEach(this::collapseThrall);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason == RemovalReason.DISCARDED && !this.level().isClientSide()) {
            DeathQueue heldDeaths = getDeaths();
            setDeaths(new DeathQueue(heldDeaths.capacity()));
            heldDeaths.forEach(this::dropForgottenLoot);
        }
        super.remove(reason);
    }

    private void collapseThrall(Mob thrall) {
        Owner.remove(thrall);
        thrall.setHealth(Math.max(1, thrall.getHealth() - thrall.getMaxHealth() / 2));
        thrall.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, THRALL_COLLAPSE_DURATION, 1));
        thrall.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, THRALL_COLLAPSE_DURATION, 1));
        undeadPuff(thrall.position().add(0, thrall.getBbHeight() / 2, 0), 0.1, 12);
    }

    public List<Mob> getThralls(double range) {
        return this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(range),
                mob -> mob.isAlive() && isThrall(mob));
    }

    public int getDeathCount() {
        return this.entityData.get(DEATH_COUNT);
    }


    public void addDeath(LivingEntity corpse) {
        if (Death.isTooFarFrom(corpse.position(), this)) return;
        Death death = Death.of(corpse);
        DeathQueue deaths = getDeaths();
        deaths.getNextToBeSwapped().ifPresent(this::dropForgottenLoot);
        deathChangeVfx(deaths.add(death), death);
        setDeaths(deaths);

    }

    public void validateDeaths() {
        DeathQueue deaths = getDeaths();
        List<Death> removed = deaths.removeTooFarFrom(this);
        if (removed.isEmpty()) return;
        removed.forEach(this::dropForgottenLoot);
        deathChangeVfx(DeathChangeType.REMOVED, null);
        setDeaths(deaths);
    }

    private void dropForgottenLoot(Death death) {
        if (this.level() instanceof ServerLevel level) {
            death.dropLoot(level, death.location(), level.damageSources().generic());
        }
    }

    private void deathChangeVfx(DeathChangeType type, @Nullable Death death) {
        Vec3 brainPos = getBrainTop();
        undeadPuff(brainPos);
        if (death != null && type != DeathChangeType.REVIVED && type != DeathChangeType.REMOVED) {
            undeadSpline(death.location().add(0, 1.5, 0), brainPos);
        }
        SoundEvent deathSound = null;
        SoundEvent raiserSound = null;
        switch (type) {
            case ADDED, SWAPPED -> {
                raiserSound = ModSounds.RAISER_ADD_DEATH.get();
                deathSound = ModSounds.RAISER_ADD_DEATH.get();
            }
            case REMOVED -> raiserSound = ModSounds.RAISER_REMOVE_DEATH.get();

            case REVIVED -> {
                raiserSound = ModSounds.RAISER_REMOVE_DEATH.get();
                deathSound = ModSounds.RAISER_REVIVE.get();
            }
        }

        SoundHelper.sound(raiserSound).playVoice(this);

        if (deathSound != null && death != null) {
            SoundHelper.sound(deathSound).at(BlockPos.containing(death.location())).withSource(SoundSource.HOSTILE)
                    .withVolume(1.0f + toInt(type == DeathChangeType.REVIVED)).withPitch(0.7f, 1.2f)
                    .play(this.level(), this.random);
        }


    }

    public Vec3 getBrainTop() {
        return this.position().add(0, 34 / 16D, 0);
    }

    public Optional<Death> chooseNextDeath() {
        return getDeaths().getLowestBy(this::getRevivalCost);
    }

    private double getRevivalCost(Death death) {
        Vec3 location = death.location();
        double cost = Math.sqrt(death.distanceToSqr(this)) - death.getStrength(this.level()) * 0.25;
        Player player = this.level().getNearestPlayer(location.x, location.y, location.z, CORPSE_PLAYER_RANGE, true);
        if (player != null) {
            cost += (CORPSE_PLAYER_RANGE - Math.sqrt(player.distanceToSqr(location))) * 2;
        }
        return cost;
    }

    public void openHead(double amount) {
        double result = opener.getOpenness() + amount;
        boolean shouldNegate = (amount > 0 && result >= 1) || (amount < 0 && result <= 0);
        opener.open(shouldNegate ? -amount : amount);
    }


    private void tickHeadOpener() {
        opener.tick();
        int capacity = this.entityData.get(DEATH_CAPACITY);
        double deathFillRatio = capacity > 0 ? (double) getDeathCount() / capacity : 0;
        if (deathFillRatio != opener.getRestingOpenness()) {
            opener.setRestingOpenness(deathFillRatio);
        }
    }

    public void revive(Death death) {
        DeathQueue deaths = getDeaths().copy();
        deaths.revive(death, level(), this).ifPresent(_ -> {
            this.deathChangeVfx(DeathChangeType.REVIVED, death);
            if (level() instanceof ServerLevel serverLevel) {
                ModAdvancements.grantCriteriaInSight(death.location().add(0, 0.5, 0), serverLevel, 32, "see_raiser_revive");
            }
        });
        setDeaths(deaths);

    }

    public double getHeadOpenness(double partialTick) {
        return opener.getOpenness(partialTick);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    public DeathQueue getDeaths() {
        return this.deaths;
    }

    public void setDeaths(DeathQueue deaths) {
        this.deaths = deaths;
        this.entityData.set(DEATH_COUNT, deaths.size());
        this.entityData.set(DEATH_CAPACITY, deaths.capacity());
    }

    public void undeadSpline(Vec3 start, Vec3 end, double speed, int count, int spacing) {
        if (!(this.level() instanceof ServerLevel level)) return;
        new SplineParticleOption(end, speed, SplineGeneratorType.ARC, ModParticles.UNDEAD_SPLINE.get(), count, spacing)
                .send(level, start);
    }


    public void undeadSpline(Vec3 start, Vec3 end) {
        undeadSpline(start, end,
                doubleInRange(PLAYER_RUNNING_SPEED, PLAYER_RUNNING_SPEED * 1.3, random) / 20,
                random.nextIntBetweenInclusive(7, 13),
                random.nextIntBetweenInclusive(1, 2));
    }

    public void undeadPuff(Vec3 location, double speed, int count) {
        if (!(this.level() instanceof ServerLevel level)) return;
        level.sendParticles(ModParticles.UNDEAD.get(), location.x, location.y, location.z, count, 0, 0, 0, speed);
    }

    public void undeadPuff(Vec3 location) {
        undeadPuff(location, doubleInRange(0.04, 0.06, random), random.nextIntBetweenInclusive(3, 5));
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!(this.level() instanceof ServerLevelAccessor serverLevelAccessor) || getDeaths().capacity() > 0) return;
        DifficultyInstance difficulty = serverLevelAccessor.getCurrentDifficultyAt(this.blockPosition());
        int capacity = (int) Math.max(1, Math.ceil(
                difficulty.getEffectiveDifficulty() * DEATH_CAPACITY_PER_DIFFICULTY));
        if (this.random.nextDouble() < difficulty.getSpecialMultiplier()) {
            capacity++;
        }
        setDeaths(new DeathQueue(capacity));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput p_421640_) {
        super.addAdditionalSaveData(p_421640_);
        p_421640_.store("deaths", DeathQueue.CODEC, getDeaths());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput p_422339_) {
        super.readAdditionalSaveData(p_422339_);
        p_422339_.read("deaths", DeathQueue.CODEC).ifPresent(this::setDeaths);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.RAISER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.RAISER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RAISER_DEATH.get();
    }

    public void forget(Death targetDeath) {
        DeathQueue deaths = getDeaths().copy();
        if (deaths.remove(targetDeath)) {
            deathChangeVfx(DeathChangeType.REMOVED, targetDeath);
            dropForgottenLoot(targetDeath);
        }
        setDeaths(deaths);
    }

    public @Nullable Mob getFollowedCandidate() {
        return this.followedCandidate;
    }

    public void setFollowedCandidate(@Nullable Mob candidate) {
        this.followedCandidate = candidate;
    }

    public boolean isThrall(LivingEntity entity) {
        return Owner.isOwnedBy(entity, this);
    }
}
