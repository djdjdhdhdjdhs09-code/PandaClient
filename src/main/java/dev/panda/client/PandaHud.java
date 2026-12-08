package dev.panda.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class PandaHud {
    private static final Text BADGE = Text.literal("Panda Client").formatted(Formatting.BOLD);
    private static final int MARGIN = 4;
    private static final int PAD = 3;
    private static final int LINE = 10;
    private static final int BACKGROUND = 0x66000000;

    private static int badgeWidth = -1;

    private static int lastFps = -1;
    private static Text fpsText = Text.empty();
    private static int fpsWidth;

    private static int lastX = Integer.MIN_VALUE;
    private static int lastY = Integer.MIN_VALUE;
    private static int lastZ = Integer.MIN_VALUE;
    private static Text coordsText = Text.empty();
    private static int coordsWidth;

    private static int lastPing = Integer.MIN_VALUE;
    private static Text pingText = Text.empty();
    private static int pingWidth;

    private PandaHud() {
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        PandaConfig cfg = PandaConfig.get();
        if (!cfg.hudEnabled) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }
        TextRenderer tr = mc.textRenderer;
        if (badgeWidth < 0) {
            badgeWidth = tr.getWidth(BADGE);
        }

        int rows = 0;
        int width = 0;

        if (cfg.showBadge) {
            rows++;
            width = Math.max(width, badgeWidth);
        }
        if (cfg.showFps) {
            int fps = mc.getCurrentFps();
            if (fps != lastFps) {
                lastFps = fps;
                fpsText = Text.literal("FPS: " + fps);
                fpsWidth = tr.getWidth(fpsText);
            }
            rows++;
            width = Math.max(width, fpsWidth);
        }
        if (cfg.showCoords) {
            int x = mc.player.getBlockX();
            int y = mc.player.getBlockY();
            int z = mc.player.getBlockZ();
            if (x != lastX || y != lastY || z != lastZ) {
                lastX = x;
                lastY = y;
                lastZ = z;
                coordsText = Text.literal("XYZ: " + x + " " + y + " " + z);
                coordsWidth = tr.getWidth(coordsText);
            }
            rows++;
            width = Math.max(width, coordsWidth);
        }
        if (cfg.showPing) {
            int ping = readPing(mc);
            if (ping != lastPing) {
                lastPing = ping;
                pingText = Text.literal(ping < 0 ? "Ping: --" : "Ping: " + ping + " ms");
                pingWidth = tr.getWidth(pingText);
            }
            rows++;
            width = Math.max(width, pingWidth);
        }
        if (rows == 0) {
            return;
        }

        int color = 0xFF000000 | cfg.textColor;
        int x = MARGIN;
        int y = MARGIN;

        context.fill(x - PAD, y - PAD, x + width + PAD, y + (rows - 1) * LINE + 8 + PAD, BACKGROUND);

        if (cfg.showBadge) {
            context.drawTextWithShadow(tr, BADGE, x, y, color);
            y += LINE;
        }
        if (cfg.showFps) {
            context.drawTextWithShadow(tr, fpsText, x, y, color);
            y += LINE;
        }
        if (cfg.showCoords) {
            context.drawTextWithShadow(tr, coordsText, x, y, color);
            y += LINE;
        }
        if (cfg.showPing) {
            context.drawTextWithShadow(tr, pingText, x, y, color);
        }
    }

    private static int readPing(MinecraftClient mc) {
        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        if (handler == null || mc.player == null) {
            return -1;
        }
        PlayerListEntry entry = handler.getPlayerListEntry(mc.player.getUuid());
        return entry == null ? -1 : entry.getLatency();
    }
  }
