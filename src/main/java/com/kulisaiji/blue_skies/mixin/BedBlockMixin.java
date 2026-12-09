package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sleeps inside Blue Skies are only possible once the sky is no longer clear, i.e. at night. The
 * vanilla message is replaced by a Blue Skies specific one, and only inside the two mod dimensions.
 */
@Mixin(BedBlock.class)
public abstract class BedBlockMixin {
  @Inject(method = "use", at = @At("HEAD"), cancellable = true)
  private void blueSkiesClearSkyOnly(
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hitResult,
      CallbackInfoReturnable<InteractionResult> cir) {
    if (level.isClientSide) {
      return;
    }

    if (!level.dimension().equals(SkiesDimensions.everbrightKey())
        && !level.dimension().equals(SkiesDimensions.everdawnKey())) {
      return;
    }

    if (level.isDay() && !level.isRaining() && !level.isThundering()) {
      player.displayClientMessage(
          Component.translatable("gui.blue_skies.bed.not_clear"), true);
      cir.setReturnValue(InteractionResult.CONSUME);
    }
  }
}
