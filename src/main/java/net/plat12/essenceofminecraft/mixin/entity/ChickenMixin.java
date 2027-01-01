package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BiConsumer;

import static net.plat12.essenceofminecraft.util.ModUtils.consumeGrass;

@Mixin(Chicken.class)
public class ChickenMixin {

    @Redirect(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/chicken/Chicken;dropFromGiftLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/BiConsumer;)Z"
            )
    )
    private boolean eomc$requireGrassToLay(Chicken self, ServerLevel serverLevel, ResourceKey<LootTable> lootTable, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        if (!ModConfig.Progression.Homesteading.ENABLE_HUSBANDRY_REWORK.get()) {
            return self.dropFromGiftLootTable(serverLevel, lootTable, biConsumer);
        }
        return self.level() instanceof ServerLevel && consumeGrass(self) &&
                self.dropFromGiftLootTable(serverLevel, lootTable, (l, s) -> {
                    s.set(ModDataComponents.FERTILIZED, Unit.INSTANCE);
                    biConsumer.accept(l, s);
                });
    }


}
