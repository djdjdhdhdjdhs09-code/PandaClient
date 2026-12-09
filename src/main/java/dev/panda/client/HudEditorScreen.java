package dev.panda.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HudEditorScreen extends Screen {
    private static final int SNAP = 4;
    private static final int HANDLE_HIT = 8;
    private static final int GUIDE_COLOR = 0xAA55FF55;

    private final Screen parent;
    private ButtonWidget minusButton;
    private ButtonWidget plusButton;
    private int selected = -1;
    private int mode;
    private int grabX;
    private int grabY;
    private int guideX = -1;
    private int guideY = -1;
    private boolean wasDown;
    private boolean armed;

    public HudEditorScreen(Screen parent) {
        super(Text.translatable("pandaclient.editor.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int rowY = this.height - 52;
        minusButton = ButtonWidget.builder(Text.literal("-"), button -> changeScale(-0.1f))
                .dimensions(cx - 105, rowY, 40, 20).build();
        plusButton = ButtonWidget.builder(Text.literal("+"), button -> changeScale(0.1f))
                .dimensions(cx + 65, rowY, 40, 20).build();
        addDrawableChild(minusButton);
        addDrawableChild(plusButton);

        int y = this.height - 28;
        addDrawableChild(ButtonWidget.builder(Text.translatable("pandaclient.editor.reset"),
                button -> PandaConfig.get().resetPositions())
                .dimensions(cx - 105, y, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions(cx + 5, y, 100, 20).build());
    }

    private void changeScale(float delta) {
        if (selected < 0) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        PandaHud.textFor(selected, mc);
        PandaHud.setScale(selected, PandaHud.getScale(selected) + delta);
        keepInside(mc);
    }

    private void keepInside(MinecraftClient mc) {
        PandaHud.setPosition(selected, PandaHud.displayX(selected, mc), PandaHud.displayY(selected, mc), mc);
    }

    private boolean hit(int id, MinecraftClient mc, int mx, int my) {
        PandaHud.textFor(id, mc);
        int x = PandaHud.displayX(id, mc);
        int y = PandaHud.displayY(id, mc);
        return mx >= x && mx < x + PandaHud.scaledWidth(id)
                && my >= y && my < y + PandaHud.scaledHeight(id);
    }

    private boolean onHandle(int id, MinecraftClient mc, int mx, int my) {
        PandaHud.textFor(id, mc);
        int hx = PandaHud.displayX(id, mc) + PandaHud.scaledWidth(id);
        int hy = PandaHud.displayY(id, mc) + PandaHud.scaledHeight(id);
        return Math.abs(mx - hx) <= HANDLE_HIT && Math.abs(my - hy) <= HANDLE_HIT;
    }

    private int[] targets(boolean horizontal, MinecraftClient mc) {
        List<Integer> list = new ArrayList<>();
        int length = horizontal ? mc.getWindow().getScaledWidth() : mc.getWindow().getScaledHeight();
        list.add(0);
        list.add(length / 2);
        list.add(length);
        for (int id = 0; id < PandaHud.COUNT; id++) {
            if (id == selected || !PandaHud.isShown(id)) {
                continue;
            }
            PandaHud.textFor(id, mc);
            int start = horizontal ? PandaHud.displayX(id, mc) : PandaHud.displayY(id, mc);
            int size = horizontal ? PandaHud.scaledWidth(id) : PandaHud.scaledHeight(id);
            list.add(start);
            list.add(start + size / 2);
            list.add(start + size);
        }
        int[] out = new int[list.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = list.get(i);
        }
        return out;
    }

    private int[] snapAxis(int start, int size, int[] targets) {
        int bestDelta = 0;
        int bestTarget = -1;
        int bestAbs = SNAP + 1;
        int[] candidates = {start, start + size / 2, start + size};
        for (int c : candidates) {
            for (int t : targets) {
                int d = t - c;
                if (Math.abs(d) < bestAbs) {
                    bestAbs = Math.abs(d);
                    bestDelta = d;
                    bestTarget = t;
                }
            }
        }
        return new int[]{start + bestDelta, bestTarget};
    }

    private void handleMouse(MinecraftClient mc, int mouseX, int mouseY) {
        long window = mc.getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!down) {
            armed = true;
            mode = 0;
            guideX = -1;
            guideY = -1;
        }
        if (down && !wasDown && armed) {
            mode = 0;
            if (selected >= 0 && PandaHud.isShown(selected) && onHandle(selected, mc, mouseX, mouseY)) {
                mode = 2;
            } else {
                for (int id = PandaHud.COUNT - 1; id >= 0; id--) {
                    if (PandaHud.isShown(id) && hit(id, mc, mouseX, mouseY)) {
                        selected = id;
                        mode = 1;
                        grabX = mouseX - PandaHud.displayX(id, mc);
                        grabY = mouseY - PandaHud.displayY(id, mc);
                        break;
                    }
                }
            }
        }
        if (down && selected >= 0) {
            if (mode == 1) {
                int sw = PandaHud.scaledWidth(selected);
                int sh = PandaHud.scaledHeight(selected);
                int[] sx = snapAxis(mouseX - grabX, sw, targets(true, mc));
                int[] sy = snapAxis(mouseY - grabY, sh, targets(false, mc));
                guideX = sx[1];
                guideY = sy[1];
                PandaHud.setPosition(selected, sx[0], sy[0], mc);
            } else if (mode == 2) {
                int x = PandaHud.displayX(selected, mc);
                PandaHud.setScale(selected, (mouseX - x) / (float) PandaHud.getBaseWidth(selected));
                keepInside(mc);
            }
        }
        wasDown = down;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        MinecraftClient mc = MinecraftClient.getInstance();
        handleMouse(mc, mouseX, mouseY);

        if (guideX >= 0) {
            context.fill(guideX, 0, guideX + 1, this.height, GUIDE_COLOR);
        }
        if (guideY >= 0) {
            context.fill(0, guideY, this.width, guideY + 1, GUIDE_COLOR);
        }

        for (int id = 0; id < PandaHud.COUNT; id++) {
            if (!PandaHud.isShown(id)) {
                continue;
            }
            Text text = PandaHud.textFor(id, mc);
            boolean highlight = id == selected || hit(id, mc, mouseX, mouseY);
            PandaHud.draw(context, this.textRenderer, id, text,
                    PandaHud.displayX(id, mc), PandaHud.displayY(id, mc), highlight);
        }

        if (selected >= 0 && PandaHud.isShown(selected)) {
            int hx = PandaHud.displayX(selected, mc) + PandaHud.scaledWidth(selected);
            int hy = PandaHud.displayY(selected, mc) + PandaHud.scaledHeight(selected);
            context.fill(hx - 4, hy - 4, hx + 4, hy + 4, 0xFF000000);
            context.fill(hx - 3, hy - 3, hx + 3, hy + 3, 0xFF55FF55);
        }

        boolean has = selected >= 0;
        minusButton.active = has;
        plusButton.active = has;
        String label = has
                ? PandaHud.name(selected) + "  " + String.format(Locale.ROOT, "%.2fx", PandaHud.getScale(selected))
                : "Tap a widget";
        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(label), cx, this.height - 46, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.translatable("pandaclient.editor.hint"), cx, this.height - 68, 0xFF55FF55);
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
