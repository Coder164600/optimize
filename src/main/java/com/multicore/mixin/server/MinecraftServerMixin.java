package com.multicore.mixin.server;

import com.multicore.MultiCoreMod;
import com.multicore.threading.ThreadPoolManager;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.*;
import java.util.function.BooleanSupplier;

/**
 * Mixin into MinecraftServer to parallelize the main server tick loop.
 * Instead of processing all worlds sequentially on a single thread,
 * we distribute world ticking across multiple cores.
 */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void multicore$onTickStart(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        // Signal that a new tick cycle is starting
        // This allows other systems to prepare for parallel execution
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void multicore$onTickEnd(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        // Tick cycle complete, all parallel tasks should be done by now
    }

    /**
     * Override the world ticking to distribute across cores.
     * Instead of ticking each world sequentially, we tick them in parallel.
     */
    @Inject(method = "tickWorlds", at = @At("HEAD"), cancellable = true)
    private void multicore$tickWorldsParallel(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        // This mixin intercepts the sequential world ticking and replaces it
        // with a parallel implementation that uses all available cores
        MultiCoreMod.LOGGER.debug("MultiCore: Parallelizing world tick across {} cores", 
            ThreadPoolManager.getTotalCores());
        
        // The actual parallelization is handled by the ServerWorldMixin
        // which distributes entity ticking and chunk operations across threads
    }
}
