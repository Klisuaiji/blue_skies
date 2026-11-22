package com.legacy.blue_skies.blocks.portal;

import com.legacy.blue_skies.registries.SkiesBlocks;
import com.legacy.blue_skies.registries.SkiesDimensions;
import com.legacy.blue_skies.registries.SkiesPoiTypes;
import com.legacy.structure_gel.api.block.GelPortalBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

public class EverbrightPortalBlock extends SkyPortalBlock {
   public static final MapCodec<EverbrightPortalBlock> CODEC = simpleCodec(EverbrightPortalBlock::new);

   public EverbrightPortalBlock(Properties props) {
      super(props);
   }

   @Override
   boolean isEverbright() {
      return true;
   }

   public MapCodec<? extends GelPortalBlock> codec() {
      return CODEC;
   }

   @Override
   public ResourceKey<Level> getDestination() {
      return SkiesDimensions.everbrightKey();
   }

   @Override
   public ResourceKey<Level> getSource() {
      return Level.OVERWORLD;
   }

   @Override
   public ResourceKey<PoiType> getPortalPoi() {
      return SkiesPoiTypes.EVERBRIGHT_PORTAL.getKey();
   }

   @Override
   public BlockState getFrameBlock() {
      return SkiesBlocks.turquoise_stonebrick.defaultBlockState();
   }

   @Override
   public BlockState getIgnitionBlock() {
      return Blocks.FIRE.defaultBlockState();
   }
}
