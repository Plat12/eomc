package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModSoundDefinitionsProvider extends SoundDefinitionsProvider {
    public ModSoundDefinitionsProvider(PackOutput output) {
        super(output);
    }

    private static String subtitle(String name) {
        return "sounds.essenceofminecraft." + name;
    }

    private static List<Identifier> sequence(Identifier prefix, int count) {
        return IntStream.rangeClosed(1, count).mapToObj(i -> prefix.withSuffix(String.valueOf(i))).toList();
    }

    @Override
    public void registerSounds() {
        numbered("floorboard_creak", 6);
        numbered("accumulator_ambient", 3);
        numbered("chalk_write", 4);
        numbered("chalk_erase", 3);
        numbered("chalk_change", 3);
        numbered("shatterplate_smash", 1);
        numbered("door_knock", 7);
        numbered("door_knock_angry", 6);
        numbered("window_tap", 13);
        add("moonstone_break", "subtitles.block.generic.break", sequence(modIdentifier("moonstone_dig"), 4));
        add("moonstone_place", "subtitles.block.generic.place", sequence(modIdentifier("moonstone_dig"), 4));
        add("moonstone_step", "subtitles.block.generic.footsteps", sequence(modIdentifier("moonstone_hit"), 6));
        add("moonstone_hit", "subtitles.block.generic.hit", sequence(modIdentifier("moonstone_mining"), 6));
        add("moonstone_fall", "subtitles.block.generic.fall", sequence(modIdentifier("moonstone_hit"), 6));
        numbered("cask_cork_pop", 1);
        numbered("cask_bubble", 24);
        add("copper_pot_boil", subtitle("copper_pot_boil"), sequence(modIdentifier("copper_pot_boiling_"), 4));
        add("copper_pot_boil_strong", subtitle("copper_pot_boil_strong"), sequence(modIdentifier("copper_pot_boiling_strong_"), 4));
        numbered("crook_pull", 2);
        add("crook_push", subtitle("crook_push"), sequence(Identifier.withDefaultNamespace("entity/player/attack/strong"), 6));
        numbered("zapped_spike_hit", 4);
        numbered("zapped_spike_throw", 4);
        numbered("arrow_return", 3);
        add("shield_rebound", subtitle("shield_rebound"), sequence(modIdentifier("rebound_"), 3));
        numbered("enchantment_discovery", 3);
        single("arrow_homing");
        numbered("book_page_flip", 7);
        numbered("book_close", 4);
        numbered("book_open", 2);
        add("revenant_form", subtitle("revenant_form"), sequence(modIdentifier("revenant_"), 3));
        numbered("dodge", 2);
        numbered("blast_furnace_ignition", 3);
        numbered("blast_furnace_blasting", 5);
        numbered("blast_furnace_blasting_soul", 5);
        numbered("crucible_open", 2);
        single("crucible_close");
        single("crucible_open_joke");
        single("crucible_transfer");
        single("blast_furnace_start_soul");
        single("blast_furnace_stop");
        single("blast_furnace_abort");
        single("blast_furnace_bootup");
        add("nodule_crack_weak", subtitle("nodule_crack"), List.of(modIdentifier("nodule_crack_weak")));
        add("nodule_crack_normal", subtitle("nodule_crack"), List.of(modIdentifier("nodule_crack_normal")));
        add("nodule_crack_intense", subtitle("nodule_crack"), List.of(modIdentifier("nodule_crack_intense")));
        add("nodule_upgrade_weak", subtitle("nodule_upgrade"), List.of(modIdentifier("nodule_upgrade_weak")));
        add("nodule_upgrade_normal", subtitle("nodule_upgrade"), List.of(modIdentifier("nodule_upgrade_normal")));
        add("nodule_upgrade_intense", subtitle("nodule_upgrade"), List.of(modIdentifier("nodule_upgrade_intense")));
        single("nodule_open");
        single("sifter_complete");
        numbered("sifter_fail", 2);
        single("sifter_success");
        single("echo_shard_ping");
        add("copper_horn_mid", subtitle("copper_horn"), List.of(modIdentifier("copper_horn_mid")));
        add("copper_horn_high", subtitle("copper_horn"), List.of(modIdentifier("copper_horn_high")));
        add("copper_horn_low", subtitle("copper_horn"), List.of(modIdentifier("copper_horn_low")));
        add("copper_trumpet", subtitle("copper_trumpet"), List.of(Identifier.withDefaultNamespace("note/trumpet")));
        add("copper_trumpet_exposed", subtitle("copper_trumpet"), List.of(Identifier.withDefaultNamespace("note/trumpet_exposed")));
        add("copper_trumpet_weathered", subtitle("copper_trumpet"), List.of(Identifier.withDefaultNamespace("note/trumpet_weathered")));
        add("copper_trumpet_oxidized", subtitle("copper_trumpet"), List.of(Identifier.withDefaultNamespace("note/trumpet_oxidized")));
        add("instrument_switch", subtitle("instrument_switch"), sequence(Identifier.withDefaultNamespace("block/copper_trapdoor/toggle"), 4));
        numbered("wrench", 3);
        single("wrench_switch");
        add("raiser_step", "subtitles.block.generic.footsteps", sequence(modIdentifier("raiser_step_"), 3));
        numbered("raiser_remove_death", 4);
        single("raiser_death");
        numbered("raiser_throb", 8);
        numbered("raiser_add_death", 6);
        numbered("raiser_revive", 3);
        numbered("raiser_revive_charge", 4);
        numbered("raiser_hurt", 3);
        numbered("raiser_ambient", 7);
        add("undeath", subtitle("undeath"), List.of(Identifier.withDefaultNamespace("mob/zombie/infect")));
        single("raiser_convert");
        numbered("disc_record", 4);
        numbered("fracture", 3);
        numbered("rescuer_set", 3);
        numbered("rescuer_rescue", 3);
        numbered("end_portal", 5);
        add("paint_use", subtitle("paint_use"), sequence(Identifier.withDefaultNamespace("item/ink_sac/ink_sac"), 3));
        add("paint_break", subtitle("paint_break"), sequence(Identifier.withDefaultNamespace("block/honeyblock/break"), 5));
        add("void_glass_break", "subtitles.block.generic.break", sequence(modIdentifier("void_glass_dig"), 3));
        single("void_glass_decay");
        numbered("endermite_duplicate", 2);
        add("endermite_idle", "subtitles.entity.endermite.ambient", sequence(modIdentifier("endermite_idle_"), 4));
        add("endermite_hurt", "subtitles.entity.endermite.hurt", sequence(modIdentifier("endermite_hurt_"), 3));
        add("endermite_death", "subtitles.entity.endermite.death", List.of(modIdentifier("endermite_death")));
        numbered("end_lightning_impact", 3);
        numbered("end_lightning_thunder", 3);
        add("end_lightning_charge", subtitle("end_lightning_charge"), sequence(modIdentifier("runestone_activate_"), 3));
        numbered("abductor_idle", 4);
        numbered("abductor_attacking_idle", 4);
        numbered("abductor_teleport", 3);
        numbered("abductor_hurt", 4);
        single("abductor_death");
        single("abductor_pull_charge");
        single("abductor_push_charge");
        single("abductor_push");
        single("abductor_pull");
        numbered("runestone_change", 2);
        numbered("runestone_activate", 3);
        numbered("runestone_deactivate", 3);
        numbered("blast_furnace_superheat", 4);
        numbered("blast_furnace_superheat_end", 3);
        numbered("blast_furnace_blasting_superheated", 3);
        numbered("void_glass_charge", 3);
        add("night_essence", definition().with(sound(modIdentifier("night_essence")).stream()));
        single("tranquilglass_hum");
        add("void_glass_hum", subtitle("void_glass_hum"), List.of(modIdentifier("tranquilglass_hum")));
        add("void_glass_sense", subtitle("void_glass_sense"), sequence(modIdentifier("void_glass_charge_"), 3));
        add("beacon_travel", subtitle("beacon_travel"), sequence(Identifier.withDefaultNamespace("block/beacon/power"), 3));
        add("fresco_place", subtitle("fresco_place"), sequence(Identifier.withDefaultNamespace("block/decorated_pot/break"), 4));
        add("fresco_rotate", subtitle("fresco_rotate"), sequence(Identifier.withDefaultNamespace("block/decorated_pot/insert_fail"), 5), 0.9f);
        add("snault_open", subtitle("snault_open"), sequence(Identifier.withDefaultNamespace("block/bamboo_wood_trapdoor/toggle"), 4));
        add("snault_close", subtitle("snault_close"), sequence(Identifier.withDefaultNamespace("block/bamboo_wood_trapdoor/toggle"), 4));
        add("snault_insert", subtitle("snault_insert"), sequence(Identifier.withDefaultNamespace("block/decorated_pot/insert"), 4), 0.9f);
        add("snault_pick_up", subtitle("snault_pick_up"), List.of(Identifier.withDefaultNamespace("random/pop")));
        add("snault_shatter", subtitle("snault_shatter"), sequence(Identifier.withDefaultNamespace("block/decorated_pot/shatter"), 5));
        borrowed("firefly_jar_open", "block.beehive.exit");
        borrowed("firefly_jar_close", "block.beehive.exit");
        borrowed("firefly_jar_catch", "block.beehive.enter");
        borrowed("firefly_jar_release", "block.beehive.enter");
        borrowed("filter_open", "block.trial_spawner.open_shutter");
        borrowed("filter_close", "block.trial_spawner.close_shutter");
        borrowed("filter_invert", "block.copper_trapdoor.open");
        borrowed("copper_component_on", "block.copper_bulb.turn_on");
        borrowed("copper_component_off", "block.copper_bulb.turn_off");
        borrowed("copper_component_switch", "block.lever.click");
        borrowed("copper_evaluator_hmm", "entity.villager.trade");
        borrowed("powder_keg_fizz", "entity.tnt.primed");
        borrowed("powder_keg_fill", "block.sand.place");
        borrowed("powder_keg_empty", "block.sand.break");
        borrowed("cask_open", "block.barrel.open");
        borrowed("cask_close", "block.barrel.close");
        borrowed("cask_seal", "item.honeycomb.wax_on");
        borrowed("cask_pour", "block.brewing_stand.brew");
        borrowed("accumulator_burst", "item.trident.thunder");
        borrowed("accumulator_repair", "entity.iron_golem.repair");
        borrowed("lightning_rod_shatter", "entity.item.break");
        borrowed("runestone_teleport", "entity.enderman.teleport");
        borrowed("spiky_prick", "entity.puffer_fish.sting");
        borrowed("vault_1", "item.spear.lunge_1");
        borrowed("vault_2", subtitle("vault_1"), "item.spear.lunge_2");
        borrowed("vault_3", subtitle("vault_1"), "item.spear.lunge_3");
        borrowed("tinctoria_harvest", "block.sweet_berry_bush.pick_berries");
        borrowed("ball_throw", "entity.snowball.throw");
        borrowed("ball_bounce", "block.honey_block.hit");
        borrowed("ball_roll", "block.honey_block.step");
        borrowed("arrow_bounce", "block.slime_block.hit");
        borrowed("arrow_fish", "entity.fishing_bobber.retrieve");
        borrowed("canvas_place", "entity.painting.place");
        borrowed("canvas_break", "entity.painting.break");
        borrowed("ancient_armor_equip", "item.armor.equip_netherite");
        borrowed("banner_equip", "block.wood.place");
        borrowed("sawdust_ignite", "block.fire.extinguish");
        borrowed("dust_spread", "block.sand.hit");
        borrowed("soul_powder_spread", subtitle("dust_spread"), "block.soul_soil.hit");
        borrowed("soulstone_crumble", "block.soul_soil.place");
        borrowed("hammerblend_slam", "block.heavy_core.place");
        borrowed("hammerblend_clang", null, "block.iron.place");
        borrowed("flagstone_carve", "ui.stonecutter.take_result");
        borrowed("fletching_table_use", "entity.villager.work_fletcher");
        borrowed("recording_jukebox_insert", "block.lever.click");
        borrowed("chalk_glimmer", "block.amethyst_block.chime");
        borrowed("armor_stand_shift", "block.wood.place");
        borrowed("armor_stand_base", subtitle("armor_stand_shift"), "block.stone.place");
        borrowed("sifter_gravel", null, "block.suspicious_gravel.place");
        borrowed("zapped_spike_shatter", null, "block.copper_grate.break");
    }

    private void borrowed(String name, String vanillaEvent) {
        borrowed(name, subtitle(name), vanillaEvent);
    }

    private void borrowed(String name, @Nullable String subtitle, String vanillaEvent) {
        SoundDefinition definition = definition();
        if (subtitle != null) definition.subtitle(subtitle);
        add(name, definition.with(sound(Identifier.withDefaultNamespace(vanillaEvent), SoundDefinition.SoundType.EVENT)));
    }

    private void single(String name) {
        add(name, subtitle(name), List.of(modIdentifier(name)));
    }

    private void numbered(String name, int count) {
        add(name, subtitle(name), sequence(modIdentifier(name + "_"), count));
    }

    private void add(String name, String subtitle, List<Identifier> files) {
        add(name, subtitle, files, 1f);
    }

    private void add(String name, String subtitle, List<Identifier> files, float volume) {
        SoundDefinition definition = definition();
        if (subtitle != null) definition.subtitle(subtitle);
        files.forEach(file -> definition.with(sound(file).volume(volume)));
        add(name, definition);
    }
}
