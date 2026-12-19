package com.kulisaiji.blue_skies.world.structure;

/**
 * Duck interface implemented by {@code StructurePlaceSettings} through a mixin,
 * carrying the per-placement {@link ModifyState} override.
 */
public interface StructureSettingsData
{
	void skies$setStateModifier(ModifyState modifier);

	ModifyState skies$getStateModifier();
}
