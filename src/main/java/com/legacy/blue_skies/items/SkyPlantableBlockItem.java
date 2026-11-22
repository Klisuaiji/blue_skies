package com.legacy.blue_skies.items;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.SpecialPlantable;
import com.legacy.blue_skies.compat.PlantType;

public class SkyPlantableBlockItem extends ItemNameBlockItem implements SpecialPlantable {
   public SkyPlantableBlockItem(Block plantBlockIn, Properties properties) {
      super(plantBlockIn, properties);
   }

   public BlockState getPlant(BlockGetter world, BlockPos pos) {
      return this.getBlock().defaultBlockState();
   }

   public PlantType getPlantType(BlockGetter world, BlockPos pos) {
      return PlantType.CROP;
   }

   @Override
   public boolean canPlacePlantAtPosition(ItemStack stack, LevelReader level, BlockPos pos, @Nullable Direction direction) {
      return this.getBlock().defaultBlockState().canSurvive(level, pos);
   }

   @Override
   public void spawnPlantAtPosition(ItemStack stack, LevelAccessor level, BlockPos pos, @Nullable Direction direction) {
      level.setBlock(pos, this.getBlock().defaultBlockState(), 3);
   }
}
