package org.eris.utils.video;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.bytedeco.ffmpeg.global.avutil;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.eris.config.ConfigManager;
import org.eris.utils.MSTimer;
import org.eris.utils.msic.MinecraftInstance;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * @since 25/4/26
 * @author Jon_awa
 */
public class VideoPlayer implements MinecraftInstance {
    private int currentFrameID;
    private Frame currentFrame;
    private FFmpegFrameGrabber grabber;
    private final MSTimer timer = new MSTimer();

    public static File copyClientVideo() {
        String videoFilePath = ConfigManager.clientDir + File.separator + "background.mp4";
        InputStream inputStream = GuiMainMenu.class.getResourceAsStream("/assets/minecraft/client/video/background.mp4");
        File videoFile = new File(videoFilePath);

        if (!videoFile.exists()) {
            try {
                if (inputStream != null) {
                    Files.copy(inputStream, Paths.get(videoFilePath), StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Minecraft.logger.error("[VideoPlayer] Failed Copy Video", new NullPointerException());
                }
            } catch (IOException exception) {
                Minecraft.logger.error("[VideoPlayer] Failed Copy Video", exception);
            }
        }

        return videoFile;
    }

    public void init(File videoFile) {
        this.close();

        try {
            avutil.av_log_set_level(avutil.AV_LOG_ERROR);
            grabber = FFmpegFrameGrabber.createDefault(videoFile);
            grabber.start();
        } catch (FFmpegFrameGrabber.Exception e) {
            Minecraft.logger.error("[VideoPlayer] Could not initialize FFmpegFrameGrabber", e);
            grabber = null;
        }
    }

    public void render(int width, int height) {
        if (grabber == null) return;

        if (timer.hasTimePassed((long) (1000 / grabber.getVideoFrameRate()), true)) {
            try {
                currentFrame = grabber.grabImage();

                if (currentFrame == null) {
                    grabber.setVideoTimestamp(0);
                    currentFrame = grabber.grabImage();
                }

                if (currentFrame != null) {
                    GL11.glDeleteTextures(currentFrameID);
                    int texID = GlStateManager.generateTexture();
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D, texID);
                    GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                    GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                    GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, currentFrame.imageWidth, currentFrame.imageHeight, 0, GL12.GL_BGR, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) currentFrame.image[0]);
                    currentFrameID = texID;
                }
            } catch (Exception e) {
                Minecraft.logger.error("[VideoPlayer] Failed to get the current frame", e);
            }
        }

        if (currentFrameID != 0 && currentFrame != null) {
            int videoWidth = currentFrame.imageWidth;
            int videoHeight = currentFrame.imageHeight;

            float widthRatio = (float) width / videoWidth;
            float heightRatio = (float) height / videoHeight;
            float scale = Math.max(widthRatio, heightRatio);

            int scaledWidth = (int) (videoWidth * scale);
            int scaledHeight = (int) (videoHeight * scale);

            int srcX = 0;
            int srcY = 0;
            int srcWidth = videoWidth;
            int srcHeight = videoHeight;

            if (scaledWidth > width) {
                srcX = (int) ((scaledWidth - width) / (2 * scale));
                srcWidth = (int) (width / scale);
            } else if (scaledHeight > height) {
                srcY = (int) ((scaledHeight - height) / (2 * scale));
                srcHeight = (int) (height / scale);
            }

            float u = (float) srcX / videoWidth;
            float v = (float) srcY / videoHeight;
            float uMax = (float) (srcX + srcWidth) / videoWidth;
            float vMax = (float) (srcY + srcHeight) / videoHeight;

            GlStateManager.pushMatrix();
            GlStateManager.enableTexture2D();
            GlStateManager.bindTexture(currentFrameID);

            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldrenderer = tessellator.getWorldRenderer();

            worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
            worldrenderer.pos(0, height, 0).tex(u, vMax).endVertex();
            worldrenderer.pos(width, height, 0).tex(uMax, vMax).endVertex();
            worldrenderer.pos(width, 0, 0).tex(uMax, v).endVertex();
            worldrenderer.pos(0, 0, 0).tex(u, v).endVertex();
            tessellator.draw();

            GlStateManager.popMatrix();
        }
    }

    public void close() {
        try {
            if (grabber != null) {
                grabber.stop();
                grabber.close();
            }
        } catch (FrameGrabber.Exception e) {
            Minecraft.logger.error("[VideoPlayer] Error closing frame", e);
        } finally {
            grabber = null;
        }
    }
}
