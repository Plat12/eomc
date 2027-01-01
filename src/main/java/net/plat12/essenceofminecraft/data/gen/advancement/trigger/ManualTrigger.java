package net.plat12.essenceofminecraft.data.gen.advancement.trigger;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class ManualTrigger extends SimpleCriterionTrigger<ManualTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, String id) {
        this.trigger(player, instance -> instance.id.equals(id));
    }

    public record TriggerInstance(
            String id) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = Codec.STRING.xmap(TriggerInstance::new, TriggerInstance::id);

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return Optional.empty();
        }
    }
}
