package com.kulisaiji.blue_skies.data;

import com.kulisaiji.blue_skies.data.providers.AlchemyRecipeProv;
import com.kulisaiji.blue_skies.data.providers.HorizoniteForgeFuelProv;
import com.kulisaiji.blue_skies.data.providers.SkiesAdvancementProv;
import com.kulisaiji.blue_skies.data.providers.SkiesLootProv;
import com.kulisaiji.blue_skies.data.providers.SkiesRecipeProv;
import com.kulisaiji.blue_skies.data.providers.SkiesTagProv;
import com.kulisaiji.blue_skies.data.providers.SnowcapMushroomFreezingProv;
import com.kulisaiji.blue_skies.data.providers.SnowcapOvenFreezingProv;
import com.kulisaiji.blue_skies.data.providers.ToolHandleTypeProv;
import com.kulisaiji.blue_skies.data.providers.journal.JournalEntryProv;
import com.kulisaiji.blue_skies.data.providers.journal.JournalRequirementProv;
import com.kulisaiji.blue_skies.data.providers.journal.JournalSectionProv;
import com.kulisaiji.blue_skies.registries.SkiesArmorTrims;
import com.kulisaiji.blue_skies.registries.SkiesBiomeModifiers;
import com.kulisaiji.blue_skies.registries.SkiesBiomes;
import com.kulisaiji.blue_skies.registries.SkiesConfiguredCarvers;
import com.kulisaiji.blue_skies.registries.SkiesConfiguredFeatures;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import com.kulisaiji.blue_skies.registries.SkiesFeaturePlacements;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class BlueSkiesDataGen {
  @SubscribeEvent
  public static void gatherData(GatherDataEvent event) {
    DataGenerator gen = event.getGenerator();
    ExistingFileHelper helper = event.getExistingFileHelper();
    PackOutput output = gen.getPackOutput();
    boolean server = event.includeServer();
    DatapackBuiltinEntriesProvider provider =
        new DatapackBuiltinEntriesProvider(
            output,
            event.getLookupProvider(),
            new RegistrySetBuilder()
                .add(Registries.DIMENSION_TYPE, SkiesDimensions::bootstrapDimensionTypes)
                .add(Registries.NOISE_SETTINGS, SkiesDimensions::bootstrapNoiseSettings)
                .add(Registries.LEVEL_STEM, SkiesDimensions::bootstrapLevelStems)
                .add(Registries.BIOME, SkiesBiomes::bootstrap)
                .add(Registries.CONFIGURED_CARVER, SkiesConfiguredCarvers::bootstrap)
                .add(Registries.CONFIGURED_FEATURE, SkiesConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, SkiesFeaturePlacements::bootstrap)
                .add(Registries.TRIM_PATTERN, SkiesArmorTrims.Pattterns::trimBootstrap)
                .add(Registries.TRIM_MATERIAL, SkiesArmorTrims.Materials::materialBootstrap)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, SkiesBiomeModifiers::bootstrap),
            Set.of("blue_skies"));
    gen.addProvider(server, provider);
    CompletableFuture<Provider> lookup = provider.getRegistryProvider();
    BlockTagsProvider blockTagProv = new SkiesTagProv.BlockTagProv(gen, helper, lookup);
    gen.addProvider(server, blockTagProv);
    gen.addProvider(
        server, new SkiesTagProv.ItemTagProv(gen, blockTagProv.contentsGetter(), helper, lookup));
    gen.addProvider(server, new SkiesTagProv.EntityTagProv(gen, helper, lookup));
    gen.addProvider(server, new SkiesTagProv.StructureTagProv(gen, helper, lookup));
    gen.addProvider(server, new SkiesTagProv.BiomeTagProv(gen, helper, lookup));
    gen.addProvider(server, new SkiesTagProv.PoiTagProv(gen, helper, lookup));
    gen.addProvider(server, new SkiesTagProv.DamageTypeProv(output, lookup, helper));
    gen.addProvider(server, new ToolHandleTypeProv(gen));
    gen.addProvider(server, new SkiesRecipeProv(output, lookup));
    gen.addProvider(server, new AlchemyRecipeProv(gen));
    gen.addProvider(server, new SnowcapOvenFreezingProv(gen));
    gen.addProvider(server, new HorizoniteForgeFuelProv(gen));
    gen.addProvider(server, new SnowcapMushroomFreezingProv(gen));
    gen.addProvider(server, new JournalEntryProv(gen));
    gen.addProvider(server, new JournalSectionProv(gen));
    gen.addProvider(server, new JournalRequirementProv(gen));
    gen.addProvider(server, new SkiesAdvancementProv(gen, lookup, helper));
    gen.addProvider(server, new SkiesLootProv(gen, lookup));
  }
}
