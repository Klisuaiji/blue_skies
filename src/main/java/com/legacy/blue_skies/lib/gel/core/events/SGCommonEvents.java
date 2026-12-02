package com.legacy.blue_skies.lib.gel.core.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.legacy.blue_skies.lib.gel.api.data.providers.NestedDataProvider;
import com.legacy.blue_skies.lib.gel.api.registry.StructureGelRegistries;
import com.legacy.blue_skies.lib.gel.api.registry.registrar.RegistrarHandler;
import com.legacy.blue_skies.lib.gel.core.StructureGelMod;
import com.legacy.blue_skies.lib.gel.core.data.generators.SGTagProv;
import com.legacy.blue_skies.lib.gel.core.registry.RegistrarLoader;
import com.legacy.blue_skies.lib.gel.core.registry.SGRegistry;
import com.legacy.blue_skies.lib.gel.core.util.Internal;

import net.minecraft.DetectedVersion;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Internal
public class SGCommonEvents
{
	/**
	 * Mod-bus listeners for the Gel subsystem.
	 *
	 * <p>Registered explicitly from {@link #register} instead of through
	 * {@code @EventBusSubscriber(bus = Bus.MOD)}: the {@code Bus} selector was deprecated in
	 * NeoForge 1.21.1 (marked for removal), so the mod hands its own bus to these static
	 * handlers directly.
	 */
	public static void register(net.neoforged.bus.api.IEventBus modBus)
	{
		modBus.addListener((NewRegistryEvent event) -> ModBus.newRegistries(event));
		modBus.addListener((RegisterEvent event) -> ModBus.onRegistry(event));
		modBus.addListener((FMLCommonSetupEvent event) -> ModBus.commonSetup(event));
		modBus.addListener((BuildCreativeModeTabContentsEvent event) -> ModBus.onTabLoad(event));
		modBus.addListener((GatherDataEvent event) -> ModBus.gatherData(event));
	}

	public static class ModBus
	{
		@SubscribeEvent
		protected static void newRegistries(final NewRegistryEvent event)
		{
			event.register(StructureGelRegistries.DATA_HANDLER_TYPE);
			event.register(StructureGelRegistries.LOOT_TABLE_ALIAS);
			event.register(StructureGelRegistries.DYNAMIC_SPAWNER_TYPE);
			event.register(StructureGelRegistries.JIGSAW_TYPE);
			event.register(StructureGelRegistries.GEL_SPREAD_BEHAVIOR);
			event.register(StructureGelRegistries.GEL_SPREAD_RESTRICTION);
		}

		@SubscribeEvent(priority = EventPriority.HIGHEST)
		protected static void onRegistry(final RegisterEvent event)
		{
			// Locate and registrar all RegistrarHandler.
			// Since NeoForge sorts event priority then by mod order, this works. Forge sorts by mod order, then event priority, so it would need to be different.
			RegistrarLoader.loadRegistrars();
		}

		@SubscribeEvent
		protected static void commonSetup(final FMLCommonSetupEvent event)
		{
		}

		@SubscribeEvent
		protected static void onTabLoad(final BuildCreativeModeTabContentsEvent event)
		{
			if (event.getTabKey().equals(CreativeModeTabs.OP_BLOCKS) && event.hasPermissions())
			{
				List<ItemStack> structureBlocks = new ArrayList<>(4);
				for (StructureMode mode : StructureMode.values())
				{
					ItemStack stack = new ItemStack(Blocks.STRUCTURE_BLOCK);
					CompoundTag blockEntityTag = new CompoundTag();
					blockEntityTag.putString("id", BlockEntityType.STRUCTURE_BLOCK.builtInRegistryHolder().key().location().toString());
					blockEntityTag.putString("mode", mode.name());
					stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(blockEntityTag));
					structureBlocks.add(stack);
				}
				insertAfter(event, structureBlocks, Items.STRUCTURE_BLOCK);

				event.accept(SGRegistry.Blocks.RED_GEL);
				event.accept(SGRegistry.Blocks.BLUE_GEL);
				event.accept(SGRegistry.Blocks.GREEN_GEL);
				event.accept(SGRegistry.Blocks.CYAN_GEL);
				event.accept(SGRegistry.Blocks.ORANGE_GEL);
				event.accept(SGRegistry.Blocks.YELLOW_GEL);
				event.accept(Items.GUNPOWDER);

				event.accept(SGRegistry.Blocks.DATA_HANDLER);
				event.accept(SGRegistry.Blocks.DYNAMIC_SPAWNER);

			}

			if (event.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS))
			{
				insertAfter(event, List.of(SGRegistry.Blocks.DYNAMIC_SPAWNER.asItem().getDefaultInstance()), Items.SPAWNER);
			}
		}

		private static void insertAfter(BuildCreativeModeTabContentsEvent event, List<ItemStack> items, ItemLike target)
		{
			ItemStack currentStack = null;

			for (ItemStack e : event.getParentEntries())
			{
				if (e.getItem() == target)
				{
					currentStack = e;
					break;
				}
			}

			for (var item : items)
				event.insertAfter(currentStack, currentStack = item, TabVisibility.PARENT_AND_SEARCH_TABS);
		}

		@SubscribeEvent
		protected static void gatherData(final GatherDataEvent event)
		{
			DataGenerator dataGen = event.getGenerator();
			PackOutput packOutput = dataGen.getPackOutput();
			boolean server = true;

			DatapackBuiltinEntriesProvider registrarProv = new DatapackBuiltinEntriesProvider(packOutput, event.getLookupProvider(), RegistrarHandler.injectRegistries(new RegistrySetBuilder()), Set.of(StructureGelMod.MODID));
			registrarProv = dataGen.addProvider(server, registrarProv);

			// Server
			var blockTags = new SGTagProv.BlockTagProv(packOutput, registrarProv.getRegistryProvider(), event.getExistingFileHelper());
			dataGen.addProvider(server, blockTags);
			dataGen.addProvider(server, new SGTagProv.ItemTagProv(packOutput, registrarProv.getRegistryProvider(), blockTags.contentsGetter(), event.getExistingFileHelper()));
			dataGen.addProvider(server, new SGTagProv.StructureTagProv(packOutput, registrarProv.getRegistryProvider(), event.getExistingFileHelper()));

			dataGen.addProvider(server, packMcmeta(packOutput, "Structure Gel resources"));
		}

		private static final DataProvider packMcmeta(PackOutput output, String description)
		{
			int serverVersion = DetectedVersion.BUILT_IN.getPackVersion(PackType.SERVER_DATA);
			return NestedDataProvider.of(new PackMetadataGenerator(output).add(PackMetadataSection.TYPE, new PackMetadataSection(Component.literal(description), serverVersion, Optional.of(new InclusiveRange<>(0, Integer.MAX_VALUE)))), description);
		}
	}
}
