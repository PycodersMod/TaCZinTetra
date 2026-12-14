package com.pycoder.taczintetra.mixin;

import com.pycoder.taczintetra.item.ModularGunItem;
import com.pycoder.taczintetra.client.GunRefitScreenState;
import com.mojang.logging.LogUtils;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.nbt.GunItemDataAccessor;
import com.tacz.guns.client.gui.GunRefitScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** TaCZinTetra 的配件由 Tetra 管理，因此隐藏 TaCZ 改装页中的原生配件槽按钮。 */
@Mixin(GunRefitScreen.class)
public abstract class ModularGunRefitScreenMixin implements GunRefitScreenState {
    @Unique
    private static final Logger TACZINTETRA_LOGGER = LogUtils.getLogger();
    @Shadow(remap = false)
    private static boolean HIDE_GUN_PROPERTY_DIAGRAMS;

    @Unique
    private final Set<String> taczintetra$previewProbeKeys = ConcurrentHashMap.newKeySet();

    @Unique
    private boolean taczintetra$propertyVisibilityCaptured;

    @Unique
    private boolean taczintetra$originalPropertyDiagramsHidden;

    // TaCZ's packaged 1.20.1 screen overrides the mapped render method as m_88315_.
    // Injecting init fails because GunRefitScreen does not declare that inherited method.
    @Inject(method = "m_88315_", at = @At("HEAD"), remap = false)
    private void taczintetra$showNativePropertyDiagramsForModularGun(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.getMainHandItem().getItem() instanceof ModularGunItem) {
            if (!taczintetra$propertyVisibilityCaptured) {
                taczintetra$originalPropertyDiagramsHidden = HIDE_GUN_PROPERTY_DIAGRAMS;
                taczintetra$propertyVisibilityCaptured = true;
            }
            // TaCZ 的原生 render 在该开关为 false 时绘制属性图。
            HIDE_GUN_PROPERTY_DIAGRAMS = false;
        }
    }

    @Inject(method = "m_88315_", at = @At("TAIL"), remap = false)
    private void taczintetra$renderNativeGunPreview(GuiGraphics graphics, int mouseX, int mouseY,
                                                     float partialTick, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || !(minecraft.player.getMainHandItem().getItem() instanceof ModularGunItem)) {
            return;
        }

        ItemStack stack = minecraft.player.getMainHandItem();
        var gunData = (GunItemDataAccessor) stack.getItem();
        var display = TimelessAPI.getGunDisplay(stack).orElse(null);
        String gunId = String.valueOf(gunData.getGunId(stack));
        String displayId = String.valueOf(gunData.getGunDisplayId(stack));
        String probeKey = gunId + "|" + displayId;
        boolean captureProbe = Boolean.getBoolean("taczintetra.refit_screen_screenshot_probe")
                && taczintetra$previewProbeKeys.add(probeKey);
        var nativeRenderer = IClientItemExtensions.of(stack).getCustomRenderer();
        var texture = display == null ? null : display.getModelTexture();
        boolean textureResourceResolved = texture != null
                && minecraft.getResourceManager().getResource(texture).isPresent();
        if (captureProbe) {
            TACZINTETRA_LOGGER.info("TaCZinTetra refit preview evidence item={} renderer={} gunId={} displayId={} displayResolved={} modelResolved={} texture={} textureResourceResolved={}",
                    BuiltInRegistries.ITEM.getKey(stack.getItem()),
                    nativeRenderer == null ? null : nativeRenderer.getClass().getName(),
                    gunId, displayId, display != null,
                    display != null && display.getGunModel() != null,
                    texture, textureResourceResolved);
        }
        // GuiGraphics delegates to Minecraft's ItemRenderer. TaCZ's registered gun renderer
        // therefore resolves the active body display/model/texture from this exact ItemStack.
        int previewCenterX = Math.max(24, graphics.guiWidth() - 97);
        int previewCenterY = Math.max(24, graphics.guiHeight() / 2 - 20);
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(previewCenterX, previewCenterY, 200.0F);
            graphics.pose().scale(48.0F, 48.0F, 1.0F);
            if (nativeRenderer != null) {
                nativeRenderer.renderByItem(stack, ItemDisplayContext.FIXED, graphics.pose(),
                        graphics.bufferSource(), 15728880, OverlayTexture.NO_OVERLAY);
            }
        } finally {
            graphics.pose().popPose();
        }
        if (captureProbe) {
            String screenshotName = "taczintetra-refit-" + probeKey.replaceAll("[^A-Za-z0-9._-]", "_");
            Screenshot.grab(minecraft.gameDirectory, screenshotName,
                    minecraft.getMainRenderTarget(), path ->
                            TACZINTETRA_LOGGER.info("TaCZinTetra refit preview screenshot captured gunId={} displayId={} path={}",
                                    gunId, displayId, path));
        }
    }

    @Override
    public void taczintetra$restorePropertyVisibility() {
        if (taczintetra$propertyVisibilityCaptured) {
            HIDE_GUN_PROPERTY_DIAGRAMS = taczintetra$originalPropertyDiagramsHidden;
            taczintetra$propertyVisibilityCaptured = false;
        }
    }

    @Inject(method = "addAttachmentTypeButtons", at = @At("HEAD"), cancellable = true, remap = false)
    private void taczintetra$hideAttachmentSlotsForTetraGun(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.getMainHandItem().getItem() instanceof ModularGunItem) {
            ci.cancel();
        }
    }

    @Inject(method = "addInventoryAttachmentButtons", at = @At("HEAD"), cancellable = true, remap = false)
    private void taczintetra$hideInventoryAttachmentSlotsForTetraGun(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.getMainHandItem().getItem() instanceof ModularGunItem) {
            ci.cancel();
        }
    }
}
