package net.plat12.essenceofminecraft.item.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;

import java.util.ArrayList;
import java.util.List;

import static net.plat12.essenceofminecraft.util.ModUtils.doubleWithVariance;
import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

public class OreNoduleItem extends Item {
    public static final int MAX_COUNT = 4;
    public static final double COUNT_INCREASE_CHANCE = 0.25;
    public static final int PARTICLE_COUNT_BASE = 8;
    public static final double PARTICLE_COUNT_VARIANCE = 0.5;
    public static final double PARTICLE_SPEED_BASE = 0.3;
    public static final double PARTICLE_SPEED_VARIANCE = 0.65;
    public static final double PARTICLE_SPREAD_BASE = 0.1;
    public static final double PARTICLE_SPREAD_VARIANCE = 0.25;
    public static final float MIN_PITCH = 1.0f;
    public static final float MAX_PITCH = 1.4f;
    public static final float SUCCESS_PITCH_MULTIPLIER = 1.5f;
    public static final double STREAK_MULTIPLIER_PER_UPGRADE = 0.15;
    public static final int CRACKS_PER_NODULE = 7;

    public OreNoduleItem(Properties properties) {
        super(properties.component(ModDataComponents.ORE_NODULE_STATE, State.initial()));
    }

    private static void playSfx(int cracks, Tier tier, boolean successful, Player player, ServerLevel level, RandomSource random) {
        double progress = (double) cracks / (CRACKS_PER_NODULE + 1);
        float pitch = (float) doubleWithVariance(
                (Mth.lerp(progress, MIN_PITCH, MAX_PITCH)
                        * (successful ? SUCCESS_PITCH_MULTIPLIER : 1.0f)), 0.25, random);
        float volume = (float) Mth.lerp(progress, 1.5, 2);
        SoundEvent crackSound =
                cracks <= 2
                        ? ModSounds.ORE_NODULE_CRACK_WEAK.get() :
                        cracks <= 5
                                ? ModSounds.ORE_NODULE_CRACK_NORMAL.get()
                                : ModSounds.ORE_NODULE_CRACK_INTENSE.get();


        if (successful) {
            SoundHelper.sound(tier.sound()).boundTo(player).withSource(SoundSource.PLAYERS).withVolume(volume)
                    .withPitch(pitch).play(level);
            volume *= 0.25f;
        }

        SoundHelper.sound(crackSound).boundTo(player).withSource(SoundSource.PLAYERS).withVolume(volume)
                .withPitch(pitch).play(level);
    }

