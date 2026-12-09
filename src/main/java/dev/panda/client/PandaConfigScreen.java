package dev.panda.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class PandaConfigScreen extends Screen {
    private final Screen parent;

    public PandaConfigScreen(Screen parent) {
        super(Text.translatable("screen.pandaclient.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        PandaConfig cfg = PandaConfig.get();
        int w = 150;
        int h = 20;
        int left = this.width / 2 - w - 5;
        int right = this.width / 2 + 5;
        int top = 36;
        int step = 24;

        addDrawableChild(toggle(left, top, w, h, "pandaclient.option.hud",
                () -> cfg.hudEnabled, v -> cfg.hudEnabled = v));
        addDrawableChild(toggle(left, top + step, w, h, "pandaclient.option.badge",
                () -> cfg.showBadge, v -> cfg.showBadge = v));
        addDrawableChild(toggle(left, top + step * 2, w, h, "pandaclient.option.fps",
                () -> cfg.showFps, v -> cfg.showFps = v));
        addDrawableChild(toggle(left, top + step * 3, w, h, "pandaclient.option.coords",
                () -> cfg.showCoords, v -> cfg.showCoords = v));

        addDrawableChild(toggle(right, top, w, h, "pandaclient.option.ping",
                () -> cfg.showPing, v -> cfg.showPing = v));
        addDrawableChild(ButtonWidget.builder(colorLabel(), button -> {
            int next = (presetIndex() + 1) % PandaConfig.PRESET_COLORS.length;
            PandaConfig.get().textColor = PandaConfig.PRESET_COLORS[next];
            button.setMessage(colorLabel());
        }).dimensions(right, top + step, w, h).build());
        addDrawableChild(toggle(right, top + step * 2, w, h, "pandaclient.option.branding",
                () -> cfg.customBranding, v -> cfg.customBranding = v));
        addDrawableChild(toggle(right, top + step * 3, w, h, "pandaclient.option.watermark",
                () -> cfg.titleWatermark, v -> cfg.titleWatermark = v));

        addDrawableChild(ButtonWidget.builder(Text.translatable("pandaclient.option.edit_hud"),
                button -> {
                    if (this.client != null) {
                        this.client.setScreen(new HudEditorScreen(this));
                    }
                }).dimensions(this.width / 2 - 100, top + step * 4, 200, h).build());

        int doneY = Math.min(this.height - 27, top + step * 5 + 8);
        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions(this.width / 2 - 100, doneY, 200, h).build());
    }

    private ButtonWidget toggle(int x, int y, int w, int h, String key,
                                BooleanSupplier getter, Consumer<Boolean> setter) {
        return ButtonWidget.builder(toggleLabel(key, getter.getAsBoolean()), button -> {
            boolean value = !getter.getAsBoolean();
            setter.accept(value);
            button.setMessage(toggleLabel(key, value));
        }).dimensions(x, y, w, h).build();
    }

    private static Text toggleLabel(String key, boolean value) {
        return Text.translatable(key)
                .append(Text.literal(": "))
                .append(Text.translatable(value ? "options.on" : "options.off"));
    }

    private static int presetIndex() {
        int current = PandaConfig.get().textColor & 0xFFFFFF;
        for (int i = 0; i < PandaConfig.PRESET_COLORS.length; i++) {
            if (PandaConfig.PRESET_COLORS[i] == current) {
                return i;
            }
        }
        return -1;
    }

    private static Text colorLabel() {
        int index = presetIndex();
        int rgb = PandaConfig.get().textColor & 0xFFFFFF;
        Text name = index >= 0
                ? Text.literal(PandaConfig.PRESET_NAMES[index]).styled(s -> s.withColor(rgb))
                : Text.translatable("pandaclient.color.custom").styled(s -> s.withColor(rgb));
        return Text.translatable("pandaclient.option.color")
                .append(Text.literal(": "))
                .append(name);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFF55FF55);
    }

    @Override
    public void removed() {
        PandaConfig.save();
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
