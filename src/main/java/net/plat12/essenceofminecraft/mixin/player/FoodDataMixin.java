package net.plat12.essenceofminecraft.mixin.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.data.attachment.attachments.FoodRegenHandler;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.servertoclient.FoodRegenSyncPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodData.class)
public abstract class FoodDataMixin implements ModUtils.FoodRegenHandlerHolder {

    @Shadow
    private int foodLevel;

    @Shadow
    private float saturationLevel;




    @Unique
    private FoodRegenHandler eomc$handler = new FoodRegenHandler();
    private ServerPlayer eomc$player;
    @Unique
    private @Nullable FoodRegenHandler eomc$lastSyncedHandler;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void eomc$replaceHungerTick(ServerPlayer player, CallbackInfo ci) {
        this.eomc$player = player;
        if (!ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) return;
        this.foodLevel = 20;
        this.saturationLevel = 20f;
        eomc$handler.tick(eomc$player);
        if (!eomc$handler.hasSameValues(eomc$lastSyncedHandler) || player.tickCount % 100 == 0) {
            eomc$lastSyncedHandler = eomc$handler.copy();
            PacketDistributor.sendToPlayer(eomc$player, new FoodRegenSyncPacket(eomc$handler.copy()));
        }
        ci.cancel();
    }


    @Inject(method = "needsFood", at = @At("HEAD"), cancellable = true)
    public void eomc$useRegenNeedsFood(CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) {
            cir.setReturnValue(eomc$handler.needsFood(eomc$player));
        }
    }


    @Inject(method = "add", at = @At("HEAD"))
    public void eomc$eatForRegen(int food, float saturation, CallbackInfo ci) {
        if (ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) {
            eomc$handler.eat(saturation, eomc$player);
        }
    }


    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    public void eomc$loadRegenHandler(ValueInput input, CallbackInfo ci) {
        eomc$handler.load(input);
    }
    @Inject(method = "addExhaustion", at = @At("HEAD"))
    public void eomc$addRegenExhaustion(float amount, CallbackInfo ci) {
        if (ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) {
            eomc$handler.addExhaustion(amount);
        }
    }


    @Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
    public void eomc$saveRegenHandler(ValueOutput output, CallbackInfo ci) {
        eomc$handler.save(output);
    }


    @Override
    public void eomc$setHandler(FoodRegenHandler handler) {
        this.eomc$handler = handler;
    }

    @Override
    public double eomc$getProgress() {
        return eomc$handler.getProgress(eomc$player);
    }

    @Override
    public double eomc$getExhaustionProgress() {
        return eomc$handler.eomc$getExhaustionProgress();
    }
}