---
name: minecraft-random-ticks
description: Ports legacy Minecraft random tick behavior to modern NeoForge randomTick APIs. Use when legacy code calls setTickRandomly(true), overrides updateTick for randomly ticking blocks, or a user mentions random ticks.
---

# Minecraft Random Ticks

## Quick Start

Legacy `setTickRandomly(true)` means the modern block must opt into random ticks via block properties:

```java
BlockBehaviour.Properties.of().randomTicks()
```

Put the behavior in:

```java
@Override
protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    // behavior
}
```

Do not replace legacy random ticks with a fixed scheduled tick loop.

## Workflow

1. Check the legacy constructor for `setTickRandomly(true)`.
2. Find the legacy `updateTick(World, BlockPos, IBlockState, Random)` implementation.
3. In the modern block registration, add `.randomTicks()` to `BlockBehaviour.Properties`.
4. Move the legacy random behavior to `protected void randomTick(BlockState, ServerLevel, BlockPos, RandomSource)`.
5. Keep the same trigger semantics: the code runs only when Minecraft chooses a random tick for that block.
6. Use `tick(...)` and `level.scheduleTick(...)` only if the legacy code was explicitly scheduled and fixed-delay.
7. Run `./gradlew build` after changing signatures.

## Example

Legacy:

```java
setTickRandomly(true);

@Override
public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
    // behavior
}
```

NeoForge 1.21.1:

```java
BlockBehaviour.Properties.of().randomTicks();

@Override
protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    // behavior
}
```
