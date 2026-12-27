package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class ClearWaterModule extends Module {
    public ClearWaterModule() {
        super("clearwater", "Clear Water", "Removes murky underwater fog for crystal-clear underwater vision.", Category.RENDER, true);
    }
}
