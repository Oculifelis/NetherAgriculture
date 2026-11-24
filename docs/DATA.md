# Nether Agriculture pack data

## Foods, treats and containers

Put an item profile at `data/<item_namespace>/netheragriculture/item_profile/<item_path>.json`. Restart the world to apply the registry and synchronize it. Any item can have a food profile or serve as a Strider treat.

A `food` object sets `nutrition`, `saturation_modifier`, optional `always_edible`, `consume_ticks`, `drink_sound`, `remainder` and an `effects` array. Each effect has an `id`, duration in `ticks`, optional zero-based `amplifier` and `chance` from 0 to 1. Each effect rolls independently. The 26 shipped foods retain their original nutrition, saturation, timing, effects and serving containers.

`strider_effects` equips an item to feed and breed a Strider. An empty array breeds without effects. The shipped treat gives Internal Heat, Long Legs, Speed and Resistance for 6,000 ticks. `burning_ticks` sets the five burning items' held-fire duration. `container` sets the item returned by jams, Blazing Blend and the placed spore bottle.

## Blocks and compost

The block tags under `data/netheragriculture/tags/block/tills_to/<result_namespace>/<result_path>.json`, `grows_into/…` and `strips_to/…` list inputs for hoe tilling, bonemeal growth and axe stripping. The bonemeal result must be a double plant. Remove an input from its original result when changing it. A tie uses the first result in identifier order. The item tags `spore_containers` and `spore_inspection_items` control collection and selection of glowing spores. These tags update on `/reload`.

The `compost_provider` item profile field names the `context_int_provider` used for the native compostable component. The shipped entries use `data/netheragriculture/context_int_provider/compostable/chance_<percent>.json`.

## Dedicated checks

Run `gradlew -PcropRuleTests :fabric:runRuleDefaults :fabric:runRuleOverride :neoforge:runRuleDefaults :neoforge:runRuleOverride --no-daemon`. Each loader boots separate worlds for the shipped pack and the replacement pack.
