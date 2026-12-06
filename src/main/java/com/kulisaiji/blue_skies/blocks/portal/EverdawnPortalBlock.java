package com.kulisaiji.blue_skies.blocks.portal;

import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesDimensions;
import com.kulisaiji.blue_skies.registries.SkiesPoiTypes;
import com.kulisaiji.blue_skies.lib.gel.api.block.GelPortalBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

/** Everdawn Portal block. */
public class EverdawnPortalBlock extends SkyPortalBlock {
  public static final MapCodec<EverdawnPortalBlock> CODEC = simpleCodec(EverdawnPortalBlock::new);

  public EverdawnPortalBlock(Properties props) {
    super(props);
  }

  @Override
  boolean isEverbright() {
    return false;
  }

  public MapCodec<? extends GelPortalBlock> codec() {
    return CODEC;
  }

  @Override
  public ResourceKey<Level> getDestination() {
    return SkiesDimensions.everdawnKey();
  }

  @Override
  public ResourceKey<Level> getSource() {
    return Level.OVERWORLD;
  }

  @Override
  public ResourceKey<PoiType> getPortalPoi() {
    return SkiesPoiTypes.EVERDAWN_PORTAL.getKey();
  }

  @Override
  public BlockState getFrameBlock() {
    return SkiesBlocks.lunar_stonebrick.defaultBlockState();
  }

  @Override
  public BlockState getIgnitionBlock() {
    return Blocks.FIRE.defaultBlockState();
  }
}
