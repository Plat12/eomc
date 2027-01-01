package net.plat12.essenceofminecraft.entity.client.luminary;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryDelivery;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.savedata.LuminaryDeliveryManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

@EventBusSubscriber(modid = EssenceOfMinecraft.MOD_ID, value = Dist.CLIENT)
public class FlyingAllay {
    private static final List<FlyingAllay> FLYING = new ArrayList<>();

    private final Allay allay;
    private final Vec3 origin;
    private final Supplier<Optional<Vec3>> target;
    private final ToLongFunction<Vec3> travelTicks;
    private final long departureTick;
    private final @Nullable UUID deliveryId;

    private FlyingAllay(ClientLevel level, Vec3 origin, Supplier<Optional<Vec3>> target, ToLongFunction<Vec3> travelTicks,
                        ItemStack stack, long departureTick, @Nullable UUID deliveryId) {
        this.allay = new Allay(EntityTypes.ALLAY, level);
        this.allay.setItemInHand(InteractionHand.MAIN_HAND, stack);
        this.origin = origin;
        this.target = target;
        this.travelTicks = travelTicks;
        this.departureTick = departureTick;
        this.deliveryId = deliveryId;
        moveTo(origin);
        target.get().ifPresent(this::faceDirection);
        saveOldTransform();
    }

    public static void addDelivery(ClientLevel level, LuminaryDelivery delivery, long departureTick) {
        removeDelivery(delivery.id());
        FLYING.add(new FlyingAllay(level, Vec3.atCenterOf(delivery.senderData().position()),
                () -> delivery.targetPos(level),
                destination -> LuminaryDeliveryManager.computeTravelTicks(delivery.senderData().position(), destination),
                delivery.stack(), departureTick, delivery.id()));
    }

    public static void removeDelivery(UUID deliveryId) {
        FLYING.removeIf(flight -> deliveryId.equals(flight.deliveryId));
    }

    public static void addFlight(ClientLevel level, Vec3 origin, Vec3 target, ItemStack stack,
                                 long departureTick, long travelTicks) {
        FLYING.add(new FlyingAllay(level, origin, () -> Optional.of(target), _ -> travelTicks,
                stack, departureTick, null));
    }

    @SubscribeEvent
    public static void tickAll(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        FLYING.removeIf(flight -> flight.allay.level() != minecraft.level);
        if (minecraft.level == null || minecraft.isPaused() || !minecraft.level.tickRateManager().runsNormally()) return;
        FLYING.removeIf(flight -> !flight.tick(minecraft.level));
    }

    @SubscribeEvent
    public static void extractAll(ExtractLevelRenderStateEvent event) {
        float partialTick = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (FlyingAllay flight : FLYING) {
            if (flight.allay.level() != event.getLevel()
                    || !event.getFrustum().isVisible(flight.allay.getBoundingBox().inflate(1))) continue;
            event.getRenderState().entityRenderStates.add(flight.extractAllayRenderState(partialTick));
        }
    }

    private boolean tick(ClientLevel level) {
        Vec3 destination = target.get().orElse(null);
        if (destination == null) return false;

        long duration = travelTicks.applyAsLong(destination);
        float progress = duration <= 0 ? 1.0F
                : Math.clamp((float) (level.getGameTime() - departureTick) / duration, 0.0F, 1.0F);
        if (progress >= 1.0F && deliveryId == null) return false;

        saveOldTransform();
        allay.tickCount++;
        faceDirection(destination);
        moveTo(origin.lerp(destination, progress));

        if (level.getRandom().nextFloat() < 0.05F) {
            SoundHelper.sound(allay.getMainHandItem().isEmpty()
                            ? SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM : SoundEvents.ALLAY_AMBIENT_WITH_ITEM)
                    .at(allay.position()).withSource(SoundSource.AMBIENT).withPitch(0.5f, 2.0f)
                    .play(level, level.getRandom());
        }
        return true;
    }

    private EntityRenderState extractAllayRenderState(float partialTick) {
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(allay, partialTick);
        if (state instanceof AllayRenderState allayState) {
            allayState.walkAnimationSpeed = 0.3F;
            allayState.holdingAnimationProgress = allay.getMainHandItem().isEmpty() ? 0.0F : 1.0F;
        }
        return state;
    }

    private void moveTo(Vec3 center) {
        allay.setPos(center.x, center.y - allay.getBbHeight() / 2, center.z);
    }

    private void faceDirection(Vec3 destination) {
        Vec3 direction = destination.subtract(allay.getBoundingBox().getCenter());
        double horizontal = direction.horizontalDistance();
        if (horizontal < 0.1) return;
        float yaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        allay.setYRot(yaw);
        allay.setYBodyRot(yaw);
        allay.setYHeadRot(yaw);
        allay.setXRot((float) (-Mth.atan2(direction.y, horizontal) * Mth.RAD_TO_DEG));
    }

    private void saveOldTransform() {
        allay.setOldPosAndRot();
        allay.yBodyRotO = allay.yBodyRot;
        allay.yHeadRotO = allay.yHeadRot;
    }
}
