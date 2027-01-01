package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.plat12.essenceofminecraft.effect.ModEffects;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class ModMobEffectTagProvider extends TagsProvider<MobEffect> {
    public ModMobEffectTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.MOB_EFFECT, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagAppender<MobEffect> tag = tag(ModTags.MobEffects.UNAFFECTED_BY_AMPLIFIER);
        Stream.of(
                MobEffects.NIGHT_VISION, MobEffects.FIRE_RESISTANCE, MobEffects.WATER_BREATHING, MobEffects.INVISIBILITY,
                MobEffects.GLOWING, MobEffects.BLINDNESS, MobEffects.DARKNESS, MobEffects.NAUSEA, MobEffects.SLOW_FALLING,
                MobEffects.WIND_CHARGED, MobEffects.INFESTED, MobEffects.WEAVING, MobEffects.OOZING,
                ModEffects.INEBRIATED, ModEffects.UNDEAD, ModEffects.PURITY, ModEffects.CORRUPTION
        ).map(Holder::key).forEach(tag::add);
    }
}
