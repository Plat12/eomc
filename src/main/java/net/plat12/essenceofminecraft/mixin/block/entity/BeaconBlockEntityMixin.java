package net.plat12.essenceofminecraft.mixin.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.savedata.BeaconCodesSaveData;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin implements ModUtils.BeaconAccessor {
    @Shadow
    @Final
    private static int MAX_LEVELS;

    @Shadow
    private List<BeaconBeamOwner.Section> beamSections;

    @Shadow
    private int levels;

    @Override
    public boolean eomc$isMaxLevel() {
        return this.levels >= MAX_LEVELS;
    }

    @Inject(method = "tick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;beamSections:Ljava/util/List;",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private static void eomc$updateBeaconCode(Level level, BlockPos pos, BlockState selfState, BeaconBlockEntity entity, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        BeaconBlockEntityMixin beacon = (BeaconBlockEntityMixin) (Object) entity;
        if (beacon.levels < MAX_LEVELS && beacon.beamSections.size() > 1) return;
        BeaconCodesSaveData.getOrCreate(serverLevel).updateBeacon(pos, beacon.beamSections);
    }

    @Inject(method = "tick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;levels:I",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private static void eomc$removeIncompleteBeaconCode(Level level, BlockPos pos, BlockState selfState, BeaconBlockEntity entity, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel)
                || ((BeaconBlockEntityMixin) (Object) entity).levels >= MAX_LEVELS) return;
        BeaconCodesSaveData.getOrCreate(serverLevel).removeBeacon(pos);
    }
}
