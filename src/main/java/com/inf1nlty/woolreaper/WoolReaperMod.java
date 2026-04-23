package com.inf1nlty.woolreaper;

import com.inf1nlty.woolreaper.compat.WRWailaPlugin;
import mcp.mobius.waila.api.impl.ModuleRegistrar;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.FishModLoader;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class WoolReaperMod implements ModInitializer {

    public static final String MOD_ID = "woolreaper";
    public static final String MOD_NAME = "Wool Reaper";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        MITEEvents.MITE_EVENT_BUS.register(new WREventListener());

        if (FishModLoader.hasMod("waila")) {
            WRWailaPlugin.register(ModuleRegistrar.instance());
        }
    }
}
