package com.talenclient.mixin;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOption;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    @Shadow
    private Channel channel;

    @Inject(method = "channelActive", at = @At("TAIL"))
    private void talenclient$optimizeSocket(ChannelHandlerContext context, CallbackInfo ci) {
        try {
            if (this.channel != null && this.channel.config() != null) {
                // Disable Nagle's algorithm & request Low-Delay IP TOS for snappier PvP packets
                this.channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                this.channel.config().setOption(ChannelOption.SO_KEEPALIVE, true);
                this.channel.config().setOption(ChannelOption.IP_TOS, 0x18);
            }
        } catch (Throwable ignored) {
        }
    }
}
