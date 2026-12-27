package com.talenclient.module;

import com.talenclient.module.impl.ArmorHudModule;
import com.talenclient.module.impl.AutoGgModule;
import com.talenclient.module.impl.AutoRespawnModule;
import com.talenclient.module.impl.BiomeHudModule;
import com.talenclient.module.impl.BorderlessModule;
import com.talenclient.module.impl.BossbarModule;
import com.talenclient.module.impl.ChatTimestampsModule;
import com.talenclient.module.impl.ClearWaterModule;
import com.talenclient.module.impl.ClockHudModule;
import com.talenclient.module.impl.ComboCounterHudModule;
import com.talenclient.module.impl.CompassHudModule;
import com.talenclient.module.impl.CooldownHudModule;
import com.talenclient.module.impl.CoordsHudModule;
import com.talenclient.module.impl.CpsHudModule;
import com.talenclient.module.impl.CustomCrosshairModule;
import com.talenclient.module.impl.FovChangerModule;
import com.talenclient.module.impl.FpsBoostModule;
import com.talenclient.module.impl.FpsHudModule;
import com.talenclient.module.impl.FreelookModule;
import com.talenclient.module.impl.FullbrightModule;
import com.talenclient.module.impl.HitColorModule;
import com.talenclient.module.impl.ItemCounterHudModule;
import com.talenclient.module.impl.KeystrokesHudModule;
import com.talenclient.module.impl.LowFireModule;
import com.talenclient.module.impl.LowHealthVignetteModule;
import com.talenclient.module.impl.MemoryHudModule;
import com.talenclient.module.impl.MineTimerHudModule;
import com.talenclient.module.impl.NoHurtCamModule;
import com.talenclient.module.impl.PingHudModule;
import com.talenclient.module.impl.PotionHudModule;
import com.talenclient.module.impl.ReachDisplayHudModule;
import com.talenclient.module.impl.RearViewModule;
import com.talenclient.module.impl.ScoreboardModule;
import com.talenclient.module.impl.ServerIpHudModule;
import com.talenclient.module.impl.SpeedHudModule;
import com.talenclient.module.impl.TargetHudModule;
import com.talenclient.module.impl.TimeChangerModule;
import com.talenclient.module.impl.ToggleSprintModule;
import com.talenclient.module.impl.ViewModelModule;
import com.talenclient.module.impl.WalletHudModule;
import com.talenclient.module.impl.WaypointsModule;
import com.talenclient.module.impl.ZoomModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // HUD Modules
        register(new FpsHudModule());
        register(new CpsHudModule());
        register(new PingHudModule());
        register(new CoordsHudModule());
        register(new KeystrokesHudModule());
        register(new ArmorHudModule());
        register(new PotionHudModule());
        register(new SpeedHudModule());
        register(new CompassHudModule());
        register(new TargetHudModule());
        register(new BiomeHudModule());
        register(new ServerIpHudModule());
        register(new MemoryHudModule());
        register(new ClockHudModule());
        register(new WalletHudModule());
        register(new MineTimerHudModule());
        register(new ComboCounterHudModule());
        register(new ReachDisplayHudModule());
        register(new WaypointsModule());
        register(new ItemCounterHudModule());
        register(new CooldownHudModule());
        register(new ScoreboardModule());
        register(new BossbarModule());

        // Utility / Movement / Visual Modules
        register(new FpsBoostModule());
        register(new BorderlessModule());
        register(new ToggleSprintModule());
        register(new AutoRespawnModule());
        register(new HitColorModule());
        register(new LowFireModule());
        register(new ClearWaterModule());
        register(new AutoGgModule());
        register(new ZoomModule());
        register(new FovChangerModule());
        register(new ViewModelModule());
        register(new CustomCrosshairModule());
        register(new LowHealthVignetteModule());
        register(new ChatTimestampsModule());
        register(new NoHurtCamModule());
        register(new TimeChangerModule());
        register(new FullbrightModule());
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<HudModule> getHudModules() {
        List<HudModule> list = new ArrayList<>();
        for (Module m : modules) {
            if (m instanceof HudModule hud) {
                list.add(hud);
            }
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        for (Module m : modules) {
            if (clazz.isInstance(m)) {
                return (T) m;
            }
        }
        return null;
    }
}
