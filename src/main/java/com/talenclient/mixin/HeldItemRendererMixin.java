package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.ViewModelModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Shadow
    protected abstract void renderArmHoldingItem(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                                 int light, float equipProgress, float swingProgress, Arm arm);

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void talenclient$renderEmptyOffhand(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                               Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                               MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                               int light, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        ViewModelModule vm = TalenClient.getInstance().getModuleManager().get(ViewModelModule.class);
        if (vm == null || !vm.isEnabled()) return;

        if (hand == Hand.OFF_HAND && item.isEmpty() && vm.alwaysShowOffhand.getValue()
                && !player.isInvisible() && !player.isUsingSpyglass()) {
            Arm offArm = player.getMainArm().getOpposite();
            float s = vm.scale.getValue().floatValue();
            matrices.push();
            matrices.translate(
                    vm.offX.getValue().floatValue(),
                    vm.offY.getValue().floatValue(),
                    vm.mainZ.getValue().floatValue()
            );
            matrices.scale(s, s, s);
            this.renderArmHoldingItem(matrices, vertexConsumers, light, equipProgress, swingProgress, offArm);
            matrices.pop();
            ci.cancel();
        }
    }

    @Inject(method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", shift = At.Shift.AFTER))
    private void talenclient$translateHand(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                          Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                          MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                          int light, CallbackInfo ci) {
        if (TalenClient.getInstance() == null) return;
        ViewModelModule vm = TalenClient.getInstance().getModuleManager().get(ViewModelModule.class);
        if (vm == null || !vm.isEnabled()) return;

        float tx = hand == Hand.MAIN_HAND ? vm.mainX.getValue().floatValue() : vm.offX.getValue().floatValue();
        float ty = hand == Hand.MAIN_HAND ? vm.mainY.getValue().floatValue() : vm.offY.getValue().floatValue();
        float tz = vm.mainZ.getValue().floatValue();
        if (!item.isEmpty() && vm.uniformItemSize.getValue() && item.getItem() instanceof ShieldItem) {
            ty -= 0.08f;
        }
        matrices.translate(tx, ty, tz);
    }

    // Apply scale RIGHT BEFORE renderItem (AFTER Minecraft translates the item to z = -0.72),
    // so perspective division does NOT cancel out the shrink — EVERY item (kelp, blaze rod, slimeball, shield, sword, blocks) truly shrinks!
    @Inject(method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void talenclient$scaleItemPostTranslate(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                                    Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                                    MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                                    int light, CallbackInfo ci) {
        if (TalenClient.getInstance() == null || item.isEmpty()) return;
        ViewModelModule vm = TalenClient.getInstance().getModuleManager().get(ViewModelModule.class);
        if (vm == null || !vm.isEnabled()) return;

        float s = vm.scale.getValue().floatValue();
        if (vm.uniformItemSize.getValue()) {
            float targetScale = vm.uniformScale.getValue().floatValue();
            float norm = 1.0f;
            if (item.getItem() instanceof ShieldItem) {
                norm = 0.65f;
            } else if (item.getItem() instanceof BlockItem) {
                norm = 0.76f;
            } else if (item.isOf(Items.TOTEM_OF_UNDYING)) {
                norm = 0.85f;
            } else if (item.getItem() instanceof BowItem || item.getItem() instanceof CrossbowItem || item.getItem() instanceof TridentItem) {
                norm = 0.84f;
            }
            s = targetScale * norm;
        }
        matrices.scale(s, s, s);
    }
}
