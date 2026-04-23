package com.inf1nlty.woolreaper.creativetab;

import com.inf1nlty.woolreaper.WoolReaperMod;
import com.inf1nlty.woolreaper.init.InitBlocks;
import huix.glacier.api.extension.creativetab.GlacierCreativeTabs;

public class WoolReaperTab extends GlacierCreativeTabs {

    public static final WoolReaperTab TAB = new WoolReaperTab();

    public WoolReaperTab() {
        super(WoolReaperMod.MOD_NAME);
    }

    public int getTabIconItemIndex() {
        return InitBlocks.WOOL_REAPER.blockID;
    }
}
