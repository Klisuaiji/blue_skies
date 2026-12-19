package com.kulisaiji.blue_skies.registries.core;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.registries.core.RegistrarHandler;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData;

/**
 * Automatically loads {@link RegistrarHandler} fields in
 * {@link RegistrarHolder}-annotated classes.
 */
public class RegistrarLoader
{
	private static boolean loaded = false;

	public static void loadRegistrars()
	{
		if (loaded)
			return;
		loaded = true;

		for (var entry : findHandlers(RegistrarHolder.class).entrySet())
		{
			List<RegistrarHandler<?>> handlers = entry.getValue();
			String modID = entry.getKey();
			var container = ModList.get().getModContainerById(modID);
			if (container.isEmpty())
				container = ModList.get().getModContainerById("blue_skies");
			IEventBus modBus = container.orElseThrow().getEventBus();
			BlueSkies.LOGGER.debug("Found and registering {} annotated {} for {}", handlers.size(), handlerStr(), modID);
			RegistrarHandler.registerHandlers(modID, modBus, handlers);
		}
	}

	private static Map<String, List<RegistrarHandler<?>>> findHandlers(Class<?> annotation)
	{
		org.objectweb.asm.Type registrarHolder = org.objectweb.asm.Type.getType(annotation);

		Map<String, List<RegistrarHandler<?>>> handlers = new HashMap<>();
		for (AnnotationData annotationData : ModList.get().getAllScanData().stream().map(ModFileScanData::getAnnotations).flatMap(Collection::stream).filter(a -> registrarHolder.equals(a.annotationType())).toList())
		{
			String className = annotationData.memberName();
			try
			{
				Class<?> clazz = Class.forName(className);

				Field[] fields = clazz.getDeclaredFields();
				for (var field : fields)
				{
					if (RegistrarHandler.class.isAssignableFrom(field.getType()))
					{
						int modifiers = field.getModifiers();
						if (Modifier.isStatic(modifiers) && Modifier.isPublic(modifiers))
						{
							try
							{
								RegistrarHandler<?> handler = RegistrarHandler.class.cast(field.get(null));
								String modID = handler.getModID();
								handlers.computeIfAbsent(modID, m -> new LinkedList<>()).add(handler);
							}
							catch (IllegalArgumentException | IllegalAccessException e)
							{
								throw new IllegalStateException("Failed to get " + handlerStr() + " field " + field + " from class " + className);
							}
						}
						else
						{
							throw new IllegalStateException("Failed to load " + handlerStr() + " " + field + " as it must be public and static.");
						}
					}
				}
			}
			catch (ClassNotFoundException e)
			{
				throw new IllegalStateException("Failed to locate " + annStr(annotation) + " class " + className);
			}
		}

		return handlers;
	}

	private static String handlerStr()
	{
		return RegistrarHandler.class.getSimpleName();
	}

	private static String annStr(Class<?> annotation)
	{
		return "@" + annotation.getSimpleName();
	}
}
