package com.pycoder.taczintetra.mixin;

import com.mojang.logging.LogUtils;
import com.pycoder.taczintetra.config.TetraItemStackProfileResolver;
import com.pycoder.taczintetra.item.ModularGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;

/** Lets the SBM first-person renderer draw the offhand for a valid paired one-handed-gun loadout. */
@Mixin(targets = "com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler",
        remap = false)
public abstract class DualGunOffhandRenderGateMixin {
    @Unique
    private static final Logger LOGGER = LogUtils.getLogger();
    @Unique
    private static boolean taczintetra$loggedSbmGate;

    @Inject(method = "mainHandBlocksOffhand", at = @At("HEAD"), cancellable = true, remap = false)
    private static void taczintetra$allowPairedGunOffhand(CallbackInfoReturnable<Boolean> callback) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack main = player.getMainHandItem();
        ItemStack offhand = player.getOffhandItem();
        boolean mainModularGun = main.getItem() instanceof ModularGunItem;
        boolean offhandModularGun = offhand.getItem() instanceof ModularGunItem;
        boolean mainTwoHanded = mainModularGun
                && TetraItemStackProfileResolver.isTwoHanded((ModularGunItem) main.getItem(), main);
        boolean pairedOneHandedGuns = mainModularGun && offhandModularGun && !mainTwoHanded;

        if (!taczintetra$loggedSbmGate && Boolean.getBoolean("taczintetra.dev_automation")) {
            taczintetra$loggedSbmGate = true;
            LOGGER.info("TaCZinTetra dev SBM offhand gate reached: main={}, offhand={}, mainTwoHanded={}, allowOffhand={}",
                    main.getItem(), offhand.getItem(), mainTwoHanded, pairedOneHandedGuns);
        }
        if (!pairedOneHandedGuns) {
            return;
        }
        callback.setReturnValue(false);
    }
}
