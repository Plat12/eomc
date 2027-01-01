package net.plat12.essenceofminecraft.data.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.plat12.essenceofminecraft.data.attachment.attachments.CopperGolemMemory;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.data.attachment.attachments.PersistedItems;
import net.plat12.essenceofminecraft.data.attachment.attachments.RescuerPos;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;

import java.util.Optional;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;

public class ModDataAttachments {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD_ID);


    public static final Supplier<AttachmentType<Float>> ARROW_RETURN_ACCELERATION = ATTACHMENT_TYPES.register("arrow_return_acceleration",
            () -> AttachmentType.builder(() -> 1.0F).sync(ByteBufCodecs.FLOAT)
                    .serialize(Codec.FLOAT.fieldOf("arrow_return_acceleration")).build());

    public static final Supplier<AttachmentType<Float>> ARROW_HOMING_POWER = ATTACHMENT_TYPES.register("arrow_homing_power",
            () -> AttachmentType.builder(() -> 1.0F)
                    .serialize(Codec.FLOAT.fieldOf("arrow_homing_power")).sync(ByteBufCodecs.FLOAT).build());


    public static final Supplier<AttachmentType<Owner>> OWNER = ATTACHMENT_TYPES.register("owner",
            () -> AttachmentType.<Owner>builder(() -> null)
                    .serialize(Owner.CODEC.fieldOf("owner")).copyOnDeath().build());


    public static final Supplier<AttachmentType<Boolean>> NO_DROP_LOOT = ATTACHMENT_TYPES.register("no_drop_loot",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("no_drop_loot")).sync(ByteBufCodecs.BOOL).build());


    public static final Supplier<AttachmentType<RescuerPos>> RESCUER_POSITION = ATTACHMENT_TYPES.register("rescuer_position",
            () -> AttachmentType.builder(() -> RescuerPos.NULL)
                    .serialize(RescuerPos.CODEC.fieldOf("rescuer_position")).sync(RescuerPos.STREAM_CODEC).copyOnDeath().build());

    public static final Supplier<AttachmentType<Long>> EVENT_TIMESTAMP = ATTACHMENT_TYPES.register("event_timestamp",
            () -> AttachmentType.builder(() -> -1L)
                    .serialize(Codec.LONG.fieldOf("event_timestamp")).sync(ByteBufCodecs.LONG).build());


    public static final Supplier<AttachmentType<Long>> ENDERMAN_CURSE = ATTACHMENT_TYPES.register("enderman_curse",
            () -> AttachmentType.builder(() -> -1L)
                    .serialize(Codec.LONG.fieldOf("enderman_curse")).sync(ByteBufCodecs.LONG).build());


    public static final Supplier<AttachmentType<Float>> HEALTH_BEFORE_DEATH = ATTACHMENT_TYPES.register("health_before_death",
            () -> AttachmentType.builder(() -> -1f)
                    .serialize(Codec.FLOAT.fieldOf("health_before_death")).sync(ByteBufCodecs.FLOAT).build());

    public static final Supplier<AttachmentType<Optional<Vec3>>> FORCED_TARGET = ATTACHMENT_TYPES.register("forced_target",
            () -> AttachmentType.<Optional<Vec3>>builder(Optional::empty)
                    .serialize(Codec.optionalField("forced_target", Vec3.CODEC, true))
                    .sync(ByteBufCodecs.optional(Vec3.STREAM_CODEC)).build());


    public static final Supplier<AttachmentType<CopperGolemMemory>> COPPER_GOLEM_MEMORY = ATTACHMENT_TYPES.register("copper_golem_memory",
            () -> AttachmentType.builder(CopperGolemMemory::create)
                    .serialize(CopperGolemMemory.CODEC.fieldOf("copper_golem_memory")).build());

    public static final Supplier<AttachmentType<PersistedItems>> PERSISTED_ITEMS = ATTACHMENT_TYPES.register("persisted_items",
            () -> AttachmentType.builder(PersistedItems::empty)
                    .serialize(PersistedItems.CODEC.fieldOf("persisted_items")).sync(PersistedItems.STREAM_CODEC).copyOnDeath().build());


    public static final Supplier<AttachmentType<SmartAi>> SMART_AI = ATTACHMENT_TYPES.register("smart_ai",
            () -> AttachmentType.<SmartAi>builder(() -> null)
                    .serialize(SmartAi.CODEC.fieldOf("smart_ai")).build());

    public static final Supplier<AttachmentType<Float>> SMART_AI_DIFFICULTY = ATTACHMENT_TYPES.register("smart_ai_difficulty",
            () -> AttachmentType.builder(() -> 0F)
                    .serialize(Codec.FLOAT.fieldOf("smart_ai_difficulty")).build());


    public static void register(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
    }



}

