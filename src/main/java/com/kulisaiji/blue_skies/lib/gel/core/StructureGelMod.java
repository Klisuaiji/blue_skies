package com.kulisaiji.blue_skies.lib.gel.core;

import com.kulisaiji.blue_skies.lib.gel.core.util.Internal;
import com.kulisaiji.blue_skies.lib.gel.core.util.LoggerWrapper;

import net.minecraft.resources.ResourceLocation;

/**
 * Support class for the trimmed Structure Gel API that is embedded in Blue Skies.
 *
 * <p>The original library is a standalone mod. This copy is not a mod on its own: it has no
 * {@code @Mod} entry point, no config file and no developer tooling, and it registers its content
 * under the {@code blue_skies} namespace so that it can coexist with the real Structure Gel mod.
 */
@Internal
public final class StructureGelMod
{
	public static final String MODID = "blue_skies_gel";
	public static final LoggerWrapper LOGGER = new LoggerWrapper(MODID);
	public static SGProxy proxy = new SGProxy();

	private StructureGelMod()
	{
	}

	public static ResourceLocation locate(String key)
	{
		return ResourceLocation.fromNamespaceAndPath(MODID, key);
	}

	public static final boolean IS_IDE = isRunningFromIDE();

	private static boolean isRunningFromIDE()
	{
		String p = System.getProperty(String.format("%s.iside", MODID));
		return Boolean.parseBoolean(p);
	}
}
