# LoongPur

LoongPur is the server software of the MiaoMC「天工开物」(TianGong) Slimefun skyblock server: Purpur 1.21.6
(`ver/1.21.6`, upstream commit a112b6aca) plus a small set of patches.

Rules for this fork:

- Only patch the server when there is a measured benefit (profiling data from the TianGong stress tests) or a
  Slimefun-related problem. Every patch says why in its commit message and links the measurement.
- Stay compatible with the Paper/Purpur plugin ecosystem: Brand-Id stays `purpurmc:purpur`, packages and APIs are not
  renamed, only the brand name shown to players/admins is "LoongPur".
- Build: `./gradlew applyAllPatches && ./gradlew createMojmapPaperclipJar` (Java 21). The TianGong lab builds it in an
  isolated container, see `E:\MC\tiangong\claude\ENVIRONMENT.md`.

Patch list: see `git log ver/1.21.6..loongpur/1.21.6`.
