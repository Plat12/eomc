package net.plat12.essenceofminecraft.sound;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

import java.util.Optional;
import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, EssenceOfMinecraft.MOD_ID);

    public static final Supplier<SoundEvent> FLOORBOARD_CREAK = register("floorboard_creak");

    public static final Supplier<SoundEvent> ACCUMULATOR_AMBIENT = register("accumulator_ambient");

    public static final Supplier<SoundEvent> CHALK_WRITE = register("chalk_write");

    public static final Supplier<SoundEvent> CHALK_ERASE = register("chalk_erase");

    public static final ResourceKey<BlockSoundSet> CHALK = ResourceKey.create(Registries.BLOCK_SOUND_SET, EssenceOfMinecraft.modIdentifier("chalk"));

    public static final ResourceKey<BlockSoundSet> CANVAS = ResourceKey.create(Registries.BLOCK_SOUND_SET, EssenceOfMinecraft.modIdentifier("canvas"));

    public static final Supplier<SoundEvent> CHALK_CHANGE = register("chalk_change");
    public static final Supplier<SoundEvent> SHATTERPLATE_SMASH = register("shatterplate_smash");
    public static final Supplier<SoundEvent> DOOR_KNOCK = register("door_knock");
    public static final Supplier<SoundEvent> DOOR_KNOCK_ANGRY = register("door_knock_angry");
    public static final Supplier<SoundEvent> WINDOW_TAP = register("window_tap");
    public static final Supplier<SoundEvent> MOONSTONE_BREAK = register("moonstone_break");
    public static final Supplier<SoundEvent> MOONSTONE_PLACE = register("moonstone_place");
    public static final Supplier<SoundEvent> MOONSTONE_HIT = register("moonstone_hit");
    public static final Supplier<SoundEvent> MOONSTONE_FALL = register("moonstone_fall");
    public static final Supplier<SoundEvent> MOONSTONE_STEP = register("moonstone_step");
    public static final ResourceKey<BlockSoundSet> MOONSTONE = ResourceKey.create(Registries.BLOCK_SOUND_SET, EssenceOfMinecraft.modIdentifier("moonstone"));
    public static final Supplier<SoundEvent> CASK_CORK_POP = register("cask_cork_pop");
    public static final Supplier<SoundEvent> CASK_BUBBLE = register("cask_bubble");
    public static final Supplier<SoundEvent> COPPER_POT_BOIL = register("copper_pot_boil");
    public static final Supplier<SoundEvent> COPPER_POT_BOIL_STRONG = register("copper_pot_boil_strong");
    public static final Supplier<SoundEvent> CROOK_PULL = register("crook_pull");
    public static final Supplier<SoundEvent> CROOK_PUSH = register("crook_push");
    public static final Supplier<SoundEvent> ZAPPED_SPIKE_HIT = register("zapped_spike_hit");
    public static final Supplier<SoundEvent> ZAPPED_SPIKE_THROW = register("zapped_spike_throw");
    public static final Supplier<SoundEvent> ARROW_RETURN = register("arrow_return");
    public static final Supplier<SoundEvent> ARROW_HOMING = register("arrow_homing");
    public static final Supplier<SoundEvent> SHIELD_REBOUND = register("shield_rebound");
    public static final Supplier<SoundEvent> ENCHANTMENT_DISCOVERY = register("enchantment_discovery");
    public static final Supplier<SoundEvent> BOOK_PAGE_FLIP = register("book_page_flip");
    public static final Supplier<SoundEvent> BOOK_CLOSE = register("book_close");
    public static final Supplier<SoundEvent> BOOK_OPEN = register("book_open");
    public static final Supplier<SoundEvent> REVENANT_FORM = register("revenant_form");
    public static final Supplier<SoundEvent> DODGE = register("dodge");
    public static final Supplier<SoundEvent> BLAST_FURNACE_IGNITION = register("blast_furnace_ignition");
    public static final Supplier<SoundEvent> BLAST_FURNACE_BLASTING = register("blast_furnace_blasting");
    public static final Supplier<SoundEvent> BLAST_FURNACE_BLASTING_SOUL = register("blast_furnace_blasting_soul");
    public static final Supplier<SoundEvent> BLAST_FURNACE_START_SOUL = register("blast_furnace_start_soul");
    public static final Supplier<SoundEvent> BLAST_FURNACE_STOP = register("blast_furnace_stop");
    public static final Supplier<SoundEvent> BLAST_FURNACE_ABORT = register("blast_furnace_abort");
    public static final Supplier<SoundEvent> BLAST_FURNACE_BOOTUP = register("blast_furnace_bootup");
    public static final Supplier<SoundEvent> CRUCIBLE_OPEN = register("crucible_open");
    public static final Supplier<SoundEvent> CRUCIBLE_CLOSE = register("crucible_close");
    public static final Supplier<SoundEvent> CRUCIBLE_OPEN_JOKE = register("crucible_open_joke");
    public static final Supplier<SoundEvent> CRUCIBLE_TRANSFER = register("crucible_transfer");

    public static final Supplier<SoundEvent> ORE_NODULE_CRACK_WEAK = register("nodule_crack_weak");
    public static final Supplier<SoundEvent> ORE_NODULE_CRACK_NORMAL = register("nodule_crack_normal");
    public static final Supplier<SoundEvent> ORE_NODULE_CRACK_INTENSE = register("nodule_crack_intense");
    public static final Supplier<SoundEvent> ORE_NODULE_UPGRADE_WEAK = register("nodule_upgrade_weak");
    public static final Supplier<SoundEvent> ORE_NODULE_UPGRADE_NORMAL = register("nodule_upgrade_normal");
    public static final Supplier<SoundEvent> ORE_NODULE_UPGRADE_INTENSE = register("nodule_upgrade_intense");
    public static final Supplier<SoundEvent> ORE_NODULE_OPEN = register("nodule_open");

    public static final Supplier<SoundEvent> SIFTER_FAIL = register("sifter_fail");
    public static final Supplier<SoundEvent> SIFTER_COMPLETE = register("sifter_complete");
    public static final Supplier<SoundEvent> SIFTER_SUCCESS = register("sifter_success");
    public static final Supplier<SoundEvent> ECHO_SHARD_PING = register("echo_shard_ping");

    public static final Supplier<SoundEvent> COPPER_HORN_LOW = register("copper_horn_low");
    public static final Supplier<SoundEvent> COPPER_HORN_MID = register("copper_horn_mid");
    public static final Supplier<SoundEvent> COPPER_HORN_HIGH = register("copper_horn_high");

    public static final Supplier<SoundEvent> COPPER_TRUMPET = register("copper_trumpet");
    public static final Supplier<SoundEvent> COPPER_TRUMPET_EXPOSED = register("copper_trumpet_exposed");
    public static final Supplier<SoundEvent> COPPER_TRUMPET_WEATHERED = register("copper_trumpet_weathered");
    public static final Supplier<SoundEvent> COPPER_TRUMPET_OXIDIZED = register("copper_trumpet_oxidized");
    public static final Supplier<SoundEvent> INSTRUMENT_SWITCH = register("instrument_switch");

    public static final Supplier<SoundEvent> WRENCH = register("wrench");
    public static final Supplier<SoundEvent> WRENCH_SWITCH = register("wrench_switch");

    public static final Supplier<SoundEvent> UNDEATH = register("undeath");
    public static final Supplier<SoundEvent> RAISER_STEP = register("raiser_step");
    public static final Supplier<SoundEvent> RAISER_REMOVE_DEATH = register("raiser_remove_death");
    public static final Supplier<SoundEvent> RAISER_DEATH = register("raiser_death");
    public static final Supplier<SoundEvent> RAISER_THROB = register("raiser_throb");
    public static final Supplier<SoundEvent> RAISER_ADD_DEATH = register("raiser_add_death");
    public static final Supplier<SoundEvent> RAISER_REVIVE = register("raiser_revive");
    public static final Supplier<SoundEvent> RAISER_REVIVE_CHARGE = register("raiser_revive_charge");
    public static final Supplier<SoundEvent> RAISER_HURT = register("raiser_hurt");
    public static final Supplier<SoundEvent> RAISER_AMBIENT = register("raiser_ambient");
    public static final Supplier<SoundEvent> RAISER_CONVERT = register("raiser_convert");
    public static final Supplier<SoundEvent> DISC_RECORD = register("disc_record");
    public static final Supplier<SoundEvent> FRACTURE = register("fracture");
    public static final Supplier<SoundEvent> RESCUER_SET = register("rescuer_set");
    public static final Supplier<SoundEvent> RESCUER_RESCUE = register("rescuer_rescue");
    public static final Supplier<SoundEvent> END_PORTAL_AMBIENT = register("end_portal");
    public static final Supplier<SoundEvent> PAINT_USE = register("paint_use");
    public static final Supplier<SoundEvent> PAINT_BREAK = register("paint_break");
    public static final Supplier<SoundEvent> VOID_GLASS_DECAY = register("void_glass_decay");
    public static final Supplier<SoundEvent> VOID_GLASS_BREAK = register("void_glass_break");
    public static final ResourceKey<BlockSoundSet> VOID_GLASS = ResourceKey.create(Registries.BLOCK_SOUND_SET, EssenceOfMinecraft.modIdentifier("void_glass"));
    public static final Supplier<SoundEvent> ENDERMITE_DUPLICATE = register("endermite_duplicate");
    public static final Supplier<SoundEvent> ENDERMITE_IDLE = register("endermite_idle");
    public static final Supplier<SoundEvent> ENDERMITE_HURT = register("endermite_hurt");
    public static final Supplier<SoundEvent> ENDERMITE_DEATH = register("endermite_death");
    public static final Supplier<SoundEvent> END_LIGHTNING_IMPACT = register("end_lightning_impact");
    public static final Supplier<SoundEvent> END_LIGHTNING_THUNDER = register("end_lightning_thunder");
    public static final Supplier<SoundEvent> END_LIGHTNING_CHARGE = register("end_lightning_charge");

    public static final Supplier<SoundEvent> RUNESTONE_CHANGE = register("runestone_change");
    public static final Supplier<SoundEvent> RUNESTONE_ACTIVATE = register("runestone_activate");
    public static final Supplier<SoundEvent> RUNESTONE_DEACTIVATE = register("runestone_deactivate");
    public static final Supplier<SoundEvent> VOID_GLASS_CHARGE = register("void_glass_charge");
    public static final Supplier<SoundEvent> VOID_GLASS_HUM = register("void_glass_hum");
    public static final Supplier<SoundEvent> VOID_GLASS_SENSE = register("void_glass_sense");


    public static final Supplier<SoundEvent> ABDUCTOR_IDLE = register("abductor_idle");
    public static final Supplier<SoundEvent> ABDUCTOR_ATTACKING_IDLE = register("abductor_attacking_idle");
    public static final Supplier<SoundEvent> ABDUCTOR_TELEPORT = register("abductor_teleport");
    public static final Supplier<SoundEvent> ABDUCTOR_HURT = register("abductor_hurt");
    public static final Supplier<SoundEvent> ABDUCTOR_DEATH = register("abductor_death");
    public static final Supplier<SoundEvent> ABDUCTOR_PULL_CHARGE = register("abductor_pull_charge");
    public static final Supplier<SoundEvent> ABDUCTOR_PUSH_CHARGE = register("abductor_push_charge");
    public static final Supplier<SoundEvent> ABDUCTOR_PUSH = register("abductor_push");
    public static final Supplier<SoundEvent> ABDUCTOR_PULL = register("abductor_pull");


    public static final Supplier<SoundEvent> BLAST_FURNACE_SUPERHEAT = register("blast_furnace_superheat");
    public static final Supplier<SoundEvent> BLAST_FURNACE_SUPERHEAT_END = register("blast_furnace_superheat_end");
    public static final Supplier<SoundEvent> BLAST_FURNACE_BLASTING_SUPERHEATED = register("blast_furnace_blasting_superheated");
    public static final Supplier<SoundEvent> NIGHT_ESSENCE = register("night_essence");
    public static final Supplier<SoundEvent> TRANQUILGLASS_HUM = register("tranquilglass_hum");
    public static final Supplier<SoundEvent> BEACON_TRAVEL = register("beacon_travel");
    public static final Supplier<SoundEvent> FRESCO_PLACE = register("fresco_place");
    public static final Supplier<SoundEvent> FRESCO_ROTATE = register("fresco_rotate");
    public static final Supplier<SoundEvent> SNAULT_OPEN = register("snault_open");
    public static final Supplier<SoundEvent> SNAULT_CLOSE = register("snault_close");
    public static final Supplier<SoundEvent> SNAULT_INSERT = register("snault_insert");
    public static final Supplier<SoundEvent> SNAULT_PICK_UP = register("snault_pick_up");
    public static final Supplier<SoundEvent> SNAULT_SHATTER = register("snault_shatter");
    public static final Supplier<SoundEvent> FIREFLY_JAR_OPEN = register("firefly_jar_open");
    public static final Supplier<SoundEvent> FIREFLY_JAR_CLOSE = register("firefly_jar_close");
    public static final Supplier<SoundEvent> FIREFLY_JAR_CATCH = register("firefly_jar_catch");
    public static final Supplier<SoundEvent> FIREFLY_JAR_RELEASE = register("firefly_jar_release");
    public static final Supplier<SoundEvent> FILTER_OPEN = register("filter_open");
    public static final Supplier<SoundEvent> FILTER_CLOSE = register("filter_close");
    public static final Supplier<SoundEvent> FILTER_INVERT = register("filter_invert");
    public static final Supplier<SoundEvent> COPPER_COMPONENT_ON = register("copper_component_on");
    public static final Supplier<SoundEvent> COPPER_COMPONENT_OFF = register("copper_component_off");
    public static final Supplier<SoundEvent> COPPER_COMPONENT_SWITCH = register("copper_component_switch");
    public static final Supplier<SoundEvent> COPPER_EVALUATOR_HMM = register("copper_evaluator_hmm");
    public static final Supplier<SoundEvent> POWDER_KEG_FIZZ = register("powder_keg_fizz");
    public static final Supplier<SoundEvent> POWDER_KEG_FILL = register("powder_keg_fill");
    public static final Supplier<SoundEvent> POWDER_KEG_EMPTY = register("powder_keg_empty");
    public static final Supplier<SoundEvent> CASK_OPEN = register("cask_open");
    public static final Supplier<SoundEvent> CASK_CLOSE = register("cask_close");
    public static final Supplier<SoundEvent> CASK_SEAL = register("cask_seal");
    public static final Supplier<SoundEvent> CASK_POUR = register("cask_pour");
    public static final Supplier<SoundEvent> ACCUMULATOR_BURST = register("accumulator_burst");
    public static final Supplier<SoundEvent> ACCUMULATOR_REPAIR = register("accumulator_repair");
    public static final Supplier<SoundEvent> LIGHTNING_ROD_SHATTER = register("lightning_rod_shatter");
    public static final Supplier<SoundEvent> RUNESTONE_TELEPORT = register("runestone_teleport");
    public static final Supplier<SoundEvent> SPIKY_PRICK = register("spiky_prick");
    public static final Holder<SoundEvent> VAULT_1 = register("vault_1");
    public static final Holder<SoundEvent> VAULT_2 = register("vault_2");
    public static final Holder<SoundEvent> VAULT_3 = register("vault_3");
    public static final Supplier<SoundEvent> TINCTORIA_HARVEST = register("tinctoria_harvest");
    public static final Supplier<SoundEvent> BALL_THROW = register("ball_throw");
    public static final Supplier<SoundEvent> BALL_BOUNCE = register("ball_bounce");
    public static final Supplier<SoundEvent> BALL_ROLL = register("ball_roll");
    public static final Supplier<SoundEvent> ARROW_BOUNCE = register("arrow_bounce");
    public static final Supplier<SoundEvent> ARROW_FISH = register("arrow_fish");
    public static final Supplier<SoundEvent> CANVAS_PLACE = register("canvas_place");
    public static final Supplier<SoundEvent> CANVAS_BREAK = register("canvas_break");
    public static final Holder<SoundEvent> ANCIENT_ARMOR_EQUIP = register("ancient_armor_equip");
    public static final Holder<SoundEvent> BANNER_EQUIP = register("banner_equip");
    public static final Supplier<SoundEvent> SAWDUST_IGNITE = register("sawdust_ignite");
    public static final Supplier<SoundEvent> DUST_SPREAD = register("dust_spread");
    public static final Supplier<SoundEvent> SOUL_POWDER_SPREAD = register("soul_powder_spread");
    public static final Supplier<SoundEvent> SOULSTONE_CRUMBLE = register("soulstone_crumble");
    public static final Supplier<SoundEvent> HAMMERBLEND_SLAM = register("hammerblend_slam");
    public static final Supplier<SoundEvent> HAMMERBLEND_CLANG = register("hammerblend_clang");
    public static final Supplier<SoundEvent> FLAGSTONE_CARVE = register("flagstone_carve");
    public static final Supplier<SoundEvent> FLETCHING_TABLE_USE = register("fletching_table_use");
    public static final Supplier<SoundEvent> RECORDING_JUKEBOX_INSERT = register("recording_jukebox_insert");
    public static final Supplier<SoundEvent> CHALK_GLIMMER = register("chalk_glimmer");
    public static final Supplier<SoundEvent> ARMOR_STAND_SHIFT = register("armor_stand_shift");
    public static final Supplier<SoundEvent> ARMOR_STAND_BASE = register("armor_stand_base");
    public static final Supplier<SoundEvent> SIFTER_GRAVEL = register("sifter_gravel");
    public static final Supplier<SoundEvent> ZAPPED_SPIKE_SHATTER = register("zapped_spike_shatter");


    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(EssenceOfMinecraft.modIdentifier(name)));
    }

    public static void bootstrapBlockSoundSets(BootstrapContext<BlockSoundSet> context) {
        context.register(CHALK, new BlockSoundSet(SoundEvents.STONE
                .withBreak(soundHolder(CHALK_ERASE.get())).withPlace(soundHolder(CHALK_WRITE.get()))));
        context.register(CANVAS, new BlockSoundSet(SoundEvents.WOOD
                .withBreak(soundHolder(CANVAS_BREAK.get())).withPlace(soundHolder(CANVAS_PLACE.get()))));
        context.register(MOONSTONE, new BlockSoundSet(1f, 1f, soundHolder(MOONSTONE_BREAK.get()), soundHolder(MOONSTONE_STEP.get()),
                soundHolder(MOONSTONE_PLACE.get()), soundHolder(MOONSTONE_HIT.get()), soundHolder(MOONSTONE_FALL.get())));
        context.register(VOID_GLASS, new BlockSoundSet(1f, 1f, soundHolder(VOID_GLASS_BREAK.get()), soundHolder(MOONSTONE_STEP.get()),
                soundHolder(MOONSTONE_PLACE.get()), soundHolder(MOONSTONE_HIT.get()), soundHolder(MOONSTONE_FALL.get())));
    }

    private static Optional<Holder<SoundEvent>> soundHolder(SoundEvent sound) {
        return Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
