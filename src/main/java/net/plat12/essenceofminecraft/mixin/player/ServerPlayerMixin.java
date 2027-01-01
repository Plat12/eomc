package net.plat12.essenceofminecraft.mixin.player;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

    @Inject(
            method = "findRespawnAndUseSpawnBlock",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void eomc$respawnAtCampfire(
            ServerLevel level,
            ServerPlayer.RespawnConfig respawnConfig,
            boolean useCharge,
            CallbackInfoReturnable<Optional<ServerPlayer.RespawnPosAngle>> cir
    ) {
        if (respawnConfig == null) {
            cir.setReturnValue(Optional.empty());
            return;
        }
        LevelData.RespawnData respawnData = respawnConfig.respawnData();
        BlockPos blockpos = respawnData.pos();
        boolean forced = respawnConfig.forced();
        BlockState blockstate = level.getBlockState(blockpos);
        Block block = blockstate.getBlock();

        if (block instanceof CampfireBlock && ModConfig.World.Campfires.RESPAWN.getAsBoolean()) {
            if (blockstate.getValue(CampfireBlock.LIT) && level.dimension().equals(Level.OVERWORLD)) {
                Optional<Vec3> standUpPos = RespawnAnchorBlock.findStandUpPosition(
                        EntityTypes.PLAYER,
                        level,
                        blockpos
                );

                if (standUpPos.isPresent()) {
                    cir.setReturnValue(
                            standUpPos.map(pos -> ServerPlayer.RespawnPosAngle.of(pos, blockpos, 0.0F))
                    );
                    return;
                }
            }

            if (!forced) {
                cir.setReturnValue(Optional.empty());
            }
        }
    }
}
