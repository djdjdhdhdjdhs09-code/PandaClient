package dev.panda.client.mixin;

import dev.panda.client.PandaConfig;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)V"),
            index = 1,
            require = 0)
    private String pandaclient$versionText(String text) {
        if (!PandaConfig.get().customBranding || text == null) {
            return text;
        }
        return text.replace("Minecraft", "Panda Client");
    }
}
