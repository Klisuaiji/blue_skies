package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.blocks.natural.SkyFarmlandBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.sensing.SecondaryPoiSensor;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Lets Blue Skies farmers treat Sky Farmland as a secondary job site.
 *
 * <p>1.21.1 rewrote {@code SecondaryPoiSensor#doTick}: the scanned positions are now built from a
 * mutable copy of the villager position instead of the 1.20.4 {@code BlockPos#offset} call
 * sequence, so the original injection anchor no longer exists.
 *
 * <p>The behaviour is instead re-attached through a type-constrained {@link ModifyVariable}. The
 * handler's first parameter is {@code List<GlobalPos>}, which is the only list-typed local stored
 * in the method, so Mixin binds the injection to the secondary-job-site list exclusively. The Blue
 * Skies entry is contributed exactly once, right after the list is created, which matches the
 * intended 1.20.4 behaviour without relying on a specific bytecode shape.
 */
@Mixin(value = SecondaryPoiSensor.class, remap = false)
/** Adds Blue Skies farmland to the farmer's secondary point-of-interest scan. */
public class SecondaryPoiSensorMixin {
  @ModifyVariable(at = @At("STORE"), method = "doTick")
  private List<GlobalPos> blue_skies$addSkyFarmland(
      List<GlobalPos> list, ServerLevel level, Villager villager) {
    if (villager.getVillagerData().getProfession() == VillagerProfession.FARMER) {
      BlockPos pos = villager.blockPosition();
      if (level.getBlockState(pos).getBlock() instanceof SkyFarmlandBlock) {
        List<GlobalPos> result = new ArrayList<>(list);
        result.add(GlobalPos.of(level.dimension(), pos));
        return result;
      }
    }

    return list;
  }
}
