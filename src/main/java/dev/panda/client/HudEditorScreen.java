package dev.panda.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private int dragging = -1;
    private int grabX;
    private int grabY;
    private boolean wasDown;
    private boolean armed;

    public HudEditorScreen(Screen parent) {
        super(Text.translatable("pandaclient.editor.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = this.height - 28;
        addDrawableChild(ButtonWidget.builder(Text.translatable("pandaclient.editor.reset"),
                button -> PandaConfig.get().resetPositions())
                .dimensions(this.width / 2 - 105, y, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions(this.width / 2 + 5, y, 100, 20).build());
    }

    private boolean hit(int id, MinecraftClient mc, int mouseX, int mouseY) {
        PandaHud.textFor(id, mc);
        int x = PandaHud.displayX(id, mc);
        int y = PandaHud.displayY(id, mc);
        return mouseX >= x && mouseX < x + PandaHud.getWidth(id)
                && mouseY >= y && mouseY < y + PandaHud.HEIGHT;
    }

    private void handleMouse(MinecraftClient mc, int mouseX, int mouseY) {
        long window = mc.getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!down) {
            armed = true;
            dragging = -1;
        }
        if (down && !wasDown && armed) {
            dragging = -1;
            for (int id = PandaHud.COUNT - 1; id >= 0; id--) {
                if (PandaHud.isShown(id) && hit(id, mc, mouseX, mouseY)) {
                    dragging = id;
                    grabX = mouseX - PandaHud.displayX(id, mc);
                    grabY = mouseY - PandaHud.displayY(id, mc);
                    break;
                }
            }
        }
        if (down && dragging >= 0) {
            PandaHud.setPosition(dragging, mouseX - grabX, mouseY - grabY, mc);
        }
        wasDown = down;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        MinecraftClient mc = MinecraftClient.getInstance();
        handleMouse(mc, mouseX, mouseY);
        for (int id = 0; id < PandaHud.COUNT; id++) {
            if (!PandaHud.isShown(id)) {
                continue;
            }
            Text text = PandaHud.textFor(id, mc);
            boolean highlight = id == dragging || hit(id, mc, mouseX, mouseY);
            PandaHud.draw(context, this.textRenderer, id, text,
                    PandaHud.displayX(id, mc), PandaHud.displayY(id, mc), highlight);
        }
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.translatable("pandaclient.editor.hint"), this.width / 2, this.height - 44, 0xFF55FF55);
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
