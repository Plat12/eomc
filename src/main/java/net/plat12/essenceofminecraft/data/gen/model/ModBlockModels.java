package net.plat12.essenceofminecraft.data.gen.model;

import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.*;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.model.generators.blockstate.CustomBlockStateModelBuilder;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.*;
import net.plat12.essenceofminecraft.block.blocks.fresco.*;
import net.plat12.essenceofminecraft.block.blocks.functional.*;
import net.plat12.essenceofminecraft.block.blocks.functional.redstone.*;
import net.plat12.essenceofminecraft.block.blocks.fungi.NetherShelfFungusBlock;
import net.plat12.essenceofminecraft.block.blocks.plants.GrapevineBlock;
import net.plat12.essenceofminecraft.block.blocks.plants.TinctoriaPlantBlock;
import net.plat12.essenceofminecraft.block.blocks.plants.WandervineBlock;
import net.plat12.essenceofminecraft.block.entity.entityblocks.*;
import net.plat12.essenceofminecraft.block.entity.render.baked.CanvasModel;
import net.plat12.essenceofminecraft.block.entity.render.baked.TilesModel;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import static net.minecraft.client.data.models.BlockModelGenerators.*;
import static net.plat12.essenceofminecraft.data.gen.model.ModelHelper.*;

public class ModBlockModels {
    private static final List<Direction> HORIZONTALS = List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
    private static final VariantMutator[] Y_ROTATIONS = {NOP, Y_ROT_90, Y_ROT_180, Y_ROT_270};
    private static final VariantMutator[] Z_ROTATIONS = {
            NOP,
            VariantMutator.Z_ROT.withValue(Quadrant.R90),
            VariantMutator.Z_ROT.withValue(Quadrant.R180),
            VariantMutator.Z_ROT.withValue(Quadrant.R270)
    };

    private final BlockModelGenerators generators;

    public ModBlockModels(BlockModelGenerators generators) {
        this.generators = generators;
    }

    private static MultiVariant variant(String model) {
        return plainVariant(block(model));
    }

    private static String suffix(boolean condition, String suffix) {
        return condition ? suffix : "";
    }

    private static VariantMutator horizontal(Direction direction) {
        return Y_ROTATIONS[HORIZONTALS.indexOf(direction)];
    }

    private static VariantMutator facing(Direction direction) {
        return switch (direction) {
            case UP -> X_ROT_270;
            case DOWN -> X_ROT_90;
            default -> horizontal(direction);
        };
    }

    private static VariantMutator lockedFacing(Direction direction) {
        return direction == Direction.NORTH ? NOP : facing(direction).then(UV_LOCK);
    }

    private static VariantMutator frescoRotation(Direction direction, int rotation) {
        return direction.getAxis().isVertical()
                ? facing(direction).then(Y_ROTATIONS[rotation])
                : horizontal(direction).then(Z_ROTATIONS[rotation]);
    }

    private static MultiVariant custom(CustomUnbakedBlockStateModel model) {
        return MultiVariant.of(new CustomBlockStateModelBuilder.Simple(model));
    }

    public void register() {
        registerRedstone();
        registerMachines();
        registerContainers();
        registerDust();
        registerPlants();
        registerStones();
        registerFrescoes();
        registerWallParts();
        registerVanillaOverrides();
    }

    private void registerRedstone() {
        cubeAll("accumulator", "accumulator_uncharged");
        for (String charge : List.of("_charged", "_charged_half", "_charged_quarter")) {
            cubeBottomTop("accumulator" + charge, "accumulator_uncharged", "accumulator" + charge, "accumulator_uncharged");
        }
        dispatch(ModBlocks.ACCUMULATOR, AccumulatorBlock.CHARGE_STATE, charge -> variant("accumulator" + switch (charge) {
            case FULL -> "_charged";
            case HALF -> "_charged_half";
            case QUARTER -> "_charged_quarter";
            case EMPTY -> "";
        }));

        shape("copper_cell_on", "copper_cell", sided("copper_cell", "_on", "copper_cell_front"));
        poweredFacing(ModBlocks.COPPER_CELL);

        registerCopperEvaluator();
        registerCopperRandomizer();
        registerCopperRouter();
        registerCopperRelay();

        dispatch(ModBlocks.COPPER_MODULATOR, CopperModulatorBlock.POWER, power -> variant("copper_modulator_" + power));

        cubeAll("filter", "filter_closed");
        cubeAll("filter_closed_inverted");
        cubeAll("filter_open");
        cubeAll("filter_open_inverted");
        accept(MultiVariantGenerator.dispatch(ModBlocks.FILTER.get())
                .with(PropertyDispatch.initial(FilterBlock.OPEN, FilterBlock.INVERTED).generate((open, inverted) ->
                        variant(open || inverted ? "filter" + (open ? "_open" : "_closed") + suffix(inverted, "_inverted") : "filter"))));

        for (String state : List.of("", "_dim", "_on")) {
            cubeAll("redstone_dimmer" + state);
        }
        dispatch(ModBlocks.REDSTONE_DIMMER, RedstoneDimmerBlock.POWER, power ->
                variant("redstone_dimmer" + (power == 0 ? "" : power < 8 ? "_dim" : "_on")));
    }

