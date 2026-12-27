package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class ScoreboardModule extends Module {
    public final Setting.BooleanSetting hideScoreboard;

    public ScoreboardModule() {
        super("scoreboard", "Scoreboard Gizle", "Toggle or cleanly hide the right-side server scoreboard during PvP.", Category.HUD, false);
        this.hideScoreboard = addSetting(new Setting.BooleanSetting("hide", "Tamamen Gizle", true));
    }
}
