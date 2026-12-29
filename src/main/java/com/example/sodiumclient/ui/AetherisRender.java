package com.example.sodiumclient.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Util;
import org.joml.Matrix4f;

/**
 * Pure Java 2D vector rendering engine for Aetheris Client v5.0.
 * Uses Tessellator + BufferBuilder + BufferRenderer with PositionColor shader.
 * Avoids DrawContext.fill() for panels/buttons, 1px GL lines, and native libs (safe on PC + Zalith/GLES).
 */
public final class AetherisRender {
    public static final int CORNER_SEGMENTS = 12;

    private static long lastFrameNs = System.nanoTime();
    private static float deltaTime = 0.016f;
    private static long lastTickMarkerNs = 0L;

    private AetherisRender() {}

    /**
     * Resets the wall-clock animation timer on Screen init() so opening a menu never jumps.
     */
    public static void resetFrameTimer() {
        lastFrameNs = System.nanoTime();
        lastTickMarkerNs = lastFrameNs;
        deltaTime = 0.0f;
    }

    /**
     * Measures real elapsed wall-clock seconds clamped to <= 0.05s (never uses MC tick-delta).
     */
    public static void beginFrame() {
        long now = System.nanoTime();
        // Guard against multiple calls within the same sub-millisecond render pass
        if (lastTickMarkerNs != 0L && (now - lastTickMarkerNs) < 1_000_000L) {
            return;
        }
        lastTickMarkerNs = now;
        float dt = Math.min((now - lastFrameNs) / 1_000_000_000.0f, 0.05f);
        lastFrameNs = now;
        deltaTime = Math.max(0.0f, dt);
    }

    public static float getDeltaTime() {
        return deltaTime;
    }

    /**
     * Frame-rate-independent exponential smoothing with direct target snap within epsilon.
     */
    public static float smooth(float current, float target, float speed, float snapEpsilon) {
        if (Math.abs(target - current) < snapEpsilon) {
            return target;
        }
        float factor = 1.0f - (float) Math.exp(-speed * deltaTime);
        float next = current + (target - current) * clamp(factor, 0f, 1f);
        return Math.abs(target - next) < snapEpsilon ? target : next;
    }

    public static float lerp(float current, float target, float speed) {
        return smooth(current, target, speed, 0.005f);
    }

    public static float easeOutCubic(float t) {
        float c = clamp(t, 0f, 1f);
        float inv = 1.0f - c;
        return 1.0f - inv * inv * inv;
    }

    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    public static int lerpColor(int c1, int c2, float t) {
        float f = clamp(t, 0f, 1f);
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * f);
        int r = Math.round(r1 + (r2 - r1) * f);
        int g = Math.round(g1 + (g2 - g1) * f);
        int b = Math.round(b1 + (b2 - b1) * f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int bilerpColor(int tl, int tr, int br, int bl, float u, float v) {
        int top = lerpColor(tl, tr, u);
        int bot = lerpColor(bl, br, u);
        return lerpColor(top, bot, v);
    }

    public static void flush(DrawContext ctx) {
        ctx.draw();
    }

    private static void setup2D() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
    }

