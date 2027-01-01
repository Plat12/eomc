package net.plat12.essenceofminecraft.mixin.block.entity;

import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.block.entity.LecternBlockEntity$1")
public interface LecternContainerAccessor {
    @Accessor("this$0")
    LecternBlockEntity eomc$getLecternBlockEntity();
}
