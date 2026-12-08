package dev.panda.client.mixin;

import dev.panda.client.PandaConfig;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientBrandRetriever.class)
public abstract class ClientBrandRetrieverMixin {
    @Inject(method = "getClientModName", at = @At("RETURN"), cancellable = true, require = 0)
    private static void pandaclient$brand(CallbackInfoReturnable<String> cir) {
        if (PandaConfig.get().customBranding) {
            cir.setReturnValue("Panda Client");
        }
    }
}
