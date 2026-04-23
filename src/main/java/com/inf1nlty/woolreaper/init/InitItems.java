package com.inf1nlty.woolreaper.init;

import com.inf1nlty.woolreaper.WoolReaperMod;
import com.inf1nlty.woolreaper.creativetab.WoolReaperTab;
import com.inf1nlty.woolreaper.item.ItemSelectStick;
import net.minecraft.Item;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public final class InitItems {

    public static Item SELECT_STICK;

    public static void registerItems(ItemRegistryEvent event) {
        SELECT_STICK = new ItemSelectStick(IdUtil.getNextItemID())
                .setUnlocalizedName("wrSelectStick")
                .setCreativeTab(WoolReaperTab.TAB)
                .setMaxStackSize(1);

        event.register(
                WoolReaperMod.MOD_NAME,
                WoolReaperMod.MOD_ID + ":select_stick",
                "select_stick",
                SELECT_STICK
        );
    }
}
