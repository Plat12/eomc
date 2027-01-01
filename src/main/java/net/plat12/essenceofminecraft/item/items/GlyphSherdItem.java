package net.plat12.essenceofminecraft.item.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class GlyphSherdItem extends TileItem {

    public static final String BLANK = "blank";

    private final String glyph;

    public GlyphSherdItem(Properties properties, String glyph) {
        super(properties, BlockSoundSets.DECORATED_POT);
        this.glyph = glyph;
    }

    @Override
    public Identifier getFrontTexture() {
        return modIdentifier("block/glyph_" + glyph);
    }

    @Override
    public Identifier getSideTexture() {
        return modIdentifier("block/glyph_" + BLANK);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> components, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, components, flag);
        components.accept(Component.translatable("tooltip.essenceofminecraft.glyph_sherd_" + glyph)
                .withStyle(ChatFormatting.GRAY));
    }
}
