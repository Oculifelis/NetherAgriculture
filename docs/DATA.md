# Nether Agriculture pack settings on Forge 1.20.1

- `data/netheragriculture/tags/entity_types/warp_hunters.json` lists the mobs that hunt affected targets. By default it contains Endermen.
- `data/netheragriculture/tags/mob_effect/provoking_effects.json` lists the effects that attract those mobs. By default it contains Warp.

Both tags apply after a server data reload and affect mobs already loaded in the world. The `warpTargetsFollowPackTags` GameTest checks the shipped defaults or, when the `qa/warp-target-override` pack is enabled above mod data, the zombie and Glowing override. Running `:forge:runGameTestServer -PportChecks -PwarpOverride` starts a fresh test world with that pack enabled.
