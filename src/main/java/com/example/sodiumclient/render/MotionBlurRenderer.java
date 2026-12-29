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
 * Feedback-loop-free framebuffer accumulation Motion Blur renderer for PC and Zalith/MobileGlues/LTW.
 * Strictly executes after renderWorld and before HUD rendering, with exact 0..1 QUAD UVs,
 * GL_CLAMP_TO_EDGE + GL_LINEAR filtering, glBlitFramebuffer copy, full GL state restoration,
 * and Mobile-Safe Mode GL error checking.
 */
public final class MotionBlurRenderer {
    private static SimpleFramebuffer prevFrame;
    private static int lastW = -1;
    private static int lastH = -1;
    private static boolean initialized = false;
    private static boolean pausedByGlError = false;
    private static final int[] PREV_VIEWPORT = new int[4];

    private MotionBlurRenderer() {}

    public static void resetErrorPause() {
        pausedByGlError = false;
    }

    public static void release() {
        if (prevFrame != null) {
            prevFrame.delete();
            prevFrame = null;
        }
        lastW = -1;
        lastH = -1;
        initialized = false;
        pausedByGlError = false;
    }

    public static void render(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null || !SodiumClientMod.CONFIG.isEnabled("motion_blur")) {
            if (prevFrame != null) {
                release();
            }
            return;
        }

        if (pausedByGlError && SodiumClientMod.CONFIG.mobileSafeMode) {
            return;
        }

        Framebuffer main = client.getFramebuffer();
        if (main == null || client.getWindow() == null) {
            return;
        }

        int winW = client.getWindow().getFramebufferWidth();
        int winH = client.getWindow().getFramebufferHeight();
        int w = Math.min(winW, main.textureWidth);
        int h = Math.min(winH, main.textureHeight);
        if (w <= 0 || h <= 0) {
            return;
        }

        boolean mobileSafe = SodiumClientMod.CONFIG.mobileSafeMode;
        if (mobileSafe) {
            // Drain unrelated pre-existing GL errors so we only react to our own FBO/blit errors
            while (GL11.glGetError() != GL11.GL_NO_ERROR) {
                // discard stale error flags
            }
        }

        // Allocate/resize dedicated prevFrame only when framebuffer dimensions change
        if (prevFrame == null || winW != lastW || winH != lastH || prevFrame.textureWidth != w || prevFrame.textureHeight != h) {
            if (prevFrame != null) {
                prevFrame.delete();
            }
            prevFrame = new SimpleFramebuffer(w, h, false, MinecraftClient.IS_SYSTEM_MAC);
            prevFrame.setClearColor(0f, 0f, 0f, 0f);
            prevFrame.clear(MinecraftClient.IS_SYSTEM_MAC);

            GlStateManager._bindTexture(prevFrame.getColorAttachment());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._bindTexture(0);

            lastW = winW;
            lastH = winH;
            initialized = false;
            pausedByGlError = false;
            main.beginWrite(false);
        }

        // Backup viewport, projection matrix, and modelView stack before touching GL state
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, PREV_VIEWPORT);
        RenderSystem.backupProjectionMatrix();
        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
        mvStack.pushMatrix();
        mvStack.identity();
        RenderSystem.applyModelViewMatrix();

        try {
            if (!initialized) {
                // First frame after alloc/resize: seed prevFrame without blending garbage
                copyMainToPrev(main, w, h);
                initialized = true;
            } else {
                // Step 1: Blend prevFrame onto main using identity 2D ortho projection and 0..1 QUAD UVs
                float blurStrength = Math.max(0.05f, Math.min(0.75f, SodiumClientMod.CONFIG.motionBlurStrength));
                int alphaByte = Math.round(blurStrength * 255.0f);

                main.beginWrite(true);
                RenderSystem.viewport(0, 0, w, h);
                Matrix4f ortho = new Matrix4f().setOrtho(0.0f, (float) w, (float) h, 0.0f, -1.0f, 1.0f);
                RenderSystem.setProjectionMatrix(ortho, VertexSorter.BY_Z);

                RenderSystem.disableDepthTest();
                RenderSystem.depthMask(false);
                RenderSystem.disableCull();
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                RenderSystem.setShaderTexture(0, prevFrame.getColorAttachment());
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

                BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
                // Exact 4 vertices in 2D top-down ortho -> OpenGL bottom-up texture UVs
                buf.vertex(0.0f, (float) h, 0.0f).texture(0.0f, 0.0f).color(255, 255, 255, alphaByte);
                buf.vertex((float) w, (float) h, 0.0f).texture(1.0f, 0.0f).color(255, 255, 255, alphaByte);
                buf.vertex((float) w, 0.0f, 0.0f).texture(1.0f, 1.0f).color(255, 255, 255, alphaByte);
                buf.vertex(0.0f, 0.0f, 0.0f).texture(0.0f, 1.0f).color(255, 255, 255, alphaByte);
                BuiltBuffer built = buf.endNullable();
                if (built != null) {
                    BufferRenderer.drawWithGlobalProgram(built);
                }

                // Strictly unbind prevFrame texture before blitting into prevFrame
                RenderSystem.setShaderTexture(0, 0);
                GlStateManager._bindTexture(0);

                // Step 2: Copy newly blended main framebuffer into prevFrame via glBlitFramebuffer
                if (!mobileSafe || GL11.glGetError() == GL11.GL_NO_ERROR) {
                    copyMainToPrev(main, w, h);
                } else {
                    pausedByGlError = true;
                    SodiumClientMod.LOGGER.warn("Aetheris Motion Blur paused after GL error during draw (Mobile-Safe Mode).");
                }
            }

            if (mobileSafe && !pausedByGlError) {
                int postErr = GL11.glGetError();
                if (postErr != GL11.GL_NO_ERROR) {
                    pausedByGlError = true;
                    SodiumClientMod.LOGGER.warn("Aetheris Motion Blur paused after GL error 0x{} during blit (Mobile-Safe Mode).",
                            Integer.toHexString(postErr));
                }
            }
        } finally {
            // Step 3: Always restore all GL/RenderSystem state cleanly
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

            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, 0);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, 0);
            main.beginWrite(false);
            RenderSystem.viewport(PREV_VIEWPORT[0], PREV_VIEWPORT[1], PREV_VIEWPORT[2], PREV_VIEWPORT[3]);
        }
    }

    private static void copyMainToPrev(Framebuffer main, int w, int h) {
        RenderSystem.setShaderTexture(0, 0);
        GlStateManager._bindTexture(0);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, prevFrame.fbo);
        GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, 0);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, 0);
    }
}
