package net.plat12.essenceofminecraft.mixin.level;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryLocalDifficulty;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.plat12.essenceofminecraft.util.misc.CustomDifficultyInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(DebugEntryLocalDifficulty.class)
public class DebugEntryLocalDifficultyMixin {

    @Inject(
            method = "display",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/DifficultyInstance;<init>(Lnet/minecraft/world/Difficulty;JJF)V"
            ),
            cancellable = true
    )
    private void eomc$showCustomDifficulty(
            DebugScreenDisplayer displayer,
            @Nullable Level serverOrClientLevel,
            @Nullable LevelChunk clientChunk,
            @Nullable LevelChunk serverChunk,
            CallbackInfo ci
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity != null && minecraft.level != null && serverChunk != null
                && serverOrClientLevel instanceof ServerLevel level) {
            BlockPos blockpos = entity.blockPosition();
            if (minecraft.level.isInsideBuildHeight(blockpos.getY())) {
                DifficultyInstance difficultyinstance = CustomDifficultyInstance.at(level, blockpos, false);
                displayer.addFactToGroup(DebugGroups.MISC, "Local Difficulty",
                        fact -> fact.formattedValue("%.2f", difficultyinstance.getEffectiveDifficulty())
                                .text(" // ")
                                .formattedValue("%.2f", difficultyinstance.getSpecialMultiplier()));
                ci.cancel();
            }
        }
    }
}