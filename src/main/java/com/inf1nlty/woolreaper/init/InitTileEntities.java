package com.inf1nlty.woolreaper.init;

import com.inf1nlty.woolreaper.block.tileentity.TileEntityWoolReaper;
import net.xiaoyu233.fml.reload.event.TileEntityRegisterEvent;

public final class InitTileEntities {

    public static void registerTileEntities(TileEntityRegisterEvent event) {
        event.register(TileEntityWoolReaper.class, "WoolReaper");
    }
}
