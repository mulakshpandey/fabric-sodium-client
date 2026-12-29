package com.example.sodiumclient.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * Self-contained 5x7 bitmap pixel font renderer for SplashOverlay.
 * Draws crisp vector quads via AetherisRender with zero java.awt and zero client.textRenderer
 * dependency so loading screen text renders cleanly from frame 1 (no tofu boxes).
 */
public final class SplashBitmapFont {
    private static final int GLYPH_W = 5;
    private static final int GLYPH_H = 7;
    private static final int ADVANCE = 6;

    private static final Map<Character, byte[]> GLYPHS = new HashMap<>(96);

    static {
        // Uppercase A-Z
        reg('A', "01110", "10001", "10001", "11111", "10001", "10001", "10001");
        reg('B', "11110", "10001", "10001", "11110", "10001", "10001", "11110");
        reg('C', "01111", "10000", "10000", "10000", "10000", "10000", "01111");
        reg('D', "11110", "10001", "10001", "10001", "10001", "10001", "11110");
        reg('E', "11111", "10000", "10000", "11110", "10000", "10000", "11111");
        reg('F', "11111", "10000", "10000", "11110", "10000", "10000", "10000");
        reg('G', "01111", "10000", "10000", "10111", "10001", "10001", "01111");
        reg('H', "10001", "10001", "10001", "11111", "10001", "10001", "10001");
        reg('I', "11111", "00100", "00100", "00100", "00100", "00100", "11111");
        reg('J', "00111", "00010", "00010", "00010", "10010", "10010", "01100");
        reg('K', "10001", "10010", "10100", "11000", "10100", "10010", "10001");
        reg('L', "10000", "10000", "10000", "10000", "10000", "10000", "11111");
        reg('M', "10001", "11011", "10101", "10101", "10001", "10001", "10001");
        reg('N', "10001", "11001", "10101", "10011", "10001", "10001", "10001");
        reg('O', "01110", "10001", "10001", "10001", "10001", "10001", "01110");
        reg('P', "11110", "10001", "10001", "11110", "10000", "10000", "10000");
        reg('Q', "01110", "10001", "10001", "10001", "10101", "10010", "01101");
        reg('R', "11110", "10001", "10001", "11110", "10100", "10010", "10001");
        reg('S', "01111", "10000", "10000", "01110", "00001", "00001", "11110");
        reg('T', "11111", "00100", "00100", "00100", "00100", "00100", "00100");
        reg('U', "10001", "10001", "10001", "10001", "10001", "10001", "01110");
        reg('V', "10001", "10001", "10001", "10001", "10001", "01010", "00100");
        reg('W', "10001", "10001", "10001", "10101", "10101", "11011", "10001");
        reg('X', "10001", "10001", "01010", "00100", "01010", "10001", "10001");
        reg('Y', "10001", "10001", "01010", "00100", "00100", "00100", "00100");
        reg('Z', "11111", "00001", "00010", "00100", "01000", "10000", "11111");

        // Lowercase a-z
        reg('a', "00000", "00000", "01110", "00001", "01111", "10001", "01111");
        reg('b', "10000", "10000", "11110", "10001", "10001", "10001", "11110");
        reg('c', "00000", "00000", "01110", "10000", "10000", "10000", "01110");
        reg('d', "00001", "00001", "01111", "10001", "10001", "10001", "01111");
        reg('e', "00000", "00000", "01110", "10001", "11111", "10000", "01110");
        reg('f', "00110", "01001", "01000", "11110", "01000", "01000", "01000");
        reg('g', "00000", "01111", "10001", "01111", "00001", "10001", "01110");
        reg('h', "10000", "10000", "11110", "10001", "10001", "10001", "10001");
        reg('i', "00100", "00000", "01100", "00100", "00100", "00100", "01110");
        reg('j', "00010", "00000", "00110", "00010", "00010", "10010", "01100");
        reg('k', "10000", "10000", "10010", "10100", "11000", "10100", "10010");
        reg('l', "01100", "00100", "00100", "00100", "00100", "00100", "01110");
        reg('m', "00000", "00000", "11010", "10101", "10101", "10101", "10101");
        reg('n', "00000", "00000", "11110", "10001", "10001", "10001", "10001");
        reg('o', "00000", "00000", "01110", "10001", "10001", "10001", "01110");
        reg('p', "00000", "11110", "10001", "10001", "11110", "10000", "10000");
        reg('q', "00000", "01111", "10001", "10001", "01111", "00001", "00001");
        reg('r', "00000", "00000", "10110", "11001", "10000", "10000", "10000");
        reg('s', "00000", "00000", "01111", "10000", "01110", "00001", "11110");
        reg('t', "01000", "01000", "11110", "01000", "01000", "01001", "00110");
        reg('u', "00000", "00000", "10001", "10001", "10001", "10011", "01101");
        reg('v', "00000", "00000", "10001", "10001", "10001", "01010", "00100");
        reg('w', "00000", "00000", "10001", "10101", "10101", "11011", "10001");
        reg('x', "00000", "00000", "10001", "01010", "00100", "01010", "10001");
        reg('y', "00000", "10001", "10001", "01111", "00001", "10001", "01110");
        reg('z', "00000", "00000", "11111", "00010", "00100", "01000", "11111");

        // Digits 0-9
        reg('0', "01110", "10001", "10011", "10101", "11001", "10001", "01110");
        reg('1', "00100", "01100", "00100", "00100", "00100", "00100", "01110");
        reg('2', "01110", "10001", "00001", "00110", "01000", "10000", "11111");
        reg('3', "11110", "00001", "00001", "01110", "00001", "00001", "11110");
        reg('4', "00010", "00110", "01010", "10010", "11111", "00010", "00010");
        reg('5', "11111", "10000", "11110", "00001", "00001", "10001", "01110");
        reg('6', "01110", "10000", "11110", "10001", "10001", "10001", "01110");
        reg('7', "11111", "00001", "00010", "00100", "01000", "01000", "01000");
        reg('8', "01110", "10001", "10001", "01110", "10001", "10001", "01110");
        reg('9', "01110", "10001", "10001", "01111", "00001", "00001", "01110");

        // Punctuation & symbols
        reg('.', "00000", "00000", "00000", "00000", "00000", "01100", "01100");
        reg('%', "11001", "11010", "00010", "00100", "01000", "01011", "10011");
        reg('•', "00000", "00000", "01110", "01110", "01110", "00000", "00000");
        reg('-', "00000", "00000", "00000", "11111", "00000", "00000", "00000");
        reg(':', "00000", "00100", "00100", "00000", "00100", "00100", "00000");
        reg('/', "00001", "00010", "00010", "00100", "01000", "01000", "10000");
        reg('!', "00100", "00100", "00100", "00100", "00100", "00000", "00100");
        reg('_', "00000", "00000", "00000", "00000", "00000", "00000", "11111");
        reg('(', "00010", "00100", "01000", "01000", "01000", "00100", "00010");
        reg(')', "01000", "00100", "00010", "00010", "00010", "00100", "01000");
        reg(' ', "00000", "00000", "00000", "00000", "00000", "00000", "00000");
    }

