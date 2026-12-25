package com.kulisaiji.blue_skies;

import com.kulisaiji.blue_skies.assets.BlueSkiesAssets;
import com.kulisaiji.blue_skies.blocks.util.Composting;
import com.kulisaiji.blue_skies.blocks.util.DispenserBehaviors;
import com.kulisaiji.blue_skies.blocks.util.Flammability;
import com.kulisaiji.blue_skies.blocks.util.MapColors;
import com.kulisaiji.blue_skies.blocks.util.ToolCompat;
import com.kulisaiji.blue_skies.client.IncompatHandler;
import com.kulisaiji.blue_skies.client.audio.SkiesMusicHandler;
import com.kulisaiji.blue_skies.client.events.SkiesClientEvents;
import com.kulisaiji.blue_skies.client.gui.screen.AlchemyTableScreen;
import com.kulisaiji.blue_skies.client.gui.screen.ArcsScreen;
import com.kulisaiji.blue_skies.client.gui.screen.BagOfSpoilsScreen;
import com.kulisaiji.blue_skies.client.gui.screen.FoodPrepScreen;
import com.kulisaiji.blue_skies.client.gui.screen.HorizoniteForgeScreen;
import com.kulisaiji.blue_skies.client.gui.screen.MountInventoryScreen;
import com.kulisaiji.blue_skies.client.gui.screen.SnowcapOvenScreen;
import com.kulisaiji.blue_skies.client.gui.screen.SummoningTableScreen;
import com.kulisaiji.blue_skies.client.gui.screen.ToolboxScreen;
import com.kulisaiji.blue_skies.client.init.SkiesAtlases;
import com.kulisaiji.blue_skies.client.init.SkiesBlockLayers;
import com.kulisaiji.blue_skies.client.init.SkiesBlockModels;
import com.kulisaiji.blue_skies.client.init.SkiesColoring;
import com.kulisaiji.blue_skies.client.init.SkiesItemModelPredicates;
import com.kulisaiji.blue_skies.client.init.SkiesResourcePackHandler;
import com.kulisaiji.blue_skies.commands.BlueSkiesCommand;
import com.kulisaiji.blue_skies.compat.*;
import com.kulisaiji.blue_skies.compat.curios.CuriosCompat;
import com.kulisaiji.blue_skies.data.BlueSkiesData;
import com.kulisaiji.blue_skies.data.BlueSkiesDataGen;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesBlockTags;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesEntityTags;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesItemTags;
import com.kulisaiji.blue_skies.events.SkiesEvents;
import com.kulisaiji.blue_skies.events.SkiesPlayerEvents;
import com.kulisaiji.blue_skies.items.util.FoodPrepUtils;
import com.kulisaiji.blue_skies.registries.SkiesAttachmentTypes;
import com.kulisaiji.blue_skies.registries.SkiesIngredientTypes;
import com.kulisaiji.blue_skies.registries.SkiesArmorTrims;
import com.kulisaiji.blue_skies.registries.SkiesContainers;
import com.kulisaiji.blue_skies.registries.SkiesEntityTypes;
import com.kulisaiji.blue_skies.registries.SkiesParticles;
import com.kulisaiji.blue_skies.registries.SkiesRegistry;
import com.kulisaiji.blue_skies.registries.SkiesWoodTypes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("blue_skies")
public class BlueSkies {
  public static final String MODID = "blue_skies";
  public static final Logger LOGGER = LogManager.getLogger("ModdingLegacy/blue_skies");
  public static final MLSupporter ML_SUPPORTER = new MLSupporter("blue_skies");
  private static final BlueSkiesScheduler SCHEDULER = new BlueSkiesScheduler();
  protected static boolean isChristmas = false;
  protected static boolean isHalloween = false;
  private static final boolean INDEV = false;
  public static IEventBus MOD_BUS;
  public static final boolean IDE = isRunningFromIDE();

  public BlueSkies(IEventBus modBus, ModContainer modContainer) {
    MOD_BUS = modBus;
    SkiesAttachmentTypes.REGISTRY.register(modBus);
    SkiesIngredientTypes.REGISTRY.register(modBus);
    // 1.21.1 registers configs on the mod container injected into the constructor;
    // ModLoadingContext no longer exposes registerConfig.
    modContainer.registerConfig(Type.COMMON, BlueSkiesConfig.COMMON_SPEC);
    // Registers the live, per-world game rules that mirror the "Game" config section.
    BlueSkiesGameRules.register();
    IEventBus forgeBus = NeoForge.EVENT_BUS;
    if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
      SCHEDULER.start(forgeBus);
    }

