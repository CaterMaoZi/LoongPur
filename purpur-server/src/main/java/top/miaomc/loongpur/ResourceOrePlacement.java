package top.miaomc.loongpur;

import java.util.Optional;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;

/** Per-attempt context: never changes the shared biome or feature registries. */
public final class ResourceOrePlacement extends PlacementContext {
    private int minimum;
    private int maximum;

    public ResourceOrePlacement(WorldGenLevel level, ChunkGenerator generator, PlacedFeature feature) {
        super(level, generator, Optional.of(feature));
    }

    public boolean allowsSurface(int y) {
        return y >= minimum && y <= maximum;
    }

    public static int[] bounds(WorldGenerationContext context, int min, int max) {
        int[] range = {min, max};
        if (context instanceof PlacementContext placement
                && placement.topFeature().map(PlacedFeature::loongpurMineral).orElse(false)) {
            double extra = LoongPurConfig.oreHeightExpansion(placement.getLevel().getLevel().getWorld().getName());
            range = expand(min, max, context.getMinGenY(), context.getMinGenY() + context.getGenDepth() - 1, extra);
            if (placement instanceof ResourceOrePlacement surface) {
                surface.minimum = range[0];
                surface.maximum = range[1];
            }
        }
        return range;
    }

    /** Expand the reachable inclusive layer count; preserve off-world triangular tails and bedrock. */
    public static int[] expand(int min, int max, int floor, int ceiling, double extra) {
        int lo = Math.max(min, floor), hi = Math.min(max, ceiling);
        if (extra <= 0 || lo > hi) return new int[] {min, max};
        int added = Math.min(ceiling - floor + 1 - (hi - lo + 1), (int) Math.ceil((hi - lo + 1) * extra));
        int below = Math.min(lo - floor, added / 2);
        int above = Math.min(ceiling - hi, added - below);
        below = Math.min(lo - floor, added - above);
        return new int[] {min - below, max + above};
    }
}
