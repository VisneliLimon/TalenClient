package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;
import com.talenclient.module.Setting;

public class ViewModelModule extends Module {
    public final Setting.NumberSetting mainX;
    public final Setting.NumberSetting mainY;
    public final Setting.NumberSetting mainZ;
    public final Setting.NumberSetting offX;
    public final Setting.NumberSetting offY;
    public final Setting.NumberSetting scale;
    public final Setting.BooleanSetting uniformItemSize;
    public final Setting.NumberSetting uniformScale;
    public final Setting.BooleanSetting alwaysShowOffhand;

    public ViewModelModule() {
        super("viewmodel", "ViewModel", "Tum itemleri kucultup esit boyuta getirir; kol pozisyonunu ve olcegini ayarlar.", Category.RENDER, true);
        this.mainX = addSetting(new Setting.NumberSetting("main_x", "Main Hand X", 0.0, -1.0, 1.0, 0.05));
        this.mainY = addSetting(new Setting.NumberSetting("main_y", "Main Hand Y", 0.0, -1.0, 1.0, 0.05));
        this.mainZ = addSetting(new Setting.NumberSetting("main_z", "Hand Depth Z", 0.0, -1.0, 1.0, 0.05));
        this.offX = addSetting(new Setting.NumberSetting("off_x", "Off Hand X", 0.0, -1.0, 1.0, 0.05));
        this.offY = addSetting(new Setting.NumberSetting("off_y", "Off Hand Y", 0.0, -1.0, 1.0, 0.05));
        this.scale = addSetting(new Setting.NumberSetting("hand_scale", "Hand Scale", 1.0, 0.4, 1.5, 0.05));
        this.uniformItemSize = addSetting(new Setting.BooleanSetting("uniform_items", "Esit Item Boyutu (Tumu)", true));
        this.uniformScale = addSetting(new Setting.NumberSetting("uniform_scale", "Item Boyutu", 0.62, 0.30, 1.10, 0.02));
        this.alwaysShowOffhand = addSetting(new Setting.BooleanSetting("show_offhand", "Always Show Offhand", true));
    }
}
