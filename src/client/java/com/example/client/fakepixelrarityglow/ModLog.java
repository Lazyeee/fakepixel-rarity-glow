package com.example.client.fakepixelrarityglow;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ModLog {

        private static final Path LOG_PATH = Path.of("config", "fakepixelrarityglow", "debug.log");
        private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        private static boolean initialized = false;

        private static synchronized void ensureReady() {
                if (initialized) return;
                initialized = true;
                try {
                        Files.createDirectories(LOG_PATH.getParent());
                        Files.deleteIfExists(LOG_PATH);
                } catch (IOException ignored) {
                }
        }

        public static synchronized void log(String message) {
                ensureReady();
                String line = "[" + LocalDateTime.now().format(TIME_FORMAT) + "] " + message;
                try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_PATH.toFile(), true))) {
                        writer.println(line);
                } catch (IOException ignored) {
                }
        }
}
