package net.plat12.essenceofminecraft.mixin.enchantment;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EnchantmentNames.class)
public class EnchantmentNamesMixin {
    @Unique
    private static final String[] COMBINED_WORDS;


    @Unique
    private static final String[] CUSTOM_WORDS = {
            "essence", "of", "minecraft", "plat", "yarn", "phantom", "paul", "enderwolf",
            "neoforge", "karate", "man", "bitchass", "eni", "stone", "seefour", "fumb", "commoble", "star", "traveler",
            "bolb", "gigaherz", "this", "vexes", "allay", "housemd", "innie", "outie", "lumon", "mark", "helly",
            "milchick", "irving", "dylan", "cobel", "kier", "eagan", "amogus", "scrimblo", "blorbo", "tumblr", "absolute",
            "cinema", "abysmal", "dogshit", "sue", "me", "mojang", "lol", "birdbrain", "kris", "berdly", "susie", "ralsei",
            "spamton", "g", "tenna", "ant-tenna", "clanker", "void-lugger", "tv", "time", "IMAGEFRIEND", "gaster", "knight",
            "gerson", "boykisser", "bhostgusters", "platinum", "fortyeight", "weirdland", "deltarune", "tomorrow", "java",
            "ihatejava", "ilovejava",
            "copperbrain", "fizzlebop", "redstone", "glowstone", "quartzcore", "blockhead", "pickblock",
            "netherite", "sniffer", "warden", "shrieker", "froglight", "bundle", "enderpearl", "voidstep",
            "codewizard", "stacktrace", "nullpointer", "segfault", "bugman", "fixit", "bleb", "yippee", "hollowvoid", "rtfm", "funnybone",
            "ratman", "cheesebrain", "dirtblock", "grass", "sandstone", "prismarine", "slimeball", "witherskull",
            "aeiou", "yandere", "baka", "doomer", "zoomer", "boomer", "sigma", "grindset",
            "minecraftstorymode", "notch", "jeb", "herobrine", "entity303", "villainsbane", "spawncamp",
            "ultraforge", "microforge", "megaforge", "chunky", "lagspike", "tpsdrop",
            "bozo", "clueless", "skibidi", "toilet", "rizzler", "grimace", "shake",
            "plankton", "krabby", "patty", "goober", "giga", "chad", "slop",
            "dripstone", "deepdark", "ancientcity", "stronghold", "fortress",
            "modrinth", "curseforge", "fabric", "forge", "essmod", "esscraft",
            "snailhouse", "slugbucket", "shellman", "mossling", "fungusfriend",
            "shart", "bonk", "beepboop", "oingo", "boingo", "shoob", "doop",
            "voidling", "recondite", "runestone", "glyph", "sigil", "primer",
            "omelet", "jorking", "goose", "beanboy", "meatcube", "breadstick",
            "shrimpo", "lobbert", "crabbo", "fishstick", "salmonrun", "tentacool"
    };

    static {
        String[] vanilla = new String[]{
                "the", "elder", "scrolls", "klaatu", "berata", "niktu", "xyzzy", "bless", "curse",
                "light", "darkness", "fire", "air", "earth", "water", "hot", "dry", "cold", "wet",
                "ignite", "snuff", "embiggen", "twist", "shorten", "stretch", "fiddle", "destroy",
                "imbue", "galvanize", "enchant", "free", "limited", "range", "of", "towards",
                "inside", "sphere", "cube", "self", "other", "ball", "mental", "physical", "grow",
                "shrink", "demon", "elemental", "spirit", "animal", "creature", "beast", "humanoid",
                "undead", "fresh", "stale", "phnglui", "mglwnafh", "cthulhu", "rlyeh", "wgahnagl",
                "fhtagn", "baguette"
        };
        COMBINED_WORDS = new String[vanilla.length + CUSTOM_WORDS.length];
        System.arraycopy(vanilla, 0, COMBINED_WORDS, 0, vanilla.length);
        System.arraycopy(CUSTOM_WORDS, 0, COMBINED_WORDS, vanilla.length, CUSTOM_WORDS.length);
    }

    @Shadow
    private RandomSource random;

    /**
     * @author Essencedev
     * @reason needed
     */
    @Overwrite
    public FormattedText getRandomName(Font font, int maxWidth) {
        StringBuilder result = new StringBuilder();
        int wordCount = this.random.nextInt(2) + 3;

        for (int i = 0; i < wordCount; i++) {
            if (i != 0) result.append(" ");
            result.append(Util.getRandom(COMBINED_WORDS, this.random));
        }

        int maxChars = maxWidth / 6;
        String full = result.toString();
        String truncated = full.length() <= maxChars ? full : full.substring(0, maxChars);

        return FormattedText.of(truncated);
    }
}