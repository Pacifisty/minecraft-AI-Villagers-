package com.aivillagers.aivillagers.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Captures everything the mod needs to know about an NPC at a given moment.
 *
 * <p>Instances are mutable – they are updated on every tick cycle or
 * whenever a relevant world event fires.</p>
 */
public class VillagerState {

    /** Earliest hour (inclusive) that counts as night-time. */
    public static final int NIGHT_START_HOUR = 19;

    /** Latest hour (exclusive) that still counts as night-time. */
    public static final int NIGHT_END_HOUR = 6;

    /** Minecraft entity UUID of the villager. */
    private final UUID villagerUuid;

    /** Display name shown in dialogue. */
    private String name;

    /** Villager profession string (e.g. "farmer", "blacksmith"). */
    private String profession;

    /** Human-readable description of the NPC's current location. */
    private String currentLocation = "unknown";

    /** In-game hour (0–23). */
    private int currentHour = 6;

    /** Description of the nearest threat, or {@code null} if none. */
    private String nearbyThreat = null;

    /** Name of the nearest player, or {@code null} if no player is close. */
    private String nearbyPlayerName = null;

    /** Per-player reputation scores in the range [-100, 100]. */
    private final Map<String, Integer> playerReputation = new HashMap<>();

    /** The NPC's dominant emotion right now. */
    private VillagerEmotion emotion = VillagerEmotion.NEUTRAL;

    /** Short-term episodic memory. */
    private final VillagerMemory memory = new VillagerMemory();

    /** Fixed personality profile. */
    private final VillagerPersonality personality;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public VillagerState(UUID villagerUuid, String name, String profession,
                         VillagerPersonality personality) {
        this.villagerUuid = villagerUuid;
        this.name = name;
        this.profession = profession;
        this.personality = personality;
    }

    // ---------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------

    public UUID getVillagerUuid() { return villagerUuid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String loc) { this.currentLocation = loc; }

    public int getCurrentHour() { return currentHour; }
    public void setCurrentHour(int hour) { this.currentHour = Math.max(0, Math.min(23, hour)); }

    public String getNearbyThreat() { return nearbyThreat; }
    public void setNearbyThreat(String threat) { this.nearbyThreat = threat; }

    public boolean hasThreat() { return nearbyThreat != null && !nearbyThreat.isBlank(); }

    public String getNearbyPlayerName() { return nearbyPlayerName; }
    public void setNearbyPlayerName(String playerName) { this.nearbyPlayerName = playerName; }

    public VillagerEmotion getEmotion() { return emotion; }
    public void setEmotion(VillagerEmotion emotion) { this.emotion = emotion; }

    public VillagerMemory getMemory() { return memory; }

    public VillagerPersonality getPersonality() { return personality; }

    // ---------------------------------------------------------------
    // Reputation helpers
    // ---------------------------------------------------------------

    /**
     * Returns the reputation score for {@code playerName}, defaulting to
     * {@code 0} when the player is unknown.
     */
    public int getReputation(String playerName) {
        return playerReputation.getOrDefault(playerName, 0);
    }

    /**
     * Adjusts the reputation score for {@code playerName} by {@code delta}.
     * The resulting value is clamped to {@code [-100, 100]}.
     */
    public void adjustReputation(String playerName, int delta) {
        int current = playerReputation.getOrDefault(playerName, 0);
        playerReputation.put(playerName, Math.max(-100, Math.min(100, current + delta)));
    }

    /**
     * Returns a human-readable label for the current reputation with
     * {@code playerName} suitable for inclusion in an AI prompt.
     */
    public String getReputationLabel(String playerName) {
        int score = getReputation(playerName);
        if (score >= 60)  return "very positive";
        if (score >= 20)  return "positive";
        if (score >= -20) return "neutral";
        if (score >= -60) return "negative";
        return "very negative";
    }

    /** Returns {@code true} when the current hour is considered night-time. */
    public boolean isNight() {
        return currentHour >= NIGHT_START_HOUR || currentHour < NIGHT_END_HOUR;
    }
}
