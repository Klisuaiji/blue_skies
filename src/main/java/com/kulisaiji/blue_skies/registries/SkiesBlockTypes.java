package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.blocks.construction.AlchemyTableBlock;
import com.kulisaiji.blue_skies.blocks.construction.BagOfSpoilsBlock;
import com.kulisaiji.blue_skies.blocks.construction.FoodPrepTableBlock;
import com.kulisaiji.blue_skies.blocks.construction.HorizoniteForgeBlock;
import com.kulisaiji.blue_skies.blocks.construction.LitSlabBlock;
import com.kulisaiji.blue_skies.blocks.construction.LitStairsBlock;
import com.kulisaiji.blue_skies.blocks.construction.MoonstonePressurePlateBlock;
import com.kulisaiji.blue_skies.blocks.construction.SkyBanefulPotBlock;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Custom block codecs registered under {@code blue_skies:*}.
 */
public final class SkiesBlockTypes {
  private SkiesBlockTypes() {}

  public static void register(RegisterEvent event) {
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("alchemy_table"), () -> AlchemyTableBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("bag_of_spoils"), () -> BagOfSpoilsBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("food_prep_table"), () -> FoodPrepTableBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("horizonite_forge"), () -> HorizoniteForgeBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("lit_slab"), () -> LitSlabBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("lit_stairs"), () -> LitStairsBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("moonstone_pressure_plate"), () -> MoonstonePressurePlateBlock.CODEC);
    event.register(Registries.BLOCK_TYPE, BlueSkies.locate("baneful_flower_pot"), () -> SkyBanefulPotBlock.CODEC);
  }
}
