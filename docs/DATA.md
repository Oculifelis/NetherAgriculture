# Nether Agriculture pack settings on Forge 1.20.1

- `data/netheragriculture/tags/entity_types/warp_hunters.json` lists the mobs that hunt affected targets. By default it contains Endermen.
- `data/netheragriculture/tags/mob_effect/provoking_effects.json` lists the effects that attract those mobs. By default it contains Warp.
- `data/netheragriculture/tags/blocks/wild_plant_soils.json` sets the ground for wild Lothun, Sinful Eyes, Azure Melons, roots and berry sprouts, both for placing them and for world generation, tall roots included. By default it contains nylium and soul soil. Nether roots also accept `forge:netherrack`.
- `data/netheragriculture/tags/blocks/fertile_soils/<crop>.json` lists extra ground that crop can be planted on, and it grows faster there. Nether farmland always works.

Both tags apply after a server data reload and affect mobs already loaded in the world. The `warpTargetsFollowPackTags` GameTest checks the shipped defaults or, when the `qa/warp-target-override` pack is enabled above mod data, the zombie and Glowing override. Running `:forge:runGameTestServer -PportChecks -PwarpOverride` starts a fresh test world with that pack enabled.
