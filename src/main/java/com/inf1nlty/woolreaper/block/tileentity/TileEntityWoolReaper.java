package com.inf1nlty.woolreaper.block.tileentity;

import com.inf1nlty.woolreaper.compat.WREZStorageCompat;
import com.inf1nlty.woolreaper.util.SelectionManager;
import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EntitySheep;
import net.minecraft.IInventory;
import net.minecraft.ItemDamageResult;
import net.minecraft.ItemShears;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.TileEntity;
import net.minecraft.TileEntityHopper;
import net.minecraft.World;
import net.xiaoyu233.fml.FishModLoader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TileEntityWoolReaper extends TileEntity implements IInventory {
    private static final boolean HAS_EZ_STORAGE = FishModLoader.hasMod("ezstorage");
    private static final int SLOT_COUNT = 9;
    private static final int SHEAR_COST = 50;
    private static final int WORK_INTERVAL_TICKS = 20;

    private static final String TAG_ITEMS = "Items";
    private static final String TAG_SLOT = "Slot";
    private static final String TAG_HAS_AREA = "HasArea";
    private static final String TAG_MIN_X = "MinX";
    private static final String TAG_MIN_Y = "MinY";
    private static final String TAG_MIN_Z = "MinZ";
    private static final String TAG_MAX_X = "MaxX";
    private static final String TAG_MAX_Y = "MaxY";
    private static final String TAG_MAX_Z = "MaxZ";
    private static final String TAG_DIMENSION = "Dimension";

    private static final int[][] ADJACENT_OFFSETS = {
            {-1, 0, 0},
            {1, 0, 0},
            {0, -1, 0},
            {0, 1, 0},
            {0, 0, -1},
            {0, 0, 1}
    };

    private final ItemStack[] inventory = new ItemStack[SLOT_COUNT];

    private boolean hasArea;
    private int areaMinX;
    private int areaMinY;
    private int areaMinZ;
    private int areaMaxX;
    private int areaMaxY;
    private int areaMaxZ;
    private int areaDimension;
    private int tickCounter;

    @Override
    public int getSizeInventory() {
        return SLOT_COUNT;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return isValidSlot(slot) ? this.inventory[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (!isValidSlot(slot) || amount <= 0) {
            return null;
        }

        ItemStack stack = this.inventory[slot];
        if (stack == null) {
            return null;
        }

        if (stack.stackSize <= amount) {
            this.inventory[slot] = null;
            this.onInventoryChanged();
            return stack;
        }

        ItemStack split = stack.splitStack(amount);
        if (stack.stackSize <= 0) {
            this.inventory[slot] = null;
        }

        this.onInventoryChanged();
        return split;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (!isValidSlot(slot)) {
            return null;
        }

        ItemStack stack = this.inventory[slot];
        this.inventory[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (!isValidSlot(slot)) {
            return;
        }

        this.inventory[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
        }

        this.onInventoryChanged();
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public String getUnlocalizedInvName() {
        return "container.wool_reaper";
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj != null
                && this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openChest() {
    }

    @Override
    public void closeChest() {
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return isValidSlot(slot)
                && isShearsItem(stack)
                && stack.stackSize > 0;
    }

    @Override
    public void destroyInventory() {
        Arrays.fill(this.inventory, null);
    }

    @Override
    public void onInventoryChanged() {
        super.onInventoryChanged();

        if (this.worldObj != null) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void updateEntity() {
        super.updateEntity();

        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }

        this.tickCounter++;
        if (this.tickCounter < WORK_INTERVAL_TICKS) {
            return;
        }

        this.tickCounter = 0;
        this.tryRunWorkCycle();
    }

    public void bindArea(SelectionManager.SelectionBox selection) {
        if (selection == null) {
            return;
        }

        this.hasArea = true;
        this.areaMinX = selection.minX();
        this.areaMinY = 0;
        this.areaMinZ = selection.minZ();
        this.areaMaxX = selection.maxX();
        this.areaMaxY = this.resolveScanMaxY();
        this.areaMaxZ = selection.maxZ();
        this.areaDimension = selection.dimension();

        this.onInventoryChanged();
    }

    public boolean hasBoundArea() {
        return this.hasArea;
    }

    public int getAreaMinX() {
        return this.areaMinX;
    }

    public int getAreaMinZ() {
        return this.areaMinZ;
    }

    public int getAreaMaxX() {
        return this.areaMaxX;
    }

    public int getAreaMaxZ() {
        return this.areaMaxZ;
    }

    public void dropContents(World world, int x, int y, int z) {
        for (int i = 0; i < this.inventory.length; i++) {
            ItemStack stack = this.inventory[i];
            if (stack == null || stack.stackSize <= 0) {
                continue;
            }

            EntityItem itemEntity = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack.copy());
            world.spawnEntityInWorld(itemEntity);
            this.inventory[i] = null;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);

        Arrays.fill(this.inventory, null);

        NBTTagList list = nbt.getTagList(TAG_ITEMS);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound itemNbt = (NBTTagCompound) list.tagAt(i);
            int slot = itemNbt.getByte(TAG_SLOT) & 255;
            if (!isValidSlot(slot)) {
                continue;
            }

            ItemStack stack = ItemStack.loadItemStackFromNBT(itemNbt);
            if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
                continue;
            }

            this.inventory[slot] = stack;
        }

        this.hasArea = nbt.getBoolean(TAG_HAS_AREA);
        this.areaMinX = nbt.getInteger(TAG_MIN_X);
        this.areaMinY = 0;
        this.areaMinZ = nbt.getInteger(TAG_MIN_Z);
        this.areaMaxX = nbt.getInteger(TAG_MAX_X);
        this.areaMaxY = nbt.hasKey(TAG_MAX_Y) ? nbt.getInteger(TAG_MAX_Y) : this.resolveScanMaxY();
        this.areaMaxZ = nbt.getInteger(TAG_MAX_Z);
        this.areaDimension = nbt.getInteger(TAG_DIMENSION);

        if (this.hasArea) {
            this.areaMinY = 0;
            this.areaMaxY = this.resolveScanMaxY();
        }

        this.tickCounter = 0;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);

        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < this.inventory.length; slot++) {
            ItemStack stack = this.inventory[slot];
            if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
                continue;
            }

            NBTTagCompound itemNbt = new NBTTagCompound();
            itemNbt.setByte(TAG_SLOT, (byte) slot);
            stack.writeToNBT(itemNbt);
            list.appendTag(itemNbt);
        }

        nbt.setTag(TAG_ITEMS, list);
        nbt.setBoolean(TAG_HAS_AREA, this.hasArea);
        nbt.setInteger(TAG_MIN_X, this.areaMinX);
        nbt.setInteger(TAG_MIN_Y, this.areaMinY);
        nbt.setInteger(TAG_MIN_Z, this.areaMinZ);
        nbt.setInteger(TAG_MAX_X, this.areaMaxX);
        nbt.setInteger(TAG_MAX_Y, this.areaMaxY);
        nbt.setInteger(TAG_MAX_Z, this.areaMaxZ);
        nbt.setInteger(TAG_DIMENSION, this.areaDimension);
    }

    private void tryRunWorkCycle() {
        if (!this.hasArea || this.areaDimension != this.worldObj.getDimensionId()) {
            return;
        }

        int shearsSlot = this.findUsableShearsSlot();
        if (shearsSlot < 0) {
            return;
        }

        List<IInventory> outputs = this.findAdjacentInventories();
        if (outputs.isEmpty()) {
            return;
        }

        AxisAlignedBB areaBox = this.createScanAreaBox();

        @SuppressWarnings("unchecked")
        List<EntitySheep> sheepList = (List<EntitySheep>) this.worldObj.getEntitiesWithinAABB(EntitySheep.class, areaBox);
        for (EntitySheep sheep : sheepList) {
            if (sheep.getSheared() || sheep.isChild()) {
                continue;
            }

            int woolColor = sheep.getFleeceColor();
            int dropCount = 1 + this.worldObj.rand.nextInt(3);
            IInventory output = this.findOutputWithCapacity(outputs, woolColor, dropCount);
            if (output == null) {
                continue;
            }

            sheep.setSheared(true);
            if (!this.insertWool(output, woolColor, dropCount)) {
                sheep.setSheared(false);
                continue;
            }

            sheep.playSound("mob.sheep.shear", 1.0F, 1.0F);
            this.damageShearsInSlot(shearsSlot);
            return;
        }
    }

    private int findUsableShearsSlot() {
        for (int slot = 0; slot < this.inventory.length; slot++) {
            ItemStack stack = this.inventory[slot];
            if (!isShearsItem(stack) || stack.stackSize <= 0) {
                continue;
            }

            if (stack.getRemainingDurability() > SHEAR_COST) {
                return slot;
            }
        }

        return -1;
    }

    private void damageShearsInSlot(int slot) {
        if (!isValidSlot(slot)) {
            return;
        }

        ItemStack stack = this.inventory[slot];
        if (stack == null) {
            return;
        }

        ItemDamageResult result = stack.tryDamageItem(this.worldObj, SHEAR_COST, false);
        if (result != null && result.itemWasDestroyed()) {
            this.inventory[slot] = null;
        }

        this.onInventoryChanged();
    }

    private List<IInventory> findAdjacentInventories() {
        ArrayList<IInventory> inventories = new ArrayList<>();

        for (int[] offset : ADJACENT_OFFSETS) {
            int x = this.xCoord + offset[0];
            int y = this.yCoord + offset[1];
            int z = this.zCoord + offset[2];
            IInventory inventory = TileEntityHopper.getInventoryAtLocation(this.worldObj, x + 0.5D, y + 0.5D, z + 0.5D);
            if (inventory == null && HAS_EZ_STORAGE) {
                inventory = WREZStorageCompat.getSpecialInventoryAt(this.worldObj, x, y, z);
            }

            if (inventory == null || inventory == this || inventories.contains(inventory)) {
                continue;
            }

            inventories.add(inventory);
        }

        return inventories;
    }

    private IInventory findOutputWithCapacity(List<IInventory> outputs, int woolColor, int requiredCount) {
        ItemStack woolTemplate = new ItemStack(Block.cloth.blockID, 1, woolColor);
        for (IInventory inventory : outputs) {
            if (this.getInsertCapacity(inventory, woolTemplate) >= requiredCount) {
                return inventory;
            }
        }

        return null;
    }

    private int getInsertCapacity(IInventory inventory, ItemStack stack) {
        if (HAS_EZ_STORAGE && WREZStorageCompat.isProxyInventory(inventory)) {
            return WREZStorageCompat.getInsertCapacity(inventory, stack);
        }

        int capacity = 0;

        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            if (!inventory.isItemValidForSlot(slot, stack)) {
                continue;
            }

            ItemStack existing = inventory.getStackInSlot(slot);
            int slotLimit = Math.min(inventory.getInventoryStackLimit(), stack.getMaxStackSize());

            if (existing == null) {
                capacity += slotLimit;
                continue;
            }

            if (!isSameStack(existing, stack)) {
                continue;
            }

            int existingLimit = Math.min(slotLimit, existing.getMaxStackSize());
            if (existing.stackSize < existingLimit) {
                capacity += existingLimit - existing.stackSize;
            }
        }

        return capacity;
    }

    private boolean insertWool(IInventory inventory, int woolColor, int amount) {
        if (HAS_EZ_STORAGE && WREZStorageCompat.isProxyInventory(inventory)) {
            return WREZStorageCompat.insertStack(inventory, new ItemStack(Block.cloth.blockID, amount, woolColor));
        }

        for (int i = 0; i < amount; i++) {
            ItemStack wool = new ItemStack(Block.cloth.blockID, 1, woolColor);
            ItemStack remaining = TileEntityHopper.insertStack(inventory, wool, -1);
            if (remaining != null) {
                return false;
            }
        }

        return true;
    }

    private static boolean isSameStack(ItemStack a, ItemStack b) {
        return a.itemID == b.itemID
                && a.getItemSubtype() == b.getItemSubtype()
                && ItemStack.areItemStackTagsEqual(a, b);
    }

    private AxisAlignedBB createScanAreaBox() {
        int maxYExclusive = this.worldObj != null ? this.worldObj.getActualHeight() : 256;
        return AxisAlignedBB.getAABBPool().getAABB(
                this.areaMinX,
                0.0D,
                this.areaMinZ,
                this.areaMaxX + 1.0D,
                maxYExclusive,
                this.areaMaxZ + 1.0D
        );
    }

    private int resolveScanMaxY() {
        if (this.worldObj == null) {
            return 255;
        }

        return Math.max(0, this.worldObj.getActualHeight() - 1);
    }

    private static boolean isShearsItem(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemShears;
    }

    private static boolean isValidSlot(int slot) {
        return slot >= 0 && slot < SLOT_COUNT;
    }
}
