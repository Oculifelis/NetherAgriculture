# Nether Agriculture pack data

## Foods, treats and containers

Put an item profile at `data/<item_namespace>/netheragriculture/item_profile/<item_path>.json`. Restart the world to apply the registry and synchronize it. Any item can have a food profile or serve as a Strider treat.

A `food` object sets `nutrition`, `saturation_modifier`, optional `always_edible`, `consume_ticks`, `drink_sound`, `remainder` and an `effects` array. Each effect has an `id`, duration in `ticks`, optional zero-based `amplifier` and `chance` from 0 to 1. Each effect rolls independently. The 26 shipped foods retain their original nutrition, saturation, timing, effects and serving containers.

`strider_effects` equips an item to feed and breed a Strider. An empty array breeds without effects. The shipped treat gives Internal Heat, Long Legs, Speed and Resistance for 6,000 ticks. `burning_ticks` sets the five burning items' held-fire duration. `container` sets the item returned by jams, Blazing Blend and the placed spore bottle.

## Blocks and compost

The block tags under `data/netheragriculture/tags/block/tills_to/<result_namespace>/<result_path>.json`, `grows_into/…` and `strips_to/…` list inputs for hoe tilling, bonemeal growth and axe stripping. The bonemeal result must be a double plant. Remove an input from its original result when changing it. A tie uses the first result in identifier order. The item tags `spore_containers` and `spore_inspection_items` control collection and selection of glowing spores. These tags update on `/reload`.

Fabric uses `data/netheragriculture/tags/item/compost_chance/<chance>.json`. The lowest listed chance applies, and zero disables composting. NeoForge uses `data/neoforge/data_maps/item/compostables.json`.

## Harvests, loot and brewing

Berry picking uses the two native block-interaction tables in `data/netheragriculture/loot_table/harvest/`. Each shipped table drops one or two matching berries, and the crop loses one growth stage. The piglin barter additions live in `data/netheragriculture/netheragriculture/barter/piglin.json`. Entries list the item, stack range and weight in their original order. They share the original barter pool with vanilla entries.

Fabric reads `data/<target_namespace>/netheragriculture/loot_edit/<target_table_path>.json` for built-in loot tables. An edit can add a referenced `extra_pool` or replace items with optional `remove_smelting`. The optional `gate` follows the existing config setting, and `without_mod` skips the edit when that mod is loaded. NeoForge's separate loot modifiers live in `data/netheragriculture/loot_modifiers/`. The native extension tables themselves are under `data/netheragriculture/loot_table/modifiers/`.

Brewing mixes live in `data/<namespace>/netheragriculture/brewing/<name>.json`. Each lists the input potion, `ingredients` and result potion. The shipped recipes brew Warp from an awkward potion and a warped berry, and Blaze Flight from slow falling and blazing golden lothun. Restart the world to load world registries. Native loot tables and native recipes also support `/reload`.

## Dedicated checks

Run `gradlew -PcropRuleTests :fabric:runRuleDefaults :fabric:runRuleOverride :neoforge:runRuleDefaults :neoforge:runRuleOverride --no-daemon`. Each loader boots separate worlds for the shipped pack and the replacement pack.

## Wild plants, vines and Warp

- `data/netheragriculture/tags/block/wild_plant_soils.json` sets the ground for wild Lothun, Sinful Eyes, Azure Melons, roots and berry sprouts, both for placing them and for world generation, tall roots included. The shipped tag includes nylium and soul soil. Each plant retains its ordinary vanilla planting conditions. Nether roots also accept the existing `c:netherracks` tag.
- `data/netheragriculture/tags/block/fertile_soils/<crop>.json` lists extra ground that crop can be planted on, and it grows faster there. Nether farmland always works.
- In `data/netheragriculture/tags/block/vine_fruit/<namespace>/<fruit>.json`, list the vines that grow and attach to that fruit. Wild vines grow wild mortofruct by default. A different block uses its default state for natural growth, bonemeal and world generation. An empty mapping disables fruit. When a vine occurs in several fruit tags, the first matching tag in Minecraft identifier order wins.
- `data/netheragriculture/tags/entity_type/warp_hunters.json` and `tags/mob_effect/provoking_effects.json` select hunters and the effects whose bearers they target. Defaults are endermen and Warp. Enderman subclasses inherit the base entry while it is present.

## Nether vegetation

- Fabric reads each `data/<namespace>/netheragriculture/biome_vegetation/<rule>.json`. Set `biomes` to a biome list or tag, `step` to a decoration step and `feature` to a placed feature id. The nine bundled entries keep Fabric's original modification ids and ordering. Pack-only entries are applied in rule id order.
- NeoForge reads its native `data/<namespace>/neoforge/biome_modifier/<rule>.json`. The three shipped vegetation files contain their original ordered feature lists.
- Both loaders read `data/<feature namespace>/netheragriculture/vegetation/<feature path>.json` when world registries load. Each `rules` array contains ordered entries with an optional `when_contains` block, a `gate` and an `add` list of `{"block":"minecraft:nether_wart_block","weight":13}` entries. The first matching rule appends to the native weighted provider. An empty list adds nothing. Gate names are `always` (default), `crimson_forest`, `warped_forest`, `crimson_bonemeal` and `warped_bonemeal`. The four named switches still honor the common configuration. Shipped forest weights are 2 and bonemeal weights are 4.

The server checks also exercise actual vine growth and attachment, all three biomes' feature order, the weighted state provider, and the installed Warp goal against a marked cow.
