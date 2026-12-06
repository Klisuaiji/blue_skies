package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.world.general_features.AbstractSkyTreeFeature;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Restores the Blue Skies custom tree generation.
 *
 * <p>1.21.1 made {@code TreeFeature#place(FeaturePlaceContext)} final and moved the actual
 * generation into a private {@code doPlace(...)} helper, so {@code AbstractSkyTreeFeature} can no
 * longer override the placement path. Without this hook every Blue Skies tree feature silently fell
 * back to vanilla {@code TreeFeature} generation using the block providers in its config JSON
 * (which are vanilla oak samples), producing oak logs and oak leaves instead of the dimension's own
 * wood types.
 */
@Mixin(value = TreeFeature.class, remap = false)
public class TreeFeatureMixin {
  @Inject(
      method = "place(Lnet/minecraft/world/level/levelgen/feature/FeaturePlaceContext;)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void blueSkies$placeCustomTree(
      FeaturePlaceContext<TreeConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
    if (!((Object) this instanceof AbstractSkyTreeFeature feature)) {
      return;
    }

    // The Blue Skies tree configs only carry oak samples as placeholders. If a data pack supplies
    // real
    // providers for this feature, let vanilla generate the tree instead of overriding it here, so
    // the
    // mixin and the JSON config never fight over the same tree.
    if (!usesPlaceholderProviders(context.config())) {
      return;
    }

    WorldGenLevel level = context.level();
    RandomSource random = context.random();
    BlockPos origin = context.origin();
    BiConsumer<BlockPos, BlockState> logs = (pos, state) -> level.setBlock(pos, state, 3);
    BiConsumer<BlockPos, BlockState> leaves = logs;
    FoliageSetter setter =
        new FoliageSetter() {
          @Override
          public void set(BlockPos pos, BlockState state) {
            level.setBlock(pos, state, 3);
          }

          @Override
          public boolean isSet(BlockPos pos) {
            return level.getBlockState(pos).isAir();
          }
        };

    cir.setReturnValue(
        feature.doPlace(level, random, origin, logs, leaves, setter, context.config()));
  }

  private static boolean usesPlaceholderProviders(TreeConfiguration config) {
    return isBlock(config.trunkProvider, Blocks.OAK_LOG)
        && isBlock(config.foliageProvider, Blocks.OAK_LEAVES);
  }

  private static boolean isBlock(BlockStateProvider provider, Block block) {
    return provider instanceof SimpleStateProvider simple
        && simple.getState(null, BlockPos.ZERO).is(block);
  }
}