    private TextureMapping sided(String name, String state, String particle) {
        TextureMapping textures = textures("bottom", block(name + "_back" + state));
        with(textures, "side", block(name + "_side" + state));
        with(textures, "top", block(name + "_top" + state));
        with(textures, "front", block(name + "_front" + state));
        return with(textures, "particle", block(particle));
    }

    private void registerCopperEvaluator() {
        for (CopperEvaluatorBlock.GateType gate : CopperEvaluatorBlock.GateType.values()) {
            for (boolean powered : new boolean[]{false, true}) {
                if (gate == CopperEvaluatorBlock.GateType.AND && !powered) continue;
                String on = suffix(powered, "_on");
                String not = suffix(gate == CopperEvaluatorBlock.GateType.NOT, "_not");
                TextureMapping textures = textures("bottom", block("copper_evaluator_back" + not + (not.isEmpty() ? "" : on)));
                with(textures, "side", block("copper_evaluator_side" + not + on));
                with(textures, "top", block("copper_evaluator_top_" + gate.getSerializedName() + on));
                with(textures, "front", block("copper_evaluator_front" + on));
                with(textures, "particle", block("copper_evaluator_front"));
                shape(evaluatorModel(gate, powered), "copper_evaluator", textures);
            }
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.COPPER_EVALUATOR.get())
                .with(PropertyDispatch.initial(CopperEvaluatorBlock.GATE_TYPE, CopperEvaluatorBlock.POWERED)
                        .generate((gate, powered) -> variant(evaluatorModel(gate, powered))))
                .with(ROTATION_FACING));
    }

    private static String evaluatorModel(CopperEvaluatorBlock.GateType gate, boolean powered) {
        return gate == CopperEvaluatorBlock.GateType.AND && !powered
                ? "copper_evaluator"
                : "copper_evaluator_" + gate.getSerializedName() + suffix(powered, "_on");
    }

    private void registerCopperRandomizer() {
        for (CopperRandomizerBlock.OutputDirection output : CopperRandomizerBlock.OutputDirection.values()) {
            if (output == CopperRandomizerBlock.OutputDirection.NONE) continue;
            String name = "copper_randomizer_" + output.getSerializedName();
            Identifier top = block("copper_randomizer_top_" + output.getSerializedName());
            Identifier side = block("copper_randomizer_side");
            Identifier sideOn = block("copper_randomizer_side_on");
            TextureMapping textures = textures("down", top);
            with(textures, "up", top);
            with(textures, "north", output == CopperRandomizerBlock.OutputDirection.FRONT ? sideOn : side);
            with(textures, "south", block("copper_randomizer_back_on"));
            with(textures, "west", output == CopperRandomizerBlock.OutputDirection.LEFT ? sideOn : side);
            with(textures, "east", output == CopperRandomizerBlock.OutputDirection.RIGHT ? sideOn : side);
            with(textures, "particle", block("copper_randomizer_top"));
            shape(name, "copper_randomizer", textures);
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.COPPER_RANDOMIZER.get())
                .with(PropertyDispatch.initial(CopperRandomizerBlock.OUTPUT).generate(output ->
                        variant("copper_randomizer" + suffix(output != CopperRandomizerBlock.OutputDirection.NONE,
                                "_" + output.getSerializedName()))))
                .with(ROTATION_FACING));
    }

    private void registerCopperRouter() {
        for (CopperRouterBlock.Mode mode : CopperRouterBlock.Mode.values()) {
            for (CopperRouterBlock.DirectionalPower power : CopperRouterBlock.DirectionalPower.values()) {
                for (boolean flipped : new boolean[]{false, true}) {
                    boolean lit = power != CopperRouterBlock.DirectionalPower.NONE;
                    String base = lit ? "copper_router_curved_front" : "copper_router_curved";
                    String name = routerModel(mode, power, flipped);
                    if (name.equals(base)) continue;
                    TextureMapping textures = textures("particle",
                            block(routerModel(mode, CopperRouterBlock.DirectionalPower.NONE, flipped)));
                    with(textures, "top", block(name));
                    shape(name, base, textures);
                }
            }
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.COPPER_ROUTER.get())
                .with(PropertyDispatch.initial(CopperRouterBlock.MODE, CopperRouterBlock.DIRECTIONAL_POWER, CopperRouterBlock.FLIPPED)
                        .generate((mode, power, flipped) -> variant(routerModel(mode, power, flipped))))
                .with(ROTATION_HORIZONTAL_FACING_ALT));
    }

    private static String routerModel(CopperRouterBlock.Mode mode, CopperRouterBlock.DirectionalPower power, boolean flipped) {
        return "copper_router_" + mode.getSerializedName() + switch (power) {
            case NONE -> "";
            case SIDE -> "_left";
            case FRONT -> "_front";
            case BOTH -> "_both";
        } + suffix(flipped, "_flipped");
    }

    private void registerCopperRelay() {
        MultiPartGenerator relay = MultiPartGenerator.multiPart(ModBlocks.COPPER_RELAY.get());
        relayPart(relay, "center", CopperRelayBlock.CENTER_POWER);
        relayPart(relay, "left", CopperRelayBlock.LEFT_POWER);
        relayPart(relay, "right", CopperRelayBlock.RIGHT_POWER);
        accept(relay);
    }

    private void relayPart(MultiPartGenerator relay, String part, BooleanProperty power) {
        for (boolean straight : new boolean[]{false, true}) {
            for (boolean powered : new boolean[]{false, true}) {
                MultiVariant model = variant("copper_relay_" + part + suffix(straight, "_straight") + suffix(powered, "_on"));
                for (Direction direction : HORIZONTALS) {
                    relay.with(condition().term(CopperRelayBlock.FACING, direction)
                            .term(CopperRelayBlock.STRAIGHT, straight)
                            .term(power, powered), model.with(horizontal(direction)));
                }
            }
        }
    }

    private void registerMachines() {
        for (BlastCoreBlock.BlastCoreState state : BlastCoreBlock.BlastCoreState.values()) {
            if (state == BlastCoreBlock.BlastCoreState.INACTIVE) continue;
            TextureMapping textures = textures("bottom", block("blast_core_bottom_hot"));
            with(textures, "top", block("blast_core_top_hot"));
            with(textures, "side", block("blast_core_side_hot"));
            with(textures, "front", block("blast_core_front" + (state == BlastCoreBlock.BlastCoreState.COOLING ? "_hot" : blastCoreSuffix(state))));
            shape("blast_core" + blastCoreSuffix(state), "blast_core", textures);
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.BLAST_CORE.get())
                .with(PropertyDispatch.initial(BlastCoreBlock.STATE).generate(state -> variant("blast_core" + blastCoreSuffix(state))))
                .with(ROTATION_HORIZONTAL_FACING));

        for (boolean open : new boolean[]{false, true}) {
            for (boolean hot : new boolean[]{false, true}) {
                String heat = suffix(hot, "_hot");
                String state = suffix(open, "_open") + heat;
                cubeBottomTop("blast_crucible" + state, "blast_crucible_bottom" + heat, "blast_crucible_side" + heat, "blast_crucible_top" + state);
            }
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.BLAST_CRUCIBLE.get())
                .with(PropertyDispatch.initial(BlastCrucibleBlock.OPEN, BlastCrucibleBlock.HOT)
                        .generate((open, hot) -> variant("blast_crucible" + suffix(open, "_open") + suffix(hot, "_hot")))));

        for (int charges = 0; charges <= 4; charges++) {
            TextureMapping textures = textures("bottom", Identifier.withDefaultNamespace("block/purpur_pillar_top"));
            with(textures, "side", block("end_rescuer_side"));
            with(textures, "top", block("end_rescuer_top_" + charges));
            create("end_rescuer" + suffix(charges < 4, "_" + charges), CUBE_BOTTOM_TOP, textures);
        }
        dispatch(ModBlocks.END_RESCUER, EndRescuerBlock.CHARGES, charges -> variant("end_rescuer" + suffix(charges < 4, "_" + charges)));

        MultiPartGenerator sifter = MultiPartGenerator.multiPart(ModBlocks.SIFTER.get()).with(variant("sifter"));
        for (int level = 1; level <= 14; level++) {
            sifter.with(condition().term(SifterBlock.LEVEL, level), variant("sifter_contents_" + level));
        }
        accept(sifter);

        for (boolean side : new boolean[]{false, true}) {
            for (boolean top : new boolean[]{false, true}) {
                cubeBottomTop(snaultModel(side, top), "snault_bottom", "snault_side" + suffix(side, "_open"), "snault_top" + suffix(top, "_open"));
            }
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.SNAULT.get())
                .with(PropertyDispatch.initial(SnaultBlock.OPEN_SIDE, SnaultBlock.OPEN_TOP)
                        .generate((side, top) -> variant(snaultModel(side, top)))));

        simple(ModBlocks.RECORDING_JUKEBOX, Identifier.withDefaultNamespace("block/jukebox"));

        accept(MultiPartGenerator.multiPart(ModBlocks.CANVAS.get())
                .with(custom(new CanvasModel()))
                .with(condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), variant("canvas"))
                .with(condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), variant("canvas").with(Y_ROT_180))
                .with(condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), variant("canvas").with(Y_ROT_90))
                .with(condition().term(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), variant("canvas").with(Y_ROT_270)));
    }

    private static String blastCoreSuffix(BlastCoreBlock.BlastCoreState state) {
        return switch (state) {
            case INACTIVE -> "";
            case COOLING -> "_cooling";
            case ACTIVE_FIRE -> "_active";
        };
    }

    private static String snaultModel(boolean side, boolean top) {
        return "snault" + (side && top ? "_open_both" : side ? "_open_side" : top ? "_open_top" : "");
    }

    private void registerContainers() {
        for (int i = 1; i <= 5; i++) {
            shape("cask_filled_" + i, "cask_filled_0", textures("1", block("cask_front_" + i)));
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.CASK.get())
                .with(PropertyDispatch.initial(CaskBlock.CASK_STATE).generate(state -> variant(switch (state) {
                    case NO_CORKS -> "cask_0";
                    case ONE_CORK -> "cask_1";
                    case TWO_CORKS -> "cask_2";
                    case THREE_CORKS -> "cask_3";
                    case FILLED_100 -> "cask_filled_0";
                    case FILLED_80 -> "cask_filled_1";
                    case FILLED_66 -> "cask_filled_2";
                    case FILLED_50 -> "cask_filled_3";
                    case FILLED_33 -> "cask_filled_4";
                    case FILLED_16, FILLED_0 -> "cask_filled_5";
                })))
                .with(ROTATION_HORIZONTAL_FACING));

        for (FireflyJarBlock.FireflyVariant fireflies : FireflyJarBlock.FireflyVariant.values()) {
            if (fireflies == FireflyJarBlock.FireflyVariant.NORMAL) continue;
            shape("firefly_jar_" + fireflies.getSerializedName(), "firefly_jar_normal",
                    textures("1", block("jar_fireflies_" + fireflies.getSerializedName())));
        }
        dispatch(ModBlocks.FIREFLY_JAR, FireflyJarBlock.VARIANT, fireflies -> variant("firefly_jar_" + fireflies.getSerializedName()));
        dispatch(ModBlocks.EMPTY_FIREFLY_JAR, EmptyFireflyJarBlock.OPEN, open -> variant(open ? "firefly_jar_open" : "firefly_jar_closed"));

        shape("luminary_off", "luminary", textures("1", block("luminary_lamp")));
        dispatch(ModBlocks.LUMINARY, LuminaryBlock.HAS_ALLAYS, hasAllays -> variant(hasAllays ? "luminary" : "luminary_off"));

        for (int stage = 0; stage <= 3; stage++) {
            cubeBottomTop("powder_keg" + suffix(stage < 3, "_" + stage), "powder_keg_bottom", "powder_keg_side_" + stage, "powder_keg_top");
        }
        dispatch(ModBlocks.POWDER_KEG, PowderKegBlock.GUNPOWDER_AMOUNT, amount ->
                variant("powder_keg" + (amount == 0 ? "_0" : amount < 14 ? "_1" : amount < 20 ? "_2" : "")));
    }

    private void registerDust() {
        for (int layer = 0; layer < AbstractDustBlock.MAX_LEVEL - 1; layer++) {
            shape("sawdust_" + layer, "soul_powder_" + layer, zeroAndParticle("sawdust"));
        }
        cubeAll("soul_powder");
        cubeAll("sawdust");
        dust(ModBlocks.SOUL_POWDER, "soul_powder");
        dust(ModBlocks.SAWDUST, "sawdust");

        cubeAll("soulstone");
        cubeAll("soulstone_active");
        dispatch(ModBlocks.SOULSTONE, SoulstoneBlock.ACTIVE, active -> variant("soulstone" + suffix(active, "_active")));

        registerSaltDust();
        simple(ModBlocks.SALTY_CAULDRON);

        for (int age = 0; age <= CheeseCauldronBlock.MAX_AGE; age++) {
            String model = "cheese_cauldron_" + age;
            create(model, Identifier.withDefaultNamespace("block/template_cauldron_full"), textures("content", block(model)));
        }
        dispatch(ModBlocks.CHEESE_CAULDRON, CheeseCauldronBlock.AGE, age -> variant("cheese_cauldron_" + age));
    }

    private void dust(DeferredBlock<?> dust, String name) {
        dispatch(dust, AbstractDustBlock.LEVEL, level ->
                variant(level == AbstractDustBlock.MAX_LEVEL ? name : name + "_" + (level - 1)));
    }

    private void registerSaltDust() {
        for (int line = 0; line <= 1; line++) {
            String height = line == 0 ? "" : "_raised";
            create("salt_dust_side" + line, block("salt_dust_side" + height), textures("line", block(
                    "salt_dust_line" + line)));
            create("salt_dust_side_alt" + line, block("salt_dust_side_alt" + height), textures("line", block(
                    "salt_dust_line" + line)));
        }

        EnumProperty<RedstoneSide> north = SaltDustBlock.NORTH;
        EnumProperty<RedstoneSide> east = SaltDustBlock.EAST;
        EnumProperty<RedstoneSide> south = SaltDustBlock.SOUTH;
        EnumProperty<RedstoneSide> west = SaltDustBlock.WEST;
        accept(MultiPartGenerator.multiPart(ModBlocks.SALT_DUST.get())
                .with(or(
                        condition().term(north, RedstoneSide.NONE).term(east, RedstoneSide.NONE)
                                .term(south, RedstoneSide.NONE).term(west, RedstoneSide.NONE),
                        connected(north, east), connected(east, south), connected(south, west), connected(west, north)
                ), variant("salt_dust_dot"))
                .with(connected(north), variant("salt_dust_side0"))
                .with(connected(south), variant("salt_dust_side_alt0"))
                .with(connected(east), variant("salt_dust_side_alt1").with(Y_ROT_270))
                .with(connected(west), variant("salt_dust_side1").with(Y_ROT_270))
                .with(condition().term(north, RedstoneSide.UP), variant("salt_dust_up"))
                .with(condition().term(east, RedstoneSide.UP), variant("salt_dust_up").with(Y_ROT_90))
                .with(condition().term(south, RedstoneSide.UP), variant("salt_dust_up").with(Y_ROT_180))
                .with(condition().term(west, RedstoneSide.UP), variant("salt_dust_up").with(Y_ROT_270)));
    }

    @SafeVarargs
    private static ConditionBuilder connected(EnumProperty<RedstoneSide>... sides) {
        ConditionBuilder condition = condition();
        for (EnumProperty<RedstoneSide> side : sides) {
            condition.term(side, RedstoneSide.SIDE, RedstoneSide.UP);
        }
        return condition;
    }

    private void registerPlants() {
        for (int stage = 0; stage <= 2; stage++) {
            cross("tinctoria_stage" + stage);
        }
        for (DyeColor color : DyeColor.values()) {
            cross("tinctoria_stage3_" + color.getSerializedName());
        }
        List.of(ModBlocks.TINCTORIA_PLANT_BLACK, ModBlocks.TINCTORIA_PLANT_BLUE, ModBlocks.TINCTORIA_PLANT_BROWN,
                ModBlocks.TINCTORIA_PLANT_CYAN, ModBlocks.TINCTORIA_PLANT_GRAY, ModBlocks.TINCTORIA_PLANT_GREEN,
                ModBlocks.TINCTORIA_PLANT_LIGHT_BLUE, ModBlocks.TINCTORIA_PLANT_LIGHT_GRAY, ModBlocks.TINCTORIA_PLANT_LIME,
                ModBlocks.TINCTORIA_PLANT_MAGENTA, ModBlocks.TINCTORIA_PLANT_ORANGE, ModBlocks.TINCTORIA_PLANT_PINK,
                ModBlocks.TINCTORIA_PLANT_PURPLE, ModBlocks.TINCTORIA_PLANT_RED, ModBlocks.TINCTORIA_PLANT_WHITE,
                ModBlocks.TINCTORIA_PLANT_YELLOW
        ).forEach(plant -> tinctoria(plant, "_" + plant.getId().getPath().substring("tinctoria_plant_".length())));
        tinctoria(ModBlocks.TINCTORIA_PLANT_RAINBOW, "_rainbow");

        for (int age = 1; age <= 3; age++) {
            shape("grape_" + age, "grape_0", textures("1", block("grapes_" + age)));
        }
        MultiPartGenerator grapevine = MultiPartGenerator.multiPart(ModBlocks.GRAPEVINE.get());
        for (int age = 0; age <= 3; age++) {
            grapevine.with(condition().term(GrapevineBlock.AGE, age), variant("grape_" + age));
        }
        for (Direction direction : HORIZONTALS) {
            grapevine.with(condition().term(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), true),
                    variant("grape_side").with(horizontal(direction)));
        }
        accept(grapevine);

        MultiPartGenerator glowGoop = MultiPartGenerator.multiPart(ModBlocks.GLOW_GOOP.get());
        attached(glowGoop, BlockModelGenerators::condition, direction -> variant("glow_goop").with(lockedFacing(direction)));
        accept(glowGoop);

        MultiPartGenerator wandervine = MultiPartGenerator.multiPart(ModBlocks.WANDERVINE.get());
        for (int age = 0; age <= 3; age++) {
            int stage = age;
            attached(wandervine, () -> condition().term(WandervineBlock.AGE, stage),
                    direction -> variant("wandervine_stage_" + stage).with(lockedFacing(direction)));
        }
        attached(wandervine, () -> condition().term(WandervineBlock.AGE, 4), direction ->
                variant("wandervine_stage_4_" + direction.getSerializedName()).with(direction == Direction.NORTH ? NOP : UV_LOCK));
        accept(wandervine);

        for (int age = 0; age <= 2; age++) {
            for (boolean termites : new boolean[]{false, true}) {
                cubeAll(moundModel(age, termites));
            }
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.TERMITE_MOUND.get())
                .with(PropertyDispatch.initial(TermiteMoundBlock.AGE, TermiteMoundBlock.TERMITES)
                        .generate((age, termites) -> variant(moundModel(age, termites)))));
    }

    private static String moundModel(int age, boolean termites) {
        return "termite_mound" + suffix(age > 0, "_holes_" + (age - 1)) + suffix(termites, "_termites");
    }

    private void tinctoria(DeferredBlock<?> plant, String color) {
        dispatch(plant, TinctoriaPlantBlock.AGE, age -> variant("tinctoria_stage" + age + suffix(age == 3, color)));
    }

    private void attached(MultiPartGenerator generator, Supplier<ConditionBuilder> base, Function<Direction, MultiVariant> model) {
        for (Direction direction : Direction.values()) {
            generator.with(base.get().term(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), true), model.apply(direction));
            ConditionBuilder detached = base.get();
            for (Direction other : Direction.values()) {
                detached.term(PipeBlock.PROPERTY_BY_DIRECTION.get(other), false);
            }
            generator.with(detached, model.apply(direction));
        }
    }

    private void registerStones() {
        cubeBottomTop("hammerblend", "hammerblend_top", "hammerblend_side", "hammerblend_top");
        simple(ModBlocks.HAMMERBLEND);
        simple(ModBlocks.FRAMING);

        TextureMapping debris = textures("bottom", block("natural_ancient_debris"));
        with(debris, "side", Identifier.withDefaultNamespace("block/basalt_side"));
        with(debris, "top", block("natural_ancient_debris"));
        create("natural_ancient_debris", CUBE_BOTTOM_TOP, debris);
        simple(ModBlocks.NATURAL_ANCIENT_DEBRIS);

        cubeBottomTop("void_glass_ore", "void_glass_ore_bottom", "void_glass_ore_side", "void_glass_ore_top");
        simple(ModBlocks.VOID_GLASS_ORE);

        cubeAll("void_glass_block");
        MultiVariant beam = variant("void_glass_beam");
        accept(MultiPartGenerator.multiPart(ModBlocks.VOID_GLASS_BLOCK.get())
                .with(variant("void_glass_block"))
                .with(condition().term(VoidGlassBlock.BEAM_X, VoidGlassBlock.BeamState.POSITIVE), beam.with(Y_ROT_90))
                .with(condition().term(VoidGlassBlock.BEAM_X, VoidGlassBlock.BeamState.NEGATIVE), beam.with(Y_ROT_270))
                .with(condition().term(VoidGlassBlock.BEAM_Y, VoidGlassBlock.BeamState.POSITIVE), beam.with(X_ROT_270))
                .with(condition().term(VoidGlassBlock.BEAM_Y, VoidGlassBlock.BeamState.NEGATIVE), beam.with(X_ROT_90))
                .with(condition().term(VoidGlassBlock.BEAM_Z, VoidGlassBlock.BeamState.POSITIVE), beam.with(Y_ROT_180))
                .with(condition().term(VoidGlassBlock.BEAM_Z, VoidGlassBlock.BeamState.NEGATIVE), beam));

        TextureMapping snailShell = textures("down", block("snail_shell_bottom"));
        with(snailShell, "up", block("snail_shell_top"));
        with(snailShell, "north", block("snail_shell_front"));
        with(snailShell, "south", block("snail_shell_back"));
        with(snailShell, "west", block("snail_shell_side"));
        with(snailShell, "east", block("snail_shell_side"));
        with(snailShell, "particle", block("snail_shell_side"));
        shape("snail_shell", "cube_mirrored_west", snailShell);
        accept(MultiVariantGenerator.dispatch(ModBlocks.SNAIL_SHELL.get(), variant("snail_shell"))
                .with(ROTATION_HORIZONTAL_FACING));

        registerShatterplate();

        registerRunestone();
    }

    private void registerShatterplate() {
        cubeBottomTop("shatterplate", "shatterplate_bottom", "shatterplate_side", "shatterplate_top");
        accept(MultiVariantGenerator.dispatch(ModBlocks.SHATTERPLATE.get(), variant("shatterplate"))
                .with(PropertyDispatch.modify(BlockStateProperties.FACING)
                        .select(Direction.DOWN, X_ROT_180)
                        .select(Direction.UP, NOP)
                        .select(Direction.NORTH, X_ROT_90)
                        .select(Direction.SOUTH, X_ROT_270)
                        .select(Direction.EAST, X_ROT_90.then(Y_ROT_90))
                        .select(Direction.WEST, X_ROT_270.then(Y_ROT_90))));
    }

    private void registerRunestone() {
        for (int rune = 0; rune <= RunestoneBlock.LAST_RUNE; rune++) {
            for (boolean active : new boolean[]{false, true}) {
                if (rune == 0 && active) continue;
                String front = "runestone_front_" + rune + suffix(active, "_on");
                TextureMapping textures = textures("front", block(front));
                with(textures, "particle", block(front));
                shape("runestone_" + rune + suffix(active, "_on"), "runestone", textures);
            }
        }
        accept(MultiVariantGenerator.dispatch(ModBlocks.RUNESTONE.get())
                .with(PropertyDispatch.initial(RunestoneBlock.RUNE, RunestoneBlock.ACTIVE)
                        .generate((rune, active) -> variant(rune == 0 && active ? "runestone" : "runestone_" + rune + suffix(active, "_on"))))
                .with(ROTATION_FACING));
    }

    private void registerFrescoes() {
        fresco(ModBlocks.CREAKING_FRESCO, CreakingFrescoBlock.PIECE);
        fresco(ModBlocks.PORTAL_FRESCO, PortalFrescoBlock.PIECE);
        fresco(ModBlocks.SNIFFER_FRESCO, SnifferFrescoBlock.PIECE);
        fresco(ModBlocks.WARDEN_FRESCO, WardenFrescoBlock.PIECE);
    }

    private void fresco(DeferredBlock<?> fresco, IntegerProperty piece) {
        accept(MultiVariantGenerator.dispatch(fresco.get())
                .with(PropertyDispatch.initial(piece).generate(index -> variant(fresco.getId().getPath() + "_" + index)))
                .with(PropertyDispatch.modify(AbstractFrescoBlock.FACING, AbstractFrescoBlock.ROTATION4)
                        .generate(ModBlockModels::frescoRotation)));
    }

    private void registerWallParts() {
        accept(MultiVariantGenerator.dispatch(ModBlocks.CHALK_MARKING.get())
                .with(PropertyDispatch.initial(ChalkBlock.ROTATION, ChalkBlock.GLOWING)
                        .generate((rotation, glowing) -> variant("chalk_rotation_" + rotation + suffix(glowing, "_glowing"))))
                .with(PropertyDispatch.modify(ChalkBlock.FACING).generate(ModBlockModels::lockedFacing)));

        shelfFungus(ModBlocks.CRIMSON_SHELF_FUNGUS);
        shelfFungus(ModBlocks.WARPED_SHELF_FUNGUS);

        accept(MultiPartGenerator.multiPart(ModBlocks.TILES.get()).with(custom(new TilesModel())));
    }

    private void shelfFungus(DeferredBlock<?> fungus) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(fungus.get());
        for (BooleanProperty half : List.of(NetherShelfFungusBlock.TOP, NetherShelfFungusBlock.BOTTOM)) {
            for (Direction direction : HORIZONTALS) {
                generator.with(condition().term(half, true).term(NetherShelfFungusBlock.FACING, direction),
                        variant(fungus.getId().getPath() + "_" + half.getName()).with(horizontal(direction)));
            }
        }
        accept(generator);
    }

    private void registerVanillaOverrides() {
        accept(MultiVariantGenerator.dispatch(Blocks.END_STONE, createRotatedVariants(plainModel(ModelLocationUtils.getModelLocation(Blocks.END_STONE)))));
        accept(MultiVariantGenerator.dispatch(Blocks.SOUL_SAND, createRotatedVariants(plainModel(ModelLocationUtils.getModelLocation(Blocks.SOUL_SAND)))));

        Identifier birchLeaves = Identifier.withDefaultNamespace("block/birch_leaves");
        ModelHelper.create(generators.modelOutput, birchLeaves, CUBE_ALL, textures("all", birchLeaves));
    }

    private void accept(BlockModelDefinitionGenerator generator) {
        generators.blockStateOutput.accept(generator);
    }

    private void simple(DeferredBlock<?> block) {
        simple(block, ModelLocationUtils.getModelLocation(block.get()));
    }

    private void simple(DeferredBlock<?> block, Identifier model) {
        accept(createSimpleBlock(block.get(), plainVariant(model)));
    }

    private <T extends Comparable<T>> void dispatch(DeferredBlock<?> block, Property<T> property, Function<T, MultiVariant> model) {
        accept(MultiVariantGenerator.dispatch(block.get()).with(PropertyDispatch.initial(property).generate(model)));
    }

    private void poweredFacing(DeferredBlock<?> block) {
        String name = block.getId().getPath();
        accept(MultiVariantGenerator.dispatch(block.get())
                .with(PropertyDispatch.initial(BlockStateProperties.POWERED).generate(powered -> variant(name + suffix(powered, "_on"))))
                .with(ROTATION_FACING));
    }

    private void create(String name, Identifier parent, TextureMapping textures) {
        ModelHelper.create(generators.modelOutput, block(name), parent, textures);
    }

    private void shape(String name, String base, TextureMapping textures) {
        create(name, block(base), textures);
    }

    private TextureMapping zeroAndParticle(String texture) {
        return with(textures("0", block(texture)), "particle", block(texture));
    }

    private void cubeAll(String name) {
        cubeAll(name, name);
    }

    private void cubeAll(String name, String texture) {
        create(name, CUBE_ALL, textures("all", block(texture)));
    }

    private void cubeBottomTop(String name, String bottom, String side, String top) {
        TextureMapping textures = textures("bottom", block(bottom));
        with(textures, "side", block(side));
        create(name, CUBE_BOTTOM_TOP, with(textures, "top", block(top)));
    }

    private void cross(String name) {
        create(name, Identifier.withDefaultNamespace("block/cross"), textures("cross", block(name)));
    }
}
