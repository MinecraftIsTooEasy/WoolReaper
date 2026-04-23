package com.inf1nlty.woolreaper.item;

import com.inf1nlty.woolreaper.block.tileentity.TileEntityWoolReaper;
import com.inf1nlty.woolreaper.init.InitBlocks;
import com.inf1nlty.woolreaper.util.SelectionManager;
import net.minecraft.ChatMessageComponent;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.Material;
import net.minecraft.RaycastCollision;
import net.minecraft.Slot;
import net.minecraft.StatCollector;
import net.minecraft.TileEntity;
import net.minecraft.ItemStack;
import net.minecraft.World;

import java.util.List;

public class ItemSelectStick extends Item {

    public ItemSelectStick(int id) {
        super(id, Material.wood, "select_stick");
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        RaycastCollision hit = player.getSelectedObject(partialTick, false);
        if (hit == null || !hit.isBlock()) {
            return false;
        }

        World world = player.worldObj;
        int x = hit.block_hit_x;
        int y = hit.block_hit_y;
        int z = hit.block_hit_z;
        int blockId = world.getBlockId(x, y, z);

        if (blockId == 0) {
            return false;
        }

        if (ctrlIsDown && InitBlocks.WOOL_REAPER != null && blockId == InitBlocks.WOOL_REAPER.blockID) {
            if (!player.onServer()) {
                return true;
            }

            TileEntity tileEntity = world.getBlockTileEntity(x, y, z);
            if (!(tileEntity instanceof TileEntityWoolReaper woolReaper)) {
                return true;
            }

            SelectionManager.SelectionBox selection = SelectionManager.getSelection(player);
            if (selection == null) {
                player.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey("chat.woolreaper.selection.incomplete"));
                return true;
            }

            if (selection.dimension() != world.getDimensionId()) {
                player.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey("chat.woolreaper.selection.dimension_mismatch"));
                return true;
            }

            woolReaper.bindArea(selection);
            player.sendChatToPlayer(
                    ChatMessageComponent.createFromTranslationWithSubstitutions(
                            "chat.woolreaper.selection.bound_y_ignored",
                            selection.minX(),
                            selection.minZ(),
                            selection.maxX(),
                            selection.maxZ()
                    )
            );
            return true;
        }

        SelectionManager.setSecondPoint(player, x, y, z, world.getDimensionId());
        wr$playSelectionSound(player);

        if (player.onServer()) {
            player.sendChatToPlayer(
                    ChatMessageComponent.createFromTranslationWithSubstitutions(
                            "chat.woolreaper.selection.point2_set",
                            x,
                            y,
                            z
                    )
            );
        }

        return true;
    }

    private static void wr$playSelectionSound(EntityPlayer player) {
        if (player == null || player.onServer()) {
            return;
        }

        player.playSound("random.pop", 0.5F, 1.75F);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extendedInfo, Slot slot) {
        SelectionManager.SelectionPoint firstPoint = SelectionManager.getFirstPoint(player);
        SelectionManager.SelectionPoint secondPoint = SelectionManager.getSecondPoint(player);

        if (firstPoint == null) {
            info.add(StatCollector.translateToLocal("tooltip.woolreaper.selection.point1_unset"));
        } else {
            info.add(StatCollector.translateToLocalFormatted(
                    "tooltip.woolreaper.selection.point1",
                    firstPoint.x(),
                    firstPoint.y(),
                    firstPoint.z()
            ));
        }

        if (secondPoint == null) {
            info.add(StatCollector.translateToLocal("tooltip.woolreaper.selection.point2_unset"));
        } else {
            info.add(StatCollector.translateToLocalFormatted(
                    "tooltip.woolreaper.selection.point2",
                    secondPoint.x(),
                    secondPoint.y(),
                    secondPoint.z()
            ));
        }

        SelectionManager.SelectionBox selection = SelectionManager.getSelection(player);
        if (selection != null) {
            info.add(StatCollector.translateToLocalFormatted(
                    "tooltip.woolreaper.selection.bounds",
                    selection.minX(),
                    selection.minZ(),
                    selection.maxX(),
                    selection.maxZ()
            ));
        }
    }
}