    private static void spewParticles(LivingEntity entity, Level level, ParticleOptions particle, RandomSource random) {
        Vec3 direction = entity.getLookAngle().normalize();
        Vec3 origin = entity.getEyePosition()
                .add(direction.scale(0.06))
                .add(0, -2 / 16D, 0);
        double x = origin.x;
        double y = origin.y;
        double z = origin.z;
        double dirX = direction.x;
        double dirY = direction.y;
        double dirZ = direction.z;
        int count = intRound(doubleWithVariance(PARTICLE_COUNT_BASE, PARTICLE_COUNT_VARIANCE, random));
        for (int i = 0; i < count; i++) {
            double speed = doubleWithVariance(PARTICLE_SPEED_BASE, PARTICLE_SPEED_VARIANCE, random);
            double spread = doubleWithVariance(PARTICLE_SPREAD_BASE, PARTICLE_SPREAD_VARIANCE, random);
            ModUtils.addParticle(level, particle, x, y, z,
                    dirX * speed + (random.nextDouble() - 0.5) * spread,
                    dirY * speed + (random.nextDouble() - 0.5) * spread,
                    dirZ * speed + (random.nextDouble() - 0.5) * spread
            );
        }

    }


    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.swing(hand, player.getItemInHand(hand).getInteractAnimation(), false);
        if (level instanceof ServerLevel serverLevel) {
            ItemStack heldStack = player.getItemInHand(hand);

            if (player.isShiftKeyDown() || heldStack.getCount() == 1) {
                crack(player, serverLevel, hand, heldStack, level.getRandom());
            } else {
                crackSingle(player, serverLevel, hand, heldStack, level.getRandom());
            }
        }
        return InteractionResult.CONSUME;
    }

    private void crackSingle(Player player, ServerLevel level, InteractionHand hand, ItemStack stack, RandomSource random) {
        ItemStack singleNodule = stack.copyWithCount(1);

        State state = singleNodule.get(ModDataComponents.ORE_NODULE_STATE);
        boolean willOpen = state != null && state.cracks >= CRACKS_PER_NODULE;

        ItemStack remaining = stack.copyWithCount(stack.getCount() - 1);

        crack(player, level, hand, singleNodule, random);

        if (!willOpen && !singleNodule.isEmpty()) {
            if (!player.addItem(singleNodule)) {
                player.drop(singleNodule, false, Prediction.SERVER_ONLY);
            }
        }

        if (!remaining.isEmpty()) {
            player.setItemInHand(hand, remaining);
        } else if (!willOpen) {
            player.setItemInHand(hand, ItemStack.EMPTY);
        }
    }

    public void crack(Player player, ServerLevel level, InteractionHand hand, ItemStack stack, RandomSource random) {
        State state = stack.get(ModDataComponents.ORE_NODULE_STATE);
        if (state == null) return;

        boolean isOpeningCrack = state.cracks >= CRACKS_PER_NODULE;

        if (isOpeningCrack) {
            State newState = new State(state.cracks + 1, state.tier, state.streak);
            ParticleOptions particle = newState.tier.particle();
            spewParticles(player, level, particle, random);
            playSfx(newState.cracks, newState.tier, false, player, level, random);
            open(player, level, hand, stack, newState.tier, random);
            return;
        }

        State newState = state.crack(random);
        boolean successful = newState.streak > state.streak;
        Tier newTier = newState.tier;

        ParticleOptions particle = successful ? newTier.particle() : new ItemParticleOption(ParticleTypes.ITEM, Items.COBBLESTONE);
        spewParticles(player, level, particle, random);
        playSfx(newState.cracks, newTier, successful, player, level, random);
        stack.set(ModDataComponents.ORE_NODULE_STATE, newState);
    }

    private void open(Player player, Level level, InteractionHand hand, ItemStack stack, Tier tier, RandomSource random) {
        List<ItemStack> rewards = new ArrayList<>();
        Item item = tier.item;
        for (int i = 0; i < stack.getCount(); i++) {
            int count = 1;
            for (int j = 0; j < MAX_COUNT - 1; j++) {
                if (random.nextDouble() < COUNT_INCREASE_CHANCE) {
                    count++;
                }
            }
            rewards.add(new ItemStack(item, count));
        }
        ModUtils.compress(rewards).forEach(s -> player.drop(s, true, Prediction.SERVER_ONLY));
        player.setItemInHand(hand, ItemStack.EMPTY);
        if (tier == Tier.DIAMOND && player instanceof ServerPlayer serverPlayer) {
            ModAdvancements.grantCriterion(serverPlayer, "crack_diamond_nodule");
        }
        SoundHelper.sound(ModSounds.ORE_NODULE_OPEN).boundTo(player).withSource(SoundSource.PLAYERS)
                .withPitch((float) doubleWithVariance(MAX_PITCH, 0.25, random)).play(level);
    }

    public enum Tier implements AutoStringRepresentable {
        COAL(Items.COAL, 0.20),
        COPPER(Items.RAW_COPPER, 0.25),
        IRON(Items.RAW_IRON, 0.30),
        LAPIS(Items.LAPIS_LAZULI, 0.35),
        REDSTONE(Items.REDSTONE, 0.40),
        GOLD(Items.RAW_GOLD, 0.45),
        EMERALD(Items.EMERALD, 0.50),
        DIAMOND(Items.DIAMOND, 0.0);


        private final Item item;
        private final double baseUpgradeChance;

        Tier(Item item, double baseUpgradeChance) {
            this.item = item;
            this.baseUpgradeChance = baseUpgradeChance;
        }

        public Item item() {
            return item;
        }

        public ParticleOptions particle() {
            return new ItemParticleOption(ParticleTypes.ITEM, item);
        }

        public Tier next() {
            return this == DIAMOND ? null : values()[this.ordinal() + 1];
        }


        public double getUpgradeChance(int streak) {
            return Math.clamp(baseUpgradeChance * (1.0 + (streak * STREAK_MULTIPLIER_PER_UPGRADE)), 0, 1);
        }


        public Tier tryUpgrade(RandomSource random, int streak) {
            Tier nextTier = next();
            if (nextTier != null && random.nextDouble() < getUpgradeChance(streak)) {
                return nextTier;
            }
            return this;
        }

        public SoundEvent sound() {
            int ord = this.ordinal();
            return ord <= 2 ?
                    ModSounds.ORE_NODULE_UPGRADE_WEAK.get() :
                    ord <= 4 ?
                            ModSounds.ORE_NODULE_UPGRADE_NORMAL.get() :
                            ModSounds.ORE_NODULE_UPGRADE_INTENSE.get();
        }

    }

    public record State(int cracks, Tier tier, int streak) {
        public static final Codec<State> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Codec.INT.fieldOf("cracks").forGetter(State::cracks),
                StringRepresentable.fromEnum(Tier::values).fieldOf("tier").forGetter(State::tier),
                Codec.INT.fieldOf("streak").forGetter(State::streak)
        ).apply(builder, State::new));

        public static State initial() {
            return new State(0, Tier.COAL, 0);
        }

        public State crack(RandomSource random) {
            int newCracks = cracks + 1;

            Tier nextTier = tier.tryUpgrade(random, streak);

            if (nextTier != tier) {
                return new State(newCracks, nextTier, streak + 1);
            } else {
                return new State(newCracks, tier, streak);
            }
        }


        public int tierIndex() {
            return tier.ordinal();
        }

    }
}