package com.talenclient.module.impl;

import com.talenclient.module.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;

import java.util.Optional;

public class BiomeHudModule extends HudModule {
    public BiomeHudModule() {
        super("biome", "Biome Display", "Displays the current biome name.", 80, 52, false);
    }

    @Override
    public void render(DrawContext ctx, float tickDelta, boolean preview) {
        String biomeName = "Plains";
        if (!preview && mc.world != null && mc.player != null) {
            Optional<RegistryKey<Biome>> key = mc.world.getBiome(mc.player.getBlockPos()).getKey();
            if (key.isPresent()) {
                String path = key.get().getValue().getPath().replace('_', ' ');
                biomeName = Character.toUpperCase(path.charAt(0)) + path.substring(1);
            }
        }
        drawTextHudBox(ctx, biomeName);
    }
}
