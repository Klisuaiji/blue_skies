package com.kulisaiji.blue_skies.mixin;

import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromBlockMemory;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Marker mixin for the villager "stay near point" behaviour.
 *
 * <p>1.20.4 patched the class through the ASM coremod; the equivalent Blue Skies behaviour is now
 * implemented by {@code SetWalkTargetFromBlockMemoryHooks}. The class is retained so the mixin
 * configuration stays valid and the target stays anchored for future behaviour work.
 */
@Mixin(value = SetWalkTargetFromBlockMemory.class, remap = false)
/** Adjusts villager walk-target selection around Blue Skies blocks. */
public class StayNearPointTaskMixin {}
