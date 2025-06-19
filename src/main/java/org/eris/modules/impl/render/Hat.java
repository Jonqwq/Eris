package org.eris.modules.impl.render;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender3D;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ColorValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.client.MathUtil;
import org.eris.utils.render.GLUtil;
import org.lwjgl.opengl.GL11;

import java.awt.*;

import static org.lwjgl.opengl.GL11.*;

public class Hat extends Module {
    public final ModeValue mode = new ModeValue("Mode", new String[]{"Astolfo", "Sexy", "Fade", "Blend"}, "Sexy");
    public final NumberValue points = new NumberValue("Points", 30, 3, 180, 1);
    public final NumberValue size = new NumberValue("Size", 0.5f, 0.1, 3, 0.1);
    private final NumberValue offSetValue = new NumberValue("Off Set", 2000.0f, 0.0f, 5000.0f, 100.0f);
    public final ColorValue colorValue = new ColorValue("Color", new Color(255, 255, 255).getRGB(), () -> mode.is("Fade") || mode.is("Blend"));
    public final ColorValue secondColorValue = new ColorValue("Second Color", new Color(0, 0, 0).getRGB(), () -> mode.is("Blend"));
    public final ColorValue thirdColorValue = new ColorValue("Third Color", new Color(0, 0, 0).getRGB(), () -> mode.is("Blend"));
    public final BoolValue target = new BoolValue("Target", true);
    private final double[][] positions = new double[(int) (points.getMax() + 1)][2];
    private int lastPoints;
    private double lastSize;

    public Hat() {
        super("Hat", Category.Render);
    }

    private void computeChineseHatPoints(final int points, final double radius) {
        for (int i = 0; i <= points; i++) {
            final double circleX = radius * StrictMath.cos(i * Math.PI * 2 / points);
            final double circleZ = radius * StrictMath.sin(i * Math.PI * 2 / points);

            this.positions[i][0] = circleX;
            this.positions[i][1] = circleZ;
        }
    }

