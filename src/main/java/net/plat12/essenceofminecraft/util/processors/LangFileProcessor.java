package net.plat12.essenceofminecraft.util.processors;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.LOGGER;


public class LangFileProcessor {
    static void main(String[] args) {
        String inputFilePath = "D:\\Games\\Minecraft\\Mod developing\\Projects\\EoMC\\src\\main\\resources\\assets\\essenceofminecraft\\lang\\old\\en_us.json";
        String outputDirectory = "D:\\Games\\Minecraft\\Mod developing\\Projects\\EoMC\\run";

        try {
            Files.createDirectories(Paths.get(outputDirectory));
            Path outputPath = Paths.get(outputDirectory, "lang_processing_output.txt");

            try (BufferedReader reader = new BufferedReader(new FileReader(inputFilePath));
                 BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath.toFile()))) {

                Pattern pattern = Pattern.compile("\"(.*?)\"\\s*:\\s*\"(.*?)\"");
                String line;

                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.equals("{") || line.equals("}")) continue;

                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        String key = matcher.group(1);
                        String value = matcher.group(2);

                        if (isPotionKey(key) || isEssenceOfMinecraftNamespace(key)) {
                            continue;
                        }

                        writer.write(String.format("\"%s\":\"%s\"%n", key, value));
                    }
                }
            }

            LOGGER.info("Processing complete. Output saved to: {}", outputPath);
        } catch (IOException e) {
            LOGGER.error("Error while processing the lang file", e);
        }
    }

    private static boolean isPotionKey(String key) {
        return key.contains("potion") ||
                key.contains("effect.") ||
                key.startsWith("item.minecraft.potion") ||
                key.startsWith("item.minecraft.splash_potion") ||
                key.startsWith("item.minecraft.lingering_potion");
    }

    private static boolean isEssenceOfMinecraftNamespace(String key) {
        return key.contains("essenceofminecraft") ||
                key.startsWith("block.essenceofminecraft.") ||
                key.startsWith("item.essenceofminecraft.");
    }
}