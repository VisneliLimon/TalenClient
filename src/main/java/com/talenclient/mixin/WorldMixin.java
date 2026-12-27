package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.TimeChangerModule;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void talenclient$overrideTime(CallbackInfoReturnable<Long> cir) {
        if (!(((Object) this) instanceof ClientWorld)) return;
        if (TalenClient.getInstance() == null) return;
        TimeChangerModule tc = TalenClient.getInstance().getModuleManager().get(TimeChangerModule.class);
        if (tc != null && tc.isEnabled() && TalenClient.getInstance().getCosmeticManager().hasTalenPlus()) {
            cir.setReturnValue(tc.getCustomTimeTicks());
        }
    }
}
