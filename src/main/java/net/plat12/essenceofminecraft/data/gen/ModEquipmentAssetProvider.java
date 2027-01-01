package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.plat12.essenceofminecraft.item.ModMaterials;

import java.util.function.BiConsumer;

public class ModEquipmentAssetProvider extends EquipmentAssetProvider {
    public ModEquipmentAssetProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        EquipmentClientInfo.Layer ancient = new EquipmentClientInfo.Layer(ModMaterials.ANCIENT.identifier());
        output.accept(ModMaterials.ANCIENT, EquipmentClientInfo.builder()
                .addLayers(EquipmentClientInfo.LayerType.HUMANOID, ancient)
                .addLayers(EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS, ancient)
                .build());
    }

    @Override
    public String getName() {
        return "Essence Of Minecraft equipment assets";
    }
}
