package net.plat12.essenceofminecraft.block.entity.entityblocks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.plat12.essenceofminecraft.block.entity.entities.SnaultBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.container.PiggyBankItemHandler;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;

public class SnaultBlock extends ExtendedEntityBlock {

    public static final BooleanProperty OPEN_SIDE = BooleanProperty.create("open_side");
    public static final BooleanProperty OPEN_TOP = BooleanProperty.create("open_top");
    public static final int MAX_ITEMS_IN_TOOLTIP = 8;
    private static final int SHUTTER_OPEN_TICKS = 20;

    public SnaultBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN_SIDE, false).setValue(OPEN_TOP, false));
    }

    public static void appendHoverText(ItemStack stack, Consumer<Component> tooltipComponents) {
        PiggyBankItemHandler contents = stack.get(ModDataComponents.PIGGY_BANK_DATA);
        boolean isEmpty = contents == null || contents.isEmpty();

        if (ClientStorage.isShiftKeyDown()) {
            if (isEmpty) {
                tooltipComponents.accept(getText("empty").withStyle(ChatFormatting.GRAY));
            } else {
                addDetailedTooltip(contents, tooltipComponents);
            }
            return;
        }

        tooltipComponents.accept(getText("info",
                SnaultBlockEntity.CAPACITY / Item.DEFAULT_MAX_STACK_SIZE).withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(getText("info_2").withStyle(ChatFormatting.GRAY));
        if (!isEmpty) {
            tooltipComponents.accept(getText("fill", contents.getFillBar(24),
                    contents.getFormattedFillPercentage()).withStyle(ChatFormatting.GRAY));
            tooltipComponents.accept(getText("shift").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void addDetailedTooltip(PiggyBankItemHandler contents, Consumer<Component> tooltipComponents) {
        Map<Item, Integer> itemCounts = new LinkedHashMap<>();
        for (ItemStack itemStack : contents.getStacks()) {
            itemCounts.merge(itemStack.getItem(), itemStack.getCount(), Integer::sum);
        }

        List<Map.Entry<Item, Integer>> topItems = itemCounts.entrySet().stream()
                .sorted(Map.Entry.<Item, Integer>comparingByValue().reversed())
                .limit(MAX_ITEMS_IN_TOOLTIP)
                .toList();
        for (Map.Entry<Item, Integer> entry : topItems) {
            tooltipComponents.accept(Component.translatable("item.container.item_count",
                            new ItemStack(entry.getKey()).getHoverName(), entry.getValue())
                    .withStyle(ChatFormatting.GRAY));
        }

        int moreCount = itemCounts.size() - topItems.size();
        if (moreCount > 0) {
            tooltipComponents.accept(Component.translatable("item.container.more_items", moreCount)
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    private static MutableComponent getText(String key, Object... args) {
        return Component.translatable("tooltip.essenceofminecraft.snault" + "." + key, args);
    }

    private static boolean isOpen(BlockState state) {
        return state.getValue(OPEN_SIDE) || state.getValue(OPEN_TOP);
    }

    private static void playShutterSound(Level level, BlockPos pos, SoundEvent sound) {
        SoundHelper.sound(sound).at(pos).withVolume(0.3F).withPitch(0.9F, 1.3F).play(level);
    }

    private static void spawnInsertParticles(ServerLevel level, BlockPos pos, Direction direction) {
        Vec3 center = Vec3.atBottomCenterOf(pos);
        if (direction == Direction.UP) {
            spawnDust(level, center.add(0, 1.1, 0), 28, 0.2F, 0, 0.2F, 0);
        } else {
            float offset = 0.05F;
            boolean isXAxis = direction.getAxis() == Direction.Axis.X;
            spawnDust(level, center.add(direction.getStepX() * 0.6, 0.9, direction.getStepZ() * 0.6),
                    4, isXAxis ? 0 : offset, offset, isXAxis ? offset : 0, 0.02);
        }
    }

    private static void spawnDust(ServerLevel level, Vec3 center, int count, float xOffset, float yOffset, float zOffset, double speed) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            level.sendParticles(ParticleTypes.DUST_PLUME,
                    center.x + xOffset * floatInRange(-1, 1, random),
                    center.y + yOffset * floatInRange(-1, 1, random),
                    center.z + zOffset * floatInRange(-1, 1, random),
                    1, 0, 0, 0, speed);
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SnaultBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN_SIDE, OPEN_TOP);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof SnaultBlockEntity be) || !isOpen(state)) {
            return;
        }

        long ticksSinceInsertion = level.getGameTime() - be.getLastInsertionTime();
        if (ticksSinceInsertion >= SHUTTER_OPEN_TICKS) {
            level.setBlockAndUpdate(pos, state.setValue(OPEN_TOP, false).setValue(OPEN_SIDE, false));
            playShutterSound(level, pos, ModSounds.SNAULT_CLOSE.get());
        } else {
            level.scheduleTick(pos, this, SHUTTER_OPEN_TICKS - (int) ticksSinceInsertion);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown() || isOpen(state)
                || !(level.getBlockEntity(pos) instanceof SnaultBlockEntity be)) {
            return super.useWithoutItem(state, level, pos, player, hitResult);
        }
        if (level instanceof ServerLevel serverLevel) {
            be.pickUp();
            spawnDust(serverLevel, Vec3.atCenterOf(pos), 24, 0.4F, 0.4F, 0.4F, 0);
            SoundHelper.sound(ModSounds.SNAULT_PICK_UP).at(pos).withVolume(0.4F).withPitch(0.1F, 0.5F).play(level);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        Direction direction = hitResult.getDirection();
        if (direction == Direction.DOWN || !PiggyBankItemHandler.canStore(ItemResource.of(stack))
                || !(level.getBlockEntity(pos) instanceof SnaultBlockEntity be)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        boolean isTop = direction == Direction.UP;
        int inserted = be.insertByHand(stack, isTop ? stack.getCount() : 1);
        if (inserted == 0) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        stack.consume(inserted, player);

        float fill = (float) be.getContents().getFillPercentage();
        float pitch = isTop ? 0.2F + 0.65F * fill : 1.1F + 0.4F * fill;
        SoundHelper.sound(ModSounds.SNAULT_INSERT).at(pos).withVolume(0.4F)
                .withPitch(pitch, pitch + 0.25F).play(level);
        spawnInsertParticles(serverLevel, pos, direction);

        BooleanProperty shutter = isTop ? OPEN_TOP : OPEN_SIDE;
        if (!state.getValue(shutter)) {
            level.setBlockAndUpdate(pos, state.setValue(shutter, true));
            playShutterSound(level, pos, ModSounds.SNAULT_OPEN.get());
        }
        level.scheduleTick(pos, this, SHUTTER_OPEN_TICKS);
        return InteractionResult.SUCCESS;
    }
}
