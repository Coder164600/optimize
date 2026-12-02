package com.multicore.config;

import com.multicore.MultiCoreMod;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Configuration for MultiCore mod.
 * Allows users to tune parallelization settings.
 */
public class MultiCoreConfig {
    private static final String CONFIG_FILE = "config/multicore.properties";
    
    // Thread pool sizes (0 = auto-detect based on available cores)
    public static int serverTickThreads = 0;
    public static int chunkGenThreads = 0;
    public static int entityTickThreads = 0;
    public static int pathfindingThreads = 0;
    public static int lightingThreads = 0;
    public static int generalThreads = 0;
    
    // Feature toggles
    public static boolean parallelWorldTicking = true;
    public static boolean parallelChunkGen = true;
    public static boolean parallelEntityTick = true;
    public static boolean parallelPathfinding = true;
    public static boolean parallelLighting = true;
    public static boolean parallelAI = true;
    public static boolean parallelParticles = true;
    
    // Performance settings
    public static int maxChunkGenQueueSize = 64;
    public static int maxPathfindingQueueSize = 32;
    public static boolean aggressiveThreading = false;
    public static boolean debugLogging = false;

    /**
     * Load configuration from file, creating defaults if needed.
     */
    public static void load() {
        Path configPath = Paths.get(CONFIG_FILE);
        Properties props = new Properties();
        
        try {
            if (Files.exists(configPath)) {
                try (InputStream is = Files.newInputStream(configPath)) {
                    props.load(is);
                }
                
                // Read values
                serverTickThreads = getInt(props, "serverTickThreads", 0);
                chunkGenThreads = getInt(props, "chunkGenThreads", 0);
                entityTickThreads = getInt(props, "entityTickThreads", 0);
                pathfindingThreads = getInt(props, "pathfindingThreads", 0);
                lightingThreads = getInt(props, "lightingThreads", 0);
                generalThreads = getInt(props, "generalThreads", 0);
                
                parallelWorldTicking = getBool(props, "parallelWorldTicking", true);
                parallelChunkGen = getBool(props, "parallelChunkGen", true);
                parallelEntityTick = getBool(props, "parallelEntityTick", true);
                parallelPathfinding = getBool(props, "parallelPathfinding", true);
                parallelLighting = getBool(props, "parallelLighting", true);
                parallelAI = getBool(props, "parallelAI", true);
                parallelParticles = getBool(props, "parallelParticles", true);
                
                maxChunkGenQueueSize = getInt(props, "maxChunkGenQueueSize", 64);
                maxPathfindingQueueSize = getInt(props, "maxPathfindingQueueSize", 32);
                aggressiveThreading = getBool(props, "aggressiveThreading", false);
                debugLogging = getBool(props, "debugLogging", false);
                
                MultiCoreMod.LOGGER.info("MultiCore config loaded from {}", configPath);
            } else {
                // Create default config
                saveDefaults(configPath);
                MultiCoreMod.LOGGER.info("MultiCore default config created at {}", configPath);
            }
        } catch (IOException e) {
            MultiCoreMod.LOGGER.error("Failed to load MultiCore config, using defaults", e);
        }
    }

    private static void saveDefaults(Path configPath) throws IOException {
        Files.createDirectories(configPath.getParent());
        
        Properties props = new Properties();
        props.setProperty("# MultiCore Configuration", "");
        props.setProperty("# Set thread counts to 0 for automatic detection based on CPU cores", "");
        props.setProperty("", "");
        props.setProperty("serverTickThreads", "0");
        props.setProperty("chunkGenThreads", "0");
        props.setProperty("entityTickThreads", "0");
        props.setProperty("pathfindingThreads", "0");
        props.setProperty("lightingThreads", "0");
        props.setProperty("generalThreads", "0");
        props.setProperty("", "");
        props.setProperty("# Feature toggles", "");
        props.setProperty("parallelWorldTicking", "true");
        props.setProperty("parallelChunkGen", "true");
        props.setProperty("parallelEntityTick", "true");
        props.setProperty("parallelPathfinding", "true");
        props.setProperty("parallelLighting", "true");
        props.setProperty("parallelAI", "true");
        props.setProperty("parallelParticles", "true");
        props.setProperty("", "");
        props.setProperty("# Performance settings", "");
        props.setProperty("maxChunkGenQueueSize", "64");
        props.setProperty("maxPathfindingQueueSize", "32");
        props.setProperty("aggressiveThreading", "false");
        props.setProperty("debugLogging", "false");
        
        try (OutputStream os = Files.newOutputStream(configPath)) {
            props.store(os, "MultiCore Configuration - Forces Minecraft to use all CPU cores");
        }
    }

    private static int getInt(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private static boolean getBool(Properties props, String key, boolean defaultValue) {
        String value = props.getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value.trim());
        }
        return defaultValue;
    }
}
