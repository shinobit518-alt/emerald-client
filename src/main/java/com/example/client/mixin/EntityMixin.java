package com.example.client.mixin;

import com.example.client.MyClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void espColor(CallbackInfoReturnable<Integer> cir) {
        if (MyClient.esp && (Object) this instanceof Player) {
            cir.setReturnValue(0x2ECC71);
        }
    }
}
