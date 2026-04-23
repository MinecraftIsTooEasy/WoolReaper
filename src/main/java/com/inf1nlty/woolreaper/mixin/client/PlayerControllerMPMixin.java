package com.inf1nlty.woolreaper.mixin.client;

import com.inf1nlty.woolreaper.item.ItemSelectStick;
import com.inf1nlty.woolreaper.util.SelectionManager;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.PlayerControllerMP;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerControllerMP.class)
public abstract class PlayerControllerMPMixin {

    @Final
    @Shadow
    private Minecraft mc;

    @Inject(method = "onPlayerDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void wr$preventGhostBreakWithSelectStick(int x, int y, int z, EnumFace face, CallbackInfoReturnable<Boolean> cir) {
        if (this.mc == null || this.mc.thePlayer == null) {
            return;
        }

        ItemStack heldStack = this.mc.thePlayer.getHeldItemStack();
        if (heldStack == null || !(heldStack.getItem() instanceof ItemSelectStick)) {
            return;
        }

        cir.setReturnValue(false);
    }

    @Inject(method = "clickBlock", at = @At("HEAD"))
    private void wr$setFirstPointClient(int x, int y, int z, EnumFace face, CallbackInfo ci) {
        if (this.mc == null || this.mc.thePlayer == null || this.mc.theWorld == null) {
            return;
        }

        ItemStack heldStack = this.mc.thePlayer.getHeldItemStack();
        if (heldStack == null || !(heldStack.getItem() instanceof ItemSelectStick)) {
            return;
        }

        if (this.mc.theWorld.getBlockId(x, y, z) == 0) {
            return;
        }

        SelectionManager.setFirstPoint(this.mc.thePlayer, x, y, z, this.mc.theWorld.getDimensionId());
        this.mc.thePlayer.playSound("random.pop", 0.35F, 1.75F);
    }
}
