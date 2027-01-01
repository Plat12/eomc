package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMapProvider;
import net.plat12.essenceofminecraft.data.gen.recipe.VanillaRecipeOverrides;
import net.plat12.essenceofminecraft.data.gen.tag.*;


@EventBusSubscriber(modid = EssenceOfMinecraft.MOD_ID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        ModDatapackProvider.addEntries(event.gatherFor(EssenceOfMinecraft.MOD_ID, "minecraft"));
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(ModModelProvider::new);
        event.addProvider(o -> new ModTileTextureProvider(o, event.getResourceManager(PackType.CLIENT_RESOURCES)));
        event.addProvider(ModEquipmentAssetProvider::new);
        event.addProvider(ModParticleDescriptionProvider::new);
        event.addProvider(ModSoundDefinitionsProvider::new);

        event.addProvider(ModBlockTagProvider::new);
        event.addProvider(ModItemTagProvider::new);

        event.addProvider(ModDataMapProvider::new);
        event.addProvider(ModGlobalLootModifiersProvider::new);

        event.addProvider(ModEntityTypeTagProvider::new);
        event.addProvider(ModDamageTypeTagProvider::new);
        event.addProvider(ModPaintingVariantTagProvider::new);
        event.addProvider(ModVillagerTypeTagProvider::new);
        event.addProvider(ModWorldPresetTagProvider::new);
        event.addProvider(ModMobEffectTagProvider::new);
        event.addProvider(ModEnchantmentTagsProvider::new);

        event.addProvider(ModLanguageProvider::new);

        event.subpack("", g -> g.gatherFor("minecraft").recipe(VanillaRecipeOverrides::new));
    }
}
