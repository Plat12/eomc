package net.plat12.essenceofminecraft.event;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.effect.effects.ZappedEffect;
import net.plat12.essenceofminecraft.gui.ui.ModHeartTypes;
import net.plat12.essenceofminecraft.particle.particles.boid.firefly.ClientFireflySwarms;
import net.plat12.essenceofminecraft.util.ClientUtils;
import net.plat12.essenceofminecraft.util.KeyMappingUtils;
import net.plat12.essenceofminecraft.util.RenderingUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import net.plat12.essenceofminecraft.util.payload.SyncedStorage;
import org.apache.commons.io.FileUtils;
import org.lwjgl.sdl.SDLMouse;

import java.nio.FloatBuffer;

import static net.plat12.essenceofminecraft.util.ClientUtils.cycleHotbar;
import static net.plat12.essenceofminecraft.util.ModUtils.MC;
import static net.plat12.essenceofminecraft.util.ModUtils.getTotalLight;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onRenderLevel(SubmitCustomGeometryEvent event) {
        ZappedEffect.LINES.forEach(line -> RenderingUtils.renderZappedLine(line, event));
    }

    @SubscribeEvent
    public static void tickClientFireflySwarms(ClientTickEvent.Post event) {
        ClientFireflySwarms.tick();
    }

    @SubscribeEvent
    public static void clearClientData(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientStorage.reset();
    }

    @SubscribeEvent
    public static void resetWorldIcon(ServerTickEvent.Post event) {
        if (!MC.get().isLocalServer()) return;
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 6000 != 0) return;
        PlayerList playerList = server.getPlayerList();
        if (playerList.getPlayerCount() <= 0) return;
        server.getWorldScreenshotFile().ifPresent(p -> {
            Player player = playerList.getPlayers().getFirst();
            if (getTotalLight(player.level(), player.blockPosition()) >= 7) {
                FileUtils.deleteQuietly(p.toFile());
                Minecraft.getInstance().gameRenderer.hasWorldScreenshot = false;
            }
        });

    }

    @SubscribeEvent
    public static void removeXpLevel(RenderHudLayerEvent.Pre event) {
        if (event.getName().equals(VanillaHudLayers.EXPERIENCE_LEVEL)
                && ModConfig.World.REMOVE_EXPERIENCE.getAsBoolean()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void runKeyChecks(ClientTickEvent.Pre event) {
        KeyMappingUtils.keyChecks();
        InputConstants.Key shiftKey = MC.get().options.keyShift.getKey();
        ClientStorage.setShiftKeyDown(shiftKey.getType() == InputConstants.Type.KEYBOARD
                ? InputConstants.isKeyDown(shiftKey.getValue())
                : (SDLMouse.SDL_GetMouseState(null, null) & 1 << shiftKey.getValue() - 1) != 0);
    }

    @SubscribeEvent
    public static void storeRecipes(RecipesReceivedEvent event) {
        ClientStorage.setClientRecipes(event.getRecipeMap());
        SyncedStorage.getClient().resetSmeltingRecipeMap();
    }

    @SubscribeEvent
    public static void clientListeners(AddClientReloadListenersEvent event) {
        event.addListener(EssenceOfMinecraft.modIdentifier("client_storage_reload"), (ResourceManagerReloadListener)
                _ -> {
                    SyncedStorage.getClient().onResourceReload();
                    ClientUtils.UNIVERSAL_COLOR_CACHE.clear();
                });
    }

    @SubscribeEvent
    public static void heartTypes(PlayerHeartTypeEvent event) {
        Player player = event.getEntity();
        ModHeartTypes.HEART_TYPE_CONDITIONS.entrySet()
                .stream()
                .filter(e -> e.getValue().test(player))
                .findFirst()
                .ifPresent(e -> event.setType(e.getKey().getValue()));
    }

    @SubscribeEvent
    public static void renderFracture(SubmitCustomGeometryEvent event) {
        RenderingUtils.renderFracture(event);
    }

    @SubscribeEvent
    public static void scrollKeyBinds(InputEvent.MouseScrollingEvent event) {
        double deltaY = event.getScrollDeltaY();
        if (deltaY == 0.0d
                || MC.get().gui.screen() != null
                || MC.getLevel() == null) return;
        if (KeyMappingUtils.CYCLE_HOTBAR.isDown()) {
            cycleHotbar(true, deltaY > 0);
            event.setCanceled(true);
        } else if (KeyMappingUtils.CYCLE_HOTBAR_SLOT.isDown()) {
            cycleHotbar(false, deltaY > 0);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void removeHungerBar(RenderHudLayerEvent.Pre event) {
        if (event.getName().equals(VanillaHudLayers.FOOD_LEVEL)
                && ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) {
            event.setCanceled(true);
        }

    }
}
