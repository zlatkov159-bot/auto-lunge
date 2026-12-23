package dev.autolunge.mixin;

import dev.autolunge.AutoLunge;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"))
    private void autolunge$swap(CallbackInfoReturnable<Boolean> cir) {
        AutoLunge.beforeAttack((Minecraft) (Object) this);
    }
}
