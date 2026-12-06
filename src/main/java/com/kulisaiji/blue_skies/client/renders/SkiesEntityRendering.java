package com.kulisaiji.blue_skies.client.renders;

import com.kulisaiji.blue_skies.client.init.SkiesRenderRefs;
import com.kulisaiji.blue_skies.client.models.entities.hostile.ArmoredFrostSpiritModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.ArtificialGolemModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.CrynocerousModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.DiophydeProwlerModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.EmberbackModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.InfestedSwarmerModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.NyctoflyModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.PolargeistModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.SeclamModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.ShrumptyModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.SpewterModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.StoneletModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.VenomSpiderModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.WhistleshellCrabModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.boss.ArachnarchModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.boss.IllagerBossModel;
import com.kulisaiji.blue_skies.client.models.entities.hostile.boss.StarlitCrusherModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.EntLeafModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.EntRootModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.EntWallModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.ScrollModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.SpearModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.pet.PetArtificialGolemModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.pet.PetNyctoflyModel;
import com.kulisaiji.blue_skies.client.models.entities.misc.pet.PetStoneletModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.AzulfoModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.CosmicFoxModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.CrogreModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.CrystalCamelModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.FireflyModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.FrostSpiritModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.GatekeeperModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.JellyDrifterModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.ReindeerModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.ShadeMonitorModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.SlivModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.SnowOwlModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.StardustRamModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.StardustWoolModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.fish.CharscaleMokiModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.fish.GrittleFlatfishModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.fish.HorizofinTunidModel;
import com.kulisaiji.blue_skies.client.models.entities.passive.fish.MonkfishModel;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.ArmoredFrostSpiritRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.CrynocerousRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.DiophydeProwlerRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.EmberbackRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.InfestedSwarmerRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.NyctoflyRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.PolargeistRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.SeclamRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.ShrumptyRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.SpiritRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.StoneletRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.VenomSpiderRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.WhistleshellCrabRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.AlchemistRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.ArachnarchRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.StarlitCrusherRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.SummonerRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.summons.ArtificialGolemRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.summons.NestedSpiderRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.hostile.boss.summons.SpewterRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.BossItemRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.DecayingSpikeRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.EntLeafRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.EntRootRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.EntWallRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.SeedBombRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.SpearRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.StrangeLightningRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.SupporterPetRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.VenomBombRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.misc.VenomSpitRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.AzulfoRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.CharscaleMokiRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.CosmicFoxRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.CrogreRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.CrystalCamelRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.FireflyRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.GatekeeperRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.GrittleFlatfishRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.HorizofinTunidRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.JellyDrifterRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.MunicipalMonkfishRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.ReindeerRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.ShadeMonitorRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.SlivRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.SnowOwlRenderer;
import com.kulisaiji.blue_skies.client.renders.entities.passive.StardustRamRenderer;
import com.kulisaiji.blue_skies.client.renders.tile_entities.SkyChestRenderer;
import com.kulisaiji.blue_skies.client.renders.tile_entities.TrophyBlockEntityRenderer;
import com.kulisaiji.blue_skies.registries.SkiesBlockEntityTypes;
import com.kulisaiji.blue_skies.registries.SkiesEntityTypes;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(modid = "blue_skies", value = Dist.CLIENT)
/** Skies Entity Rendering. */
public class SkiesEntityRendering {
  @SubscribeEvent
  public static void initLayers(RegisterLayerDefinitions event) {
    event.registerLayerDefinition(
        SkiesRenderRefs.AZULFO, () -> AzulfoModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.STARDUST_RAM, () -> StardustRamModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.STARDUST_RAM_FUR, () -> StardustWoolModel.createWoolLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.REINDEER, () -> ReindeerModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.REINDEER_SADDLE,
        () -> ReindeerModel.createBodyLayer(new CubeDeformation(0.3F)));
    event.registerLayerDefinition(
        SkiesRenderRefs.REINDEER_XMAS_GLOW,
        () -> ReindeerModel.createBodyLayer(new CubeDeformation(0.005F)));
    event.registerLayerDefinition(
        SkiesRenderRefs.STARDUST_RAM, () -> StardustRamModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.JELLY_DRIFTER,
        () -> JellyDrifterModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(SkiesRenderRefs.SNOW_OWL, () -> SnowOwlModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.FROST_SPIRIT, () -> FrostSpiritModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.GRITTLE_FLATFISH, () -> GrittleFlatfishModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.MUNICIPAL_MONKFISH, () -> MonkfishModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.ARMORED_FROST_SPIRIT,
        () -> ArmoredFrostSpiritModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.CRYNOCEROUS, () -> CrynocerousModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.POLARGEIST, () -> PolargeistModel.createBodyLayer());
    event.registerLayerDefinition(SkiesRenderRefs.STONELET, () -> StoneletModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.WHISTLESHELL_CRAB, () -> WhistleshellCrabModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.SHRUMPTY, () -> ShrumptyModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.DIOPHYDE_PROWLER, () -> DiophydeProwlerModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.SECLAM, () -> SeclamModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(SkiesRenderRefs.FIREFLY, () -> FireflyModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.COSMIC_FOX, () -> CosmicFoxModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.CRYSTAL_CAMEL, () -> CrystalCamelModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.SHADE_MONITOR,
        () -> ShadeMonitorModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.SLIV, () -> SlivModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.CROGRE, () -> CrogreModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.CROGRE_SADDLE,
        () -> CrogreModel.createBodyLayer(new CubeDeformation(0.3F)));
    event.registerLayerDefinition(
        SkiesRenderRefs.CHARSCALE_MOKI, () -> CharscaleMokiModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.HORIZOFIN_TUNID, () -> HorizofinTunidModel.createBodyLayer());
    event.registerLayerDefinition(SkiesRenderRefs.NYCTOFLY, () -> NyctoflyModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.VENOM_SPIDER, () -> VenomSpiderModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.EMBERBACK, () -> EmberbackModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.INFESTED_SWARMER,
        () -> InfestedSwarmerModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.INFESTED_SWARMER_GLOW,
        () -> InfestedSwarmerModel.createBodyLayer(new CubeDeformation(0.005F)));
    event.registerLayerDefinition(
        SkiesRenderRefs.SUMMONER, () -> IllagerBossModel.createBodyLayer(false));
    event.registerLayerDefinition(
        SkiesRenderRefs.ARTIFICIAL_GOLEM,
        () -> ArtificialGolemModel.createBodyLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(
        SkiesRenderRefs.ALCHEMIST, () -> IllagerBossModel.createBodyLayer(true));
    event.registerLayerDefinition(
        SkiesRenderRefs.ALCHEMY_SCROLL, () -> ScrollModel.createScrollLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.STARLIT_CRUSHER, () -> StarlitCrusherModel.createBodyLayer());
    event.registerLayerDefinition(SkiesRenderRefs.ENT_ROOT, () -> EntRootModel.createRootLayer());
    event.registerLayerDefinition(SkiesRenderRefs.ENT_WALL, () -> EntWallModel.createWallLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.ENT_LEAF, () -> EntLeafModel.createLeafLayer(CubeDeformation.NONE));
    event.registerLayerDefinition(SkiesRenderRefs.SPEWTER, () -> SpewterModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.ARACHNARCH, () -> ArachnarchModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.NESTED_SPIDER, () -> VenomSpiderModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.GATEKEEPER, () -> GatekeeperModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.BABY_NYCTOFLY_SUPPORTER_PET, () -> PetNyctoflyModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.PEBBLET_SUPPORTER_PET, () -> PetStoneletModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.BABY_ARTIFICIAL_GOLEM_SUPPORTER_PET,
        () -> PetArtificialGolemModel.createBodyLayer());
    event.registerLayerDefinition(
        SkiesRenderRefs.SPEAR, () -> SpearModel.createSpearLayer(CubeDeformation.NONE, false));
    event.registerLayerDefinition(
        SkiesRenderRefs.SOULBOUND_SPEAR,
        () -> SpearModel.createSpearLayer(CubeDeformation.NONE, true));
  }

  @SubscribeEvent
  public static void initRenders(RegisterRenderers event) {
    event.registerEntityRenderer(SkiesEntityTypes.AZULFO, AzulfoRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.STARDUST_RAM, StardustRamRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.REINDEER, ReindeerRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.JELLY_DRIFTER, JellyDrifterRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SNOW_OWL, SnowOwlRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.FROST_SPIRIT, SpiritRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.GRITTLE_FLATFISH, GrittleFlatfishRenderer::new);
    event.registerEntityRenderer(
        SkiesEntityTypes.MUNICIPAL_MONKFISH, MunicipalMonkfishRenderer::new);
    event.registerEntityRenderer(
        SkiesEntityTypes.ARMORED_FROST_SPIRIT, ArmoredFrostSpiritRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.CRYNOCEROUS, CrynocerousRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.POLARGEIST, PolargeistRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.STONELET, StoneletRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.WHISTLESHELL_CRAB, WhistleshellCrabRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SHRUMPTY, ShrumptyRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.DIOPHYDE_PROWLER, DiophydeProwlerRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SECLAM, SeclamRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.FIREFLY, FireflyRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.COSMIC_FOX, CosmicFoxRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.CRYSTAL_CAMEL, CrystalCamelRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SHADE_MONITOR, ShadeMonitorRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SLIV, SlivRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.CROGRE, CrogreRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.CHARSCALE_MOKI, CharscaleMokiRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.HORIZOFIN_TUNID, HorizofinTunidRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.NYCTOFLY, NyctoflyRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.VENOM_SPIDER, VenomSpiderRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.VENOM_SPIT, VenomSpitRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.EMBERBACK, EmberbackRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.INFESTED_SWARMER, InfestedSwarmerRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.GATEKEEPER, GatekeeperRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SUMMONER, SummonerRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.ARTIFICIAL_GOLEM, ArtificialGolemRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.STRANGE_LIGHTNING, StrangeLightningRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.FLUCTUANT_SPHERE, NoopRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.ALCHEMIST, AlchemistRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.DECAYING_SPIKE, DecayingSpikeRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.STARLIT_CRUSHER, StarlitCrusherRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.ENT_ROOT, EntRootRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.ENT_WALL, EntWallRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.ENT_LEAF, EntLeafRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SPEWTER, SpewterRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SEED_BOMB, SeedBombRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.ARACHNARCH, ArachnarchRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.VENOM_BOMB, VenomBombRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.NESTED_SPIDER, NestedSpiderRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SPEAR, SpearRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.SUPPORTER_PET, SupporterPetRenderer::new);
    event.registerEntityRenderer(SkiesEntityTypes.BOSS_ITEM, BossItemRenderer::new);
    event.registerBlockEntityRenderer(
        SkiesBlockEntityTypes.BLUEBRIGHT_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.STARLIT_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(
        SkiesBlockEntityTypes.FROSTBRIGHT_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.LUNAR_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.DUSK_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.MAPLE_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.COMET_CHEST, SkyChestRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.SKY_SIGN, SignRenderer::new);
    event.registerBlockEntityRenderer(
        SkiesBlockEntityTypes.SKY_HANGING_SIGN, HangingSignRenderer::new);
    event.registerBlockEntityRenderer(SkiesBlockEntityTypes.TROPHY, TrophyBlockEntityRenderer::new);
  }
}
