package com.aivillagers.aivillagers.persistence;

import com.aivillagers.aivillagers.entity.VillagerMemory;
import com.aivillagers.aivillagers.util.LoggerHelper;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Persists and loads {@link VillagerMemory} to/from JSON files.
 *
 * <p>Each villager's memory is stored in a separate file named
 * {@code <uuid>.memory.json} under the data directory.</p>
 */
public final class MemoryRepository {

    private static final Path DATA_DIR = Paths.get("data", "aivillagers", "memory");

    private MemoryRepository() {}

    /**
     * Persists the current memory of the given villager.
     *
     * @param uuid   villager UUID
     * @param memory the memory object to save
     */
    public static void save(UUID uuid, VillagerMemory memory) {
        Path file = DATA_DIR.resolve(uuid + ".memory.json");
        MemoryDto dto = new MemoryDto(memory.getEntries());
        boolean ok = JsonStorage.write(file, dto);
        if (!ok) {
            LoggerHelper.warn("Could not save memory for villager " + uuid);
        }
    }

    /**
     * Loads memory for the given villager UUID.
     *
     * @param uuid villager UUID
     * @return a populated {@link VillagerMemory}, or an empty one if no
     *         data is found on disk
     */
    public static VillagerMemory load(UUID uuid) {
        Path file = DATA_DIR.resolve(uuid + ".memory.json");
        MemoryDto dto = JsonStorage.read(file, MemoryDto.class);
        VillagerMemory memory = new VillagerMemory();
        if (dto != null && dto.entries != null) {
            dto.entries.forEach(memory::remember);
        }
        return memory;
    }

    // ---------------------------------------------------------------
    // DTO
    // ---------------------------------------------------------------

    /** Plain data object used for JSON serialisation. */
    private static class MemoryDto {
        List<String> entries;

        MemoryDto(List<String> entries) {
            this.entries = entries != null ? new ArrayList<>(entries) : new ArrayList<>();
        }
    }
}
