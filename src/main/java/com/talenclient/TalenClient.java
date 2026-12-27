package com.talenclient;

import com.talenclient.config.ConfigManager;
import com.talenclient.cosmetics.CosmeticManager;
import com.talenclient.gui.HudEditorScreen;
import com.talenclient.gui.ModMenuScreen;
import com.talenclient.module.Module;
import com.talenclient.module.ModuleManager;
import com.talenclient.module.impl.AutoGgModule;
import com.talenclient.module.impl.ComboCounterHudModule;
import com.talenclient.module.impl.MineTimerHudModule;
import com.talenclient.module.impl.ReachDisplayHudModule;
import com.talenclient.module.impl.WaypointsModule;
import com.talenclient.util.DiscordRpcManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TalenClient implements ClientModInitializer {
    public static final String MOD_ID = "talenclient";
    public static final String CLIENT_NAME = "TalenClient";
    public static final String VERSION = "2.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(CLIENT_NAME);

    private static TalenClient instance;

    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private CosmeticManager cosmeticManager;
    private DiscordRpcManager discordRpcManager;

    private KeyBinding openMenuKey;
    private KeyBinding openHudEditorKey;
    private KeyBinding zoomKey;
    private KeyBinding rearViewKey;
    private KeyBinding mineResetKey;
    private KeyBinding freelookKey;
    private KeyBinding waypointKey;

    @Override
    public void onInitializeClient() {
        instance = this;
        LOGGER.info("Initializing {} v{}", CLIENT_NAME, VERSION);

        this.moduleManager = new ModuleManager();
        this.cosmeticManager = new CosmeticManager();
        this.configManager = new ConfigManager();
        this.configManager.load(this.moduleManager);
        this.discordRpcManager = new DiscordRpcManager();
        this.discordRpcManager.start();

        this.openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.mod_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.talenclient"
        ));

        this.openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.hud_editor",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.talenclient"
        ));

        this.zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.talenclient"
        ));

        this.rearViewKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.rear_view",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.talenclient"
        ));

        this.mineResetKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.mine_reset",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.talenclient"
        ));

        this.freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.freelook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                "category.talenclient"
        ));

        this.waypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.talenclient.waypoint",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.talenclient"
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && moduleManager != null) {
                ComboCounterHudModule combo = moduleManager.get(ComboCounterHudModule.class);
                if (combo != null && combo.isEnabled()) combo.onPlayerAttack(entity);
                ReachDisplayHudModule reach = moduleManager.get(ReachDisplayHudModule.class);
                if (reach != null && reach.isEnabled()) reach.onPlayerAttack(entity);
            }
            return ActionResult.PASS;
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay && message != null && moduleManager != null) {
                String txt = message.getString();
                AutoGgModule gg = moduleManager.get(AutoGgModule.class);
                if (gg != null) gg.onChatMessage(txt);
                MineTimerHudModule mt = moduleManager.get(MineTimerHudModule.class);
                if (mt != null) mt.onChatMessage(txt);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ModMenuScreen());
                }
            }

            while (openHudEditorKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HudEditorScreen(null));
                }
            }

            while (mineResetKey.wasPressed()) {
                MineTimerHudModule mt = moduleManager.get(MineTimerHudModule.class);
                if (mt != null && client.currentScreen == null) {
                    if (!mt.isEnabled()) mt.setEnabled(true);
                    mt.resetTimer();
                }
            }

            while (waypointKey.wasPressed()) {
                WaypointsModule wp = moduleManager.get(WaypointsModule.class);
                boolean f3Held = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_F3);
                if (wp != null && client.currentScreen == null && !f3Held) {
                    wp.addCurrentWaypoint();
                }
            }

            for (Module module : moduleManager.getModules()) {
                if (module.isEnabled()) {
                    module.onTick();
                }
            }
            if (cosmeticManager != null) {
                cosmeticManager.tickCosmeticEffects();
            }
        });
    }

    public static TalenClient getInstance() {
        return instance;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CosmeticManager getCosmeticManager() {
        return cosmeticManager;
    }

    public KeyBinding getZoomKey() {
        return zoomKey;
    }

    public KeyBinding getRearViewKey() {
        return rearViewKey;
    }

    public KeyBinding getFreelookKey() {
        return freelookKey;
    }

    public void saveConfig() {
        if (configManager != null && moduleManager != null) {
            configManager.save(moduleManager);
        }
    }
}
