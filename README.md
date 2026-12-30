# Furry World

![Furry World](src/main/resources/furry_world_logo.png)

A Minecraft mod that adds settlements of anthropomorphic animals to the Overworld. There is no trading: you earn reputation, and the settlement shares food, help and fursuit patterns with you.

The mod is in beta: balance may still change between versions, so back up worlds you care about.

![A large settlement with a square, watchtowers, houses and animal pens](docs/images/settlement.jpg)

| | |
|---|---|
| ![Beaver, fox, bear, dog and mole with two cubs](docs/images/residents.jpg) Residents and cubs | ![Wolves with clubs attack the square](docs/images/raid.jpg) A raid of barbarian wolves |
| ![Reputation, requests and patterns on the stand](docs/images/stand.jpg) The settlement stand | ![A player in a white and pink fursuit next to a fox](docs/images/fursuit.jpg) The fursuit |

![Owonite, UwUnite and ToTonite with their tools](docs/images/tools.jpg)

## Installation

This page is about the version for Minecraft 26.4.1. There is also a version for [Minecraft 1.21.1](https://github.com/mykytovych/furry-world/tree/mc-1.21.1). Download both from [Releases](https://github.com/mykytovych/furry-world/releases).

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.4.1 (it is still in beta).
2. Download [GeckoLib](https://modrinth.com/mod/geckolib) for NeoForge 26.4.1. The mod does not start without it.
3. Put both files, `furry_world-26.4.1-<version>.jar` and GeckoLib, into the `mods` folder. In multiplayer the server and every player need both.

Worlds from the 1.21.1 version of the mod are not supported: reputation in settlements would be lost.

Settlements and wolf camps appear only in newly generated chunks. `/locate structure furry_world:settlement` and `/locate structure furry_world:wolf_camp` find the nearest ones.

## What is in the mod

- **Settlements**: small, medium and large villages with a square and a stand in the middle, a storage with a chest, guards, animal pens and different houses. Most also have a mine or a sawmill, and bigger ones have workshops, gardens, a playground, a pond or a market. They appear on fairly flat ground in plains, forests, birch forests, dappled forests, meadows, taigas, savannas and snowy plains, and are built of local materials. In dappled forests they are made of poplar with cinnabar brick roofs and decorated with pumpkins and jack o'lanterns. Foxes, dogs, bears, moles and beavers live there and stay close to home. To find one, use `/locate structure furry_world:settlement`. Everybody except the bears hides in houses at night and when a barbarian wolf is near.
- **Growing settlements**: while a settlement has a free bed under a roof, two adults raise a cub there about every 5 minutes. The cub may be a fox, a dog, a bear, a mole or a beaver, plays tag with others and grows up in one game day. To make room for more residents, build any house with a bed nearby: it becomes a part of the settlement, and the border moves outwards with it. The stand shows how many residents and beds there are.
- **Reputation**: every settlement remembers each player separately. Use the stand to see your reputation and to complete daily requests. Killing wolves nearby and bringing back what they stole helps too. Hitting residents, taking things from the storage chest and breaking buildings makes it worse. Bears attack enemies, and those with a job share only with acquaintances. If nobody is left alive in a settlement, its requests stop and your reputation there no longer changes.
- **Raids**: on some nights a pack of 4-6 wolves attacks a settlement while a player is there. A bar at the top of the screen shows how many of them are left. After a minute the wolves start to glow, and the bears go and look for them. Kill the whole pack, and everybody who hurt at least one wolf gets reputation. Everybody except the bears hides during a raid and runs away from wolves that get close. Turn off the game rule `raids` or `spawn_mobs` to have no night raids.
- **Talking**: right-click a resident and he has something to say. A lazy fox, a caring dog, a stern bear, a grumpy mole and a pedantic beaver all talk in their own way, and more warmly as your reputation grows. He also notices the night, the rain, wolves, your fursuit and a crying pickaxe.
- **Companion**: a fox travels with friends of his settlement. Right-click him to take him along. He follows you, picks up items around you and brings them over, but leaves things that players threw away. Right-click him again to make him wait, and sneak and right-click to send him home. You can have one companion at a time. If monsters or an accident would kill him, he drops his bag and flees home. He does not travel to other dimensions.
- **Owonite**: an ore about as common as iron, but found deeper (most common around Y -24). You need an iron pickaxe or better to mine it.
- **Owonite tools**: sword, paw pickaxe, axe, shovel and hoe. They are slightly better than iron and weaker than diamond. The paw pickaxe digs faster than the other tools.
- **UwUnite**: a very rare ore from the deepest layers (most common around Y -44). You need a diamond pickaxe or better to mine it.
- **UwUnite tools**: the same five tools, between diamond and netherite. A UwUnite tool in your main hand slowly heals you, half a heart every 5 seconds. The paw pickaxe digs faster than the other tools too.
- **ToTonite**: an ore that is found only next to water, at any height: in the beds of oceans, rivers and lakes and in flooded caves. You need an iron pickaxe or better to mine it.
- **ToTonite tools**: better gold. They dig faster than any other tool, take great enchantments, and the sword strikes faster than other swords, but break very quickly, and the pickaxe mines only what a stone one can. The more worn a tool is, the faster it digs. When only a quarter of its durability is left, it starts crying: slow on land, but very fast underwater. Water and rain slowly repair a tool in your main hand. Its hits sadden enemies, so they move slower and hit weaker for a few seconds.
- **Mineral blocks**: nine pieces of Owonite, UwUnite or ToTonite make a block with a face, and a block turns back into nine pieces. A block needs the same pickaxe as its ore, and beacons can stand on it.
- **Disenchantvil**: an anvil made of ToTonite in the shape of the usual recipe. Put in an enchanted item and a book, and pick an enchantment from the list. It moves to the book, the item stays whole, and you pay with experience levels: from 2 for Efficiency I to 16 for Sharpness V or Mending and 30 at most. Curses cannot be moved. It also splits books that hold several enchantments. It wears out and falls like a vanilla anvil. You can find one in the forge of a large settlement and of some medium ones.
- **Fursuit**: four wearable parts that protect like iron armor. Take the patterns from a settlement stand as your reputation grows, then craft each part from its pattern, any wool and Owonite. Crafting does not use the pattern up. The head gives night vision, the body with a tail halves fall damage, the paw pants make you 10% faster, and the paws make your steps quiet, so sculk sensors and wardens do not notice them. Wolves do not attack a player in the full suit unless that player hits them first.
- **Resident fox**: walks on two legs and comes in three fur colors: red, snow and silver. He wanders around the settlement and can become your companion. Then he carries a backpack.
- **Barbarian wolf**: a hostile mob with a club. He comes in gray, black and brown, roams the surface at night in packs of 2-3 and attacks players and residents on sight. Players come first, then bears. He does not spawn near settlements. If a player helps to kill him, he may drop his plunder: food, arrows, coal, sometimes iron, gold, an emerald or Owonite. Wolves from a raid carry more.
- **Wolf camp**: tents of barbarian wolves around a smoking fire, on fairly flat ground in the forests, plains, taigas, savannas and snowy lands of the Overworld, away from settlements and villages. The wolves sleep on straw beds, stay near their tents day and night and do not come back once they are defeated. The chest in the tent of the chief always has a stolen sack, and may have metals, emeralds, minerals of this mod and enchanted gear. Some camps also have barrels with supplies.
- **Stolen sack**: wolves sometimes drop it, and there is always one in the chest of a wolf camp. Right-click a stand with it to give it back and earn 5 reputation points. Any inhabited settlement takes it.
- **Herder dog**: a green resident in a straw hat. He looks after cows, sheep, pigs, chickens and goats: heals them, helps their young grow and breeds them while the herd is small. Right-click him and he shares food with you once per game day, if his settlement knows you.
- **Miner mole**: a short resident with a helmet, big digging paws and an Owonite pickaxe. Right-click him and he shares coal, raw metals, stone or sometimes Owonite with you once per game day, if his settlement knows you.
- **Lumberjack beaver**: a resident in a checked shirt with an axe and a flat tail. He shares logs and saplings of local trees in the same way.
- **Guardian bear**: a big resident with a halberd. He attacks barbarian wolves and other hostile mobs on sight, except creepers. He leaves players alone until they hit him or become enemies of his settlement.

The dog and the bear have three fur colors each. Every resident slowly heals when he is not fighting and has a spawn egg.

## Advancements

The mod has its own tab with 27 advancements: for finding settlements and making friends there, fighting barbarian wolves, mining the new ores, working on a Disenchantvil and wearing a fursuit, even against the Ender Dragon. One of them can be earned only in a dappled forest. Three of them are hidden. The hardest ones give some experience.

## Settings

Everything is in `config/furry_world-synced.toml`: ore frequency and heights, paw pickaxe speed, how often wolves spawn, their pack size and how far they notice players, how herders look after animals and how much food they share, how far guardians notice hostile mobs, how fast residents heal, when they hide and run away from wolves, how far apart settlements are and how big they get, how often cubs are born, who they are and how fast they grow up, how often raids happen and how big they are, how far apart wolf camps are and how far their wolves walk, how far companions pick up items, what the parts of a fursuit do, how many levels the Disenchantvil takes, how often it chips and how many medium settlements have a forge, and all reputation points and levels. Changes of ores and of the distances of settlements and camps only affect newly generated chunks. Changes of wolf packs and of the distances of settlements and camps need a world restart.

### Reputation levels

| Level | Points | What it gives |
|---|---|---|
| Enemy | below 0 | bears attack you |
| Stranger | 0-24 | requests on the stand |
| Acquaintance | 25-59 | gifts from herders, miners and lumberjacks once per game day, pattern of the fursuit paws |
| Friend | 60-119 | a fox can become your companion, patterns of the fursuit pants and body |
| One of Their Own | 120+ | pattern of the fursuit head |

Operators can set their reputation in the nearest settlement with `/furry_world reputation <points>` and start a raid there with `/furry_world raid` and bring a cub into a free bed with `/furry_world cub`. Requests come from data packs: `data/<namespace>/furry_world/settlement_request/`. What moles and beavers share is in the loot tables `furry_world:gameplay/miner_gift` and `furry_world:gameplay/lumberjack_gift`, and what wolves drop is in `furry_world:entities/wolf` and `furry_world:entities/wolf_raider`.

## Requirements

- Minecraft 26.4.1
- NeoForge 26.4.1.7-beta or newer
- GeckoLib 5.6 or newer for NeoForge 26.4.1

## Building

You need Java 25.

```
./gradlew build
```

The mod file appears in `build/libs`. To start a test client:

```
./gradlew runClient
```

## Use of generative AI

This mod was created using generative AI. It helped to make the code, models, textures, buildings and texts. The idea, the design decisions and the playtesting are human.

## License

MIT, see [LICENSE](LICENSE). Third-party assets are listed in [CREDITS.md](CREDITS.md).
