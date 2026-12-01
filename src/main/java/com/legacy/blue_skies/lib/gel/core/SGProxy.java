package com.legacy.blue_skies.lib.gel.core;

import com.legacy.blue_skies.lib.gel.core.block_entity.DataHandlerBlockEntity;
import com.legacy.blue_skies.lib.gel.core.block_entity.DynamicSpawnerBlockEntity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class SGProxy
{
	public void openDataHandlerScreen(DataHandlerBlockEntity dataHandler)
	{
	}

	public void openBuildingToolScreen(ItemStack stack, InteractionHand hand)
	{
	}

	public void setViewBounds(boolean shouldViewBounds)
	{
	}

	public boolean shouldViewBounds()
	{
		return false;
	}

	public void clearToolRenderCache()
	{
	}

	public void openDynamicSpawnerScreen(DynamicSpawnerBlockEntity spawner)
	{
	}
	

	public void clearRegistryKeyCache()
	{
	}
}
