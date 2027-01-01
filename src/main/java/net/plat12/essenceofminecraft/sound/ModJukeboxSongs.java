package net.plat12.essenceofminecraft.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.JukeboxSong;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModJukeboxSongs {
    public static final ResourceKey<JukeboxSong> NIGHT_ESSENCE =
            ResourceKey.create(Registries.JUKEBOX_SONG, modIdentifier("night_essence"));

    public static void bootstrap(BootstrapContext<JukeboxSong> context) {
        context.register(NIGHT_ESSENCE, new JukeboxSong(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.NIGHT_ESSENCE.get()),
                Component.translatable(Util.makeDescriptionId("jukebox_song", NIGHT_ESSENCE.identifier())),
                109, 8));
    }
}
