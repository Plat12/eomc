package net.plat12.essenceofminecraft;

import com.google.common.reflect.TypeToken;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.ShulkerRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterEntitySpectatorShadersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.render.baked.CanvasModel;
import net.plat12.essenceofminecraft.block.entity.render.baked.TilesModel;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.entity.client.lightning.EndLightningBoltRenderer;
import net.plat12.essenceofminecraft.entity.client.projectile.FletchedArrowRenderer;
import net.plat12.essenceofminecraft.entity.client.projectile.ZappedSpikeRenderer;
import net.plat12.essenceofminecraft.entity.client.projectile.bouncingball.BouncingBallModel;
import net.plat12.essenceofminecraft.entity.client.projectile.bouncingball.BouncingBallRenderer;
import net.plat12.essenceofminecraft.entity.client.projectile.grapplinghook.GrapplingHookModel;
import net.plat12.essenceofminecraft.entity.client.projectile.grapplinghook.GrapplingHookRenderer;
import net.plat12.essenceofminecraft.entity.client.raiser.RaiserModel;
import net.plat12.essenceofminecraft.entity.client.raiser.RaiserRenderer;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.menu.FletchingMenu;
import net.plat12.essenceofminecraft.gui.screen.*;
import net.plat12.essenceofminecraft.item.model.*;
import net.plat12.essenceofminecraft.item.model.arrow.ArrowPartProperty;
import net.plat12.essenceofminecraft.item.model.arrow.ArrowPotionOverlayProperty;
import net.plat12.essenceofminecraft.item.model.nodule.OreNoduleCracksProperty;
import net.plat12.essenceofminecraft.item.model.nodule.OreNoduleTierProperty;
import net.plat12.essenceofminecraft.particle.particles.*;
import net.plat12.essenceofminecraft.particle.particles.boid.firefly.*;
import net.plat12.essenceofminecraft.particle.particles.cube.CubicSmokeParticle;
import net.plat12.essenceofminecraft.util.KeyMappingUtils;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.RenderingUtils;

import java.util.List;
import java.util.Optional;

import static net.plat12.essenceofminecraft.particle.ModParticles.*;
import static net.plat12.essenceofminecraft.util.ClientUtils.*;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

@Mod(value = EssenceOfMinecraft.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = EssenceOfMinecraft.MOD_ID, value = Dist.CLIENT)
public class EssenceOfMinecraftClient {

    public EssenceOfMinecraftClient(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        registerParticleProviders(bus);
        registerRenderers(bus);
        registerScreens(bus);
        registerBlockStateModels(bus);
        registerItemModelTypes(bus);
    }

