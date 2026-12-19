package com.kulisaiji.blue_skies.world.structure;

/**
 * Duck interface implemented by {@code StructurePlaceSettings} through a mixin,
 * carrying extra per-placement state used by template pieces.
 */
public interface StructureSettingsData
{
	void skies$setNatural(boolean natural);

	boolean skies$isNatural();

	void skies$setStateModifier(ModifyState modifier);

	ModifyState skies$getStateModifier();
}
