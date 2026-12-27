package com.talenclient.module.impl;

import com.talenclient.module.Category;
import com.talenclient.module.Module;

public class ChatTimestampsModule extends Module {
    public ChatTimestampsModule() {
        super("chattime", "Chat Timestamps", "Adds [HH:mm] timestamps to incoming chat messages.", Category.RENDER, false, true);
    }
}
