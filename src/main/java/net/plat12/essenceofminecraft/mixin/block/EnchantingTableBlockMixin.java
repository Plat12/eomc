package net.plat12.essenceofminecraft.mixin.block;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.CustomEnchantingTableBlockEntity;
import net.plat12.essenceofminecraft.gui.menu.CustomEnchantingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.plat12.essenceofminecraft.util.ModUtils.menuProviderAt;


@Mixin(EnchantingTableBlock.class)
public class EnchantingTableBlockMixin {

    private static MenuProvider eomc$createMenu(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof CustomEnchantingTableBlockEntity be) {
            Component name = be.getDisplayName();
            return menuProviderAt(pos, name, (id, inventory, player) ->
                    new CustomEnchantingMenu(id, inventory, player, be));
        }
        return null;
    }

    @Inject(
            method = "newBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/entity/BlockEntity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$replaceBlockEntity(BlockPos pos, BlockState state, CallbackInfoReturnable<BlockEntity> cir) {
        cir.setReturnValue(new CustomEnchantingTableBlockEntity(pos, state));
    }

    @Redirect(
            method = "getTicker",
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/world/level/block/entity/BlockEntityTypes;ENCHANTING_TABLE:Lnet/minecraft/world/level/block/entity/BlockEntityType;")
    )
    private BlockEntityType<?> eomc$replaceBlockEntityType() {
        return ModBlockEntities.CUSTOM_ENCHANTING_TABLE_BE.get();
    }

    @SuppressWarnings("unchecked")
    @Inject(
            method = "getTicker",
            at = @At("RETURN"),
            cancellable = true
    )
    private <T extends BlockEntity> void eomc$replaceTicker(Level level, BlockState state,
                                                                      BlockEntityType<T> blockEntityType,
                                                                      CallbackInfoReturnable<BlockEntityTicker<T>> cir) {
        cir.setReturnValue((BlockEntityTicker<T>) CustomEnchantingTableBlockEntity.getTicker());


    }

    /**
     * @author EssenceDev
     * @reason Replaced by BE behaviour
     */
    @Overwrite
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    }

    /**
     * @author EssenceDev
     * @reason Replaced by custom BE menu
     */
    @Overwrite
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            player.openMenu(eomc$createMenu(state, level, pos));
        }

        return InteractionResult.SUCCESS;

    }

    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof CustomEnchantingTableBlockEntity be ? be.comparatorOutput() : 0;
    }

    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
}
