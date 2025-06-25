package org.eris.utils.fontRender;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.eris.modules.impl.render.HUD;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.render.GradientUtil;
import org.eris.utils.render.RenderUtil;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class AWTFontRenderer extends FontRenderer implements MinecraftInstance,AutoCloseable {
    private final byte[][] charWidth = new byte[256][];
    private final int[] textures = new int[256];
    private final FontRenderContext context = new FontRenderContext(new AffineTransform(), true, true);
    private final Font font;
    private final Font backupFont;
    private final int fontWidth;
    private final int fontHeight;
    private int textureWidth = 0;
    private int textureHeight = 0;
    private static final int[] colorCode = new int[32];

    public AWTFontRenderer(Font font) {
        super(mc.gameSettings, new ResourceLocation("textures/font/ascii.png"), mc.getTextureManager(), false);
        this.font = font;
        this.backupFont = new Font(Font.SANS_SERIF, font.getStyle(), font.getSize());
        Arrays.fill(this.textures, -1);
        Rectangle2D fontBounds = font.getMaxCharBounds(this.context);
        this.fontWidth = (int) Math.ceil(fontBounds.getWidth());
        this.fontHeight = (int) Math.ceil(fontBounds.getHeight());
        this.textureWidth = this.resizeToOpenGLSupportResolution(this.fontWidth * 16);
        this.textureHeight = this.resizeToOpenGLSupportResolution(this.fontHeight * 16);
    }

    @Override
    public final int getHeight() {
        return fontHeight / 2;
    }

    @Override
    public float getMiddleOfBox(float height) {
        return height / 2f - getHeight() / 2f;
    }

    public int drawString(String str, float x, float y, int color) {
        return drawString(str, x, y, color, false);
    }

    @Override
    public final int drawStringWithShadow(String string, float x, float y, int color) {
        this.drawString(string, x + 0.5f, y + 0.5f, color, true);
        return this.drawString(string, x, y, color);
    }

    public final float drawCenteredString(String text, float x, float y, int color) {
        return drawString(text, x - (float) getStringWidth(text) / 2, y, color);
    }

    public void drawStringDynamic(String text, double x, double y, int tick1, int tick2) {
        drawStringDynamic(text, (float) x, (float) y, tick1, tick2, 1);
    }

    public void drawStringDynamic(String text, float x, float y, int tick1, int tick2, float alpha) {
        drawStringDynamic(text, x, y, tick1, tick2, alpha, false);
    }

    public void drawStringDynamic(String text, float x, float y, int tick1, int tick2, float alpha, boolean darker) {
        GradientUtil.applyGradientHorizontal(x, y, (float) getStringWidth(text), getHeight(), alpha, darker ? HUD.color(tick1).darker() : HUD.color(tick1), darker ? HUD.color(tick2).darker() : HUD.color(tick2), () -> {
            RenderUtil.setAlphaLimit(0);
            drawString(text, x, y, -1);
        });
    }

    @Override
    public final int drawString(String str, float x, float y, int color, boolean darken) {
        y = y - 2;
        x *= 2;
        y *= 2;
        y -= 2;
        int offset = 0;

        if (darken) {
            color = (color & 0xFCFCFC) >> 2 | color & 0xFF000000;
        }

        float r, g, b, a;
        r = (color >> 16 & 0xFF) / 255f;
        g = (color >> 8 & 0xFF) / 255f;
        b = (color & 0xFF) / 255f;
        a = (color >> 24 & 0xFF) / 255f;

        if (a == 0) {
            a = 1;
        }

        GlStateManager.color(r, g, b, a);
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.5, 0.5, 0.5);

        char[] chars = str.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char chr = chars[i];

            if (chr == '§' && i != chars.length - 1) {
                color = "0123456789abcdef".indexOf(chars[++i]);

                if (color != -1) {
                    if (darken) {
                        color |= 0x10;
                    }
                    color = colorCode[color];
                    r = (color >> 16 & 0xFF) / 255f;
                    g = (color >> 8 & 0xFF) / 255f;
                    b = (color & 0xFF) / 255f;
                    GlStateManager.color(r, g, b, a);
                }
                continue;
            }

            offset += drawChar(chr, x + offset, y);
        }

        GlStateManager.popMatrix();
        return offset;
    }

    @Override
    public final int getStringWidth(String text) {
        if (text == null) {
            return 0;
        }
        int width = 0;
        char[] currentData = text.toCharArray();

        int size = text.length();
        int i = 0;
        while (i < size) {
            char chr = currentData[i];

            char character = text.charAt(i);
            if (character == '§') {
                ++i;
            } else {
                width += getOrGenerateCharWidthMap(chr >> 8)[chr & 0xFF];
            }
            ++i;
        }
        return width / 2;
    }

    @Override
    public String trimStringToWidth(String text, int width) {
        return this.trimStringToWidth(text, width, false);
    }

    @Override
    public String trimStringToWidth(String string, int width, boolean reverse) {
        StringBuilder stringbuilder = new StringBuilder();
        int currentWidth = 0;
        int index = reverse ? string.length() - 1 : 0;
        int step = reverse ? -1 : 1;
        boolean isFormatCode = false;
        boolean isBoldStyle = false;

        for (int i = index; i >= 0 && i < string.length() && currentWidth < width; i += step) {
            char c = string.charAt(i);
            int charWidth = this.getStringWidth(String.valueOf(c));

            if (isFormatCode) {
                isFormatCode = false;
                if (c != 'l' && c != 'L') {
                    if (c == 'r' || c == 'R') {
                        isBoldStyle = false;
                    }
                } else {
                    isBoldStyle = true;
                }
            } else if (charWidth < 0) {
                isFormatCode = true;
            } else {
                currentWidth += charWidth;
                if (isBoldStyle) {
                    ++currentWidth;
                }
            }

            if (currentWidth > width) {
                break;
            }

            if (reverse) {
                stringbuilder.insert(0, c);
            } else {
                stringbuilder.append(c);
            }
        }

        return stringbuilder.toString();
    }

    private int drawChar(char chr, float x, float y) {
        int region = chr >> 8;
        int id = chr & 0xFF;
        int xTexCoord = (id & 0xF) * fontWidth;
        int yTexCoord = (id >> 4) * (fontHeight + 5);
        int width = getOrGenerateCharWidthMap(region)[id];

        GlStateManager.bindTexture(getOrGenerateCharTexture(region));
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2d(wrapTextureCoord(xTexCoord, textureWidth), wrapTextureCoord(yTexCoord, textureHeight));
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2d(wrapTextureCoord(xTexCoord, textureWidth), wrapTextureCoord(yTexCoord + fontHeight, textureHeight));
        GL11.glVertex2f(x, y + fontHeight);
        GL11.glTexCoord2d(wrapTextureCoord(xTexCoord + width, textureWidth), wrapTextureCoord(yTexCoord + fontHeight, textureHeight));
        GL11.glVertex2f(x + width, y + fontHeight);
        GL11.glTexCoord2d(wrapTextureCoord(xTexCoord + width, textureWidth), wrapTextureCoord(yTexCoord, textureHeight));
        GL11.glVertex2f(x + width, y);
        GL11.glEnd();

        return width;
    }

    private int getOrGenerateCharTexture(int id) {
        if (textures[id] == -1) {
            return textures[id] = generateCharTexture(id);
        }
        return textures[id];
    }

    private int generateCharTexture(int id) {
        int textureId = GL11.glGenTextures();
        int offset = id << 8;
        BufferedImage img = new BufferedImage(textureWidth, textureHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = (Graphics2D) img.getGraphics();

        g.setColor(new Color(255, 255, 255, 1));
        g.fillRect(0, 0, textureWidth, textureHeight);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                char c = (char) ((y << 4 | x) | offset);
                final String chr = String.valueOf(c);

                if (font.canDisplay(c)) {
                    g.setFont(font);
                    g.setColor(Color.WHITE);
                    FontMetrics metrics = g.getFontMetrics();
                    g.drawString(chr, x * fontWidth, y * (fontHeight + 5) + metrics.getAscent());
                } else {
                    g.setFont(backupFont);
                    g.setColor(Color.WHITE);
                    FontMetrics metrics = g.getFontMetrics();
                    g.drawString(chr, x * fontWidth, y * (fontHeight + 5) + metrics.getAscent());
                    g.setFont(font);
                }
            }
        }

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, textureWidth, textureHeight, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, this.imageToBuffer(img));

        return textureId;
    }

    private byte[] getOrGenerateCharWidthMap(int id) {
        if (charWidth[id] == null) {
            return charWidth[id] = generateCharWidthMap(id);
        }

        return charWidth[id];
    }

    private double wrapTextureCoord(int coord, int size) {
        return coord / (double) size;
    }

    private int resizeToOpenGLSupportResolution(int size) {
        int power = 0;
        while (size > 1 << power) {
            power++;
        }
        return 1 << power;
    }

    private byte[] generateCharWidthMap(int id) {
        int offset = id << 8;
        byte[] widthMap = new byte[256];

        for (int i = 0; i < widthMap.length; i++) {
            char c = (char) (i | offset);
            if (font.canDisplay(c)) {
                widthMap[i] = (byte) this.font.getStringBounds(String.valueOf(c), context).getWidth();
            } else {
                widthMap[i] = (byte) this.backupFont.getStringBounds(String.valueOf(c), context).getWidth();
            }
        }

        return widthMap;
    }

    private ByteBuffer imageToBuffer(BufferedImage img) {
        int[] arr = img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth());
        ByteBuffer buf = ByteBuffer.allocateDirect(4 * arr.length);

        for (int i : arr) {
            buf.putInt(i << 8 | i >> 24 & 0xFF);
        }

        return buf.flip();
    }

    @Override
    public void close() {
        for (int textureId : textures) {
            if (textureId != -1) {
                GL11.glDeleteTextures(textureId);
            }
        }
    }

    static {
        for (int i = 0; i < 32; ++i) {
            int base = (i >> 3 & 1) * 85;
            int r = (i >> 2 & 1) * 170 + base;
            int g = (i >> 1 & 1) * 170 + base;
            int b = (i & 1) * 170 + base;
            if (i == 6) {
                r += 85;
            }

            if (i >= 16) {
                r /= 4;
                g /= 4;
                b /= 4;
            }

            colorCode[i] = (r & 255) << 16 | (g & 255) << 8 | b & 255;
        }
    }
}
