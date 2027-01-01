package net.plat12.essenceofminecraft.data.component;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.component.components.*;
import net.plat12.essenceofminecraft.data.component.components.canvas.Canvas;
import net.plat12.essenceofminecraft.data.component.components.canvas.Paint;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSong;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathQueue;
import net.plat12.essenceofminecraft.item.items.OreNoduleItem;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;
import net.plat12.essenceofminecraft.util.container.PiggyBankItemHandler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PiggyBankItemHandler>> PIGGY_BANK_DATA =
            register("piggy_bank_data", PiggyBankItemHandler.CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WineData>> WINE_DATA =
            register("wine_data", WineData.CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CaskData>> CASK_DATA =
            register("cask_data", CaskData.CODEC);


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> SALTED =
            register("salted", Unit.CODEC, Unit.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> WAS_RANDOMLY_ENCHANTED =
            register("was_randomly_enchanted", Unit.CODEC, Unit.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ESSENCE_USED_TO_ENCHANT =
            register("essence_used_to_enchant", Codec.INT, ByteBufCodecs.INT);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> INSTRUMENT_MODE =
            register("instrument_mode", Codec.INT, ByteBufCodecs.INT);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GrapplingCrossbowState>> GRAPPLING_CROSSBOW_STATE =
            register("grappling_crossbow_state", StringRepresentable.fromEnum(GrapplingCrossbowState::values));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> GRAPPLING_CROSSBOW_HOOK =
            register("grappling_crossbow_hook", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SerializableItemStack>> STORED_ITEM =
            register("stored_item", SerializableItemStack.CODEC, SerializableItemStack.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> HONING_AMOUNT =
            register("honing_amount", Codec.FLOAT, ByteBufCodecs.FLOAT);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<InnateEnchantment>> INNATE_ENCHANTMENT =
            register("innate_enchantment", InnateEnchantment.CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<OreNoduleItem.State>> ORE_NODULE_STATE =
            register("ore_nodule_state", OreNoduleItem.State.CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ArrowParts>> ARROW_PARTS =
            register("arrow_parts", ArrowParts.CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ArmorStandState>> ARMOR_STAND_STATE =
            register("armor_stand_state", ArmorStandState.CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DeathQueue>> STORED_DEATHS =
            register("stored_deaths", DeathQueue.CODEC, DeathQueue.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MultiLodestoneTracker>> MULTI_LODESTONE_TRACKER =
            register("multi_lodestone_tracker", MultiLodestoneTracker.CODEC);


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<NoteBlockSong>> NOTE_BLOCK_SONG =
            register("note_block_song", NoteBlockSong.CODEC, NoteBlockSong.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Paint>> PAINT =
            register("paint", Paint.CODEC, Paint.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Canvas>> CANVAS =
            register("canvas", Canvas.CODEC, Canvas.STREAM_CODEC);


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> STORED_DAMAGE =
            register("stored_damage", Codec.FLOAT, ByteBufCodecs.FLOAT);


    private static final Map<DeferredHolder<DataComponentType<?>, ?>, AddToTooltip<?>> DEFERRED_TOOLTIP_HANDLERS = new HashMap<>();
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Component>>> STORED_ALLAYS =
            registerWithTooltip("stored_allays", builder -> builder.persistent(ComponentSerialization.CODEC.listOf()).networkSynchronized(
                            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list())),
                    (value, context, tooltipAdder,
                     flag, componentGetter) -> tooltipAdder.accept(Component.literal(
                            "☀".repeat(value.size())).withStyle(ChatFormatting.AQUA))
            );


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ELECTRIC_CHARGE =
            registerWithTooltip("electric_charge", builder -> builder.persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT),
                    (value, context, tooltipAdder,
                     flag, componentGetter) -> tooltipAdder.accept(pluralTranslatable(
                            "tooltip.essenceofminecraft.charged", value).withStyle(ChatFormatting.YELLOW)));


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_ESSENCE =
            registerWithTooltip("stored_essence", builder -> builder.persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT),
                    (value, context, tooltipAdder,
                     flag, componentGetter) -> tooltipAdder.accept(Component.translatable(
                            "tooltip.essenceofminecraft.stored_essence", value).withStyle(ChatFormatting.DARK_PURPLE)));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> FERTILIZED =
            registerWithTooltip("fertilized", builder -> builder.persistent(Unit.CODEC)
                            .networkSynchronized(Unit.STREAM_CODEC),
                    (value, context, tooltipAdder,
                     flag, componentGetter) -> tooltipAdder.accept(Component.translatable(
                            "tooltip.essenceofminecraft.fertilized").withStyle(ChatFormatting.GRAY)));
    private static Map<DataComponentType<?>, AddToTooltip<?>> tooltipHandlers = null;

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name,
                                                                                           UnaryOperator<DataComponentType.Builder<T>> builderOperator) {

        return DATA_COMPONENT_TYPES.register(name, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name, Codec<T> codec) {
        return register(name, b -> b.persistent(codec));
    }

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name, Codec<T> codec,
                                                                                           StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        return register(name, b -> b.persistent(codec).networkSynchronized(streamCodec));
    }


    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }


    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> registerWithTooltip(
            String name,
            UnaryOperator<DataComponentType.Builder<T>> builderOperator,
            AddToTooltip<T> tooltipLogic) {

        DeferredHolder<DataComponentType<?>, DataComponentType<T>> holder = register(name, builderOperator);
        DEFERRED_TOOLTIP_HANDLERS.put(holder, tooltipLogic);

        return holder;
    }

    public static Map<DataComponentType<?>, AddToTooltip<?>> getTooltipHandlers() {
        if (tooltipHandlers == null) {
            tooltipHandlers = new HashMap<>();
            DEFERRED_TOOLTIP_HANDLERS.forEach((holder, handler) ->
                    tooltipHandlers.put(holder.get(), handler)
            );
        }
        return tooltipHandlers;
    }

    @FunctionalInterface
    public interface AddToTooltip<T> {
        void addToTooltip(T value, Item.TooltipContext context, Consumer<Component> tooltipAdder,
                          TooltipFlag flag, DataComponentGetter componentGetter);
    }


}
