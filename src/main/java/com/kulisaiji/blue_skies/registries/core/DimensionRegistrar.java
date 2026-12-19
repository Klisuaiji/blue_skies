package com.kulisaiji.blue_skies.registries.core;

import java.util.function.Function;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

/**
 * Registers a dimension type, its noise settings and its level stem through
 * {@link RegistrarHandler}s. Instances are typically created from a static
 * initializer of a {@link RegistrarHolder} class.
 */
public class DimensionRegistrar
{
	private final Registrar.Pointer<DimensionType> dimensionType;
	private final Registrar.Pointer<NoiseGeneratorSettings> noiseSettings;
	private final Registrar.Pointer<LevelStem> levelStem;
	private final ResourceKey<Level> levelKey;

	public DimensionRegistrar(ResourceLocation registryName, Function<BootstrapContext<?>, DimensionType> dimensionType, Function<BootstrapContext<?>, NoiseGeneratorSettings> noiseSettings, Function<BootstrapContext<?>, ChunkGenerator> chunkGeneratorFactory)
	{
		String modID = registryName.getNamespace();
		var dimTypeHandler = RegistrarHandler.getOrCreate(Registries.DIMENSION_TYPE, modID);
		var noiseSettingsHandler = RegistrarHandler.getOrCreate(Registries.NOISE_SETTINGS, modID);
		var levelStemHandler = RegistrarHandler.getOrCreate(Registries.LEVEL_STEM, modID);
		this.dimensionType = dimTypeHandler.createPointer(ResourceKey.create(Registries.DIMENSION_TYPE, registryName), dimensionType);
		this.noiseSettings = noiseSettingsHandler.createPointer(ResourceKey.create(Registries.NOISE_SETTINGS, registryName), noiseSettings);
		this.levelStem = levelStemHandler.createPointer(ResourceKey.create(Registries.LEVEL_STEM, registryName), c -> new LevelStem(this.dimensionType.getHolder(c).get(), chunkGeneratorFactory.apply(c)));
		this.levelKey = ResourceKey.create(Registries.DIMENSION, registryName);
	}

	public Registrar.Pointer<DimensionType> getType()
	{
		return this.dimensionType;
	}

	public Registrar.Pointer<NoiseGeneratorSettings> getNoiseSettings()
	{
		return this.noiseSettings;
	}

	public Registrar.Pointer<LevelStem> getLevelStem()
	{
		return this.levelStem;
	}

	public ResourceKey<Level> getLevelKey()
	{
		return this.levelKey;
	}
}
