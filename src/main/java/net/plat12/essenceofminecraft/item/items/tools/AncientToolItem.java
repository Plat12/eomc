package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.plat12.essenceofminecraft.item.ModMaterials;
import net.plat12.essenceofminecraft.registry.HolderHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;


public class AncientToolItem extends Item {

    private final boolean isAxe;
    private final boolean isHoe;
    private final boolean isShovel;


    public AncientToolItem(ToolMaterial toolMaterial, float attackDamage, float attackSpeed, Item.Properties properties, boolean isAxe, boolean isHoe, boolean isPickaxe, boolean isShovel) {
        super(createProperties(properties, toolMaterial, attackDamage, attackSpeed, isAxe, isHoe, isPickaxe, isShovel));
        this.isAxe = isAxe;
        this.isHoe = isHoe;
        this.isShovel = isShovel;

    }

    private static Item.Properties createProperties(Item.Properties baseProperties,
                                                    ToolMaterial toolMaterial, float attackDamage, float attackSpeed,
                                                    boolean isAxe, boolean isHoe, boolean isPickaxe, boolean isShovel) {
        ItemAttributeModifiers attributes = ancientReach(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                attackDamage + toolMaterial.attackDamageBonus(),
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                                attackSpeed,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND), EquipmentSlotGroup.MAINHAND)
                .build();

        return baseProperties
                .stacksTo(1)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .enchantable(toolMaterial.enchantmentValue())
                .delayedComponent(DataComponents.TOOL, context -> new Tool(
                        List.of(
                                Tool.Rule.deniesDrops(context.getOrThrow(toolMaterial.incorrectBlocksForDrops())),
                                Tool.Rule.minesAndDrops(
                                        getMinedBlocks(context, isAxe, isHoe, isPickaxe, isShovel),
                                        toolMaterial.speed())),
                        1.0F, 1, true))
                .attributes(attributes)
                .component(DataComponents.WEAPON, new Weapon(2, isAxe ? 5 : 0));
    }

    private static HolderSet<Block> getMinedBlocks(HolderGetter.Provider lookup,
                                                   boolean isAxe, boolean isHoe, boolean isPickaxe, boolean isShovel) {
        List<TagKey<Block>> tags = new ArrayList<>(2);
        if (isPickaxe) tags.add(BlockTags.MINEABLE_WITH_PICKAXE);
        if (isAxe) tags.add(BlockTags.MINEABLE_WITH_AXE);
        if (isShovel) tags.add(BlockTags.MINEABLE_WITH_SHOVEL);
        if (isHoe) tags.add(BlockTags.MINEABLE_WITH_HOE);

        if (tags.size() != 2) return HolderSet.empty();

        return HolderHelper.join(lookup.getOrThrow(tags.get(0)), lookup.getOrThrow(tags.get(1)));
    }

    public static @NotNull ItemAttributeModifiers ancientArmorAttributes(ArmorType type) {
        return ModMaterials.ANCIENT_ARMOR_MATERIAL.createAttributes(type).withModifierAdded(
                Attributes.BLOCK_INTERACTION_RANGE,
                new AttributeModifier(modIdentifier("ancient_reach_" + type.getName()),
                        1f, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.bySlot(type.getSlot()));
    }

    private static ItemAttributeModifiers.Builder ancientReach(ItemAttributeModifiers.Builder builder, EquipmentSlotGroup slot) {
        return builder.add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(
                        modIdentifier("ancient_reach"),
                        1f, AttributeModifier.Operation.ADD_VALUE), slot);
    }


    @Override
    public InteractionResult useOn(UseOnContext context) {
        List<ResourceKey<BlockTransformer>> transformers = new ArrayList<>(2);
        if (isAxe) transformers.add(BlockTransformers.AXE);
        if (isShovel) transformers.add(BlockTransformers.SHOVEL);
        if (isHoe) transformers.add(BlockTransformers.HOE);

        for (ResourceKey<BlockTransformer> key : transformers) {
            Holder<BlockTransformer> transformer = context.getLevel().registryAccess().getOrThrow(key);
            InteractionResult result = transformer.value().transformBlock(context, transformer);
            if (result != InteractionResult.PASS) return result;
        }
        return InteractionResult.PASS;
    }


    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
        return (itemAbility == ItemAbilities.AXE_DIG && isAxe) ||
                (itemAbility == ItemAbilities.HOE_DIG && isHoe) ||
                ((itemAbility == ItemAbilities.SHOVEL_DIG || itemAbility == ItemAbilities.SHOVEL_DOUSE) && isShovel);
    }
}
