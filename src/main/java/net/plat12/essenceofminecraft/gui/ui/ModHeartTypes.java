package net.plat12.essenceofminecraft.gui.ui;

import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.plat12.essenceofminecraft.effect.ModEffects;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModHeartTypes {
    public static final Map<EnumProxy<Hud.HeartType>, Predicate<Player>> HEART_TYPE_CONDITIONS = new HashMap<>();
    public static final EnumProxy<Hud.HeartType> UNDEAD = createHeartType("undead", p -> p.hasEffect(ModEffects.UNDEAD));


    private static EnumProxy<Hud.HeartType> createHeartType(String name, Predicate<Player> condition) {
        Identifier base = modIdentifier("hud/heart/" + name + "_");
        Identifier full = base.withSuffix("full");
        Identifier half = base.withSuffix("half");
        Identifier hardcoreFull = base.withSuffix("hardcore_full");
        Identifier hardcoreHalf = base.withSuffix("hardcore_half");

        EnumProxy<Hud.HeartType> result = new EnumProxy<>(
                Hud.HeartType.class,
                full, full, half, half,
                hardcoreFull, hardcoreFull, hardcoreHalf, hardcoreHalf
        );
        HEART_TYPE_CONDITIONS.put(result, condition);
        return result;
    }

}
