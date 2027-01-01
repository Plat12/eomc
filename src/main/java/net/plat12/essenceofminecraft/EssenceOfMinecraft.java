package net.plat12.essenceofminecraft;

import com.mojang.logging.LogUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.ModPoiTypes;
import net.plat12.essenceofminecraft.block.dispenser.ModDispenseBehaviors;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.enchantment.component.effect.ModEnchantmentEffects;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.loot.ModLootOperators;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.AnvilNameUpdatePacket;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.EnchantmentUpdatePacket;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.HotbarCyclePacket;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.PerfectableEnchantUpdatePacket;
import net.plat12.essenceofminecraft.util.payload.servertoclient.*;
import net.plat12.essenceofminecraft.worldgen.ModFeatures;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;
import org.slf4j.Logger;


// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(EssenceOfMinecraft.MOD_ID)
public class EssenceOfMinecraft {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "essenceofminecraft";
    public static final String PACKET_PROTOCOL = MOD_ID + ".protocol";


    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public EssenceOfMinecraft(IEventBus bus, ModContainer modContainer) {

        // InstrumentSound ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
        ModEntities.register(bus);
        ModItems.register(bus);
        ModBlocks.register(bus);
        ModEffects.register(bus);
        ModDataAttachments.register(bus);
        ArrowPartRegistry.ARROW_PARTS.register(bus);
        ModLootOperators.register(bus);
        ModDataComponents.register(bus);
        ModSounds.register(bus);
        ModBlockEntities.register(bus);
        ModDispenseBehaviors.register(bus);
        ModParticles.register(bus);
        ModTreePlacers.register(bus);
        ModFeatures.register(bus);
        ModMenus.register(bus);
        ModEnchantmentEffects.register(bus);
        ModEnchantmentEffectComponents.register(bus);
        ModRecipes.register(bus);
        ModAdvancements.TRIGGERS.register(bus);
        ModPoiTypes.POI_TYPES.register(bus);


        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED, ModConfig.SPEC);
    }


    public static Identifier modIdentifier(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }


    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {


    }

    @EventBusSubscriber(modid = MOD_ID)
    public static class ModRegistrationEvents {

        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.SNAULT.get(),
                    (snault, _) -> snault.getContents());
            event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.BLAST_CORE.get(),
                    (core, _) -> core.getItemHandler());
            event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.BLAST_CRUCIBLE.get(),
                    (crucible, _) -> crucible.getItemHandler());
            event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.CASK.get(),
                    (cask, _) -> cask.getItemHandler());
            event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.CUSTOM_ENCHANTING_TABLE_BE.get(),
                    (table, _) -> table.getItemHandler());
        }

        @SubscribeEvent
        public static void registerPackets(RegisterPayloadHandlersEvent event) {
            serverToClient(event, SeedPacket.TYPE, SeedPacket.STREAM_CODEC, SeedPacket::handle);
            serverToClient(event, TimeSinceDeathPacket.TYPE, TimeSinceDeathPacket.STREAM_CODEC, TimeSinceDeathPacket::handle);
            serverToClient(event, EnchantmentDiscoveryPacket.TYPE, EnchantmentDiscoveryPacket.STREAM_CODEC, EnchantmentDiscoveryPacket::handle);
            serverToClient(event, EnchantingTableLibraryDataSyncPacket.TYPE, EnchantingTableLibraryDataSyncPacket.STREAM_CODEC, EnchantingTableLibraryDataSyncPacket::handle);
            serverToClient(event, ParticlePacket.TYPE, ParticlePacket.STREAM_CODEC, ParticlePacket::handle);
            serverToClient(event, BulkParticlePacket.TYPE, BulkParticlePacket.STREAM_CODEC, BulkParticlePacket::handle);


            serverToClient(event, EchoBellTimeStampPacket.TYPE, EchoBellTimeStampPacket.STREAM_CODEC, EchoBellTimeStampPacket::handle);
            serverToClient(event, LuminaryDeliveryPacket.TYPE, LuminaryDeliveryPacket.STREAM_CODEC, LuminaryDeliveryPacket::handle);
            serverToClient(event, LuminaryFlightPacket.TYPE, LuminaryFlightPacket.STREAM_CODEC, LuminaryFlightPacket::handle);
            serverToClient(event, FoodRegenSyncPacket.TYPE, FoodRegenSyncPacket.STREAM_CODEC, FoodRegenSyncPacket::handle);
            serverToClient(event, SkyFlashPacket.TYPE, SkyFlashPacket.STREAM_CODEC, SkyFlashPacket::handle);
            serverToClient(event, FireflySwarmPacket.TYPE, FireflySwarmPacket.STREAM_CODEC, FireflySwarmPacket::handle);
            serverToClient(event, MapBlocksPacket.TYPE, MapBlocksPacket.STREAM_CODEC, MapBlocksPacket::handle);
            serverToClient(event, FireflySwarmRemovalPacket.TYPE, FireflySwarmRemovalPacket.STREAM_CODEC, FireflySwarmRemovalPacket::handle);


            clientToServer(event, EnchantmentUpdatePacket.TYPE, EnchantmentUpdatePacket.STREAM_CODEC, EnchantmentUpdatePacket::handle);
            clientToServer(event, PerfectableEnchantUpdatePacket.TYPE, PerfectableEnchantUpdatePacket.STREAM_CODEC, PerfectableEnchantUpdatePacket::handle);
            clientToServer(event, AnvilNameUpdatePacket.TYPE, AnvilNameUpdatePacket.STREAM_CODEC, AnvilNameUpdatePacket::handle);
            clientToServer(event, HotbarCyclePacket.TYPE, HotbarCyclePacket.STREAM_CODEC, HotbarCyclePacket::handle);

        }


        private static <T extends CustomPacketPayload> void serverToClient(RegisterPayloadHandlersEvent event,
                                                                           CustomPacketPayload.Type<T> type,
                                                                           StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                           IPayloadHandler<T> handler) {
            event.registrar(PACKET_PROTOCOL).playToClient(type, codec, handler);
        }

        private static <T extends CustomPacketPayload> void clientToServer(RegisterPayloadHandlersEvent event,
                                                                           CustomPacketPayload.Type<T> type,
                                                                           StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                           IPayloadHandler<T> handler) {
            event.registrar(PACKET_PROTOCOL).playToServer(type, codec, handler);
        }


        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.RAISER.get(), RaiserEntity.createAttributes().build());

        }

        @SubscribeEvent
        public static void registerRegistries(NewRegistryEvent event) {
            event.register(ArrowPartRegistry.ARROW_PART_REGISTRY);
        }

        @SubscribeEvent
        public static void registerDataMapTypes(RegisterDataMapTypesEvent event) {
            event.register(ModDataMaps.SIFTER_FILL_CHANCES);
            event.register(ModDataMaps.EFFECT_POTION_DATA);
            event.register(ModDataMaps.POTION_INGREDIENTS);
            event.register(ModDataMaps.ESSENCE_VALUES);
            event.register(ModDataMaps.SUPERHEAT_TICKS);
            event.register(ModDataMaps.GRAVITY_MULTIPLIERS);
            event.register(ModDataMaps.SHAPER_CONVERSIONS);
            event.register(ModDataMaps.SAPLINGS_FROM_LEAVES);
            event.register(ModDataMaps.EFFECT_MIXES);
        }


    }


}
