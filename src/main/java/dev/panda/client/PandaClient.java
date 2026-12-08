package dev.panda.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PandaClient implements ClientModInitializer {
    public static final String MOD_ID = "pandaclient";

    private static final Text WATERMARK_TITLE = Text.literal("Panda Client").formatted(Formatting.BOLD);
    private static final Text WATERMARK_SUB = Text.literal("Lightweight \u2022 Mobile ready");

    private static KeyBinding toggleHudKey;
    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        PandaConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pandaclient.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pandaclient.open_config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        ClientTickEvents.END_CLIENT_TICK.register(PandaClient::onTick);

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(MOD_ID, "hud"),
                PandaHud::render);

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        renderTitleWatermark(context));
            }
        });
    }

    private static void onTick(MinecraftClient client) {
        while (toggleHudKey.wasPressed()) {
            PandaConfig cfg = PandaConfig.get();
            cfg.hudEnabled = !cfg.hudEnabled;
            PandaConfig.save();
        }
        while (openConfigKey.wasPressed()) {
            client.setScreen(new PandaConfigScreen(client.currentScreen));
        }
    }

    private static void renderTitleWatermark(DrawContext context) {
        PandaConfig cfg = PandaConfig.get();
        if (!cfg.titleWatermark) {
            return;
        }
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int width = Math.max(tr.getWidth(WATERMARK_TITLE), tr.getWidth(WATERMARK_SUB));
        context.fill(4, 4, 4 + width + 8, 4 + 24, 0x80000000);
        context.drawTextWithShadow(tr, WATERMARK_TITLE, 8, 8, 0xFF000000 | cfg.textColor);
        context.drawTextWithShadow(tr, WATERMARK_SUB, 8, 18, 0xFFAAAAAA);
    }
}
