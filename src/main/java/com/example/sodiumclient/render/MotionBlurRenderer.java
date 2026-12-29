package com.example.sodiumclient.render;

import com.example.sodiumclient.SodiumClientMod;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/**
 * Dual-quad half-resolution Motion Blur renderer built specifically for PC + Android/Zalith
 * (MobileGlues/LTW). Avoids glBlitFramebuffer entirely and reports live FBO status.
 */
public final class MotionBlurRenderer {
    private static SimpleFramebuffer prevFrame;
    private static int lastPrevW = -1;
    private static int lastPrevH = -1;
    private static boolean initialized = false;
    private static boolean hadGuiOpen = false;
    private static boolean pausedByGlError = false;
    private static volatile String fboStatus = "FBO: OFF";

    private MotionBlurRenderer() {}

    public static String getFboStatus() {
        if (SodiumClientMod.CONFIG == null || !SodiumClientMod.CONFIG.isEnabled("motion_blur")) {
            return "FBO: OFF";
        }
        return fboStatus;
    }

    public static void resetErrorPause() {
        pausedByGlError = false;
        initialized = false;
        if (SodiumClientMod.CONFIG != null && !SodiumClientMod.CONFIG.isEnabled("motion_blur")) {
            fboStatus = "FBO: OFF";
        }
    }

    public static void release() {
        if (prevFrame != null) {
            prevFrame.delete();
            prevFrame = null;
        }
        lastPrevW = -1;
        lastPrevH = -1;
        initialized = false;
        pausedByGlError = false;
        fboStatus = "FBO: OFF";
    }

    public static void render(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null
                || !SodiumClientMod.CONFIG.isEnabled("motion_blur")) {
            if (prevFrame != null || !"FBO: OFF".equals(fboStatus)) {
                release();
            }
            return;
        }

        boolean mobileSafe = SodiumClientMod.CONFIG.mobileSafeMode;
        if (pausedByGlError && mobileSafe) {
            return;
        }

        Framebuffer main = client.getFramebuffer();
        if (main == null || client.getWindow() == null) {
            return;
        }

        int mainW = Math.min(client.getWindow().getFramebufferWidth(), main.textureWidth);
        int mainH = Math.min(client.getWindow().getFramebufferHeight(), main.textureHeight);
        if (mainW <= 0 || mainH <= 0) {
            return;
        }

        // Half-resolution accumulation buffer: smoother blur and lower mobile GPU fill cost
        int prevW = Math.max(1, mainW / 2);
        int prevH = Math.max(1, mainH / 2);

        // Drain stale unrelated GL errors before allocating or drawing
        while (GL11.glGetError() != GL11.GL_NO_ERROR) {
            // discard unrelated pre-existing errors
        }

        // Allocate/resize half-res prevFrame only when dimensions change
        if (prevFrame == null || prevW != lastPrevW || prevH != lastPrevH) {
            if (prevFrame != null) {
                prevFrame.delete();
            }
            prevFrame = new SimpleFramebuffer(prevW, prevH, false, MinecraftClient.IS_SYSTEM_MAC);
            prevFrame.setClearColor(0f, 0f, 0f, 0f);
            prevFrame.clear(MinecraftClient.IS_SYSTEM_MAC);

            GlStateManager._bindTexture(prevFrame.getColorAttachment());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._bindTexture(0);

            // Verify FBO completeness immediately
            prevFrame.beginWrite(false);
            int status = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
            main.beginWrite(false);

            lastPrevW = prevW;
            lastPrevH = prevH;
            initialized = false;
            pausedByGlError = false;

            if (status != GL30.GL_FRAMEBUFFER_COMPLETE) {
                fboStatus = String.format("FBO: ERR 0x%04X", status);
                if (mobileSafe) {
                    pausedByGlError = true;
                }
                return;
            }
        }

        boolean guiOpenNow = (client.currentScreen != null);
        boolean guiJustClosed = hadGuiOpen && !guiOpenNow;
        hadGuiOpen = guiOpenNow;

        RenderSystem.backupProjectionMatrix();
        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
        mvStack.pushMatrix();
        mvStack.identity();
        RenderSystem.applyModelViewMatrix();

        try {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

            if (!initialized || guiJustClosed) {
                // First frame after enable, resize, or closing a GUI: seed prevFrame (blend OFF)
                drawFullscreenQuad(prevFrame, prevW, prevH, main.getColorAttachment(), 255, false);
                initialized = true;
            } else {
                // Pass 1: Blend half-res prevFrame onto main (higher blurStrength = stronger ghosting)
                float blurStrength = Math.max(0.15f, Math.min(0.85f, SodiumClientMod.CONFIG.motionBlurStrength));
                int alphaByte = Math.round(blurStrength * 255.0f);
                drawFullscreenQuad(main, mainW, mainH, prevFrame.getColorAttachment(), alphaByte, true);

                // Pass 2: Copy newly blended main into half-res prevFrame (blend OFF, alpha = 1.0f)
                drawFullscreenQuad(prevFrame, prevW, prevH, main.getColorAttachment(), 255, false);
            }

            int err = GL11.glGetError();
            if (err != GL11.GL_NO_ERROR) {
                fboStatus = String.format("FBO: ERR 0x%04X", err);
                if (mobileSafe) {
                    pausedByGlError = true;
                    SodiumClientMod.LOGGER.warn("Motion Blur paused in Mobile-Safe Mode ({})", fboStatus);
                }
            } else {
                fboStatus = "FBO: OK";
            }
        } finally {
            RenderSystem.setShaderTexture(0, 0);
            GlStateManager._bindTexture(0);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();

            mvStack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();

            main.beginWrite(false);
            RenderSystem.viewport(0, 0, mainW, mainH);
        }
    }

    private static void drawFullscreenQuad(Framebuffer target, int targetW, int targetH,
                                           int sourceTexId, int alphaByte, boolean blend) {
        RenderSystem.setShaderTexture(0, 0);
        GlStateManager._bindTexture(0);

        target.beginWrite(false);
        RenderSystem.viewport(0, 0, targetW, targetH);
        Matrix4f ortho = new Matrix4f().setOrtho(0.0f, (float) targetW, (float) targetH, 0.0f, -1.0f, 1.0f);
        RenderSystem.setProjectionMatrix(ortho, VertexSorter.BY_Z);

        if (blend) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
        } else {
            RenderSystem.disableBlend();
        }

        RenderSystem.setShaderTexture(0, sourceTexId);
        GlStateManager._bindTexture(sourceTexId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);

        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        // Exact 0..1 UVs matching top-down ortho -> OpenGL bottom-up texture orientation
        buf.vertex(0.0f, (float) targetH, 0.0f).texture(0.0f, 0.0f).color(255, 255, 255, alphaByte);
        buf.vertex((float) targetW, (float) targetH, 0.0f).texture(1.0f, 0.0f).color(255, 255, 255, alphaByte);
        buf.vertex((float) targetW, 0.0f, 0.0f).texture(1.0f, 1.0f).color(255, 255, 255, alphaByte);
        buf.vertex(0.0f, 0.0f, 0.0f).texture(0.0f, 1.0f).color(255, 255, 255, alphaByte);
        BuiltBuffer built = buf.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.setShaderTexture(0, 0);
        GlStateManager._bindTexture(0);
    }
}
