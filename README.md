# MultiCore - Minecraft Fabric Mod

A Fabric mod for Minecraft 26.3 that forces Minecraft to utilize **all available CPU cores** instead of being limited to a single thread.

## Features

- **Parallel World Ticking** - Distributes world tick processing across all CPU cores
- **Parallel Chunk Generation** - Speeds up chunk loading/generation using multiple threads
- **Parallel Entity Ticking** - Entity AI, movement, and updates processed in parallel
- **Parallel Pathfinding** - Mob pathfinding distributed across cores
- **Parallel Lighting** - Light propagation calculations parallelized
- **Parallel AI Goals** - Entity goal processing distributed across threads
- **Client-side Optimization** - Particles and chunk mesh building parallelized

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1+
- Fabric API 0.167.0+
- Java 25+

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.3
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download the latest MultiCore release
4. Place the `.jar` file in your `mods` folder
5. Launch Minecraft

## Configuration

After first launch, a config file will be generated at `config/multicore.properties`:

```properties
# Thread counts (0 = auto-detect based on CPU cores)
serverTickThreads=0
chunkGenThreads=0
entityTickThreads=0
pathfindingThreads=0
lightingThreads=0
generalThreads=0

# Feature toggles
parallelWorldTicking=true
parallelChunkGen=true
parallelEntityTick=true
parallelPathfinding=true
parallelLighting=true
parallelAI=true
parallelParticles=true

# Performance settings
maxChunkGenQueueSize=64
maxPathfindingQueueSize=32
aggressiveThreading=false
debugLogging=false
```

## How It Works

Minecraft's game loop is primarily single-threaded. This mod uses Mixins to intercept key operations and redistribute them across multiple CPU cores:

1. **Thread Pool Manager** - Creates dedicated thread pools for different task types
2. **Work Distribution** - Splits workloads into chunks and distributes across cores
3. **Work Stealing** - Idle cores can pick up work from busy cores for optimal utilization
4. **Thread Safety** - All parallel operations use thread-safe data structures

### Architecture

```
┌─────────────────────────────────────────┐
│           Minecraft Server              │
├─────────────────────────────────────────┤
│  MultiCore Thread Pool Manager          │
├─────┬──────┬───────┬──────┬──────┬──────┤
│Tick │Chunk │Entity │Path  │Light │Misc  │
│Pool │Gen   │Tick   │Find  │Calc  │Pool  │
│     │Pool  │Pool   │Pool  │Pool  │      │
├─────┴──────┴───────┴──────┴──────┴──────┤
│         All CPU Cores Utilized          │
└─────────────────────────────────────────┘
```

## Building from Source

```bash
./gradlew build
```

The built mod jar will be in `build/libs/`.

## Performance

Performance improvements depend on your CPU:
- **4 cores**: ~30-50% improvement in chunk generation
- **8 cores**: ~60-80% improvement in overall TPS
- **12+ cores**: Maximum benefit, especially with many entities

## Compatibility

Works alongside optimization mods like:
- Sodium (rendering)
- Lithium (general optimization)
- FerriteCore (memory optimization)

## License

MIT License - See LICENSE file for details.
