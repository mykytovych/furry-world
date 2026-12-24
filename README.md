# Furry World

A Minecraft mod that adds settlements of anthropomorphic animals to the Overworld. There is no trading: you earn reputation, and the settlement shares food, help and fursuit patterns with you.

The mod is in early development.

## What is in the mod now

- **Owonite**: an ore about as common as iron, but found deeper (most common around Y -24). You need an iron pickaxe or better to mine it.
- **Owonite tools**: sword, paw pickaxe, axe, shovel and hoe. They are slightly better than iron and weaker than diamond. The paw pickaxe digs faster than the other tools.
- **Resident fox**: walks on two legs and comes in three fur colors: red, snow and silver. For now he only wanders around, and you can spawn him with a spawn egg.
- **Barbarian wolf**: a hostile mob with a club. He comes in gray, black and brown, roams the surface at night in packs of 2-3 and attacks players and residents on sight. Players come first.
- **Herder dog**: a green resident in a straw hat. He looks after cows, sheep, pigs, chickens and goats: heals them, helps their young grow and breeds them while the herd is small. Right-click him once per game day and he shares food with you.
- **Guardian bear**: a big resident with a halberd. He attacks barbarian wolves and other hostile mobs on sight, except creepers. He leaves players alone until they hit him.

The dog and the bear have three fur colors each and, like the fox, appear only from spawn eggs for now.

## Settings

Everything is in `config/furry_world-server.toml`: ore frequency and heights, paw pickaxe speed, how often wolves spawn, their pack size and how far they notice players, how herders look after animals and how much food they share, and how far guardians notice hostile mobs. Ore changes only affect newly generated chunks. Wolf spawn changes need a world restart.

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
