package com.kulisaiji.blue_skies.asm_hooks;

import com.kulisaiji.blue_skies.registries.SkiesEmissives;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Chunk renderer hooks called from {@code LevelRendererMixin}.
 *
 * <p>Blue Skies' translucent blocks and emissive blocks need light values that vanilla does not give
 * them: translucent geometry is not lit by the section builder, and emissive blocks have to borrow
 * light from their neighbours so they do not look flat inside a dark cave.
 */
public class LevelRendererHooks {
  /** Packed light value for a fully lit face (sky 15, block 15). */
  private static final int FULL_BRIGHT = 15728880;

  /** Neighbour probing order: the face itself, then the sides, then down. */
  private static final Direction[] SEARCH_ORDER =
      new Direction[] {
        Direction.UP,
        Direction.NORTH,
        Direction.SOUTH,
        Direction.EAST,
        Direction.WEST,
        Direction.DOWN
      };

  private LevelRendererHooks() {}

  /**
   * @return {@code true} when the block is registered as emissive and needs the custom light pass
   */
  public static boolean isEmissive(BlockState state) {
    return SkiesEmissives.EMISSIVES.containsKey(state.getBlock());
  }

  /**
   * Computes the packed light value used for emissive and translucent geometry.
   *
   * <p>The render type is resolved directly instead of through a {@code SectionCompiler} local
   * variable mixin: that bytecode layout changes between versions and is also rewritten by renderer
   * optimisation mods.
   *
   * @return the packed sky/block light value
   */
  public static int getLight(BlockAndTintGetter level, BlockState state, BlockPos pos) {
    RenderType renderType = ItemBlockRenderTypes.getChunkRenderType(state);

    if (renderType == null || renderType == RenderType.cutout()) {
      return FULL_BRIGHT;
    }

    int skyLight = level.getBrightness(LightLayer.SKY, pos);
    int blockLight = level.getBrightness(LightLayer.BLOCK, pos);

    for (Direction dir : SEARCH_ORDER) {
      BlockPos offsetPos = pos.relative(dir);
      skyLight = Math.max(skyLight, level.getBrightness(LightLayer.SKY, offsetPos));
      // Neighbour block light loses one level, exactly like vanilla light propagation.
      blockLight = Math.max(blockLight, level.getBrightness(LightLayer.BLOCK, offsetPos) - 1);
    }

    int emission = state.getLightEmission(level, pos);
    if (blockLight < emission) {
      blockLight = emission;
    }

    return skyLight << 20 | blockLight << 4;
  }
}