    private SplashBitmapFont() {}

    private static void reg(char ch, String... rows) {
        byte[] data = new byte[GLYPH_H];
        for (int r = 0; r < GLYPH_H; r++) {
            int bits = 0;
            String row = rows[r];
            for (int c = 0; c < GLYPH_W; c++) {
                bits = (bits << 1) | (row.charAt(c) == '1' ? 1 : 0);
            }
            data[r] = (byte) bits;
        }
        GLYPHS.put(ch, data);
    }

    public static float measureWidth(String text, float pixelScale) {
        if (text == null || text.isEmpty()) return 0f;
        return (text.length() * ADVANCE - 1) * pixelScale;
    }

    public static void drawCentered(DrawContext ctx, String text, float centerX, float y,
                                    float pixelScale, int color, int shadowColor) {
        float w = measureWidth(text, pixelScale);
        draw(ctx, text, centerX - w * 0.5f, y, pixelScale, color, shadowColor);
    }

    public static void draw(DrawContext ctx, String text, float x, float y,
                            float pixelScale, int color, int shadowColor) {
        if (text == null || text.isEmpty() || ((color >>> 24) == 0)) return;
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();
        BufferBuilder buf = AetherisRender.beginQuads();

        boolean drawShadow = (shadowColor >>> 24) != 0;
        if (drawShadow) {
            emitString(buf, mat, text, x + pixelScale * 0.7f, y + pixelScale * 0.7f, pixelScale, shadowColor);
        }
        emitString(buf, mat, text, x, y, pixelScale, color);
        AetherisRender.endQuads(buf);
    }

    private static void emitString(BufferBuilder buf, Matrix4f mat, String text,
                                   float startX, float startY, float ps, int color) {
        float cursorX = startX;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            byte[] glyph = GLYPHS.get(ch);
            if (glyph == null) {
                glyph = GLYPHS.get(Character.toUpperCase(ch));
            }
            if (glyph != null) {
                for (int r = 0; r < GLYPH_H; r++) {
                    int rowBits = glyph[r] & 0x1F;
                    if (rowBits == 0) continue;
                    // Merge adjacent horizontal lit pixels into a single quad for minimal vertex count
                    int c = 0;
                    while (c < GLYPH_W) {
                        if (((rowBits >> (GLYPH_W - 1 - c)) & 1) == 1) {
                            int runStart = c;
                            while (c < GLYPH_W && ((rowBits >> (GLYPH_W - 1 - c)) & 1) == 1) {
                                c++;
                            }
                            AetherisRender.putQuad(buf, mat,
                                    cursorX + runStart * ps, startY + r * ps,
                                    (c - runStart) * ps, ps, color);
                        } else {
                            c++;
                        }
                    }
                }
            }
            cursorX += ADVANCE * ps;
        }
    }
}
