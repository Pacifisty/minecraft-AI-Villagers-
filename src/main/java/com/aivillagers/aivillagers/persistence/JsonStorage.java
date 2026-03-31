package com.aivillagers.aivillagers.persistence;

import com.aivillagers.aivillagers.util.LoggerHelper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Low-level JSON file storage utility.
 *
 * <p>Reads and writes arbitrary objects as pretty-printed JSON using Gson.
 * All I/O errors are caught and logged; callers receive {@code null} on
 * read failure and a boolean flag on write failure.</p>
 */
public final class JsonStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonStorage() {}

    /**
     * Writes {@code value} to {@code file} as JSON.
     *
     * @param file  target file path (parent directories are created if needed)
     * @param value the object to serialise
     * @return {@code true} on success
     */
    public static boolean write(Path file, Object value) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                GSON.toJson(value, w);
            }
            return true;
        } catch (IOException | JsonIOException e) {
            LoggerHelper.error("Failed to write JSON to " + file, e);
            return false;
        }
    }

    /**
     * Reads {@code file} and deserialises it as an instance of
     * {@code type}.
     *
     * @param file target file path
     * @param type class of the expected type
     * @return deserialised object, or {@code null} if the file does not
     *         exist or cannot be parsed
     */
    public static <T> T read(Path file, Class<T> type) {
        if (!Files.exists(file)) {
            return null;
        }
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return GSON.fromJson(r, type);
        } catch (IOException | JsonSyntaxException e) {
            LoggerHelper.error("Failed to read JSON from " + file, e);
            return null;
        }
    }
}
