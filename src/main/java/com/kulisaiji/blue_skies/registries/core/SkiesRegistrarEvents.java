package com.kulisaiji.blue_skies.registries.core;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Hooks the {@link RegistrarHandler} system into the mod event bus.
 */
public final class SkiesRegistrarEvents
{
	private SkiesRegistrarEvents()
	{
	}

	public static void register(IEventBus modBus)
	{
		// Highest priority so handlers are discovered before any other RegisterEvent listener runs.
		modBus.addListener(EventPriority.HIGHEST, (RegisterEvent event) -> RegistrarLoader.loadRegistrars());
	}
}
