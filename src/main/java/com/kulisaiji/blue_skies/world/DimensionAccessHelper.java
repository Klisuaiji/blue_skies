package com.kulisaiji.blue_skies.world;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import com.kulisaiji.blue_skies.BlueSkies;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.neoforged.fml.util.ObfuscationReflectionHelper;

/** Helpers for building {@link NoiseGeneratorSettings} for the sky dimensions. */
public class DimensionAccessHelper
{
	private static final Method NOISE_ROUTER_NONE = ObfuscationReflectionHelper.findMethod(NoiseRouterData.class, "none");

	public static NoiseRouter noneNoiseRouter()
	{
		try
		{
			return (NoiseRouter) NOISE_ROUTER_NONE.invoke(null);
		}
		catch (IllegalAccessException | InvocationTargetException e)
		{
			BlueSkies.LOGGER.error("Could not access NoiseRouterData.none", e);
			throw new IllegalStateException(e);
		}
	}

	public static NoiseGeneratorSettings newDimensionSettings(NoiseSettings noise, BlockState defaultBlock, BlockState defaultFluid, NoiseRouter noiseRouter, SurfaceRules.RuleSource surfaceRule, int seaLevel, boolean useLegacyRandomSource)
	{
		return new NoiseGeneratorSettings(noise, defaultBlock, defaultFluid, noiseRouter, surfaceRule, java.util.List.of(), seaLevel, false, false, false, useLegacyRandomSource);
	}
}
