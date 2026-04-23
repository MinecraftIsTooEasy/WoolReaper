package com.inf1nlty.woolreaper.init;

import com.inf1nlty.woolreaper.WoolReaperMod;
import com.inf1nlty.woolreaper.block.BlockWoolReaper;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.xiaoyu233.fml.reload.event.BlockRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public final class InitBlocks {

    public static Block WOOL_REAPER;

    public static void registerBlocks(BlockRegistryEvent event) {
        WOOL_REAPER = new BlockWoolReaper(IdUtil.getNextBlockID());
        Item.itemsList[WOOL_REAPER.blockID] = new ItemBlock(WOOL_REAPER).setMaxStackSize(1);

        event.registerBlock(
                WoolReaperMod.MOD_NAME,
                WoolReaperMod.MOD_ID + ":wool_reaper",
                "wool_reaper",
                WOOL_REAPER
        );
    }
}
