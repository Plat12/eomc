package net.plat12.essenceofminecraft.data.gen.advancement.trigger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.*;
import java.util.stream.StreamSupport;

public class StatsTrigger extends SimpleCriterionTrigger<StatsTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }


    public void trigger(ServerPlayer player) {
        this.trigger(player, i -> i.trigger(player));
    }

    public interface StatSource {

        Codec<Stat<?>> STAT_CODEC = Codec.STRING.comapFlatMap(
                name -> {
                    // name format: "stattype_ns.stattype_path:value_ns.value_path"
                    int colon = name.indexOf(':');
                    if (colon < 0) return DataResult.error(() -> "Invalid stat name: " + name);

                    String typePart = name.substring(0, colon).replace('.', ':');
                    String valuePart = name.substring(colon + 1).replace('.', ':');

                    Identifier typeKey = Identifier.tryParse(typePart);
                    Identifier valueKey = Identifier.tryParse(valuePart);
                    if (typeKey == null) return DataResult.error(() -> "Invalid stat type key: " + typePart);
                    if (valueKey == null) return DataResult.error(() -> "Invalid stat value key: " + valuePart);

                    StatType<?> statType = BuiltInRegistries.STAT_TYPE.get(typeKey).map(Holder.Reference::value).orElse(null);
                    if (statType == null) return DataResult.error(() -> "Unknown stat type: " + typeKey);

                    return lookupStat(statType, valueKey);
                },
                ObjectiveCriteria::getName
        );
        Codec<StatSource> CODEC = Codec.STRING.dispatch(
                "type",
                source -> switch (source) {
                    case Standard ignored -> "standard";
                    case Custom ignored -> "custom";
                    case WholeType ignored -> "whole_type";
                    case WholeTypeButOnlyBlockItems ignored -> "whole_type_block_items";
                    default -> throw new IllegalStateException("Unknown StatSource: " + source);
                },
                type -> switch (type) {
                    case "standard" -> Standard.CODEC.fieldOf("standard");
                    case "custom" -> Custom.CODEC.fieldOf("custom");
                    case "whole_type" -> WholeType.CODEC.fieldOf("whole_type");
                    case "whole_type_block_items" -> WholeTypeButOnlyBlockItems.CODEC.fieldOf("whole_type_block_items");
                    default -> throw new IllegalStateException("Unknown type: " + type);
                }
        );

        @SuppressWarnings("unchecked")
        private static <T> DataResult<Stat<?>> lookupStat(StatType<T> type, Identifier valueKey) {
            Registry<T> registry = type.getRegistry();
            T value = registry.get(valueKey).map(Holder.Reference::value).orElse(null);
            if (value == null) return DataResult.error(() -> "Unknown stat value: " + valueKey + " in "
                    + BuiltInRegistries.STAT_TYPE.getKey(type));
            return DataResult.success(type.get(value));
        }

        int get(ServerStatsCounter statsCounter);

        record Standard(Set<Stat<?>> stats) implements StatSource {

            static final Codec<Standard> CODEC = RecordCodecBuilder.create(i -> i.group(
                    STAT_CODEC.listOf()
                            .xmap(list -> (Set<Stat<?>>) new HashSet<>(list), List::copyOf)
                            .fieldOf("stats")
                            .forGetter(Standard::stats)
            ).apply(i, Standard::new));

            @Override
            public int get(ServerStatsCounter statsCounter) {
                return stats.stream().filter(Objects::nonNull).mapToInt(statsCounter::getValue).sum();
            }
        }

        record Custom(Set<Identifier> stats) implements StatSource {

            static final Codec<Custom> CODEC = RecordCodecBuilder.create(i -> i.group(
                    Identifier.CODEC.listOf()
                            .xmap(list -> (Set<Identifier>) new HashSet<>(list), List::copyOf)
                            .fieldOf("stats")
                            .forGetter(Custom::stats)
            ).apply(i, Custom::new));

            @Override
            public int get(ServerStatsCounter statsCounter) {
                return stats.stream()
                        .filter(Objects::nonNull)
                        .mapToInt(s -> {
                            Identifier value = Stats.CUSTOM.getRegistry()
                                    .get(Identifier.fromNamespaceAndPath(s.getNamespace(), s.getPath()))
                                    .map(Holder.Reference::value)
                                    .orElse(null);
                            if (value == null) {
                                return 0;
                            }
                            return statsCounter.getValue(Stats.CUSTOM.get(value));
                        })
                        .sum();
            }
        }

        record WholeType(StatType<?> type) implements StatSource {

            static final Codec<WholeType> CODEC = RecordCodecBuilder.create(i -> i.group(
                    BuiltInRegistries.STAT_TYPE.byNameCodec()
                            .fieldOf("stat_type")
                            .forGetter(WholeType::type)
            ).apply(i, WholeType::new));

            @Override
            public int get(ServerStatsCounter statsCounter) {
                return StreamSupport.stream(type.spliterator(), false).mapToInt(statsCounter::getValue).sum();
            }
        }

        record WholeTypeButOnlyBlockItems(StatType<Item> type) implements StatSource {

            static final Codec<WholeTypeButOnlyBlockItems> CODEC = RecordCodecBuilder.create(i -> i.group(
                    BuiltInRegistries.STAT_TYPE.byNameCodec()
                            .fieldOf("stat_type")
                            .forGetter(WholeTypeButOnlyBlockItems::type)
            ).apply(i, t -> new WholeTypeButOnlyBlockItems((StatType<Item>) t)));

            @Override
            public int get(ServerStatsCounter statsCounter) {
                return StreamSupport.stream(type.spliterator(), false)
                        .filter(t -> t.getValue() instanceof BlockItem)
                        .mapToInt(statsCounter::getValue).sum();
            }
        }
    }

    public record TriggerInstance(StatSource source, int threshold) implements SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(i -> i.group(
                StatSource.CODEC.fieldOf("source").forGetter(TriggerInstance::source),
                Codec.INT.fieldOf("threshold").forGetter(TriggerInstance::threshold)
        ).apply(i, TriggerInstance::new));

        public boolean trigger(ServerPlayer player) {
            return source.get(player.getStats()) >= threshold;
        }

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return Optional.empty();
        }
    }

}
