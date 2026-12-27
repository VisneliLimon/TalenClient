package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounterHudModule extends HudModule {
    public ItemCounterHudModule() {
        super("itemcounter", "Totem & Pearl HUD", "Counts Totems, Golden Apples, Ender Pearls, and Rockets in your inventory.", 8, 272, false);
    }

    private int countItem(Item target) {
        if (mc.player == null) return 0;
        int total = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (!st.isEmpty() && st.isOf(target)) {
                total += st.getCount();
            }
        }
        return total;
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        int totems = preview ? 3 : countItem(Items.TOTEM_OF_UNDYING);
        int gapples = preview ? 32 : (countItem(Items.GOLDEN_APPLE) + countItem(Items.ENCHANTED_GOLDEN_APPLE));
        int pearls = preview ? 16 : countItem(Items.ENDER_PEARL);
        int rockets = preview ? 64 : countItem(Items.FIREWORK_ROCKET);

        String line = "Totem:" + totems + "  Elma:" + gapples + "  Pearl:" + pearls + "  Roket:" + rockets;
        drawTextHudBox(ctx, line);
    }
}
