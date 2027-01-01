package net.plat12.essenceofminecraft.item.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSong;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSongAlbum;

public class EngravableDiscItem extends Item {
    public EngravableDiscItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        NoteBlockSong song = itemStack.get(ModDataComponents.NOTE_BLOCK_SONG);
        String suffix = song == null ? "" : song instanceof NoteBlockSongAlbum ? "_album" : "_engraved";
        return Component.translatable("item.essenceofminecraft.engravable_disc" + suffix);
    }
}
