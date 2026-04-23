package com.inf1nlty.woolreaper.compat;

import com.inf1nlty.woolreaper.block.BlockWoolReaper;
import com.inf1nlty.woolreaper.block.tileentity.TileEntityWoolReaper;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.ServerPlayer;
import net.minecraft.StatCollector;
import net.minecraft.TileEntity;
import net.minecraft.World;

import java.util.List;

public class WRWailaPlugin implements IWailaDataProvider {

    private static final String NBT_HAS_AREA = "WRHasArea";
    private static final String NBT_MIN_X = "WRMinX";
    private static final String NBT_MIN_Z = "WRMinZ";
    private static final String NBT_MAX_X = "WRMaxX";
    private static final String NBT_MAX_Z = "WRMaxZ";

    private static final WRWailaPlugin INSTANCE = new WRWailaPlugin();

    public static void register(IWailaRegistrar registrar) {
        registrar.registerBodyProvider(INSTANCE, BlockWoolReaper.class);
        registrar.registerNBTProvider(INSTANCE, TileEntityWoolReaper.class);
    }

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return currenttip;
    }

    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        NBTTagCompound tag = accessor.getNBTData();
        if (tag != null && tag.getBoolean(NBT_HAS_AREA)) {
            appendAreaTooltip(
                    currenttip,
                    tag.getInteger(NBT_MIN_X),
                    tag.getInteger(NBT_MIN_Z),
                    tag.getInteger(NBT_MAX_X),
                    tag.getInteger(NBT_MAX_Z)
            );
            return currenttip;
        }

        TileEntity tileEntity = accessor.getTileEntity();
        if (tileEntity instanceof TileEntityWoolReaper woolReaper && woolReaper.hasBoundArea()) {
            appendAreaTooltip(
                    currenttip,
                    woolReaper.getAreaMinX(),
                    woolReaper.getAreaMinZ(),
                    woolReaper.getAreaMaxX(),
                    woolReaper.getAreaMaxZ()
            );
            return currenttip;
        }

        currenttip.add(StatCollector.translateToLocal("hud.msg.woolreaper.waila.unbound"));
        return currenttip;
    }

    @Override
    public List<String> getWailaTail(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return currenttip;
    }

    @Override
    public NBTTagCompound getNBTData(ServerPlayer player, TileEntity te, NBTTagCompound tag, World world, int x, int y, int z) {
        if (!(te instanceof TileEntityWoolReaper woolReaper) || !woolReaper.hasBoundArea()) {
            return tag;
        }

        tag.setBoolean(NBT_HAS_AREA, true);
        tag.setInteger(NBT_MIN_X, woolReaper.getAreaMinX());
        tag.setInteger(NBT_MIN_Z, woolReaper.getAreaMinZ());
        tag.setInteger(NBT_MAX_X, woolReaper.getAreaMaxX());
        tag.setInteger(NBT_MAX_Z, woolReaper.getAreaMaxZ());
        return tag;
    }

    private static void appendAreaTooltip(List<String> tooltip, int minX, int minZ, int maxX, int maxZ) {
        tooltip.add(StatCollector.translateToLocalFormatted("hud.msg.woolreaper.waila.bound", minX, minZ, maxX, maxZ));
    }
}
