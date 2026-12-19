package com.kulisaiji.blue_skies.mixin;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kulisaiji.blue_skies.util.IRotatable;
import com.kulisaiji.blue_skies.world.structure.ModifyState;
import com.kulisaiji.blue_skies.world.structure.StructureSettingsData;
import com.kulisaiji.blue_skies.world.structure.processor.RemoveFillerProcessor;
import com.kulisaiji.blue_skies.world.structure.processor.SkiesStructureProcessorTags;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class TemplateMixins
{
	@Mixin(value = StructurePlaceSettings.class, remap = false)
	public static class StructurePlaceSettingsMixin implements StructureSettingsData
	{
		private boolean skies$natural = true;
		private ModifyState skies$stateModifier = ModifyState.NOOP;

		@Override
		public void skies$setNatural(boolean natural)
		{
			skies$natural = natural;
		}

		@Override
		public boolean skies$isNatural()
		{
			return skies$natural;
		}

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
				at = @At("HEAD"),
				remap = false,
				method = "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)Ljava/util/List;")
		//@formatter:on
		private static void addFillerProcessor_processBlockInfos(ServerLevelAccessor pServerLevel, BlockPos pOffset, BlockPos p_74520_, StructurePlaceSettings settings, List<StructureTemplate.StructureBlockInfo> blockInfos, @Nullable StructureTemplate template, CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> callback)
		{
			StructureSettingsData settingsData = (StructureSettingsData) settings;
			if (settingsData.skies$isNatural() && !settings.getProcessors().contains(RemoveFillerProcessor.INSTANCE) && blockInfos.stream().anyMatch(info -> info.state().is(SkiesStructureProcessorTags.LEGACY_FILLER)))
			{
				settings.getProcessors().add(0, RemoveFillerProcessor.INSTANCE);
			}
		}

		//@formatter:off
		@Inject(
				at = @At("TAIL"),
				remap = false,
				method = "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)Ljava/util/List;")
		//@formatter:on
		private static void modifyStates_processBlockInfos(ServerLevelAccessor level, BlockPos pOffset, BlockPos p_74520_, StructurePlaceSettings settings, List<StructureTemplate.StructureBlockInfo> blockInfos, @Nullable StructureTemplate template, CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> callback)
		{
			StructureSettingsData settingsData = (StructureSettingsData) settings;
			if (settingsData.skies$isNatural())
			{
				ModifyState stateModifier = settingsData.skies$getStateModifier();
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

					int removeCount = toRemove.size();
					if (removeCount > 0)
					{
						for (int i = removeCount - 1; i > -1; i--)
						{
							processedBlocks.remove(toRemove.get(i).intValue());
						}
					}
				}
			}
		}

		//@formatter:off
		@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V"), method = "placeInWorld")
		private void loadBlockEntity(
				BlockEntity target,
				CompoundTag tag, HolderLookup.Provider lookup,
				Operation<Void> original,
				ServerLevelAccessor p_230329_, BlockPos p_230330_, BlockPos p_230331_, StructurePlaceSettings settings)
		//@formatter:on
		{
			original.call(target, tag, lookup);

			if (target instanceof IRotatable r)
				r.transform(settings.getMirror(), settings.getRotation());
		}
	}

	@Mixin(value = PlaceCommand.class, remap = false)
	public static class PlaceCommandMixin
	{
		//@formatter:off
		@ModifyExpressionValue(
				at = @At(
						value = "NEW",
						target = "net/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings"),
				method = "placeTemplate")
		//@formatter:on
		private static StructurePlaceSettings modifySettings_placeTemplate(StructurePlaceSettings original)
		{
			((StructureSettingsData) original).skies$setNatural(false);
			return original;
		}
	}

	@Mixin(value = StructureBlockEntity.class, remap = false)
	public static class StructureBlockEntityMixin
	{
		//@formatter:off
		@ModifyExpressionValue(
				at = @At(
						value = "NEW",
						target = "net/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings"
						),
				method = "placeStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)V")
		//@formatter:on
		private StructurePlaceSettings modifySettings_placeStructure(StructurePlaceSettings original)
		{
			((StructureSettingsData) original).skies$setNatural(false);
			return original;
		}
	}
}
