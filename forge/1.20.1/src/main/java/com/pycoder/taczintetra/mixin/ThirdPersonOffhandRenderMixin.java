package com.pycoder.taczintetra.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.pycoder.taczintetra.config.TetraItemStackProfileResolver;
import com.pycoder.taczintetra.item.ModularGunItem;
import com.pycoder.taczintetra.runtime.GunInputRouter;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.renderer.item.AnimateGeoItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** TaCZ 动画渲染器的第一人称/副手适配；第一人称几何渲染仍由 TaCZ 原生处理。 */
@Mixin(AnimateGeoItemRenderer.class)
public abstract class ThirdPersonOffhandRenderMixin {
    @Unique
    private static final Logger LOGGER = LogUtils.getLogger();
    @Unique
    private static final Set<String> loggedRenderRoutes = ConcurrentHashMap.newKeySet();
    @Unique
    private static final Set<String> loggedOffhandBlockDecisions = ConcurrentHashMap.newKeySet();
    @Unique
    private static final Set<String> loggedHandChecks = ConcurrentHashMap.newKeySet();

    /** SBM defaults to main hand only; paired one-handed modular guns can render in either hand. */
    public boolean canRenderInHand(ItemStack stack, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) return true;
        LocalPlayer player = Minecraft.getInstance().player;
        boolean allowOffhand = player != null && stack.getItem() instanceof ModularGunItem
                && taczintetra$isDualPistolLoadout(player);
        String handKey = hand + "|" + stack.getItem() + "|" + allowOffhand;
        if (Boolean.getBoolean("taczintetra.dev_automation") && loggedHandChecks.add(handKey)) {
            LOGGER.info("TaCZinTetra dev canRenderInHand gate reached: hand={}, item={}, playerPresent={}, allow={}",
                    hand, stack.getItem(), player != null, allowOffhand);
        }
        return allowOffhand;
    }

    @Inject(method = "blockOffhandRender", at = @At("HEAD"), cancellable = true, remap = false)
    private void taczintetra$allowDualPistolOffhandRender(CallbackInfoReturnable<Boolean> callback) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;

        boolean allowOffhand = taczintetra$isDualPistolLoadout(player);
        String decisionKey = player.getMainHandItem().getItem() + "|"
                + player.getOffhandItem().getItem() + "|" + allowOffhand;
        if (Boolean.getBoolean("taczintetra.dev_automation")
                && loggedOffhandBlockDecisions.add(decisionKey)) {
            LOGGER.info("TaCZinTetra dev off-hand render gate: main={}, offhand={}, allowOffhand={}",
                    player.getMainHandItem().getItem(), player.getOffhandItem().getItem(), allowOffhand);
        }
        if (allowOffhand) {
            // 保留 TaCZ 渲染器自身的副手门控兼容行为；SBM 的两个独立门控由专用 mixin 处理。
            callback.setReturnValue(false);
        }
    }

    private static boolean taczintetra$isDualPistolLoadout(LocalPlayer player) {
        ItemStack main = player.getMainHandItem();
        ItemStack offhand = player.getOffhandItem();
        boolean mainGun = main.getItem() instanceof ModularGunItem;
        boolean offhandGun = offhand.getItem() instanceof ModularGunItem;
        boolean mainTwoHanded = mainGun
                && TetraItemStackProfileResolver.isTwoHanded((ModularGunItem) main.getItem(), main);
        return GunInputRouter.offhandShootAllowed(mainGun, offhandGun, mainTwoHanded);
    }

    @Inject(method = {"renderByItem", "m_108829_"}, at = @At("HEAD"), cancellable = true,
            require = 0, remap = false)
    private void taczintetra$renderThirdPersonOffhand(ItemStack stack, ItemDisplayContext context,
                                                       PoseStack poseStack, MultiBufferSource buffers,
                                                       int light, int overlay, CallbackInfo callback) {
        if (!(stack.getItem() instanceof ModularGunItem)) return;
        if (context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) return;

        var displayOptional = TimelessAPI.getGunDisplay(stack);
        String routePrefix = stack.getItem() + "|" + context + "|";
        if (displayOptional.isEmpty()) {
            taczintetra$logRenderRoute(routePrefix + "missing-display", stack, null, false);
            return;
        }
        boolean rendered = displayOptional.map(display -> {
            BedrockGunModel model = display.getGunModel();
            if (model == null || display.getModelTexture() == null) {
                taczintetra$logRenderRoute(routePrefix + display.getModelTexture(), stack,
                        display.getModelTexture(), false);
                return false;
            }
            poseStack.pushPose();
            try {
                Vector3f scale = display.getTransform().getScale().getThirdPerson();
                if (scale != null) poseStack.scale(scale.x(), scale.y(), scale.z());
                model.render(poseStack, stack, context,
                        RenderType.entityCutout(display.getModelTexture()), light, overlay);
            } finally {
                poseStack.popPose();
            }
            taczintetra$logRenderRoute(routePrefix + display.getModelTexture(), stack,
                    display.getModelTexture(), true);
            return true;
        }).orElse(false);
        if (rendered) callback.cancel();
    }

    @Unique
    private static void taczintetra$logRenderRoute(String key, ItemStack stack,
                                                   net.minecraft.resources.ResourceLocation texture,
                                                   boolean rendered) {
        if (Boolean.getBoolean("taczintetra.dev_automation") && loggedRenderRoutes.add(key)) {
            boolean textureResourceResolved = texture != null
                    && Minecraft.getInstance().getResourceManager().getResource(texture).isPresent();
            LOGGER.info("TaCZinTetra dev third-person off-hand render route: item={}, displayTexture={}, textureResourceResolved={}, rendered={}",
                    stack.getItem(), texture, textureResourceResolved, rendered);
        }
    }
}
