package com.inf1nlty.woolreaper.compat;

import com.inf1nlty.woolreaper.init.InitBlocks;
import com.inf1nlty.woolreaper.init.InitItems;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import shims.java.net.minecraft.text.Text;

import java.util.List;

public class WREmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registerInfos(registry);
    }

    private void registerInfos(EmiRegistry registry) {
        infoBlockMetaRange(registry, InitBlocks.WOOL_REAPER, 0, 3, "woolreaper.emi.info.wool_reaper");
        infoItem(registry, InitItems.SELECT_STICK, "woolreaper.emi.info.select_stick");
    }

    private void infoItem(EmiRegistry registry, Item item, String infoKey) {
        if (item == null) {
            return;
        }

        registry.addRecipe(new EmiInfoRecipe(
                List.of(EmiStack.of(item)),
                List.of(Text.translatable(infoKey)),
                null
        ));
    }

    private void infoBlockMetaRange(EmiRegistry registry, Block block, int minMeta, int maxMeta, String infoKey) {
        if (block == null) {
            return;
        }

        Item item = Item.itemsList[block.blockID];
        if (item == null) {
            return;
        }

        for (int meta = minMeta; meta <= maxMeta; meta++) {
            registry.addRecipe(new EmiInfoRecipe(
                    List.of(EmiStack.of(new ItemStack(item, 1, meta))),
                    List.of(Text.translatable(infoKey)),
                    null
            ));
        }
    }
}
