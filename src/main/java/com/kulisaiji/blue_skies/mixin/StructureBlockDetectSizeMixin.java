package com.kulisaiji.blue_skies.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets a structure block in SAVE mode auto-detect the size of an exported template, ignoring
 * surrounding air so structures saved in-world do not include empty padding.
 */
@Mixin(value = StructureBlockEntity.class, remap = false)
public class StructureBlockDetectSizeMixin {
  @Inject(at = @At("RETURN"), method = "detectSize", cancellable = true)
  private void detectSizeHook(CallbackInfoReturnable<Boolean> callback) {
    if (callback.getReturnValue()) {
      return;
    }

    StructureBlockEntity blockEntity = (StructureBlockEntity) (Object) this;
    if (blockEntity.getMode() != StructureMode.SAVE) {
      return;
    }

    Level level = blockEntity.getLevel();
    if (level == null) {
      return;
    }

    BlockPos origin = blockEntity.getBlockPos().offset(1, 1, 1);
    int maxSize = StructureBlockEntity.MAX_SIZE_PER_AXIS;
    Vec3i bounds =
        createBounds(level, origin, new Vec3i(maxSize, maxSize, maxSize));
    bounds = createBounds(level, origin, bounds);
    if (bounds.getX() > 0 && bounds.getY() > 0 && bounds.getZ() > 0) {
      blockEntity.setStructurePos(new BlockPos(1, 1, 1));
      blockEntity.setStructureSize(bounds);
      blockEntity.setChanged();
      BlockState state = level.getBlockState(blockEntity.getBlockPos());
      level.sendBlockUpdated(blockEntity.getBlockPos(), state, state, 3);
      callback.setReturnValue(true);
    }
  }

  /**
   * Finds the largest non-empty box starting at {@code origin}. Each axis stops at the first
   * all-air plane perpendicular to it.
   */
  private static Vec3i createBounds(Level level, BlockPos origin, Vec3i searchBounds) {
    int maxX = 0;
    int px = 0;
    xPlane:
    for (; px < searchBounds.getX(); px++) {
      for (int y = 0; y < searchBounds.getY(); y++) {
        for (int z = 0; z < searchBounds.getZ(); z++) {
          if (!level.getBlockState(origin.offset(px, y, z)).isAir()) {
            continue xPlane;
          }
        }
      }
      break;
    }
    maxX = px;

    int maxY = 0;
    int py = 0;
    yPlane:
    for (; py < searchBounds.getY(); py++) {
      for (int x = 0; x < maxX; x++) {
        for (int z = 0; z < searchBounds.getZ(); z++) {
          if (!level.getBlockState(origin.offset(x, py, z)).isAir()) {
            continue yPlane;
          }
        }
      }
      break;
    }
    maxY = py;

    int maxZ = 0;
    int pz = 0;
    zPlane:
    for (; pz < searchBounds.getZ(); pz++) {
      for (int x = 0; x < maxX; x++) {
        for (int y = 0; y < maxY; y++) {
          if (!level.getBlockState(origin.offset(x, y, pz)).isAir()) {
            continue zPlane;
          }
        }
      }
      break;
    }
    maxZ = pz;

    return new Vec3i(maxX, maxY, maxZ);
  }
}
