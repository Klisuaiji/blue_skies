package com.kulisaiji.blue_skies.world.structure;

import java.util.function.Function;

import javax.annotation.Nullable;

import com.kulisaiji.blue_skies.world.structure.processor.RemoveFillerProcessor;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Extension of {@link TemplateStructurePiece} that keeps rotation and mirror in
 * NBT and supports {@link ModifyState} block placement overrides.
 */
public abstract class SkiesTemplateStructurePiece extends TemplateStructurePiece implements ModifyState
{
	public Rotation rotation = Rotation.NONE;
	public Mirror mirror = Mirror.NONE;

	public SkiesTemplateStructurePiece(StructurePieceType structurePieceType, int componentType, StructureTemplateManager structureManager, ResourceLocation templateName, StructurePlaceSettings placeSettings, BlockPos pos)
	{
		super(structurePieceType, componentType, structureManager, templateName, templateName.toString(), placeSettings, pos);
	}

	public SkiesTemplateStructurePiece(StructurePieceType structurePieceType, int componentType, StructureTemplateManager structureManager, ResourceLocation templateName, BlockPos pos)
	{
		this(structurePieceType, componentType, structureManager, templateName, new StructurePlaceSettings(), pos);
	}

	public SkiesTemplateStructurePiece(StructurePieceType structurePieceType, CompoundTag nbt, StructureTemplateManager structureManager, Function<ResourceLocation, StructurePlaceSettings> placeSettingsGetter)
	{
		super(structurePieceType, nbt, structureManager, placeSettingsGetter);
		this.rotation = getRotation(nbt);
		this.mirror = getMirror(nbt);
	}

	public SkiesTemplateStructurePiece(StructurePieceType structurePieceType, CompoundTag nbt, StructureTemplateManager structureManager)
	{
		this(structurePieceType, nbt, structureManager, name -> new StructurePlaceSettings());
	}

	protected StructurePlaceSettings getPlaceSettings(StructureTemplateManager structureManager)
	{
		return new StructurePlaceSettings();
	}

	protected void setupPlaceSettings(StructureTemplateManager structureManager)
	{
		StructurePlaceSettings placeSettings = this.getPlaceSettings(structureManager).setRotation(this.rotation).setMirror(this.mirror);
		placeSettings.setRotation(this.rotation);
		placeSettings.setMirror(this.mirror);
		if (this.useFillerProcessor() && !placeSettings.getProcessors().contains(RemoveFillerProcessor.INSTANCE))
			placeSettings.addProcessor(RemoveFillerProcessor.INSTANCE);
		this.placeSettings = placeSettings;
		this.boundingBox = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
	}

	/** @return If this piece should strip filler/air blocks while placing. */
	protected boolean useFillerProcessor()
	{
		return true;
	}

	public static BlockPos getPos(CompoundTag nbt)
	{
		return new BlockPos(nbt.getInt("TPX"), nbt.getInt("TPY"), nbt.getInt("TPZ"));
	}

	public static Rotation getRotation(CompoundTag nbt)
	{
		return Rotation.valueOf(nbt.getString("Rot"));
	}

	public static Mirror getMirror(CompoundTag nbt)
	{
		return Mirror.valueOf(nbt.getString("Mirror"));
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext level, CompoundTag nbt)
	{
		super.addAdditionalSaveData(level, nbt);
		nbt.putString("Rot", this.rotation.name());
		nbt.putString("Mirror", this.mirror.name());
	}

	@Override
	@Nullable
	public BlockState modifyState(ServerLevelAccessor level, RandomSource rand, BlockPos pos, BlockState originalState)
	{
		return originalState;
	}
}
