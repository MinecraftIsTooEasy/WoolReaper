package com.inf1nlty.woolreaper.compat;

import com.zerofall.ezstorage.block.BlockInputPort;
import com.zerofall.ezstorage.block.StorageMultiblock;
import com.zerofall.ezstorage.tileentity.TileEntityInventoryProxy;
import com.zerofall.ezstorage.tileentity.TileEntityStorageCore;
import com.zerofall.ezstorage.util.BlockRef;
import com.zerofall.ezstorage.util.EZInventory;
import net.minecraft.Block;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class WREZStorageCompat {

    public static boolean isProxyInventory(IInventory inventory) {
        return inventory instanceof TileEntityInventoryProxy || inventory instanceof WREZStorageCoreRefInventory;
    }

    public static int getInsertCapacity(IInventory inventory, ItemStack stack) {
        if (!isProxyInventory(inventory) || stack == null || stack.stackSize <= 0) {
            return 0;
        }

        EZInventory ezInventory = resolveInventory(inventory);
        if (ezInventory == null) {
            return 0;
        }

        long remaining = Math.max(0L, ezInventory.maxItems - ezInventory.getTotalCount());
        if (remaining == 0L) {
            return 0;
        }

        return (int) Math.min(Integer.MAX_VALUE, remaining);
    }

    public static boolean insertStack(IInventory inventory, ItemStack stack) {
        if (!isProxyInventory(inventory) || stack == null || stack.stackSize <= 0) {
            return false;
        }

        EZInventory ezInventory = resolveInventory(inventory);
        if (ezInventory == null) {
            return false;
        }

        ItemStack remaining = ezInventory.input(stack.copy());
        if (remaining != null && remaining.stackSize > 0) {
            return false;
        }

        TileEntityStorageCore core = resolveCore(inventory);
        if (core != null) {
            core.updateTileEntity();
        }

        return true;
    }

    public static IInventory getSpecialInventoryAt(World world, int x, int y, int z) {
        if (world == null) {
            return null;
        }

        Block block = world.getBlock(x, y, z);
        if (!(block instanceof BlockInputPort)) {
            return null;
        }

        TileEntityStorageCore connectedCore = findConnectedCore(world, block, x, y, z);
        if (connectedCore != null) {
            return new WREZStorageCoreRefInventory(connectedCore);
        }

        TileEntity tileEntity = world.getBlockTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityStorageCore core) {
            return new WREZStorageCoreRefInventory(core);
        }

        return null;
    }

    private static EZInventory resolveInventory(IInventory inventory) {
        if (inventory instanceof TileEntityInventoryProxy proxy) {
            EZInventory ezInventory = proxy.getInventory();
            if (ezInventory != null) {
                return ezInventory;
            }

            if (proxy.core != null) {
                proxy.core.scanMultiblock(null, false);
                ezInventory = proxy.getInventory();
                if (ezInventory != null) {
                    return ezInventory;
                }
            }

            World world = proxy.getWorldObj();
            if (world != null) {
                for (Object object : world.loadedTileEntityList) {
                    if (object instanceof TileEntityStorageCore core) {
                        core.scanMultiblock(null, false);
                    }
                }
            }

            return proxy.getInventory();
        }

        if (inventory instanceof WREZStorageCoreRefInventory coreRef) {
            TileEntityStorageCore core = coreRef.core;
            if (core == null) {
                return null;
            }

            EZInventory ezInventory = core.getInventory();
            if (ezInventory != null) {
                return ezInventory;
            }

            core.scanMultiblock(null, false);
            return core.getInventory();
        }

        return null;
    }

    private static TileEntityStorageCore resolveCore(IInventory inventory) {
        if (inventory instanceof TileEntityInventoryProxy proxy) {
            return proxy.core;
        }
        if (inventory instanceof WREZStorageCoreRefInventory coreRef) {
            return coreRef.core;
        }
        return null;
    }

    private static TileEntityStorageCore findConnectedCore(World world, Block block, int x, int y, int z) {
        if (!(block instanceof StorageMultiblock multiblock)) {
            return null;
        }

        return multiblock.findCore(new BlockRef(block, x, y, z), world, null);
    }
}
