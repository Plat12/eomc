package net.plat12.essenceofminecraft.entity.entities.raiser.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.mixin.entity.LivingEntityInvoker;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

import static net.plat12.essenceofminecraft.util.ModUtils.makePoofParticles;

// store the exact location of death separately just to be safe.
public record Death(Vec3 location, CompoundTag corpseData) {

    public static final Codec<Death> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Vec3.CODEC.fieldOf("location").forGetter(Death::location),
            CompoundTag.CODEC.fieldOf("corpseData").forGetter(Death::corpseData)
    ).apply(builder, Death::new));

    public static final StreamCodec<ByteBuf, Death> STREAM_CODEC = StreamCodec.composite(
            Vec3.STREAM_CODEC,
            Death::location,
            ByteBufCodecs.COMPOUND_TAG,
            Death::corpseData,
            Death::new
    );


    public static Death of(LivingEntity corpse) {
        if (corpse instanceof Avatar) throw new IllegalArgumentException();
        corpse.setData(ModDataAttachments.NO_DROP_LOOT, true);
        ModUtils.reset(corpse, false);
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, corpse.level().registryAccess());
        corpse.saveWithoutId(output.child("corpse"));
        output.store("type", EntityType.CODEC, corpse.getType());
        return new Death(corpse.position(), output.buildResult());
    }

    private static double getStrengthFromAttributes(AttributeSupplier attributes) {
        double damage = attributes.hasAttribute(Attributes.ATTACK_DAMAGE)
                ? attributes.getBaseValue(Attributes.ATTACK_DAMAGE) : 0;
        return attributes.getBaseValue(Attributes.MAX_HEALTH) + damage * 3;
    }

    public static boolean isTooFarFrom(Vec3 location, LivingEntity entity) {
        double followRange = Math.max(entity.getAttributeValue(Attributes.FOLLOW_RANGE), 32);
        return entity.distanceToSqr(location) > (followRange * followRange);
    }

    private Optional<LivingEntity> createCorpse(Level level) {
        ValueInput input = getValueInput(level);
        return input.read("type", EntityType.CODEC)
                .map(type -> type.create(level, EntitySpawnReason.LOAD))
                .filter(LivingEntity.class::isInstance)
                .map(LivingEntity.class::cast)
                .map(corpse -> {
                    corpse.load(input.childOrEmpty("corpse"));
                    return corpse;
                });
    }

    public void dropLoot(ServerLevel level, Vec3 position, DamageSource source) {
        createCorpse(level).ifPresent(corpse -> {
            corpse.setData(ModDataAttachments.NO_DROP_LOOT, false);
            corpse.snapTo(position);
            corpse.skipDropExperience();
            ((LivingEntityInvoker) corpse).essenceofminecraft$dropAllDeathLoot(level, source);
        });
    }

    @SuppressWarnings("unchecked")
    public double getStrength(Level level) {
        return getValueInput(level).read("type", EntityType.CODEC)
                .filter(DefaultAttributes::hasSupplier)
                .map(type -> DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type))
                .map(Death::getStrengthFromAttributes)
                .orElse(0.0);
    }

    private @NonNull ValueInput getValueInput(Level level) {
        return TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), corpseData);
    }

    public Optional<LivingEntity> revive(Level level, LivingEntity reviver) {
        return revive(location, level, reviver);
    }


    public double distanceToSqr(Entity entity) {
        return entity.distanceToSqr(location);
    }

    public Optional<LivingEntity> revive(Vec3 location, Level level, LivingEntity reviver) {
        LivingEntity entity = createCorpse(level).orElse(null);
        if (entity == null) return Optional.empty();

        entity.setHealth(entity.getMaxHealth());
        entity.snapTo(location);
        level.addFreshEntity(entity);
        makePoofParticles(entity);
        entity.addEffect(new MobEffectInstance(ModEffects.UNDEAD, -1, 0));
        if (entity instanceof Mob mob) {
            Owner.set(mob, reviver, 6000);
        }
        entity.setData(ModDataAttachments.NO_DROP_LOOT, false);
        return Optional.of(entity);
    }

    public boolean isTooFarFrom(LivingEntity entity) {
        return isTooFarFrom(location, entity);
    }

    public Component name(Level level) {
        ValueInput input = getValueInput(level);
        return input.childOrEmpty("corpse")
                .read("CustomName", ComponentSerialization.CODEC)
                .orElse(input.read("type", EntityType.CODEC)
                        .map(EntityType::getDescription)
                        .orElse(Component.empty()));
    }

    public <T> Optional<T> getEntityData(String key, Codec<T> codec, Level level) {
        return TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), corpseData)
                .childOrEmpty("corpse")
                .read(key, codec);
    }

    public Death copy() {
        return new Death(new Vec3(location.x, location.y, location.z), this.corpseData.copy());
    }
}
