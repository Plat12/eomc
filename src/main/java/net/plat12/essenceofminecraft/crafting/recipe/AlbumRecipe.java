package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSongAlbum;
import net.plat12.essenceofminecraft.item.ModItems;

public class AlbumRecipe extends CustomRecipe {
    public AlbumRecipe() {
        super();
    }

    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        return NoteBlockSongAlbum.canCreate(craftingInput.items());
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput) {
        ItemStack result = new ItemStack(ModItems.ENGRAVABLE_DISC.get());
        result.set(ModDataComponents.NOTE_BLOCK_SONG, NoteBlockSongAlbum.createTrusted(craftingInput.items()));
        return result;

    }


    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.ALBUM.get();
    }
}
