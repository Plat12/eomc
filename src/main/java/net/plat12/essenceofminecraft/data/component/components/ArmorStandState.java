package net.plat12.essenceofminecraft.data.component.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.decoration.ArmorStand;

public record ArmorStandState(boolean isSmall, boolean hasArms, boolean hasBasePlate,
                              ArmorStand.ArmorStandPose pose) {
    public static final Codec<ArmorStandState> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.BOOL.fieldOf("isSmall").forGetter(ArmorStandState::isSmall),
            Codec.BOOL.fieldOf("hasArms").forGetter(ArmorStandState::hasArms),
            Codec.BOOL.fieldOf("hasBasePlate").forGetter(ArmorStandState::hasBasePlate),
            ArmorStand.ArmorStandPose.CODEC.fieldOf("pose").forGetter(ArmorStandState::pose)
    ).apply(builder, ArmorStandState::new));


    public static final ArmorStandState DEFAULT =
            new ArmorStandState(false, true, true, ArmorStand.ArmorStandPose.DEFAULT);

    public static final ArmorStandState SMALL =
            new ArmorStandState(true, true, true, ArmorStand.ArmorStandPose.DEFAULT);


    public static ArmorStandState of(ArmorStand stand) {
        return new ArmorStandState(stand.isSmall(), stand.showArms(), stand.showBasePlate(), stand.getArmorStandPose());
    }

    public void apply(ArmorStand stand) {
        stand.setShowArms(hasArms);
        stand.setNoBasePlate(!hasBasePlate);
        stand.setArmorStandPose(pose);
        stand.setSmall(isSmall);
    }

    public int index() {
        int result = 0;
        if (isSmall) result |= 1;
        if (hasArms) result |= 2;
        if (hasBasePlate) result |= 4;
        return result;
    }
}
