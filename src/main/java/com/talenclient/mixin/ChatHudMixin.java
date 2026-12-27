package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.ChatTimestampsModule;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Mixin(ChatHud.class)
public class ChatHudMixin {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;ILnet/minecraft/client/gui/hud/MessageIndicator;Z)V",
            at = @At("HEAD"), argsOnly = true)
    private Text talenclient$prependTimestamp(Text message) {
        if (message == null || TalenClient.getInstance() == null) return message;
        ChatTimestampsModule mod = TalenClient.getInstance().getModuleManager().get(ChatTimestampsModule.class);
        if (mod != null && mod.isEnabled() && TalenClient.getInstance().getCosmeticManager().hasTalenPlus()) {
            String ts = "[" + LocalTime.now().format(FMT) + "] ";
            MutableText prefix = Text.literal(ts).formatted(Formatting.DARK_GRAY);
            return prefix.append(message);
        }
        return message;
    }
}
