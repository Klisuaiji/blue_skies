package com.kulisaiji.blue_skies.mixin.gel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kulisaiji.blue_skies.lib.gel.core.block.DataHandlerBlock;
import com.kulisaiji.blue_skies.lib.gel.core.registry.SGRegistry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = Block.class, remap = false)
public class BlockMixin
{
	@Inject(at = @At("HEAD"), method = "isExceptionForConnection", cancellable = true)
	private static void isExceptionForConnectionHook(BlockState state, CallbackInfoReturnable<Boolean> callback)
	{
		if (state.is(SGRegistry.Blocks.DATA_HANDLER.get()) && !state.getValue(DataHandlerBlock.CONNECT_TO_BLOCKS))
			callback.setReturnValue(true);
	}
}
