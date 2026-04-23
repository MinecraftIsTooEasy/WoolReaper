package com.inf1nlty.woolreaper.block;

import com.inf1nlty.woolreaper.WoolReaperMod;
import com.inf1nlty.woolreaper.block.tileentity.TileEntityWoolReaper;
import com.inf1nlty.woolreaper.creativetab.WoolReaperTab;
import com.inf1nlty.woolreaper.item.ItemSelectStick;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.IBlockAccess;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

import java.util.List;

public class BlockWoolReaper extends BlockContainer {

    private static final int WOOD_VARIANT_COUNT = 4;
    private static final String[] WOOD_KEYS = {"oak", "spruce", "birch", "jungle"};

    private final Icon[] woodIcons = new Icon[WOOD_VARIANT_COUNT];

    public BlockWoolReaper(int id) {
        super(id, Material.wood, new BlockConstants());
        this.setHardness(2.0F);
        this.setStepSound(soundWoodFootstep);
        this.setUnlocalizedName("woolReaper");
        this.setCreativeTab(WoolReaperTab.TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityWoolReaper();
    }

    @Override
    public void registerIcons(IconRegister iconRegister) {
        for (int i = 0; i < WOOD_VARIANT_COUNT; i++) {
            this.woodIcons[i] = iconRegister.registerIcon(WoolReaperMod.MOD_ID + ":" + WOOD_KEYS[i] + "_reaper");
        }

        this.blockIcon = this.woodIcons[0];
    }

    @Override
    public Icon getIcon(int side, int metadata) {
        return this.woodIcons[normalizeWoodMetadata(metadata)];
    }

    @Override
    public Icon getBlockTexture(IBlockAccess blockAccess, int x, int y, int z, int side) {
        return this.getIcon(side, blockAccess.getBlockMetadata(x, y, z));
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < WOOD_VARIANT_COUNT;
    }

    @Override
    public int getBlockSubtypeUnchecked(int metadata) {
        return normalizeWoodMetadata(metadata);
    }

    @Override
    public int getItemSubtype(int metadata) {
        return normalizeWoodMetadata(metadata);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void getItemStacks(int id, CreativeTabs creativeTabs, List list) {
        for (int woodMeta = 0; woodMeta < WOOD_VARIANT_COUNT; woodMeta++) {
            list.add(new ItemStack(id, 1, woodMeta));
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack heldStack = player.getHeldItemStack();
        if (heldStack != null && heldStack.getItem() instanceof ItemSelectStick) {
            return false;
        }

        if (!player.onServer()) {
            return true;
        }

        TileEntity tileEntity = world.getBlockTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityWoolReaper woolReaper) {
            player.displayGUIChest(x, y, z, woolReaper);
        }

        return true;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        int metadata = normalizeWoodMetadata(info.getMetadata());
        return this.dropBlockAsEntityItem(info, this.blockID, metadata, 1, 1.0F);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int metadata) {
        if (!world.isRemote) {
            TileEntity tileEntity = world.getBlockTileEntity(x, y, z);
            if (tileEntity instanceof TileEntityWoolReaper woolReaper) {
                woolReaper.dropContents(world, x, y, z);
            }
        }

        super.breakBlock(world, x, y, z, blockId, metadata);
    }

    private static int normalizeWoodMetadata(int metadata) {
        if (metadata < 0 || metadata >= WOOD_VARIANT_COUNT) {
            return 0;
        }

        return metadata;
    }
}
