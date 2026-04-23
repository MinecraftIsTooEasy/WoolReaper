package com.inf1nlty.woolreaper;

import com.google.common.eventbus.Subscribe;
import com.inf1nlty.woolreaper.init.InitBlocks;
import com.inf1nlty.woolreaper.init.InitItems;
import com.inf1nlty.woolreaper.init.InitRecipes;
import com.inf1nlty.woolreaper.init.InitTileEntities;
import net.xiaoyu233.fml.reload.event.BlockRegistryEvent;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import net.xiaoyu233.fml.reload.event.TileEntityRegisterEvent;

public class WREventListener {

	@Subscribe
	public void onItemRegister(ItemRegistryEvent event) {
		InitItems.registerItems(event);
	}

	@Subscribe
	public void onBlockRegister(BlockRegistryEvent event) {
		InitBlocks.registerBlocks(event);
	}

	@Subscribe
	public void onTileEntityRegister(TileEntityRegisterEvent event) {
		InitTileEntities.registerTileEntities(event);
	}

	@Subscribe
	public void onRecipeRegister(RecipeRegistryEvent event) {
		InitRecipes.registerRecipes(event);
	}

}
