package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.*;

import static net.minecraft.world.level.block.Block.canSupportRigidBlock;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.BASELINE_ENCHANTABILITY;

public class WrenchItem extends Item {

    public static final Set<Property<?>> EDITABLE_PROPERTIES = Set.of(
            BlockStateProperties.FACING,
            BlockStateProperties.HORIZONTAL_FACING,
            BlockStateProperties.AXIS,
            BlockStateProperties.HORIZONTAL_AXIS,
            BlockStateProperties.HALF,
            BlockStateProperties.STAIRS_SHAPE,
            BlockStateProperties.SLAB_TYPE,
            BlockStateProperties.ROTATION_16,
            BlockStateProperties.ATTACH_FACE,
            BlockStateProperties.DOOR_HINGE,
            BlockStateProperties.ORIENTATION,
            BlockStateProperties.VERTICAL_DIRECTION,
            BlockStateProperties.COPPER_GOLEM_POSE,
            BlockStateProperties.FACING_HOPPER,
            BlockStateProperties.RAIL_SHAPE,
            BlockStateProperties.RAIL_SHAPE_STRAIGHT
    );

    public WrenchItem(Properties properties) {
        super(properties.repairable(Tags.Items.INGOTS_COPPER).durability(180)
                .enchantable(BASELINE_ENCHANTABILITY).stacksTo(1));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();

        if (!level.isClientSide() && player != null) {
            BlockPos blockpos = context.getClickedPos();
            BlockState blockstate = level.getBlockState(blockpos);

            if (handleInteraction(player, blockstate, level, blockpos, context.getItemInHand())) {
                context.getItemInHand().hurtAndBreak(1, player,
                        context.getHand()
                                == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                if (player instanceof ServerPlayer serverPlayer) {
                    ModAdvancements.grantCriterion(serverPlayer, "use_wrench");
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        return InteractionResult.SUCCESS;
    }


    private boolean handleInteraction(Player player, BlockState stateClicked, Level level, BlockPos pos, ItemStack wrenchStack) {
        if (stateClicked.hasProperty(BlockStateProperties.SLAB_TYPE)
                && stateClicked.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE
                || stateClicked.hasProperty(BlockStateProperties.EXTENDED)
                && stateClicked.getValue(BlockStateProperties.EXTENDED)
                || stateClicked.getBlock() instanceof PistonHeadBlock
                || stateClicked.getBlock() instanceof MovingPistonBlock
                || stateClicked.getBlock() instanceof BedBlock) {
            return false;
        }
        Holder<Block> holder = stateClicked.typeHolder();
        StateDefinition<Block, BlockState> statedefinition = holder.value().getStateDefinition();
        Collection<Property<?>> allProperties = statedefinition.getProperties();

        Collection<Property<?>> editableProperties = allProperties.stream()
                .filter(EDITABLE_PROPERTIES::contains)
                .toList();

        if (editableProperties.isEmpty()) {
            return false;
        }

        Property<?> currentProperty = getCurrentProperty(wrenchStack, holder, editableProperties);

        if (player.isShiftKeyDown() && editableProperties.size() > 1) {
            Property<?> nextProperty = getNextProperty(editableProperties, currentProperty);
            setCurrentProperty(wrenchStack, holder, nextProperty);
            SoundHelper.sound(ModSounds.WRENCH_SWITCH).at(pos).withPitch(0.8f, 1.2f).play(level);
        } else {
            BlockState newState = tryChangingProperty(stateClicked, currentProperty, level, pos);
            if (newState == null) {
                newState = tryChangingAnyProperty(stateClicked, editableProperties, currentProperty, level, pos);
                if (newState == null) {
                    return false;
                }
            }

            level.setBlock(pos, newState, Block.UPDATE_ALL);

            SoundHelper.sound(ModSounds.WRENCH).at(pos).withPitch(0.8f, 1.2f).play(level);
        }

        return true;
    }

    private <T extends Comparable<T>> BlockState tryChangingProperty(BlockState state, Property<T> property, Level level, BlockPos pos) {
        if (state.hasProperty(BlockStateProperties.CHEST_TYPE)
                && state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE) return null;
        List<T> allowedValues = new ArrayList<>(property.getPossibleValues());
        T currentValue = state.getValue(property);
        int currentIndex = allowedValues.indexOf(currentValue);

        for (int i = 1; i < allowedValues.size(); i++) {
            int nextIndex = (currentIndex + i) % allowedValues.size();
            T nextValue = allowedValues.get(nextIndex);

            if (nextValue == SlabType.DOUBLE) {
                continue;
            }

            if (nextValue instanceof RailShape railShape && (!canSupportRigidBlock(level, pos.below()) ||
                    (railShape == RailShape.ASCENDING_EAST && !canSupportRigidBlock(level, pos.east())) ||
                    (railShape == RailShape.ASCENDING_WEST && !canSupportRigidBlock(level, pos.west())) ||
                    (railShape == RailShape.ASCENDING_NORTH && !canSupportRigidBlock(level, pos.north())) ||
                    (railShape == RailShape.ASCENDING_SOUTH && !canSupportRigidBlock(level, pos.south())))) {
                continue;
            }

            BlockState newState = state.setValue(property, nextValue);
            if (newState.canSurvive(level, pos)) {
                return newState;
            }
        }

        return null;
    }

    private BlockState tryChangingAnyProperty(BlockState state, Collection<Property<?>> editableProperties,
                                              Property<?> excludeProperty, Level level, BlockPos pos) {
        for (Property<?> property : editableProperties) {
            if (property.equals(excludeProperty)) {
                continue;
            }

            BlockState newState = tryChangingProperty(state, property, level, pos);
            if (newState != null) {
                return newState;
            }
        }

        return null;
    }


    private Property<?> getCurrentProperty(ItemStack stack, Holder<Block> block, Collection<Property<?>> editableProperties) {
        DebugStickState debugState = stack.get(DataComponents.DEBUG_STICK_STATE);
        if (debugState != null) {
            Property<?> property = debugState.properties().get(block);
            if (property != null && editableProperties.contains(property)) {
                return property;
            }
        }
        return editableProperties.iterator().next();
    }

    private void setCurrentProperty(ItemStack stack, Holder<Block> block, Property<?> property) {
        DebugStickState debugState = stack.getOrDefault(DataComponents.DEBUG_STICK_STATE, new DebugStickState(Map.of()));
        stack.set(DataComponents.DEBUG_STICK_STATE, debugState.withProperty(block, property));
    }

    private Property<?> getNextProperty(Collection<Property<?>> properties, Property<?> current) {
        List<Property<?>> propertyList = new ArrayList<>(properties);
        int currentIndex = propertyList.indexOf(current);
        int nextIndex = (currentIndex + 1) % propertyList.size();
        return propertyList.get(nextIndex);
    }
}