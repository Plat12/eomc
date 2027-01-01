package net.plat12.essenceofminecraft.util.processors;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.LOGGER;

public class OggMonoConverter {

    private static final String[] FFMPEG_INFO_CMD = {"ffmpeg", "-i"};

    private static final String[] FFPROBE_CMD = {"ffprobe", "-v", "error", "-select_streams", "a:0",
            "-show_entries", "stream=channels", "-of", "csv=p=0"};

    private static final String[] FFMPEG_CONVERT_CMD = {"ffmpeg", "-y", "-i", null, "-ac", "1", null};

    static void main(String[] args) {

        String directoryPath = "D:\\Games\\Minecraft\\Mod developing\\Projects\\EoMC\\src\\main\\resources\\assets\\essenceofminecraft\\sounds";
        File directory = new File(directoryPath);

        if (!directory.exists() || !directory.isDirectory()) {
            LOGGER.error("The specified path is not a valid directory.");
            System.exit(1);
        }

        if (!isCommandAvailable("ffmpeg")) {
            LOGGER.error("ffmpeg is not available. Please install ffmpeg and make sure it's in your PATH.");
            System.exit(1);
        }

        try {
            List<File> oggFiles = findOggFiles(directory.toPath());
            LOGGER.info("Found {} .ogg files.", oggFiles.size());

            int convertedCount = 0;
            for (File oggFile : oggFiles) {
                if (convertToMonoIfNeeded(oggFile)) {
                    convertedCount++;
                }
            }

            LOGGER.info("Conversion complete. {} files were converted to mono.", convertedCount);

        } catch (IOException e) {
            LOGGER.error("Error while processing files", e);
        }
    }

    private static boolean isCommandAvailable(String command) {
        try {
            ProcessBuilder builder = new ProcessBuilder(
                    System.getProperty("os.name").toLowerCase().contains("win") ?
                            new String[]{"where", command} : new String[]{"which", command}
            );

            Process process = builder.start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static List<File> findOggFiles(Path directory) throws IOException {
        List<File> oggFiles = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(directory)) {
            oggFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".ogg"))
                    .map(Path::toFile)
                    .collect(Collectors.toList());
        }

        return oggFiles;
    }

    private static boolean convertToMonoIfNeeded(File oggFile) {
        try {
            int channels = getAudioChannels(oggFile);

            if (channels == 1) {
                LOGGER.info("{} is already mono. Skipping.", oggFile.getPath());
                return false;
            } else if (channels <= 0) {
                LOGGER.warn("Couldn't determine channel count for {}. Skipping.", oggFile.getPath());
                return false;
            }

            LOGGER.info("Converting {} to mono...", oggFile.getPath());

            File tempFile = File.createTempFile("mono_", ".ogg");
            tempFile.deleteOnExit();

            boolean success = convertToMono(oggFile, tempFile);

            if (success) {
                Files.delete(oggFile.toPath());
                Files.copy(tempFile.toPath(), oggFile.toPath());
                tempFile.delete();
                return true;
            } else {
                LOGGER.error("Failed to convert {}", oggFile.getPath());
                tempFile.delete();
                return false;
            }

        } catch (IOException e) {
            LOGGER.error("Error processing file {}", oggFile.getPath(), e);
        }

        return false;
    }

    private static int getAudioChannels(File oggFile) {
        try {
            String[] command = new String[FFPROBE_CMD.length + 1];
            System.arraycopy(FFPROBE_CMD, 0, command, 0, FFPROBE_CMD.length);
            command[command.length - 1] = oggFile.getAbsolutePath();

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line);
                }
            }

            if (process.waitFor(30, TimeUnit.SECONDS)) {
                try {
                    return Integer.parseInt(output.toString().trim());
                } catch (NumberFormatException e) {
                }
            }
        } catch (Exception e) {
        }

        try {
            String[] command = new String[FFMPEG_INFO_CMD.length + 1];
            System.arraycopy(FFMPEG_INFO_CMD, 0, command, 0, FFMPEG_INFO_CMD.length);
            command[command.length - 1] = oggFile.getAbsolutePath();

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            StringBuilder output = new StringBuilder();
            try (InputStream stream = process.getErrorStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    if (line.contains("Audio:") && line.contains("stereo")) {
                        return 2;
                    } else if (line.contains("Audio:") && line.contains("mono")) {
                        return 1;
                    } else if (line.contains("Audio:") && line.contains("channels")) {
                        String[] parts = line.split(",");
                        for (String part : parts) {
                            part = part.trim();
                            if (part.contains("channels")) {
                                String channelStr = part.split("channels")[0].trim();
                                try {
                                    return Integer.parseInt(channelStr);
                                } catch (NumberFormatException e) {
                                }
                            } else if (part.equals("stereo")) {
                                return 2;
                            } else if (part.equals("mono")) {
                                return 1;
                            }
                        }
                    }
                }
            }

            process.waitFor(30, TimeUnit.SECONDS);

            String outputStr = output.toString();
            if (outputStr.contains("stereo")) {
                return 2;
            } else if (outputStr.contains("mono")) {
                return 1;
            }

        } catch (Exception e) {
            LOGGER.error("Error getting channel count", e);
        }

        return -1;
    }

    private static boolean convertToMono(File input, File output) {
        try {
            String[] command = new String[FFMPEG_CONVERT_CMD.length];
            System.arraycopy(FFMPEG_CONVERT_CMD, 0, command, 0, FFMPEG_CONVERT_CMD.length);
            command[3] = input.getAbsolutePath();
            command[6] = output.getAbsolutePath();

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    while (reader.readLine() != null) {
                    }
                } catch (IOException e) {
                }
            }).start();

            boolean finished = process.waitFor(60, TimeUnit.SECONDS);
            return finished && process.exitValue() == 0;

        } catch (Exception e) {
            LOGGER.error("Error converting to mono", e);
            return false;
        }
    }
}

