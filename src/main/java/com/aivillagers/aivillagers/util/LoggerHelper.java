package com.aivillagers.aivillagers.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Centralised logging helper for the AI Villagers mod.
 *
 * <p>Wraps SLF4J (available via Fabric's bundled Log4j2 implementation)
 * and prefixes all messages with the mod identifier for easy filtering
 * in the server log.</p>
 */
public final class LoggerHelper {

    private static final Logger LOGGER =
            LoggerFactory.getLogger("aivillagers");

    private LoggerHelper() {}

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void debug(String message) {
        LOGGER.debug(message);
    }

    public static void warn(String message) {
        LOGGER.warn(message);
    }

    public static void error(String message) {
        LOGGER.error(message);
    }

    public static void error(String message, Throwable cause) {
        LOGGER.error(message, cause);
    }
}
