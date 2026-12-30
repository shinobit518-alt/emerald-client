package com.example.client.mixin;

import com.example.client.MyClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    private boolean espTarget() {
        Entity self = (Entity) (Object) this;
        return MyClient.esp && self.level().isClientSide()
            && self instanceof LivingEntity
            && self != Minecraft.getInstance().player;
    }

    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void espGlow(CallbackInfoReturnable<Boolean> cir) {
        if (espTarget()) cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void espColor(CallbackInfoReturnable<Integer> cir) {
        if (espTarget()) cir.setReturnValue(0x2ECC71);
    }
}
