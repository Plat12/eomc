package net.plat12.essenceofminecraft.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModTrimMaterials {
    public static final ResourceKey<TrimMaterial> VOID_GLASS = createKey("void_glass");
    public static final ResourceKey<TrimMaterial> MYSTIC_ESSENCE = createKey("mystic_essence");
    public static final ResourceKey<TrimMaterial> RAISER_CORTEX = createKey("raiser_cortex");
    public static final ResourceKey<TrimMaterial> SMOKY_IRON = createKey("smoky_iron");
    public static final ResourceKey<TrimMaterial> SNAIL_SHELL = createKey("snail_shell");

    public static void bootstrap(BootstrapContext<TrimMaterial> context) {
        register(context, VOID_GLASS, 0x96D0A4);
        register(context, MYSTIC_ESSENCE, 0x7799D1);
        register(context, RAISER_CORTEX, 0xD587A8);
        register(context, SMOKY_IRON, 0x9F7391);
        register(context, SNAIL_SHELL, 0x8A5F42);
    }

    private static void register(BootstrapContext<TrimMaterial> context, ResourceKey<TrimMaterial> key, int textColor) {
        context.register(key, new TrimMaterial(
                modIdentifier("trim/eomc_" + key.identifier().getPath()),
                Component.translatable(Util.makeDescriptionId("trim_material", key.identifier())).withColor(textColor)));
    }

    private static ResourceKey<TrimMaterial> createKey(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, modIdentifier(name));
    }
}
