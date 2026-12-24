# Furry World

A Minecraft mod that adds settlements of anthropomorphic animals to the Overworld. There is no trading: you earn reputation, and the settlement shares food, help and fursuit patterns with you.

The mod is in early development.

## What is in the mod now

- **Owonite**: an ore about as common as iron, but found deeper (most common around Y -24). You need an iron pickaxe or better to mine it.
- **Owonite tools**: sword, paw pickaxe, axe, shovel and hoe. They are slightly better than iron and weaker than diamond. The paw pickaxe digs faster than the other tools.
- **Resident fox**: walks on two legs and comes in three fur colors: red, snow and silver. For now he only wanders around, and you can spawn him with a spawn egg.

## Settings

Ore frequency, ore heights and the paw pickaxe speed are in `config/furry_world-server.toml`. Ore changes only affect newly generated chunks.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.268 or newer
- GeckoLib 4.9.6 or newer for NeoForge 1.21.1

## Building

You need Java 21.

```
./gradlew build
```

The mod file appears in `build/libs`. To start a test client:

```
./gradlew runClient
```

## License

MIT, see [LICENSE](LICENSE). Third-party assets are listed in [CREDITS.md](CREDITS.md).
