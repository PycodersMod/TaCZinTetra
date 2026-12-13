package com.pycoder.taczintetra.mixin;

import com.pycoder.taczintetra.config.TetraItemStackProfileResolver;
import com.pycoder.taczintetra.item.ModularGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets the SBM first-person renderer draw the offhand for a valid paired one-handed-gun loadout. */
@Mixin(targets = "com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler",
        remap = false)
public abstract class DualGunOffhandRenderGateMixin {
    @Inject(method = "mainHandBlocksOffhand", at = @At("HEAD"), cancellable = true, remap = false)
    private static void taczintetra$allowPairedGunOffhand(CallbackInfoReturnable<Boolean> callback) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack main = player.getMainHandItem();
        ItemStack offhand = player.getOffhandItem();
        if (!(main.getItem() instanceof ModularGunItem mainGun)
                || !(offhand.getItem() instanceof ModularGunItem offhandGun)
                || TetraItemStackProfileResolver.isTwoHanded(mainGun, main)) {
            return;
        }
        callback.setReturnValue(false);
    }
}
