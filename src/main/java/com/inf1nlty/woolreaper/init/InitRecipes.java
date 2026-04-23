package com.inf1nlty.woolreaper.init;

import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;

public final class InitRecipes {

    public static void registerRecipes(RecipeRegistryEvent event) {
        registerWoolReaperRecipes(event);
        registerSelectStickRecipe(event);
    }

    private static void registerWoolReaperRecipes(RecipeRegistryEvent event) {
        for (int woodMeta = 0; woodMeta < 4; woodMeta++) {
            event.registerShapedRecipe(
                    new ItemStack(InitBlocks.WOOL_REAPER, 1, woodMeta),
                    true,
                    "PPP",
                    "PRP",
                    "PPP",
                    'P', new ItemStack(Block.planks, 1, woodMeta),
                    'R', new ItemStack(Item.redstone, 1, 0)
            );
        }
    }

    private static void registerSelectStickRecipe(RecipeRegistryEvent event) {
        event.registerShapedRecipe(
                new ItemStack(InitItems.SELECT_STICK, 1, 0),
                true,
                "G",
                "S",
                'G', new ItemStack(Item.silk, 1, 0),
                'S', new ItemStack(Item.stick, 1, 0)
        );
    }
}
