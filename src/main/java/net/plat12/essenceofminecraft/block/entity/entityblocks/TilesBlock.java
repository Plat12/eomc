package net.plat12.essenceofminecraft.block.entity.entityblocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer.TransformParticle;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.entity.entities.TilesBlockEntity;
import net.plat12.essenceofminecraft.block.tile.TileSlot;
import net.plat12.essenceofminecraft.item.items.CopperTileItem;
import net.plat12.essenceofminecraft.item.items.TileItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class TilesBlock extends ExtendedEntityBlock {

    public TilesBlock(Properties properties) {
        super(properties);
    }

    public static boolean isUnsupported(LevelReader level, BlockPos pos, TileSlot slot) {
        BlockPos supportPos = pos.relative(slot.face());
        VoxelShape surface = level.getBlockState(supportPos).getBlockSupportShape(level, supportPos).getFaceShape(slot.face().getOpposite());
        return Shapes.joinIsNotEmpty(surface, slot.supportShape(), BooleanOp.ONLY_SECOND);
    }

    private static boolean isUnsupported(LevelReader level, BlockPos pos, TilesBlockEntity tiles, TileSlot slot) {
        return tiles.hasTile(slot) && isUnsupported(level, pos, slot);
    }

    private static @Nullable TileSlot getTargetedSlot(Player player, BlockPos pos, TilesBlockEntity tiles) {
        Vec3 origin = Vec3.atLowerCornerOf(pos);
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0f, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK && blockHit.getBlockPos().equals(pos)) {
            TileSlot slot = TileSlot.forHit(blockHit.getDirection(), hit.getLocation().subtract(origin), tiles::hasTile);
            if (slot != null) return slot;
        }
        return TileSlot.closestToRay(player.getEyePosition().subtract(origin), player.getViewVector(1.0f), tiles::hasTile);
    }

    private static void playBreakEffects(ServerLevel level, BlockPos pos, TileSlot slot, TileItem tile) {
        Vec3 center = Vec3.atLowerCornerOf(pos).add(slot.box().getCenter());
        BlockSoundSet sounds = level.registryAccess().getOrThrow(tile.getSounds()).value();
        sounds.breakSound().ifPresent(s -> level.playSound(null, center.x, center.y, center.z, s, SoundSource.BLOCKS,
                (sounds.volume() + 1.0f) / 2.0f, sounds.pitch() * 0.8f));
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, tile), center.x, center.y, center.z,
                8, 0.1, 0.1, 0.1, 0.05);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TilesBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof TilesBlockEntity tiles ? tiles.getShape() : Shapes.empty();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        level.scheduleTick(pos, this, 1);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof TilesBlockEntity tiles
                && TileSlot.onFace(direction).stream().anyMatch(slot -> isUnsupported(level, pos, tiles, slot))) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof TilesBlockEntity tiles)) return;
        for (TileSlot slot : TileSlot.ALL) {
            if (!isUnsupported(level, pos, tiles, slot)) continue;
            TileItem tile = tiles.getTile(slot);
            tiles.setTile(slot, null);
            playBreakEffects(level, pos, slot, tile);
            popResource(level, pos, new ItemStack(tile));
        }
        if (tiles.countTiles() == 0) {
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        boolean isAxe = stack.is(ItemTags.AXES);
        if ((isAxe || stack.is(Items.HONEYCOMB)) && level.getBlockEntity(pos) instanceof TilesBlockEntity tiles) {
            TileSlot slot = TileSlot.forHit(hitResult.getDirection(),
                    hitResult.getLocation().subtract(Vec3.atLowerCornerOf(pos)), tiles::hasTile);
            if (slot != null && tiles.getTile(slot) instanceof CopperTileItem tile
                    && (isAxe ?
                    tile.isWaxed() || tile.getWeatherState() != WeatherState.UNAFFECTED : !tile.isWaxed())) {
                Holder<SoundEvent> sound;
                if (!isAxe) {
                    tiles.setTile(slot, CopperTileItem.getVariant(tile.getWeatherState(), true));
                    TransformParticle.WAX_ON.send(level, player, pos);
                    sound = SoundEvents.HONEYCOMB_WAX_ON;
                    stack.consume(1, player);
                } else {
                    if (tile.isWaxed()) {
                        tiles.setTile(slot, CopperTileItem.getVariant(tile.getWeatherState(), false));
                        TransformParticle.WAX_OFF.send(level, player, pos);
                        sound = SoundEvents.AXE_WAX_OFF;
                    } else {
                        tiles.setTile(slot, CopperTileItem.getVariant(tile.getWeatherState().previous(), false));
                        TransformParticle.SCRAPE.send(level, player, pos);
                        sound = SoundEvents.AXE_SCRAPE;
                    }
                    stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                }
                level.playSound(player, pos, sound.value(), SoundSource.BLOCKS);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof TilesBlockEntity tiles)) return;
        WeatherState stage = tiles.getYoungestCopperStage();
        if (stage == null || stage == WeatherState.OXIDIZED) return;

        List<TileSlot> weatheringSlots = TileSlot.ALL.stream()
                .filter(s -> tiles.getTile(s) instanceof CopperTileItem tile && !tile.isWaxed()
                        && tile.getWeatherState() == stage && random.nextFloat() < 0.05688889f)
                .toList();
        if (weatheringSlots.isEmpty()) return;

        int sameStageCount = 0;
        int olderCount = 0;
        for (BlockPos neighborPos : BlockPos.withinManhattan(pos, 4)) {
            if (neighborPos.equals(pos)) continue;
            WeatherState neighborStage = null;
            if (level.getBlockEntity(neighborPos) instanceof TilesBlockEntity neighborTiles) {
                neighborStage = neighborTiles.getYoungestCopperStage();
            } else if (level.getBlockState(neighborPos).getBlock() instanceof WeatheringCopper copper) {
                neighborStage = copper.getAge();
            }
            if (neighborStage == null) continue;
            if (neighborStage.compareTo(stage) < 0) return;
            if (neighborStage == stage) {
                sameStageCount++;
            } else {
                olderCount++;
            }
        }

        float olderRatio = (olderCount + 1f) / (olderCount + sameStageCount + 1f);
        float chance = olderRatio * olderRatio * (stage == WeatherState.UNAFFECTED ? 0.75f : 1f);
        for (TileSlot slot : weatheringSlots) {
            if (random.nextFloat() < chance) {
                tiles.setTile(slot, CopperTileItem.getVariant(stage.next(), false));
            }
        }
    }

    @Override
    public void spawnDestroyByEntityParticles(Level level, @Nullable Entity entity, BlockPos pos, BlockState state) {
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack,
                                       boolean willHarvest, FluidState fluid) {
        if (level.getBlockEntity(pos) instanceof TilesBlockEntity tiles) {
            TileSlot slot = getTargetedSlot(player, pos, tiles);
            if (slot != null) {
                TileItem tile = tiles.getTile(slot);
                if (level instanceof ServerLevel serverLevel) {
                    playBreakEffects(serverLevel, pos, slot, tile);
                }
                if (tiles.countTiles() > 1) {
                    tiles.setTile(slot, null);
                    if (willHarvest) {
                        popResource(level, pos, new ItemStack(tile));
                    }
                    return false;
                }
            }
        }
        return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TilesBlockEntity tiles
                ? tiles.getDrops() : List.of();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        if (level.getBlockEntity(pos) instanceof TilesBlockEntity tiles) {
            TileSlot slot = getTargetedSlot(player, pos, tiles);
            if (slot != null) return new ItemStack(tiles.getTile(slot));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        if (level.getBlockEntity(pos) instanceof TilesBlockEntity tiles) {
            TileItem tile = tiles.getMainTile();
            if (tile != null) return Optional.of(tile.getSounds());
        }
        return super.getSounds(state, level, pos, entity);
    }
}
