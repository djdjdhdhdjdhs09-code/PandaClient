package dev.panda.client.mixin;

import dev.panda.client.PandaConfig;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "getWindowTitle", at = @At("RETURN"), cancellable = true, require = 0)
    private void pandaclient$windowTitle(CallbackInfoReturnable<String> cir) {
        if (!PandaConfig.get().customBranding) {
            return;
        }
        String original = cir.getReturnValue();
        if (original != null) {
            cir.setReturnValue(original.replace("Minecraft", "Panda Client"));
        }
    }
  }
