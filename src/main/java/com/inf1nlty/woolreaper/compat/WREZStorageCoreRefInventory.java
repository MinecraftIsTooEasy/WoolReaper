package com.inf1nlty.woolreaper.compat;

import com.zerofall.ezstorage.tileentity.TileEntityStorageCore;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;

public final class WREZStorageCoreRefInventory implements IInventory {

    final TileEntityStorageCore core;

    public WREZStorageCoreRefInventory(TileEntityStorageCore core) {
        this.core = core;
    }

    @Override
    public int getSizeInventory() {
        return 0;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        return null;
    }

    @Override
    public ItemStack decrStackSize(int i, int i1) {
        return null;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int i) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack itemStack) {
    }

    @Override
    public String getCustomNameOrUnlocalized() {
        return "container.ezstorage_core_ref";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return Integer.MAX_VALUE;
    }

    @Override
    public void onInventoryChanged() {
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        return true;
    }

    @Override
    public void openChest() {
    }

    @Override
    public void closeChest() {
    }

    @Override
    public boolean isItemValidForSlot(int i, ItemStack itemStack) {
        return false;
    }

    @Override
    public void destroyInventory() {
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this.core);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof WREZStorageCoreRefInventory other && other.core == this.core;
    }
}
