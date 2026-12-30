package com.example.client.mixin;

import com.example.client.MyClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void espGlow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (MyClient.esp && entity instanceof net.minecraft.world.entity.LivingEntity && entity != Minecraft.getInstance().player) {
            cir.setReturnValue(true);
        }
    }
}
