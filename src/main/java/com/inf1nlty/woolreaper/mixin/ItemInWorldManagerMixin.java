package com.inf1nlty.woolreaper.mixin;

import com.inf1nlty.woolreaper.item.ItemSelectStick;
import com.inf1nlty.woolreaper.util.SelectionManager;
import net.minecraft.ChatMessageComponent;
import net.minecraft.ServerPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.ItemInWorldManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInWorldManager.class)
public abstract class ItemInWorldManagerMixin {

    @Shadow
    public ServerPlayer thisPlayerMP;

    @Inject(method = "onBlockClicked", at = @At("HEAD"), cancellable = true)
    private void wr$setFirstPoint(int x, int y, int z, EnumFace face, CallbackInfo ci) {
        ItemStack heldStack = this.thisPlayerMP.getHeldItemStack();
        if (!wr$isHoldingSelectStick(heldStack)) {
            return;
        }

        if (this.thisPlayerMP.worldObj.getBlockId(x, y, z) == 0) {
            return;
        }

        if (this.thisPlayerMP.onServer()) {
            SelectionManager.setFirstPoint(this.thisPlayerMP, x, y, z, this.thisPlayerMP.worldObj.getDimensionId());
            this.thisPlayerMP.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions("chat.woolreaper.selection.point1_set", x, y, z));
        }

        ci.cancel();
    }

    @Inject(method = "tryHarvestBlock", at = @At("HEAD"), cancellable = true)
    private void wr$preventCreativeBreakWithSelectStick(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        ItemStack heldStack = this.thisPlayerMP.getHeldItemStack();
        if (!wr$isHoldingSelectStick(heldStack)) {
            return;
        }

        cir.setReturnValue(false);
    }

    @Inject(method = "removeBlock", at = @At("HEAD"), cancellable = true)
    private void wr$preventRemoveBlockWithSelectStick(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        ItemStack heldStack = this.thisPlayerMP.getHeldItemStack();
        if (!wr$isHoldingSelectStick(heldStack)) {
            return;
        }

        cir.setReturnValue(false);
    }

    @Unique
    private static boolean wr$isHoldingSelectStick(ItemStack heldStack) {
        return heldStack != null && heldStack.getItem() instanceof ItemSelectStick;
    }
}
