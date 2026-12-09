package dev.panda.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.joml.Matrix3x2fStack;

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
    private static final String[] NAMES = {"Badge", "FPS", "Coords", "Ping"};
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

    public static String name(int id) {
        return NAMES[id];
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

    public static float getScale(int id) {
        PandaConfig cfg = PandaConfig.get();
        float s;
        if (id == BADGE) {
            s = cfg.badgeScale;
        } else if (id == FPS) {
            s = cfg.fpsScale;
        } else if (id == COORDS) {
            s = cfg.coordsScale;
        } else {
            s = cfg.pingScale;
        }
        return s < 0.5f ? 1.0f : Math.min(s, 3.0f);
    }

    public static void setScale(int id, float scale) {
        float s = Math.max(0.5f, Math.min(3.0f, Math.round(scale * 20.0f) / 20.0f));
        PandaConfig cfg = PandaConfig.get();
        if (id == BADGE) {
            cfg.badgeScale = s;
        } else if (id == FPS) {
            cfg.fpsScale = s;
        } else if (id == COORDS) {
            cfg.coordsScale = s;
        } else {
            cfg.pingScale = s;
        }
    }

    public static int getBaseWidth(int id) {
        return Math.max(1, WIDTHS[id]);
    }

    public static int scaledWidth(int id) {
        return Math.max(1, Math.round(WIDTHS[id] * getScale(id)));
    }

    public static int scaledHeight(int id) {
        return Math.max(1, Math.round(HEIGHT * getScale(id)));
    }

    public static int displayX(int id, MinecraftClient mc) {
        int max = Math.max(0, mc.getWindow().getScaledWidth() - scaledWidth(id));
        return Math.max(0, Math.min(rawX(id), max));
    }

    public static int displayY(int id, MinecraftClient mc) {
        int max = Math.max(0, mc.getWindow().getScaledHeight() - scaledHeight(id));
        return Math.max(0, Math.min(rawY(id), max));
    }

    public static void setPosition(int id, int x, int y, MinecraftClient mc) {
        int maxX = Math.max(0, mc.getWindow().getScaledWidth() - scaledWidth(id));
        int maxY = Math.max(0, mc.getWindow().getScaledHeight() - scaledHeight(id));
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
        float s = getScale(id);
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate((float) x, (float) y);
        matrices.scale(s, s);
        drawPlain(context, tr, id, text, highlight);
        matrices.popMatrix();
    }

    private static void drawPlain(DrawContext context, TextRenderer tr, int id, Text text, boolean highlight) {
        int w = WIDTHS[id];
        int accent = 0xFF000000 | PandaConfig.get().textColor;
        context.fill(0, 0, w, HEIGHT, BACKGROUND);
        context.fill(0, 0, ACCENT_WIDTH, HEIGHT, accent);
        if (highlight) {
            context.fill(0, -1, w + 1, 0, accent);
            context.fill(0, HEIGHT, w + 1, HEIGHT + 1, accent);
            context.fill(w, 0, w + 1, HEIGHT, accent);
        }
        context.drawTextWithShadow(tr, text, ACCENT_WIDTH + PAD, PAD, accent);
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
