package net.plat12.essenceofminecraft.item;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.sound.ModSounds;

import java.util.EnumMap;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;

public class ModMaterials {
    public static final ToolMaterial ANCIENT_TOOL_MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            250,
            6f,
            1.5f,
            10,
            Tags.Items.BRICKS
    );
    public static ResourceKey<EquipmentAsset> ANCIENT = createId("ancient");
    public static final ArmorMaterial ANCIENT_ARMOR_MATERIAL = new ArmorMaterial(
            15,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 1);
                map.put(ArmorType.LEGGINGS, 4);
                map.put(ArmorType.CHESTPLATE, 5);
                map.put(ArmorType.HELMET, 2);
                map.put(ArmorType.BODY, 4);
            }),
            10,
            ModSounds.ANCIENT_ARMOR_EQUIP,
            0f,
            0f,
            Tags.Items.BRICKS,
            ANCIENT
    );

    static ResourceKey<EquipmentAsset> createId(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(MOD_ID, name));
    }
}
