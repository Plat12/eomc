package net.plat12.essenceofminecraft.entity.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.VoidGlassOreBlock;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class EndLightningBoltEntity extends Entity {
    public static final int GLASS_RADIUS = 8;
    public static final int GLASS_RADIUS_FOCUSED = GLASS_RADIUS / 2;

    public static final float DAMAGE_RADIUS = 3.0F;
    private static final float[] REACH_STEPS = {0.3f, 0.45f, 0.8f, 1.0f};
    private static final int REACH_TICKS = REACH_STEPS.length - 1;
    private static final int VOID_ORIGIN_ANGLES = 16;
    public long seed;
    private int life = 2;
    private int flashes;
    private @Nullable Vec3 voidOrigin;

    public EndLightningBoltEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.seed = this.random.nextLong();
        this.flashes = this.random.nextInt(7) + 7;
    }


    public float getReach() {
        return REACH_STEPS[Math.min(this.tickCount, REACH_TICKS)];
    }

    public Vec3 getVoidOrigin() {
        if (this.voidOrigin == null) {
            this.voidOrigin = findVoidOrigin();
        }
        return this.voidOrigin;
    }

    private Vec3 findVoidOrigin() {
        RandomSource originRandom = RandomSource.create(this.getUUID().getLeastSignificantBits());
        double startAngle = originRandom.nextDouble() * Mth.TWO_PI;
        double originY = this.level().getMinY() - 96;
        Vec3 origin = this.position();
        for (int distance : new int[]{64, 80, 96, 112, 144}) {
            for (int i = 0; i < VOID_ORIGIN_ANGLES; i++) {
                double angle = startAngle + Mth.TWO_PI * i / VOID_ORIGIN_ANGLES;
                origin = new Vec3(
                        this.getX() + Math.cos(angle) * distance, originY, this.getZ() + Math.sin(angle) * distance);
                if (isVoidColumn(angle, distance) && isVoidColumn(angle, distance - 8)) {
                    return origin;
                }
            }
        }
        return origin;
    }

    private boolean isVoidColumn(double angle, int distance) {
        return this.level().getHeight(Heightmap.Types.WORLD_SURFACE,
                Mth.floor(this.getX() + Math.cos(angle) * distance),
                Mth.floor(this.getZ() + Math.sin(angle) * distance)) <= this.level().getMinY();
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.WEATHER;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount < REACH_TICKS) {
            this.seed = this.random.nextLong();
            return;
        }

        if (this.life == 2) {
            if (this.level().isClientSide()) {
                SoundHelper.sound(ModSounds.END_LIGHTNING_THUNDER).at(this.position()).withSource(SoundSource.WEATHER)
                        .withVolume(10000.0f).withPitch(0.8f, 1.5f).play(this.level(), this.random);
                SoundHelper.sound(ModSounds.END_LIGHTNING_IMPACT).at(this.position()).withSource(SoundSource.WEATHER)
                        .withVolume(4.0f).withPitch(0.8f, 1.5f).play(this.level(), this.random);
            } else {
                tryConvertEndStone();
                this.gameEvent(GameEvent.LIGHTNING_STRIKE);
            }
        }

        --this.life;

        if (this.life < 0) {
            if (this.flashes == 0) {
                this.discard();
            } else if (this.life < -this.random.nextInt(10)) {
                --this.flashes;
                this.life = 1;
                this.seed = this.random.nextLong();
            }
        }

        if (this.life >= 0) {
            if (this.level().isClientSide()) {
                this.level().setSkyFlashTime(4);
            } else {
                List<Entity> entities = this.level().getEntities(
                        this,
                        new AABB(
                                this.getX() - DAMAGE_RADIUS, this.getY() - DAMAGE_RADIUS, this.getZ() - DAMAGE_RADIUS,
                                this.getX() + DAMAGE_RADIUS,
                                this.getY() + 6.0 + DAMAGE_RADIUS, this.getZ() + DAMAGE_RADIUS
                        ),
                        entity -> entity.isAlive() && !(entity instanceof ItemEntity item
                                && item.getItem().is(ModItems.VOID_GLASS_SHARD))
                );

                for (Entity entity : entities) {
                    entity.hurt(level().damageSources().lightningBolt(), 10);
                }

            }
        }
    }

    private void tryConvertEndStone() {
        Level level = level();
        if (level.isClientSide()) return;
        BlockPos strikePos = blockPosition().below();
        boolean focused = false;
        BlockState strikeState = level.getBlockState(strikePos);
        if (strikeState.getBlock() instanceof LightningRodBlock rod) {
            focused = true;
            rod.onLightningStrike(strikeState, level, strikePos);
            strikePos = strikePos.relative(strikeState.getValue(BlockStateProperties.FACING).getOpposite());
        }
        RandomSource random = getRandom();
        int radius = focused ? GLASS_RADIUS_FOCUSED : GLASS_RADIUS;
        int maxOres = focused ? ModConfig.Progression.End.Storms.MAX_ORES_FOCUSED.getAsInt()
                : ModConfig.Progression.End.Storms.MAX_ORES.getAsInt();
        int oreCount = random.nextIntBetweenInclusive(1, maxOres);

        List<BlockPos> candidates = new ArrayList<>();
        ModUtils.processCube(strikePos, radius, pos -> {
            if (level.getBlockState(pos).is(Blocks.END_STONE) && level.canSeeSky(pos.above())
                    && !level.isEmptyBlock(pos.below())) {
                candidates.add(pos);
            }
        });
        Collections.shuffle(candidates, new Random(random.nextLong()));
        int toConvert = Math.min(oreCount, candidates.size());
        BlockState oreState = ModBlocks.VOID_GLASS_ORE.get().defaultBlockState().setValue(VoidGlassOreBlock.UNSTABLE, true);
        long tickCount = level.getGameTime();
        for (int i = 0; i < toConvert; i++) {
            BlockPos target = candidates.get(i);
            level.removeBlock(target, false);
            FallingBlockEntity ore = FallingBlockEntity.fall(level, target, oreState);
            ore.setNoGravity(true);
            double speed = ModUtils.doubleInRange(0.1, 0.3, random);
            long fallTick = tickCount + random.nextIntBetweenInclusive(40, 60);
            ore.push(0, speed, 0);
            ore.setData(ModDataAttachments.EVENT_TIMESTAMP, fallTick);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double size = 64.0 * getViewScale();
        return distance < size * size;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float v) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
    }
}