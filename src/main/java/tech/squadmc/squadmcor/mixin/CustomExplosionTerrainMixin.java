package tech.squadmc.squadmcor.mixin;

import com.atsuishio.superbwarfare.tools.CustomExplosion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import tech.squadmc.squadmcor.explosion.BlockDestructionBudget;

import tech.squadmc.squadmcor.explosion.TerrainRules;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** SBW 0.8.9.2: filter destruction before loot and onBlockExploded, including delayed tiers. */
@Mixin(value = CustomExplosion.class, remap = false)
public abstract class CustomExplosionTerrainMixin {
    @Shadow @Final private Level level;
    @Shadow public abstract double getX();
    @Shadow public abstract double getY();
    @Shadow public abstract double getZ();
    @Unique private static final TagKey<Block> SQUADMC$PROTECTED = TagKey.create(
            Registries.BLOCK, new ResourceLocation("squadmc", "explosion_protected"));
    @Unique private final BlockDestructionBudget squadmc$budget = new BlockDestructionBudget();
    // Separate RNG: selecting terrain must not advance the world's damage/physics RNG.
    @Unique private final Random squadmc$terrainRandom = new Random();

    @ModifyVariable(method = "processBlockList", at = @At("HEAD"), argsOnly = true)
    private Collection<BlockPos> squadmc$lessTerrainDamage(Collection<BlockPos> blocks) {
        ArrayList<BlockPos> eligible = new ArrayList<>();
        var rules = TerrainRules.current;
        double radius = rules.radius();
        for (BlockPos pos : blocks) {
            if (pos.distToCenterSqr(getX(), getY(), getZ()) > radius * radius) continue;
            var state = level.getBlockState(pos);
            if (!state.isAir() && !state.is(SQUADMC$PROTECTED)) eligible.add(pos.immutable());
        }
        int count = squadmc$budget.take(eligible.size(), rules.oneBlockPer());
        if (count <= 0) return new ArrayList<>();

        // Prefer exposed surface blocks and the first block below the surface.
        // Deeper blocks are used only when the upper layers are exhausted.
        Map<BlockPos, Long> randomKeys = new HashMap<>();
        for (BlockPos pos : eligible) randomKeys.put(pos, squadmc$terrainRandom.nextLong());
        eligible.sort((a, b) -> {
            int byLayer = Integer.compare(squadmc$surfaceLayer(a), squadmc$surfaceLayer(b));
            return byLayer != 0 ? byLayer
                    : Long.compare(randomKeys.get(a), randomKeys.get(b));
        });
        return new ArrayList<>(eligible.subList(0, Math.min(count, eligible.size())));
    }

    @Unique
    private int squadmc$surfaceLayer(BlockPos pos) {
        int depth = 0;
        BlockPos above = pos.above();
        while (depth < 2 && !level.getBlockState(above).isAir()) {
            depth++;
            above = above.above();
        }
        return depth;
    }
}
