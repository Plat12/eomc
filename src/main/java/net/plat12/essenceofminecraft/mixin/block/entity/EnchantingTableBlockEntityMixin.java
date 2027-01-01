package net.plat12.essenceofminecraft.mixin.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantingTableBlockEntity.class)
public class EnchantingTableBlockEntityMixin {


    @ModifyArg(
            method = "<init>(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntity;<init>(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"),
            index = 0
    )
    private static BlockEntityType<?> eomc$replaceBlockEntityType(BlockEntityType<?> originalType) {
        return ModBlockEntities.CUSTOM_ENCHANTING_TABLE_BE.get();
    }


    @Inject(method = "bookAnimationTick", at = @At("TAIL"))
    private static void eomc$playBookSounds(Level level, BlockPos pos, BlockState state, EnchantingTableBlockEntity enchantingTable, CallbackInfo ci) {
        float oldOpen = enchantingTable.oOpen;
        float open = enchantingTable.open;

        Player player = ModUtils.MC.getPlayer();
        if (oldOpen <= 0.1f && open > 0.1f) {
            SoundHelper.sound(ModSounds.BOOK_OPEN).at(pos).withVolume(0.5f).withPitch(0.8f, 1.2f).play(level);
        }

        if (oldOpen >= 0.9f && open < 0.9f) {
            SoundHelper.sound(ModSounds.BOOK_CLOSE).at(pos).withVolume(0.5f).withPitch(0.8f, 1.2f).play(level);
        }

        if (level.getRandom().nextFloat() < 0.25f && Math.abs(enchantingTable.flip - enchantingTable.oFlip) > 0.1f
                && open > 0.3f) {
            SoundHelper.sound(ModSounds.BOOK_PAGE_FLIP).at(pos).withVolume(0.1f).withPitch(0.9f, 1.1f).play(level);
        }
    }
}