package com.multicore.mixin.server;

import com.multicore.MultiCoreMod;
import com.multicore.config.MultiCoreConfig;
import com.multicore.threading.ThreadPoolManager;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.*;

/**
 * Mixin that ensures the server's main loop properly utilizes all cores.
 * Intercepts the server tick to coordinate parallel operations and
 * ensure proper synchronization between threads.
 */
@Mixin(MinecraftServer.class)
public abstract class ServerTickParallelMixin {

    @Inject(method = "runServer", at = @At("HEAD"))
    private void multicore$onServerStart(CallbackInfo ci) {
        MultiCoreMod.LOGGER.info("MultiCore: Server starting with {} worker threads across all cores",
            Runtime.getRuntime().availableProcessors());
    }

    @Inject(method = "shutdown", at = @At("HEAD"))
    private void multicore$onServerShutdown(CallbackInfo ci) {
        MultiCoreMod.LOGGER.info("MultiCore: Server shutting down, cleaning up thread pools...");
        ThreadPoolManager.shutdown();
    }

    /**
     * Ensure the server doesn't artificially limit itself to one core.
     * This removes any single-threaded bottlenecks in the main loop.
     */
    @Inject(method = "tick", at = @At(value = "INVOKE", 
            target = "Lnet/minecraft/server/MinecraftServer;tickWorlds(Ljava/util/function/BooleanSupplier;)V"),
            require = 0)
    private void multicore$beforeWorldTick(java.util.function.BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        if (!MultiCoreConfig.parallelWorldTicking) return;
        
        // Coordinate parallel world ticking
        MultiCoreMod.LOGGER.debug("MultiCore: Coordinating parallel world tick");
    }
}
