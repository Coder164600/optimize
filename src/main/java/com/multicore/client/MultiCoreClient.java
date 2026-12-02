package com.multicore.client;

import net.fabricmc.api.ClientModInitializer;
import com.multicore.MultiCoreMod;

public class MultiCoreClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MultiCoreMod.LOGGER.info("MultiCore client-side initialized!");
    }
}
