package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class FullbrightModule extends Module {
    public FullbrightModule() {
        super("fullbright", "Fullbright", "Increases world gamma so dark caves are clearly visible.", Category.RENDER, false);
    }
}
