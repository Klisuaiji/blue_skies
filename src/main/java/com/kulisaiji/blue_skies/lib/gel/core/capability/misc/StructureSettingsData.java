package com.kulisaiji.blue_skies.lib.gel.core.capability.misc;

import com.kulisaiji.blue_skies.lib.gel.api.structure.base.IModifyState;

public interface StructureSettingsData
{
	void structure_gel$setNatural(boolean natural);
	
	boolean structure_gel$isNatural();
	
	void structure_gel$setStateModifier(IModifyState modifier);
	
	IModifyState structure_gel$getStateModifier();
}
