package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.world.structure.ModifyState;
import com.kulisaiji.blue_skies.world.structure.StructureSettingsData;
import java.util.List;
import java.util.ListIterator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mixins that attach {@link ModifyState} support to vanilla structure placement. */
public final class TemplateMixins {
  private TemplateMixins() {}

  /** Stores the per-placement state modifier on vanilla's settings object. */
  @Mixin(value = StructurePlaceSettings.class, remap = false)
  public static class StructurePlaceSettingsMixin implements StructureSettingsData {
    private ModifyState skies$stateModifier = ModifyState.NOOP;

    @Override
    public void skies$setStateModifier(ModifyState modifier) {
      this.skies$stateModifier = modifier;
    }

    @Override
    public ModifyState skies$getStateModifier() {
      return this.skies$stateModifier;
    }
  }

  /** Rewrites or removes template block infos after vanilla processors have run. */
  @Mixin(value = StructureTemplate.class, remap = false)
  public static class StructureTemplateMixin {
    @Inject(
        at = @At("TAIL"),
        remap = false,
        method =
            "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)Ljava/util/List;")
    private static void blueSkies$modifyStates(
        ServerLevelAccessor level,
        BlockPos pOffset,
        BlockPos pSecondOffset,
        StructurePlaceSettings settings,
        List<StructureBlockInfo> blockInfos,
        @Nullable StructureTemplate template,
        CallbackInfoReturnable<List<StructureBlockInfo>> callback) {
      ModifyState stateModifier = ((StructureSettingsData) settings).skies$getStateModifier();
      if (stateModifier == ModifyState.NOOP) {
        return;
      }

      RandomSource rand = level.getRandom();
      List<StructureBlockInfo> processedBlocks = callback.getReturnValue();
      ListIterator<StructureBlockInfo> iterator = processedBlocks.listIterator();
      while (iterator.hasNext()) {
        StructureBlockInfo info = iterator.next();
        BlockState originalState = info.state();
        BlockState modifiedState =
            stateModifier.modifyState(level, rand, info.pos(), originalState);
        if (modifiedState == null) {
          iterator.remove();
        } else if (modifiedState != originalState) {
          iterator.set(new StructureBlockInfo(info.pos(), modifiedState, info.nbt()));
        }
      }
    }
  }
}
