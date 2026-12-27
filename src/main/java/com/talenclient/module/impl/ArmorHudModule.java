package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import com.talenclient.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ArmorHudModule extends HudModule {
    public ArmorHudModule() {
        super("armor", "Armor Status", "Displays equipped armor pieces and durability.", 8, 224, false);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        List<ItemStack> items = new ArrayList<>();
        if (preview) {
            items.add(new ItemStack(Items.DIAMOND_HELMET));
            items.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
            items.add(new ItemStack(Items.DIAMOND_LEGGINGS));
            items.add(new ItemStack(Items.DIAMOND_BOOTS));
        } else if (mc.player != null) {
            for (int i = 3; i >= 0; i--) {
                ItemStack stack = mc.player.getInventory().getArmorStack(i);
                if (!stack.isEmpty()) {
                    items.add(stack);
                }
            }
        }

        if (items.isEmpty()) {
            this.width = 48;
            this.height = 18;
            return;
        }

        int rowH = 18;
        int pad = 4;
        int maxTextW = 0;
        for (ItemStack stack : items) {
            String dur = getDurabilityText(stack);
            maxTextW = Math.max(maxTextW, mc.textRenderer.getWidth(dur));
        }

        this.width = pad * 2 + 18 + (maxTextW > 0 ? maxTextW + 4 : 0);
        this.height = pad * 2 + items.size() * rowH;

        if (showBackground.getValue()) {
            RenderUtil.drawFeatherBox(ctx, 0, 0, width, height, 0x9912141A, 0x44FFFFFF);
        }

        int yOff = pad;
        for (ItemStack stack : items) {
            ctx.drawItem(stack, pad, yOff);
            String dur = getDurabilityText(stack);
            if (!dur.isEmpty()) {
                ctx.drawText(mc.textRenderer, dur, pad + 20, yOff + 4, resolveTextColor(), textShadow.getValue());
            }
            yOff += rowH;
        }
    }

    private String getDurabilityText(ItemStack stack) {
        if (!stack.isDamageable()) return "";
        int remaining = stack.getMaxDamage() - stack.getDamage();
        return String.valueOf(remaining);
    }
}
