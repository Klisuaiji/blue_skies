package com.kulisaiji.blue_skies.mixin;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kulisaiji.blue_skies.world.structure.ModifyState;
import com.kulisaiji.blue_skies.world.structure.StructureSettingsData;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class TemplateMixins
{
	@Mixin(value = StructurePlaceSettings.class, remap = false)
	public static class StructurePlaceSettingsMixin implements StructureSettingsData
	{
		private ModifyState skies$stateModifier = ModifyState.NOOP;

		@Override
		public void skies$setStateModifier(ModifyState modifier)
		{
			skies$stateModifier = modifier;
		}

		@Override
		public ModifyState skies$getStateModifier()
		{
			return skies$stateModifier;
		}
	}

	@Mixin(value = StructureTemplate.class, remap = false)
	public static class StructureTemplateMixin
	{
		//@formatter:off
		@Inject(
				at = @At("TAIL"),
				remap = false,
				method = "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)Ljava/util/List;")
		//@formatter:on
		private static void modifyStates_processBlockInfos(ServerLevelAccessor level, BlockPos pOffset, BlockPos p_74520_, StructurePlaceSettings settings, List<StructureTemplate.StructureBlockInfo> blockInfos, @Nullable StructureTemplate template, CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> callback)
		{
			ModifyState stateModifier = ((StructureSettingsData) settings).skies$getStateModifier();
			if (stateModifier != ModifyState.NOOP)
			{
				RandomSource rand = level.getRandom();
				List<StructureTemplate.StructureBlockInfo> processedBlocks = callback.getReturnValue();
				List<Integer> toRemove = new ArrayList<>();
				int size = processedBlocks.size();
				for (int i = 0; i < size; i++)
				{
					StructureBlockInfo info = processedBlocks.get(i);
					BlockState state = info.state();
					BlockPos infoPos = info.pos();
					BlockState modifiedState = stateModifier.modifyState(level, rand, infoPos, state);
					if (modifiedState == null)
					{
						toRemove.add(i);
					}
					else if (state != modifiedState)
					{
						processedBlocks.set(i, new StructureBlockInfo(infoPos, modifiedState, info.nbt()));
					}
				}

				for (int i = toRemove.size() - 1; i > -1; i--)
				{
					processedBlocks.remove(toRemove.get(i).intValue());
				}
			}
		}
	}
}