    private static void teardown2D() {
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void putVertex(BufferBuilder buf, Matrix4f mat, float x, float y, int color) {
        int a = (color >>> 24) & 0xFF;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;
        buf.vertex(mat, x, y, 0.0f).color(r, g, b, a);
    }

    private static void drawBuilt(BufferBuilder buf) {
        BuiltBuffer built = buf.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
    }

    /**
     * Rounded rectangle using TRIANGLE_FAN with 12 smooth segments per corner.
     */
    public static void fillRoundRect(DrawContext ctx, float x, float y, float w, float h, float radius, int color) {
        if (w <= 0f || h <= 0f || (color >>> 24) == 0) return;
        float r = clamp(radius, 0f, Math.min(w, h) * 0.5f);
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();

        setup2D();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        putVertex(buf, mat, x + w * 0.5f, y + h * 0.5f, color);

        emitRoundPerimeter(buf, mat, x, y, w, h, r, CORNER_SEGMENTS, (vx, vy) -> color);
        drawBuilt(buf);
        teardown2D();
    }

    /**
     * Rounded rectangle with smooth 4-corner bilinear gradient using TRIANGLE_FAN.
     */
    public static void fillRoundGradient(DrawContext ctx, float x, float y, float w, float h, float radius,
                                         int topLeft, int topRight, int bottomRight, int bottomLeft) {
        if (w <= 0f || h <= 0f) return;
        if (((topLeft | topRight | bottomRight | bottomLeft) >>> 24) == 0) return;
        float r = clamp(radius, 0f, Math.min(w, h) * 0.5f);
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();

        int centerColor = bilerpColor(topLeft, topRight, bottomRight, bottomLeft, 0.5f, 0.5f);
        setup2D();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        putVertex(buf, mat, x + w * 0.5f, y + h * 0.5f, centerColor);

        emitRoundPerimeter(buf, mat, x, y, w, h, r, CORNER_SEGMENTS, (vx, vy) -> {
            float u = (vx - x) / w;
            float v = (vy - y) / h;
            return bilerpColor(topLeft, topRight, bottomRight, bottomLeft, u, v);
        });
        drawBuilt(buf);
        teardown2D();
    }

    /**
     * Vertical gradient full-rect helper (implemented via Tessellator, not DrawContext.fill).
     */
    public static void fillRectGradient(DrawContext ctx, float x, float y, float w, float h,
                                        int topLeft, int topRight, int bottomRight, int bottomLeft) {
        fillRoundGradient(ctx, x, y, w, h, 0f, topLeft, topRight, bottomRight, bottomLeft);
    }

    /**
     * Thick rounded border drawn via TRIANGLE_STRIP (never uses 1px GL lines).
     */
    public static void drawRoundBorder(DrawContext ctx, float x, float y, float w, float h,
                                       float radius, float thickness, int color) {
        drawRoundGradientBorder(ctx, x, y, w, h, radius, thickness, color, color, color, color);
    }

    /**
     * Thick rounded border with smooth 4-corner gradient via TRIANGLE_STRIP.
     */
    public static void drawRoundGradientBorder(DrawContext ctx, float x, float y, float w, float h,
                                               float radius, float thickness,
                                               int topLeft, int topRight, int bottomRight, int bottomLeft) {
        if (w <= 0f || h <= 0f || thickness <= 0f) return;
        if (((topLeft | topRight | bottomRight | bottomLeft) >>> 24) == 0) return;

        float rOut = clamp(radius, 0f, Math.min(w, h) * 0.5f);
        float t = Math.min(thickness, Math.min(w, h) * 0.5f);
        float rIn = Math.max(0f, rOut - t);
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();

        float[] cx = {x + w - rOut, x + w - rOut, x + rOut, x + rOut};
        float[] cy = {y + rOut, y + h - rOut, y + h - rOut, y + rOut};
        float[] startAngles = {(float) (-Math.PI * 0.5), 0f, (float) (Math.PI * 0.5), (float) Math.PI};

        float inLeft = x + t;
        float inRight = x + w - t;
        float inTop = y + t;
        float inBottom = y + h - t;

        setup2D();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        float firstOx = 0, firstOy = 0, firstIx = 0, firstIy = 0;
        int firstColor = 0;
        boolean hasFirst = false;

        for (int c = 0; c < 4; c++) {
            float sa = startAngles[c];
            for (int i = 0; i <= CORNER_SEGMENTS; i++) {
                float angle = sa + (float) (Math.PI * 0.5) * ((float) i / CORNER_SEGMENTS);
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                float ox = cx[c] + cos * rOut;
                float oy = cy[c] + sin * rOut;
                float ix;
                float iy;
                if (rOut > t) {
                    ix = cx[c] + cos * rIn;
                    iy = cy[c] + sin * rIn;
                } else {
                    ix = clamp(cx[c] + cos * rIn, inLeft, inRight);
                    iy = clamp(cy[c] + sin * rIn, inTop, inBottom);
                }
                int col = bilerpColor(topLeft, topRight, bottomRight, bottomLeft, (ox - x) / w, (oy - y) / h);
                putVertex(buf, mat, ox, oy, col);
                putVertex(buf, mat, ix, iy, col);
                if (!hasFirst) {
                    firstOx = ox;
                    firstOy = oy;
                    firstIx = ix;
                    firstIy = iy;
                    firstColor = col;
                    hasFirst = true;
                }
            }
        }
        // Close strip cleanly
        if (hasFirst) {
            putVertex(buf, mat, firstOx, firstOy, firstColor);
            putVertex(buf, mat, firstIx, firstIy, firstColor);
        }

        drawBuilt(buf);
        teardown2D();
    }

    /**
     * Soft multi-ring outer shadow using hollow rounded border strips so translucent interiors stay clean.
     */
    public static void fillRoundShadow(DrawContext ctx, float x, float y, float w, float h,
                                       float radius, float blurSize, int color) {
        if (w <= 0f || h <= 0f || blurSize <= 0f || (color >>> 24) == 0) return;
        int baseAlpha = (color >>> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;
        int layers = 6;
        float step = blurSize / layers;
        for (int i = 0; i < layers; i++) {
            float spread = (i + 1) * step;
            float falloff = 1.0f - (float) i / layers;
            int alpha = Math.round(baseAlpha * falloff * falloff * 0.48f);
            if (alpha <= 1) continue;
            int layerCol = (alpha << 24) | rgb;
            drawRoundBorder(ctx, x - spread, y - spread, w + spread * 2f, h + spread * 2f,
                    radius + spread, step + 0.6f, layerCol);
        }
    }

    /**
     * Smooth filled circle via TRIANGLE_FAN.
     */
    public static void fillCircle(DrawContext ctx, float cx, float cy, float radius, int segments, int color) {
        if (radius <= 0f || (color >>> 24) == 0) return;
        int segs = Math.max(12, segments);
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();
        setup2D();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        putVertex(buf, mat, cx, cy, color);
        for (int i = 0; i <= segs; i++) {
            float a = (float) (Math.PI * 2.0 * i / segs);
            putVertex(buf, mat, cx + (float) Math.cos(a) * radius, cy + (float) Math.sin(a) * radius, color);
        }
        drawBuilt(buf);
        teardown2D();
    }

    /**
     * Smooth circular ring arc via TRIANGLE_STRIP with gradient color sweep.
     */
    public static void drawRingArc(DrawContext ctx, float cx, float cy, float radius, float thickness,
                                   float startAngleRad, float sweepAngleRad, int segments,
                                   int startColor, int endColor) {
        if (radius <= 0f || thickness <= 0f || Math.abs(sweepAngleRad) < 0.001f) return;
        int segs = Math.max(8, segments);
        float rOut = radius + thickness * 0.5f;
        float rIn = Math.max(0f, radius - thickness * 0.5f);
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();

        setup2D();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segs; i++) {
            float t = (float) i / segs;
            float a = startAngleRad + sweepAngleRad * t;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            int col = lerpColor(startColor, endColor, t);
            putVertex(buf, mat, cx + cos * rOut, cy + sin * rOut, col);
            putVertex(buf, mat, cx + cos * rIn, cy + sin * rIn, col);
        }
        drawBuilt(buf);
        teardown2D();
    }

    /**
     * Draws a crisp faceted geometric crystal emblem matching the Aetheris Client icon.
     * Procedural vector rendering ensures sharp quality before textures load (SplashOverlay) and on Zalith/GLES.
     */
    public static void drawAetherisCrystal(DrawContext ctx, float cx, float cy, float size, long timeMs) {
        double phase = timeMs * 0.003;
        float pulse = (float) (0.5 + 0.5 * Math.sin(phase));
        float scale = 0.94f + pulse * 0.08f;
        float s = size * scale;

        int cyan = AetherisTheme.accentPrimary();
        int violet = AetherisTheme.accentSecondary();

        // Pulsing halo glow rings
        fillCircle(ctx, cx, cy, s * 1.45f, 32, AetherisTheme.withAlpha(cyan, 0.07f + pulse * 0.06f));
        fillCircle(ctx, cx, cy, s * 1.05f, 28, AetherisTheme.withAlpha(violet, 0.10f + pulse * 0.07f));

        // Rotating orbital arc accents
        float rot = (float) ((timeMs * 0.0014) % (Math.PI * 2.0));
        drawRingArc(ctx, cx, cy, s * 1.24f, Math.max(1.8f, s * 0.075f), rot, (float) (Math.PI * 1.15), 32,
                AetherisTheme.withAlpha(cyan, 0.9f), AetherisTheme.withAlpha(violet, 0.15f));
        drawRingArc(ctx, cx, cy, s * 1.24f, Math.max(1.8f, s * 0.075f), rot + (float) Math.PI, (float) (Math.PI * 0.75), 24,
                AetherisTheme.withAlpha(violet, 0.9f), AetherisTheme.withAlpha(cyan, 0.15f));

        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();
        setup2D();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        // Outer faceted diamond (4 quadrants for clean crisp bevel shading)
        float topY = cy - s;
        float botY = cy + s;
        float leftX = cx - s * 0.76f;
        float rightX = cx + s * 0.76f;

        // Top-left facet (bright cyan)
        putTri(buf, mat, cx, cy, cyan, cx, topY, AetherisTheme.TEXT_PRIMARY, leftX, cy, cyan);
        // Top-right facet (cyan -> violet)
        putTri(buf, mat, cx, cy, violet, rightX, cy, violet, cx, topY, cyan);
        // Bottom-left facet (mid cyan-blue)
        putTri(buf, mat, cx, cy, AetherisRender.lerpColor(cyan, violet, 0.35f), leftX, cy, cyan, cx, botY, violet);
        // Bottom-right facet (deep violet)
        putTri(buf, mat, cx, cy, violet, cx, botY, AetherisTheme.withAlpha(violet, 0.9f), rightX, cy, AetherisRender.lerpColor(violet, cyan, 0.25f));

        // Bright inner diamond core
        float cs = s * 0.44f;
        float cTopY = cy - cs;
        float cBotY = cy + cs;
        float cLeftX = cx - cs * 0.76f;
        float cRightX = cx + cs * 0.76f;
        int coreWhite = AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, 0.85f + pulse * 0.15f);

        putTri(buf, mat, cx, cy, coreWhite, cx, cTopY, cyan, cLeftX, cy, coreWhite);
        putTri(buf, mat, cx, cy, coreWhite, cRightX, cy, violet, cx, cTopY, cyan);
        putTri(buf, mat, cx, cy, coreWhite, cLeftX, cy, cyan, cx, cBotY, violet);
        putTri(buf, mat, cx, cy, coreWhite, cx, cBotY, violet, cRightX, cy, violet);

        drawBuilt(buf);
        teardown2D();
    }

