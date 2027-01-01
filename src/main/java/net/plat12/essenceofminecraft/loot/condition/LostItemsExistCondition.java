package net.plat12.essenceofminecraft.loot.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.util.savedata.LostItemsSaveData;
import org.jspecify.annotations.Nullable;


public class LostItemsExistCondition implements LootItemCondition {

    public static final MapCodec<LostItemsExistCondition> CODEC = MapCodec.unit(new LostItemsExistCondition());

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        return null;
    }

    @Override
    public boolean test(LootContext context) {
        return LostItemsSaveData.getOrCreate(context.getLevel()).hasItems();
    }

    @Override
    public void validate(ValidationContext context) {
    }
}
