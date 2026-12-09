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
    public static final int BADGE = 0;
    public static final int FPS = 1;
    public static final int COORDS = 2;
    public static final int PING = 3;
    public static final int COUNT = 4;

    public static final int PAD = 3;
    public static final int HEIGHT = 8 + PAD * 2;

    private static final int ACCENT_WIDTH = 2;
    private static final int BACKGROUND = 0xAA0D140D;
    private static final Text BADGE_TEXT = Text.literal("Panda Client").formatted(Formatting.BOLD);

    private static final Text[] TEXTS = new Text[COUNT];
    private static final int[] WIDTHS = new int[COUNT];

    private static int lastFps = Integer.MIN_VALUE;
    private static int lastX = Integer.MIN_VALUE;
    private static int lastY = Integer.MIN_VALUE;
    private static int lastZ = Integer.MIN_VALUE;
    private static int lastPing = Integer.MIN_VALUE;

    private PandaHud() {
    }

    public static boolean isShown(int id) {
        PandaConfig cfg = PandaConfig.get();
        if (id == BADGE) {
            return cfg.showBadge;
        }
        if (id == FPS) {
            return cfg.showFps;
        }
        if (id == COORDS) {
            return cfg.showCoords;
        }
        return cfg.showPing;
    }

    private static int rawX(int id) {
        PandaConfig cfg = PandaConfig.get();
        if (id == BADGE) {
            return cfg.badgeX;
        }
        if (id == FPS) {
            return cfg.fpsX;
        }
        if (id == COORDS) {
            return cfg.coordsX;
        }
        return cfg.pingX;
    }

    private static int rawY(int id) {
        PandaConfig cfg = PandaConfig.get();
        if (id == BADGE) {
            return cfg.badgeY;
        }
        if (id == FPS) {
            return cfg.fpsY;
        }
        if (id == COORDS) {
            return cfg.coordsY;
        }
        return cfg.pingY;
    }

    public static int displayX(int id, MinecraftClient mc) {
        int max = Math.max(0, mc.getWindow().getScaledWidth() - WIDTHS[id]);
        return Math.max(0, Math.min(rawX(id), max));
    }

    public static int displayY(int id, MinecraftClient mc) {
        int max = Math.max(0, mc.getWindow().getScaledHeight() - HEIGHT);
        return Math.max(0, Math.min(rawY(id), max));
    }

    public static int getWidth(int id) {
        return WIDTHS[id];
    }

    public static void setPosition(int id, int x, int y, MinecraftClient mc) {
        int maxX = Math.max(0, mc.getWindow().getScaledWidth() - WIDTHS[id]);
        int maxY = Math.max(0, mc.getWindow().getScaledHeight() - HEIGHT);
        int cx = Math.max(0, Math.min(x, maxX));
        int cy = Math.max(0, Math.min(y, maxY));
        PandaConfig cfg = PandaConfig.get();
        if (id == BADGE) {
            cfg.badgeX = cx;
            cfg.badgeY = cy;
        } else if (id == FPS) {
            cfg.fpsX = cx;
            cfg.fpsY = cy;
        } else if (id == COORDS) {
            cfg.coordsX = cx;
            cfg.coordsY = cy;
        } else {
            cfg.pingX = cx;
            cfg.pingY = cy;
        }
    }

    private static void store(int id, Text text, TextRenderer tr) {
        TEXTS[id] = text;
        WIDTHS[id] = tr.getWidth(text) + ACCENT_WIDTH + PAD * 2;
    }

    public static Text textFor(int id, MinecraftClient mc) {
        TextRenderer tr = mc.textRenderer;
        if (id == BADGE) {
            if (TEXTS[BADGE] == null) {
                store(BADGE, BADGE_TEXT, tr);
            }
        } else if (id == FPS) {
            int fps = mc.getCurrentFps();
            if (TEXTS[FPS] == null || fps != lastFps) {
                lastFps = fps;
                store(FPS, Text.literal("FPS: " + fps), tr);
            }
        } else if (id == COORDS) {
            int x = 0;
            int y = 64;
            int z = 0;
            if (mc.player != null) {
                x = mc.player.getBlockX();
                y = mc.player.getBlockY();
                z = mc.player.getBlockZ();
            }
            if (TEXTS[COORDS] == null || x != lastX || y != lastY || z != lastZ) {
                lastX = x;
                lastY = y;
                lastZ = z;
                store(COORDS, Text.literal("XYZ: " + x + " " + y + " " + z), tr);
            }
        } else {
            int ping = readPing(mc);
            if (TEXTS[PING] == null || ping != lastPing) {
                lastPing = ping;
                store(PING, Text.literal(ping < 0 ? "Ping: --" : "Ping: " + ping + " ms"), tr);
            }
        }
        return TEXTS[id];
    }

    public static void draw(DrawContext context, TextRenderer tr, int id, Text text,
                            int x, int y, boolean highlight) {
        int w = WIDTHS[id];
        int accent = 0xFF000000 | PandaConfig.get().textColor;
        context.fill(x, y, x + w, y + HEIGHT, BACKGROUND);
        context.fill(x, y, x + ACCENT_WIDTH, y + HEIGHT, accent);
        if (highlight) {
            context.fill(x, y - 1, x + w + 1, y, accent);
            context.fill(x, y + HEIGHT, x + w + 1, y + HEIGHT + 1, accent);
            context.fill(x + w, y, x + w + 1, y + HEIGHT, accent);
        }
        context.drawTextWithShadow(tr, text, x + ACCENT_WIDTH + PAD, y + PAD, accent);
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
        for (int id = 0; id < COUNT; id++) {
            if (!isShown(id)) {
                continue;
            }
            Text text = textFor(id, mc);
            draw(context, tr, id, text, displayX(id, mc), displayY(id, mc), false);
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
