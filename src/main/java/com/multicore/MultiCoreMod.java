package com.multicore;

import com.multicore.config.MultiCoreConfig;
import com.multicore.threading.ThreadPoolManager;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MultiCoreMod implements ModInitializer {
    public static final String MOD_ID = "multicore";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("========================================");
        LOGGER.info("  MultiCore - Multi-Core CPU Optimizer  ");
        LOGGER.info("========================================");
        
        // Load configuration
        MultiCoreConfig.load();
        
        int availableCores = Runtime.getRuntime().availableProcessors();
        LOGGER.info("Detected {} CPU cores available", availableCores);
        LOGGER.info("Parallel World Ticking: {}", MultiCoreConfig.parallelWorldTicking);
        LOGGER.info("Parallel Chunk Generation: {}", MultiCoreConfig.parallelChunkGen);
        LOGGER.info("Parallel Entity Ticking: {}", MultiCoreConfig.parallelEntityTick);
        LOGGER.info("Parallel Pathfinding: {}", MultiCoreConfig.parallelPathfinding);
        LOGGER.info("Parallel Lighting: {}", MultiCoreConfig.parallelLighting);
        LOGGER.info("Parallel AI: {}", MultiCoreConfig.parallelAI);
        
        // Initialize the thread pool manager with all available cores
        ThreadPoolManager.initialize(availableCores);
        
        LOGGER.info("========================================");
        LOGGER.info("MultiCore initialized successfully!");
        LOGGER.info("All {} CPU cores will now be utilized.", availableCores);
        LOGGER.info("========================================");
    }
}
