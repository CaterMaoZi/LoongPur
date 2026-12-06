# LoongPur

LoongPur is the server software of the MiaoMC「天工开物」(TianGong) Slimefun skyblock server: Purpur 1.21.6
(`ver/1.21.6`, upstream commit a112b6aca) plus a small set of patches.

Rules for this fork:

- Only patch the server when there is a measured benefit (profiling data from the TianGong stress tests) or a
  Slimefun-related problem. Every patch says why in its commit message and links the measurement.
- Stay compatible with the Paper/Purpur plugin ecosystem: Brand-Id stays `purpurmc:purpur`, packages and APIs are not
  renamed, only the brand name shown to players/admins is "LoongPur".
- Build: `./gradlew applyAllPatches && ./gradlew createMojmapPaperclipJar` (Java 21).

Patch list: see `git log ver/1.21.6..loongpur/1.21.6`.

## Server settings

`loongpur.yml` holds only the settings implemented by this fork. It is created at startup; restart after editing.
The startup log and `/loongpur` show the MiaoMC / CaterMaoZi attribution alongside Paper and Purpur.

- `vanilla-tech.worlds`: exact world names allowed to use the original piston duplication, bedrock breaking and
  end-portal gravity duplication mechanics. `vanilla-tech.world-prefixes` also supports rotating resource worlds.
  On the first migration, an existing `-Dloongpur.vanillaTechWorlds` value populates the world list. Once the list
  exists in YAML, that list is authoritative, including an explicitly empty list.
- `resource-ores.world-prefixes`: resource world prefixes, initially `res_`.
  `resource-ores.excluded-prefixes` initially excludes `res_end_`; resource nether minerals are included.
- `resource-ores.extra-vein-chance`: probability of repeating a mineral feature's original placement pipeline,
  initially `0.12`. `redstone-extra-vein-chance` is `0.20` and replaces, rather than adds to, the ordinary bonus.
  Original vein shape, count, rarity and biome filters remain in effect. Existing chunks and mining drops are unchanged.
- `resource-ores.surface-extra-vein-chance`: an independent `0.08` chance to repeat the feature at exposed surface
  height. The mineral must still fit its height range and natural replacement target; grass and buildings are not replaced.
- `resource-ores.height-expansion`: increase the reachable inclusive layer count by `0.10`, rounded up. Expansion
  is shared between both ends, moving clipped layers to the other end. Off-world triangular distribution tails remain
  intact. Dirt, gravel and decorative stone features do not receive mineral bonuses.

## Where the measured improvements live

The recipe ingredient patch honors Purpur's `ExactChoice` predicate before the exact-component fast path. This
allows TianGong resource ores to keep their Slimefun smelting recipe after an anvil rename, including consecutive
smelts into an existing output stack. Ingredients without a predicate retain their original exact matching.

The retained core patches provide per-world technical mechanics and `EntityPortalReadyEvent` for custom end portals.
The attempted all-air chunk optimization was removed: in the same A/B run its section scan reduced minimum TPS
from 19.68 to 13.08. It is not offered as a tuning switch.

The substantial measured optimizations are in the plugins and their existing configuration files:

- MiaoSkyCore caches locked-guide icons during each render (6.3 to 0.78 ms per tick in the original workload).
- The Slimefun fork reuses serialization of equal machine inventory stacks within one world save and defers disabled
  debug formatting (360–560 ms to 75–158 ms per save in that workload).
- MiaoSkyCore's index scans no longer synchronously reload cached-but-unloaded chunks.
- Slimefun's chunk tick governor and MiaoSkyCore `perf.yml` coordinate island-wide throttling; TianGongTech settles
  buffered work by elapsed game time. These settings stay with their owning plugins.

Measurements come from the TianGong 60-player stress test. The new ore setting
is a gameplay change, not a performance claim.
