package net.plat12.essenceofminecraft.item;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Function;
import java.util.function.UnaryOperator;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;


public class ModRarities {
    private static int rarityIndex = 3;
    public static final EnumProxy<Rarity> LEGENDARY = createRarity("legendary", 0xFA8925);
    public static final EnumProxy<Rarity> MYTHIC = createRarity("mythic", 0xFE2492);
    public static final EnumProxy<Rarity> UNOBTAINABLE = createRarity("unobtainable", 0xFF4A43);


    public static Rarity getRarity(ItemStack stack) {
        Rarity base = stack.getOrDefault(DataComponents.RARITY, Rarity.COMMON);
        return !EnchantmentHelper.hasAnyEnchantments(stack) || base == MYTHIC.getValue()
                || base == UNOBTAINABLE.getValue() ? base
                : Rarity.values()[Math.max(base.ordinal() + 1, 2)];
    }

    private static EnumProxy<Rarity> createRarity(String name, UnaryOperator<Style> modifier) {
        return new EnumProxy<>(Rarity.class, ++rarityIndex, MOD_ID + ":" + name, modifier);
    }

    private static EnumProxy<Rarity> createRarity(String name, int color) {
        return createRarity(name, s -> s.withColor(color));
    }

    public record RarityContainer(Either<Rarity, EnumProxy<Rarity>> value) {

        public static RarityContainer of(Rarity rarity) {
            return new RarityContainer(Either.left(rarity));
        }

        public static RarityContainer of(EnumProxy<Rarity> rarity) {
            return new RarityContainer(Either.right(rarity));
        }

        public Rarity get() {
            return value.map(Function.identity(), EnumProxy::getValue);
        }
    }
}
