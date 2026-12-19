package com.kulisaiji.blue_skies.mixin;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes {@link ChunkAccess}'s height accessor so structure hooks can recover the owning level. */
public final class ChunkAccessMixin {
  private ChunkAccessMixin() {}

  @Mixin(value = ChunkAccess.class, remap = false)
  public interface Access {
    @Accessor("levelHeightAccessor")
    LevelHeightAccessor getHeightAccessor();
  }
}