    private static void registerParticleProviders(IEventBus bus) {
        DependentDeferredRegister.ParticleProviders particles = DependentDeferredRegister.createParticleProviders(EssenceOfMinecraft.MOD_ID);
        particles.registerSpriteRegistration(FIREFLY, FireflyParticle.Factory::new);
        particles.registerSpriteRegistration(PALE_FIREFLY, PaleFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(SCULK_FIREFLY, SculkFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(LUSH_FIREFLY, LushFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(END_FIREFLY, EndFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(SOUL_FIREFLY, SoulFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(WARPED_FIREFLY, WarpedFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(CRIMSON_FIREFLY, CrimsonFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(MUSHROOM_FIREFLY, MushroomFireflyParticle.Factory::new);
        particles.registerSpriteRegistration(HANGING_COLORED_DROPLET, ColoredDripParticle.HangingFactory::new);
        particles.registerSpriteRegistration(FALLING_COLORED_DROPLET, ColoredDripParticle.FallingFactory::new);
        particles.registerSpriteRegistration(LANDING_COLORED_DROPLET, ColoredDripParticle.LandingFactory::new);
        particles.registerSpriteRegistration(WANDERING_TERMITE, TermiteParticle.Factory::new);
        particles.registerSpriteRegistration(TRAIL_TERMITE, TrailTermiteParticle.Factory::new);
        particles.registerSpriteRegistration(ZAPPED_SPARK, ZappedSparkParticle.Factory::new);
        particles.registerSpriteRegistration(IMPROVED_CHERRY_LEAVES, s -> new ImprovedFallingLeavesParticle.UntintedProvider(s, Leaf.CHERRY));
        particles.registerSpriteRegistration(IMPROVED_PALE_OAK_LEAVES, s -> new ImprovedFallingLeavesParticle.UntintedProvider(s, Leaf.PALE_OAK));
        particles.registerSpriteRegistration(IMPROVED_TINTED_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.OAK));
        particles.registerSpriteRegistration(ACACIA_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.ACACIA));
        particles.registerSpriteRegistration(AZALEA_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.AZALEA));
        particles.registerSpriteRegistration(FLOWERING_AZALEA_LEAVES, s -> new ImprovedFallingLeavesParticle.UntintedProvider(s, Leaf.AZALEA));
        particles.registerSpriteRegistration(BIRCH_LEAVES, s -> new ImprovedFallingLeavesParticle.UntintedProvider(s, Leaf.BIRCH));
        particles.registerSpriteRegistration(JUNGLE_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.JUNGLE));
        particles.registerSpriteRegistration(MANGROVE_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.MANGROVE));
        particles.registerSpriteRegistration(POPLAR_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.POPLAR));
        particles.registerSpriteRegistration(SPRUCE_LEAVES, s -> new ImprovedFallingLeavesParticle.TintedLeavesProvider(s, Leaf.SPRUCE));
        particles.registerSpriteRegistration(ENCHANT_SPLINE, SplineParticle.BasicFactory::new);
        particles.registerSpriteRegistration(CURSE_SPLINE, SplineParticle.CurseFactory::new);
        particles.registerSpriteRegistration(CUBIC_SMOKE, CubicSmokeParticle.Factory::new);
        particles.registerSpriteRegistration(UNDEAD, SpellParticle.Provider::new);
        particles.registerSpriteRegistration(UNDEAD_SPLINE, SplineParticle.BasicFactory::new);
        particles.registerSpriteRegistration(ORBIT, OrbitingParticle.Factory::new);
        particles.register(bus);
    }

    private static void registerRenderers(IEventBus bus) {
        DependentDeferredRegister.EntityRenderers renderers = DependentDeferredRegister.createEntityRenderers(EssenceOfMinecraft.MOD_ID);
        renderers.registerRenderer(ModEntities.BOUNCING_BALL, BouncingBallRenderer::new);
        renderers.registerRenderer(ModEntities.SULFUR_BALL, BouncingBallRenderer::new);
        renderers.registerRenderer(ModEntities.ZAPPED_SPIKE, ZappedSpikeRenderer::new);
        renderers.registerRenderer(ModEntities.GRAPPLING_HOOK, GrapplingHookRenderer::new);
        renderers.registerRenderer(ModEntities.FLETCHED_ARROW, FletchedArrowRenderer::new);
        renderers.registerRenderer(ModEntities.RAISER, RaiserRenderer::new);
        renderers.registerRenderer(ModEntities.END_LIGHTNING_BOLT, EndLightningBoltRenderer::new);
        renderers.register(bus);

        DependentDeferredRegister.BlockEntityRenderers blockEntityRenderers = DependentDeferredRegister.createBlockEntityRenderers(EssenceOfMinecraft.MOD_ID);
        blockEntityRenderers.registerRenderer(ModBlockEntities.CUSTOM_ENCHANTING_TABLE_BE, EnchantTableRenderer::new);
        blockEntityRenderers.register(bus);
    }

    private static void registerScreens(IEventBus bus) {
        DependentDeferredRegister.MenuScreen screens = DependentDeferredRegister.createMenuScreens(EssenceOfMinecraft.MOD_ID);
        screens.registerScreen(ModMenus.CASK_MENU, CaskScreen::new);
        screens.registerScreen(ModMenus.CUSTOM_ENCHANTING_TABLE_MENU, CustomEnchantingScreen::new);
        screens.registerScreen(ModMenus.CUSTOM_ANVIL_MENU, CustomAnvilScreen::new);
        screens.registerScreen(ModMenus.BLAST_CRUCIBLE_MENU, BlastCrucibleScreen::new);
        screens.registerScreen(ModMenus.BLAST_CORE_MENU, BlastCoreScreen::new);
        screens.registerScreen(ModMenus.FLETCHING_MENU,
                (FletchingMenu m, Inventory i, Component t) ->
                        new SimpleScreen<>(m, i, t, "fletching_table_gui"));
        screens.register(bus);
    }

    private static void registerBlockStateModels(IEventBus bus) {
        DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> models =
                DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, EssenceOfMinecraft.MOD_ID);
        models.register("tiles", () -> TilesModel.CODEC);
        models.register("canvas", () -> CanvasModel.CODEC);
        models.register(bus);
    }

    private static void registerItemModelTypes(IEventBus bus) {
        DeferredRegister<MapCodec<? extends ItemTintSource>> tintSources =
                DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, EssenceOfMinecraft.MOD_ID);
        tintSources.register("revenant_scrap", () -> REVENANT_SCRAP_TINT_CODEC);
        tintSources.register("engravable_disc_1", () -> DISC_PRIMARY_TINT_CODEC);
        tintSources.register("engravable_disc_2", () -> DISC_SECONDARY_TINT_CODEC);
        tintSources.register("canvas", () -> CANVAS_TINT_CODEC);
        tintSources.register("paint", () -> PAINT_TINT_CODEC);
        tintSources.register("firework_top", () -> FIREWORK_TINT_CODEC_TOP);
        tintSources.register("firework_middle", () -> FIREWORK_TINT_CODEC_MIDDLE);
        tintSources.register("firework_bottom", () -> FIREWORK_TINT_CODEC_BOTTOM);
        tintSources.register(bus);

        DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> rangeProperties =
                DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, EssenceOfMinecraft.MOD_ID);
        rangeProperties.register("ore_nodule_tier", () -> OreNoduleTierProperty.MAP_CODEC);
        rangeProperties.register("ore_nodule_cracks", () -> OreNoduleCracksProperty.MAP_CODEC);
        rangeProperties.register("armor_stand_type", () -> ArmorStandTypeProperty.MAP_CODEC);
        rangeProperties.register("depth_sensor", () -> DepthSensorProperty.MAP_CODEC);
        rangeProperties.register("copper_tube", () -> CopperTubeProperty.MAP_CODEC);
        rangeProperties.register("firework_fuse_length", () -> FireworkFuseLengthProperty.MAP_CODEC);
        rangeProperties.register(bus);

        DeferredRegister<SelectItemModelProperty.Type<?, ?>> selectProperties =
                DeferredRegister.create(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, EssenceOfMinecraft.MOD_ID);
        selectProperties.register("arrow_part", () -> ArrowPartProperty.TYPE);
        selectProperties.register(bus);

        DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> conditionalProperties =
                DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, EssenceOfMinecraft.MOD_ID);
        conditionalProperties.register("arrow_potion_overlay", () -> ArrowPotionOverlayProperty.MAP_CODEC);
        conditionalProperties.register("echo_bell", () -> EchoBellProperty.MAP_CODEC);
        conditionalProperties.register("lich_skull_active", () -> LichSkullActiveProperty.MAP_CODEC);
        conditionalProperties.register("luminary_empty", () -> LuminaryEmptyProperty.MAP_CODEC);
        conditionalProperties.register("paint_glowing", () -> PaintGlowingProperty.MAP_CODEC);
        conditionalProperties.register(bus);
    }

    @SubscribeEvent
    public static void registerInfiniteEssencePack(AddPackFindersEvent event) {
        event.addPackFinders(modIdentifier("resourcepacks/infinite_essence"), PackType.CLIENT_RESOURCES,
                Component.translatable("resourcePack.essenceofminecraft.infinite_essence"), PackSource.BUILT_IN,
                false, Pack.Position.TOP);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BouncingBallModel.LAYER_LOCATION, BouncingBallModel::createBodyLayer);
        event.registerLayerDefinition(GrapplingHookModel.LAYER_LOCATION, GrapplingHookModel::createBodyLayer);
        event.registerLayerDefinition(RaiserModel.LAYER_LOCATION, RaiserModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(RenderingUtils.COLORED_STARS, RenderPassLayouts.COLOR_ONLY, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RenderingUtils.FRACTURE_GLINT_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
    }

    @SubscribeEvent
    public static void registerEntitySpectatorShaders(RegisterEntitySpectatorShadersEvent event) {

    }

    @SubscribeEvent
    public static void registerKeyBinds(RegisterKeyMappingsEvent event) {
        event.register(KeyMappingUtils.CYCLE_HOTBAR);
        event.register(KeyMappingUtils.CYCLE_HOTBAR_SLOT);
    }

    @SubscribeEvent
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(CreeperRenderer.class, (Creeper creeper, CreeperRenderState state) ->
                state.setRenderData(RenderingUtils.TINT_COLOR, ((ModUtils.TintableEntity) creeper).eomc$getTintColor()));

        event.registerEntityModifier(ShulkerRenderer.class, (Shulker shulker, ShulkerRenderState state) ->
                state.setRenderData(RenderingUtils.TINT_COLOR, ((ModUtils.TintableEntity) shulker).eomc$getTintColor()));

        event.registerEntityModifier(
                new TypeToken<ArrowRenderer<AbstractArrow, ArrowRenderState>>() {
                },
                (AbstractArrow arrow, ArrowRenderState state) -> {
                    ItemStack stack = arrow.getPickupItemStackOrigin();
                    if (arrow instanceof ModUtils.ArrowWithDisplayItem arrowWithItem) {
                        stack = arrowWithItem.getDisplayItemStack();
                    } else if (arrow instanceof Arrow tippedArrow && tippedArrow.getColor() != -1) {
                        stack = new ItemStack(Items.TIPPED_ARROW);
                        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
                                Optional.empty(), Optional.of(tippedArrow.getColor()), List.of(), Optional.empty()));
                    }
                    if (stack.isEmpty()) {
                        stack = new ItemStack(Items.ARROW);
                    }
                    ItemStackRenderState itemState = new ItemStackRenderState();
                    ModUtils.MC.get().getItemModelResolver()
                            .updateForNonLiving(itemState, stack, ItemDisplayContext.FIXED, arrow);
                    state.setRenderData(RenderingUtils.ARROW_ITEM, itemState);
                });

        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                if (state.arrowCount <= 0) return;
                ItemStackRenderState itemState = new ItemStackRenderState();
                ModUtils.MC.get().getItemModelResolver()
                        .updateForNonLiving(itemState, new ItemStack(Items.ARROW), ItemDisplayContext.FIXED, avatar);
                state.setRenderData(RenderingUtils.ARROW_ITEM, itemState);
            }
        });
    }
}
