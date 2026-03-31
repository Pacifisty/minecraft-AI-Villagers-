package com.aivillagers.aivillagers.persistence;

import com.aivillagers.aivillagers.entity.VillagerPersonality;
import com.aivillagers.aivillagers.util.LoggerHelper;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Persists and loads {@link VillagerPersonality} to/from JSON files.
 *
 * <p>Personality data is immutable after creation so it is only written once
 * (when the villager is first registered) and then read on every server
 * start.</p>
 */
public final class PersonalityRepository {

    private static final Path DATA_DIR =
            Paths.get("data", "aivillagers", "personality");

    private PersonalityRepository() {}

    /**
     * Persists the personality of the given villager.
     *
     * @param uuid        villager UUID
     * @param personality personality profile to save
     */
    public static void save(UUID uuid, VillagerPersonality personality) {
        Path file = DATA_DIR.resolve(uuid + ".personality.json");
        PersonalityDto dto = PersonalityDto.from(personality);
        boolean ok = JsonStorage.write(file, dto);
        if (!ok) {
            LoggerHelper.warn("Could not save personality for villager " + uuid);
        }
    }

    /**
     * Loads the personality for the given villager UUID.
     *
     * @param uuid villager UUID
     * @return the saved {@link VillagerPersonality}, or a default one if
     *         no data exists on disk
     */
    public static VillagerPersonality load(UUID uuid) {
        Path file = DATA_DIR.resolve(uuid + ".personality.json");
        PersonalityDto dto = JsonStorage.read(file, PersonalityDto.class);
        if (dto == null) {
            return new VillagerPersonality();
        }
        return dto.toPersonality();
    }

    // ---------------------------------------------------------------
    // DTO
    // ---------------------------------------------------------------

    private static class PersonalityDto {
        int extroversion;
        int caution;
        int kindness;
        int curiosity;
        int discipline;
        int greed;
        int courage;

        static PersonalityDto from(VillagerPersonality p) {
            PersonalityDto dto = new PersonalityDto();
            dto.extroversion = p.getExtroversion();
            dto.caution      = p.getCaution();
            dto.kindness     = p.getKindness();
            dto.curiosity    = p.getCuriosity();
            dto.discipline   = p.getDiscipline();
            dto.greed        = p.getGreed();
            dto.courage      = p.getCourage();
            return dto;
        }

        VillagerPersonality toPersonality() {
            VillagerPersonality p = new VillagerPersonality();
            p.setExtroversion(extroversion);
            p.setCaution(caution);
            p.setKindness(kindness);
            p.setCuriosity(curiosity);
            p.setDiscipline(discipline);
            p.setGreed(greed);
            p.setCourage(courage);
            return p;
        }
    }
}
