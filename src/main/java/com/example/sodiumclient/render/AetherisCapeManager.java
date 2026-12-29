package com.example.sodiumclient.render;

import com.example.sodiumclient.ui.AetherisRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Generates crisp 64x32 Aetheris Cape textures purely via NativeImage + NativeImageBackedTexture
 * (zero java.awt / BufferedImage dependency; safe on PC and Zalith/Android).
 */
public final class AetherisCapeManager {
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private AetherisCapeManager() {}

    public static Identifier getCapeTexture(String style) {
        String key = (style == null || style.isBlank()) ? "Obsidian Cyan" : style;
        Identifier existing = CACHE.get(key);
        if (existing != null) {
            return existing;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getTextureManager() == null) {
            return null;
        }
        try {
            NativeImage img = buildCapeImage(key);
            NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
            String slug = key.toLowerCase().replaceAll("[^a-z0-9]+", "_");
            Identifier id = mc.getTextureManager().registerDynamicTexture("aetheris_cape_" + slug, tex);
            CACHE.put(key, id);
            return id;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static int[] getStyleAccents(String style) {
        if ("Aurora Violet".equalsIgnoreCase(style)) {
            return new int[]{0xFFC084FC, 0xFF38BDF8};
        } else if ("Emerald Pulse".equalsIgnoreCase(style)) {
            return new int[]{0xFF10F5A0, 0xFF00B8FF};
        }
        return new int[]{0xFF00E5FF, 0xFF8B5CF6};
    }

    private static NativeImage buildCapeImage(String style) {
        NativeImage img = new NativeImage(64, 32, false);
        int[] acc = getStyleAccents(style);
        int c1 = acc[0];
        int c2 = acc[1];
        int bgTop = 0xFF090E1B;
        int bgBot = 0xFF141028;

        // Clear image
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                img.setColor(x, y, toAbgr(0xFF070B14));
            }
        }

        // Paint outer & inner cape faces (standard MC cape UV layout: front/back 10x16)
        paintFace(img, 1, 1, 10, 16, bgTop, bgBot, c1, c2, true);
        paintFace(img, 12, 1, 10, 16, bgTop, bgBot, c1, c2, false);

        return img;
    }

    private static void paintFace(NativeImage img, int ox, int oy, int w, int h,
                                  int bgTop, int bgBot, int c1, int c2, boolean drawCrystal) {
        for (int y = 0; y < h; y++) {
            float v = (float) y / Math.max(1, h - 1);
            int base = AetherisRender.lerpColor(bgTop, bgBot, v);
            int border = AetherisRender.lerpColor(c1, c2, v);
            for (int x = 0; x < w; x++) {
                boolean isBorder = (x == 0 || x == w - 1 || y == 0 || y == h - 1);
                int col = isBorder ? border : base;
                if (drawCrystal && !isBorder) {
                    int dx = Math.abs((x * 2) - (w - 1));
                    int dy = Math.abs((y * 2) - (h - 2));
                    if (dx + dy <= 4) {
                        col = 0xFFF8FAFC;
                    } else if (dx + dy <= 7) {
                        col = AetherisRender.lerpColor(c1, c2, v);
                    } else if (dx + dy == 8) {
                        col = AetherisRender.lerpColor(base, c1, 0.35f);
                    }
                }
                img.setColor(ox + x, oy + y, toAbgr(col));
            }
        }
    }

    private static int toAbgr(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}
