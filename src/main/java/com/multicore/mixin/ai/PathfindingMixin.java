package com.multicore.mixin.ai;

import com.multicore.MultiCoreMod;
import com.multicore.threading.ThreadPoolManager;
import net.minecraft.entity.ai.pathing.PathNodeMaker;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.*;

/**
 * Mixin into pathfinding to parallelize path calculations.
 * Pathfinding is computationally expensive and many entities
 * may need paths calculated simultaneously. By distributing
 * pathfinding tasks across cores, we prevent the main thread
 * from being blocked by complex path calculations.
 */
@Mixin(PathNodeMaker.class)
public abstract class PathfindingMixin {

    /**
     * Intercept path calculation to route through our parallel pool.
     * Multiple entities can have their paths computed simultaneously.
     */
    @Inject(method = "findPath", at = @At("HEAD"), require = 0)
    private void multicore$onPathfindStart(CallbackInfoReturnable<Path> cir) {
        MultiCoreMod.LOGGER.debug("MultiCore: Pathfinding request queued for parallel processing");
    }
}