    if (FMLEnvironment.dist == Dist.CLIENT) {
      SCHEDULER.runChecks();
      modContainer.registerConfig(Type.CLIENT, BlueSkiesConfig.CLIENT_SPEC);
      BlueSkiesAssets.init();
      modBus.addListener(BlueSkies::clientInit);
      modBus.addListener(BlueSkies::registerMenus);
      modBus.addListener(SkiesBlockModels::modelRegistry);
      modBus.addListener(SkiesBlockModels::onModelBake);
      // Item/block tint handlers — tool handles rely on tintindex 0 for their dynamic colour.
      modBus.addListener(SkiesColoring::registerBlockColors);
      modBus.addListener(SkiesColoring::registerItemColors);
      modBus.addListener(SkiesResourcePackHandler::packRegistry);
      modBus.addListener(SkiesClientEvents::registerOverlays);
      modBus.addListener(SkiesClientEvents::initDimensionRenderInfo);
      modBus.addListener(SkiesArmorTrims::registerSpriteData);
      modBus.addListener(SkiesParticles.Register::registerParticleFactories);
      forgeBus.register(SkiesMusicHandler.class);
      forgeBus.register(SkiesClientEvents.class);
    }

    SkiesBlockTags.init();
    SkiesItemTags.init();
    SkiesEntityTags.init();
    modBus.addListener(BlueSkies::commonInit);
    modBus.addListener(SkiesEntityTypes::onAttributesRegistered);
    modBus.addListener(EventPriority.LOWEST, SkiesEntityTypes.SpawnConditions::registerPlacements);
    modBus.addListener(SkiesEntityTypes.SpawnConditions::registerPlacementOverrides);
    modBus.register(SkiesRegistry.class);
    modBus.register(BlueSkiesDataGen.class);
    forgeBus.addListener(BlueSkies::onCommandsRegistered);
    forgeBus.addListener(BlueSkiesData::addListeners);
    forgeBus.register(SkiesEvents.class);
    forgeBus.register(SkiesPlayerEvents.class);
  }

  public static ResourceLocation locate(String key) {
    return ResourceLocation.fromNamespaceAndPath("blue_skies", key);
  }

  public static String find(String key) {
    return "blue_skies:" + key;
  }

  public static void commonInit(FMLCommonSetupEvent event) {
    // Entitlement check: the remaster only runs on top of the original 1.20.4 artifact, which is
    // verified by digest and never injected. Throws here to stop startup with an explicit screen.
    OriginalModGuard.verifyOrFail();

    // Arcs become real Curios accessories when Curios is installed; without Curios this is a no-op.
    CuriosCompat.register();

    if (isRunningFromIDE()) {
      LOGGER.warn("Blue Skies is being run from an IDE or via Gradle.");
      LOGGER.warn(
          "If you are planning to make a contribution to Blue Skies, please refer to the LICENSE.md"
              + " file at the root directory of this repository.");
    } else if (isIndevBuild()) {
      LOGGER.warn(
          "This is an indev build of Blue Skies. Do NOT expect support with it! Things WILL break."
              + " Treat it like a Minecraft snapshot version!");
    }

    event.enqueueWork(
        () -> {
          DispenserBehaviors.init();
          Composting.init();
          MapColors.init();
          Flammability.init();
        });
    ToolCompat.init();
    BlueSkiesData.addSyncedListeners();
  }

  public static void registerMenus(RegisterMenuScreensEvent event) {
    event.register(SkiesContainers.ARC_INVENTORY, ArcsScreen::new);
    event.register(SkiesContainers.MOUNT_INVENTORY, MountInventoryScreen::new);
    event.register(SkiesContainers.HORIZONITE_FORGE, HorizoniteForgeScreen::new);
    event.register(SkiesContainers.SNOWCAP_OVEN, SnowcapOvenScreen::new);
    event.register(SkiesContainers.SUMMONING_TABLE, SummoningTableScreen::new);
    event.register(SkiesContainers.ALCHEMY_TABLE, AlchemyTableScreen::new);
    event.register(SkiesContainers.TOOLBOX, ToolboxScreen::new);
    event.register(SkiesContainers.FOOD_PREP_TABLE, FoodPrepScreen::new);
    event.register(SkiesContainers.BAG_OF_SPOILS, BagOfSpoilsScreen::new);
  }

  public static void clientInit(FMLClientSetupEvent event) {
    event.enqueueWork(
        () -> {
          SkiesWoodTypes.init();
          SkiesAtlases.initWoodTypes();
          SkiesBlockLayers.init();
          SkiesItemModelPredicates.init();
        });
    CuriosCompat.registerClientRenderers();
    SkiesClientEvents.Panoramas.registerPanoramas();
    FoodPrepUtils.FoodColor.setupColors();
    IncompatHandler.initStartup();
  }

  public static void onCommandsRegistered(RegisterCommandsEvent event) {
    BlueSkiesCommand.register(event.getDispatcher());
  }

  private static boolean isRunningFromIDE() {
    String p = System.getProperty(String.format("%s.iside", "blue_skies"));
    return Boolean.parseBoolean(p);
  }

  public static Logger makeLogger(Class<?> containerClass) {
    return LogManager.getLogger("ModdingLegacy/blue_skies/" + containerClass.getSimpleName());
  }

  public static boolean isIndevBuild() {
    return IDE;
  }
}