    /**
     * Subtle animated ambient backdrop used on full-screen Aetheris menus.
     */
    public static void drawAmbientBackdrop(DrawContext ctx, float w, float h, boolean overWorld) {
        if (overWorld) {
            fillRectGradient(ctx, 0, 0, w, h,
                    AetherisTheme.BACKDROP_DIM,
                    AetherisTheme.BACKDROP_DIM,
                    AetherisTheme.BACKDROP_DIM,
                    AetherisTheme.BACKDROP_DIM);
        } else {
            fillRectGradient(ctx, 0, 0, w, h,
                    AetherisTheme.BACKDROP_SPLASH_A,
                    0xFF080E1E,
                    AetherisTheme.BACKDROP_SPLASH_B,
                    0xFF070C1A);
        }

        // Subtle breathing corner ambient glows
        float pulse = (float) (0.5 + 0.5 * Math.sin(Util.getMeasuringTimeMs() * 0.0014));
        float glowR = Math.min(w, h) * 0.48f;
        fillCircle(ctx, w * 0.12f, h * 0.16f, glowR, 28,
                AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), (overWorld ? 0.02f : 0.06f) + pulse * (overWorld ? 0.01f : 0.025f)));
        fillCircle(ctx, w * 0.88f, h * 0.84f, glowR * 1.1f, 28,
                AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), (overWorld ? 0.02f : 0.07f) + (1f - pulse) * (overWorld ? 0.01f : 0.025f)));
    }

    /**
     * Draws a crisp horizontal cyan-to-violet gradient accent bar (quad, never 1px GL line).
     */
    public static void drawAccentBar(DrawContext ctx, float x, float y, float w, float h) {
        int c1 = AetherisTheme.accentPrimary();
        int c2 = AetherisTheme.accentSecondary();
        fillRoundGradient(ctx, x, y, w, h, h * 0.5f, c1, c2, c2, c1);
    }

    /**
     * Draws a uniform 8x8 crisp vector icon inside AetherisButton (zero broken Unicode glyphs).
     */
    public static void drawMiniIcon(DrawContext ctx, int iconId, float x, float y, float size, int color) {
        if (iconId <= 0 || size <= 0f || (color >>> 24) == 0) return;
        float cx = x + size * 0.5f;
        float cy = y + size * 0.5f;
        float r = size * 0.45f;
        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();

        switch (iconId) {
            case 1 -> { // PLAY triangle
                setup2D();
                BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
                putTri(buf, mat, x + size * 0.22f, y + size * 0.12f, color,
                        x + size * 0.22f, y + size * 0.88f, color,
                        x + size * 0.86f, cy, color);
                drawBuilt(buf);
                teardown2D();
            }
            case 2 -> { // GLOBE ring + crosshair
                drawRingArc(ctx, cx, cy, r * 0.92f, 1.15f, 0f, (float) (Math.PI * 2.0), 18, color, color);
                fillRoundRect(ctx, cx - r * 0.85f, cy - 0.55f, r * 1.7f, 1.1f, 0.5f, color);
                fillRoundRect(ctx, cx - 0.55f, cy - r * 0.85f, 1.1f, r * 1.7f, 0.5f, color);
            }
            case 3 -> { // MODULES 2x2 grid
                float cell = size * 0.36f;
                float gap = size - cell * 2f;
                fillRoundRect(ctx, x, y, cell, cell, 0.8f, color);
                fillRoundRect(ctx, x + cell + gap, y, cell, cell, 0.8f, color);
                fillRoundRect(ctx, x, y + cell + gap, cell, cell, 0.8f, color);
                fillRoundRect(ctx, x + cell + gap, y + cell + gap, cell, cell, 0.8f, color);
            }
            case 4 -> { // COSMETICS 4-point diamond star
                setup2D();
                BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
                float mid = size * 0.16f;
                putTri(buf, mat, cx, y, color, cx - mid, cy, color, cx + mid, cy, color);
                putTri(buf, mat, cx, y + size, color, cx + mid, cy, color, cx - mid, cy, color);
                putTri(buf, mat, x, cy, color, cx, cy + mid, color, cx, cy - mid, color);
                putTri(buf, mat, x + size, cy, color, cx, cy - mid, color, cx, cy + mid, color);
                drawBuilt(buf);
                teardown2D();
            }
            case 5 -> { // MODS stacked layers
                fillRoundRect(ctx, x + 0.5f, y + 0.6f, size - 1f, size * 0.34f, 0.8f, color);
                drawRoundBorder(ctx, x + 0.5f, y + size * 0.54f, size - 1f, size * 0.36f, 0.8f, 1.0f, color);
            }
            case 6 -> { // GEAR ring + 4 cardinal ticks
                drawRingArc(ctx, cx, cy, r * 0.68f, 1.4f, 0f, (float) (Math.PI * 2.0), 16, color, color);
                fillRoundRect(ctx, cx - 0.7f, y, 1.4f, size * 0.24f, 0.4f, color);
                fillRoundRect(ctx, cx - 0.7f, y + size * 0.76f, 1.4f, size * 0.24f, 0.4f, color);
                fillRoundRect(ctx, x, cy - 0.7f, size * 0.24f, 1.4f, 0.4f, color);
                fillRoundRect(ctx, x + size * 0.76f, cy - 0.7f, size * 0.24f, 1.4f, 0.4f, color);
            }
            case 7 -> { // VIDEO monitor frame + base
                drawRoundBorder(ctx, x + 0.3f, y + 0.8f, size - 0.6f, size * 0.62f, 1.0f, 1.1f, color);
                fillRoundRect(ctx, cx - size * 0.24f, y + size * 0.80f, size * 0.48f, 1.2f, 0.5f, color);
            }
            case 8 -> { // QUIT X cross
                float t = 0.75f;
                setup2D();
                BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
                // Diagonal \
                putTri(buf, mat, x + 1f - t, y + 1f + t, color, x + size - 1f - t, y + size - 1f + t, color, x + size - 1f + t, y + size - 1f - t, color);
                putTri(buf, mat, x + 1f - t, y + 1f + t, color, x + size - 1f + t, y + size - 1f - t, color, x + 1f + t, y + 1f - t, color);
                // Diagonal /
                putTri(buf, mat, x + size - 1f - t, y + 1f - t, color, x + 1f - t, y + size - 1f - t, color, x + 1f + t, y + size - 1f + t, color);
                putTri(buf, mat, x + size - 1f - t, y + 1f - t, color, x + 1f + t, y + size - 1f + t, color, x + size - 1f + t, y + 1f + t, color);
                drawBuilt(buf);
                teardown2D();
            }
            default -> {}
        }
    }

    /**
     * Emits a solid axis-aligned quad into an active POSITION_COLOR QUADS BufferBuilder.
     */
    public static BufferBuilder beginQuads() {
        setup2D();
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    }

    public static void putQuad(BufferBuilder buf, Matrix4f mat, float x, float y, float w, float h, int color) {
        putVertex(buf, mat, x, y + h, color);
        putVertex(buf, mat, x + w, y + h, color);
        putVertex(buf, mat, x + w, y, color);
        putVertex(buf, mat, x, y, color);
    }

    public static void endQuads(BufferBuilder buf) {
        drawBuilt(buf);
        teardown2D();
    }

    private static void putTri(BufferBuilder buf, Matrix4f mat,
                               float x1, float y1, int c1,
                               float x2, float y2, int c2,
                               float x3, float y3, int c3) {
        putVertex(buf, mat, x1, y1, c1);
        putVertex(buf, mat, x2, y2, c2);
        putVertex(buf, mat, x3, y3, c3);
    }

    @FunctionalInterface
    private interface ColorSampler {
        int sample(float vx, float vy);
    }

    private static void emitRoundPerimeter(BufferBuilder buf, Matrix4f mat,
                                           float x, float y, float w, float h, float r,
                                           int segs, ColorSampler sampler) {
        float[] cx = {x + w - r, x + w - r, x + r, x + r};
        float[] cy = {y + r, y + h - r, y + h - r, y + r};
        float[] startAngles = {(float) (-Math.PI * 0.5), 0f, (float) (Math.PI * 0.5), (float) Math.PI};

        float firstX = 0, firstY = 0;
        int firstColor = 0;
        boolean hasFirst = false;

        for (int c = 0; c < 4; c++) {
            float sa = startAngles[c];
            for (int i = 0; i <= segs; i++) {
                float angle = sa + (float) (Math.PI * 0.5) * ((float) i / segs);
                float vx = cx[c] + (float) Math.cos(angle) * r;
                float vy = cy[c] + (float) Math.sin(angle) * r;
                int col = sampler.sample(vx, vy);
                putVertex(buf, mat, vx, vy, col);
                if (!hasFirst) {
                    firstX = vx;
                    firstY = vy;
                    firstColor = col;
                    hasFirst = true;
                }
            }
        }
        if (hasFirst) {
            putVertex(buf, mat, firstX, firstY, firstColor);
        }
    }
}