    private void addCircleVertices(final int points, final Color[] colors, final int alpha) {
        for (int i = 0; i <= points; i++) {
            final double[] pos = this.positions[i];
            final Color clr = colors[i];
            GL11.glColor4f(clr.getRed() / 255.0f, clr.getGreen() / 255.0f, clr.getBlue() / 255.0f, alpha / 255.0f);
            glVertex3d(pos[0], 0, pos[1]);
        }
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {

        if (this.lastSize != this.size.getValue() || this.lastPoints != this.points.getValue()) {
            this.lastSize = this.size.getValue();
            this.computeChineseHatPoints(this.lastPoints = this.points.getValue().intValue(), this.lastSize);
        }

        drawHat(event, mc.thePlayer);

//        if (!Client.instance.getFriendManager().getFriends().isEmpty())
//            for (Friend friend : Client.instance.getFriendManager().getFriends()) {
//                drawHat(event, mc.theWorld.getPlayerEntityByName(friend.getUsername()));
//            }
//
//        if (target.get() && !getModule(KillAura.class).targets.isEmpty())
//            for (EntityLivingBase target : getModule(KillAura.class).targets) {
//                if (target instanceof EntityPlayer)
//                    drawHat(event, (EntityPlayer) target);
//            }
    }

    public void drawHat(EventRender3D event, EntityPlayer player) {
        if (player == mc.thePlayer && mc.gameSettings.thirdPersonView == 0)
            return;
        glDisable(GL_TEXTURE_2D);
        glDisable(GL_CULL_FACE);
        glDepthMask(false);
        glDisable(GL_DEPTH_TEST);
        glShadeModel(GL_SMOOTH);
        GLUtil.startBlend();

        final float partialTicks = event.getPartialTicks();
        final double rx = RenderManager.getRenderPosX();
        final double ry = RenderManager.getRenderPosY();
        final double rz = RenderManager.getRenderPosZ();

        glTranslated(-rx, -ry, -rz);

        final double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.getPartialTicks();
        final double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.getPartialTicks();
        final double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.getPartialTicks();

        final int points = this.points.getValue().intValue();
        final double radius = this.size.getValue();

        Color[] colors = new Color[181];
        Color[] colorMode = switch (this.mode.getValue()) {
            case "Astolfo" -> new Color[]{new Color(252, 106, 140), new Color(252, 106, 213),
                    new Color(218, 106, 252), new Color(145, 106, 252), new Color(106, 140, 252),
                    new Color(106, 213, 252), new Color(106, 213, 252), new Color(106, 140, 252),
                    new Color(145, 106, 252), new Color(218, 106, 252), new Color(252, 106, 213),
                    new Color(252, 106, 140)};
            case "Sexy" ->
                    new Color[]{new Color(255, 150, 255),
                            new Color(255, 132, 199),
                            new Color(211, 101, 187),
                            new Color(160, 80, 158),
                            new Color(120, 63, 160),
                            new Color(123, 65, 168),
                            new Color(104, 52, 152),
                            new Color(142, 74, 175),
                            new Color(160, 83, 179),
                            new Color(255, 110, 189),
                            new Color(255, 150, 255)};
            case "Fade" ->
                    new Color[]{new Color(colorValue.getValue()),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue()).darker(),
                            new Color(this.colorValue.getValue()).darker().darker(),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue()).darker(),
                            new Color(this.colorValue.getValue()).darker().darker(),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue()).darker(),
                            new Color(this.colorValue.getValue()).darker().darker(),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue())};
            case "Blend" ->
                    new Color[]{new Color(this.colorValue.getValue()).darker().darker(),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue()),
                            new Color(this.colorValue.getValue()).darker().darker(),
                            new Color(this.secondColorValue.getValue()).darker().darker(),
                            new Color(this.secondColorValue.getValue()),
                            new Color(this.secondColorValue.getValue()),
                            new Color(this.secondColorValue.getValue()),
                            new Color(this.secondColorValue.getValue()).darker().darker(),
                            new Color(this.thirdColorValue.getValue()).darker().darker(),
                            new Color(this.thirdColorValue.getValue()),
                            new Color(this.thirdColorValue.getValue()),
                            new Color(this.thirdColorValue.getValue()),
                            new Color(this.thirdColorValue.getValue()).darker().darker()};
            default -> new Color[]{Color.WHITE};
        };

        for (int i = 0; i < colors.length; ++i) {
            colors[i] = this.fadeBetween(colorMode, (this.offSetValue.getValue()), (double) i * ((double) (this.offSetValue.getValue()) / this.points.getValue()));
        }

        glPushMatrix();

        // Position
        {
            glTranslated(x, y + 1.9, z);
            if (player.isSneaking())
                glTranslated(0, -0.2, 0);
        }

        // Yaw
        {
            glRotatef(MathUtil.interpolate(player.prevRotationYawHead, player.rotationYawHead, partialTicks), 0, -1, 0);
        }

        // Pitch
        {
            final float pitch = MathUtil.interpolate(player.prevRotationPitchHead, player.rotationPitchHead, partialTicks);
            glRotatef(pitch / 3.f, 1, 0, 0);
            glTranslated(0, 0, pitch / 270.f);
        }

        // Outline
        {
            glEnable(GL_LINE_SMOOTH);
            glHint(GL_LINE_SMOOTH_HINT, GL_NICEST);
            glLineWidth(2.0f);

            glBegin(GL_LINE_LOOP);
            {
                this.addCircleVertices(points - 1, colors, 0xFF);
            }
            glEnd();

            glDisable(GL_LINE_SMOOTH);
            glHint(GL_LINE_SMOOTH_HINT, GL_DONT_CARE);
        }

        // Cone
        {
            glBegin(GL_TRIANGLE_FAN);
            {
                glVertex3d(0, radius / 2, 0);

                this.addCircleVertices(points, colors, 0x80);
            }
            glEnd();
        }

        glPopMatrix();

        glTranslated(rx, ry, rz);

        GLUtil.endBlend();
        glDepthMask(true);
        glShadeModel(GL_FLAT);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glEnable(GL_TEXTURE_2D);
    }

    public Color fadeBetween(final Color[] table, final double speed, final double offset) {
        return this.fadeBetween(table, (System.currentTimeMillis() + offset) % speed / speed);
    }

    public Color fadeBetween(final Color[] table, final double progress) {
        final int i = table.length;
        if (progress == 1.0) {
            return table[0];
        }
        if (progress == 0.0) {
            return table[i - 1];
        }
        final double max = Math.max(0.0, (1.0 - progress) * (i - 1));
        final int min = (int) max;
        return this.fadeBetween(table[min], table[min + 1], max - min);
    }

    public Color fadeBetween(final Color start, final Color end, double progress) {
        if (progress > 1.0) {
            progress = 1.0 - progress % 1.0;
        }
        return this.gradient(start, end, progress);
    }

    public Color gradient(final Color start, final Color end, final double progress) {
        final double invert = 1.0 - progress;
        return new Color((int) (start.getRed() * invert + end.getRed() * progress), (int) (start.getGreen() * invert + end.getGreen() * progress), (int) (start.getBlue() * invert + end.getBlue() * progress), (int) (start.getAlpha() * invert + end.getAlpha() * progress));
    }
}
