package org.eris.ui.hud.notification;

import lombok.Getter;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.eris.Client;
import org.eris.managers.impl.DynamicIslandManager;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.impl.render.Notification;
import org.eris.utils.MSTimer;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MinecraftInstance;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.RoundedUtil;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.DecelerateAnimation;

import java.awt.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Jon_awa
 * @since 2025/1/8
 * @version 4.0
 */
public class NotificationManager implements MinecraftInstance {
    private final NotificationType notificationType;
    private final String title;
    private final String description;
    private final float time;
    private final MSTimer timer;
    private final Animation animation;
    private static float toggleTime = 2.0f;
    private static final CopyOnWriteArrayList<NotificationManager> notifications = new CopyOnWriteArrayList<>();

    public NotificationManager(NotificationType notificationType, String title, String description, float time) {
        this.title = title;
        this.description = description;
        this.time = (long) (time * 1000);
        this.timer = new MSTimer();
        this.notificationType = notificationType;
        this.animation = new DecelerateAnimation(300, 1.0);
    }

    public static void drawNotifications() {
        final ScaledResolution sr = new ScaledResolution(mc);
        float yOffset = 0;
        int notificationHeight = 0, notificationWidth = 0, actualOffset;

        setToggleTime(2f);

        for (NotificationManager notification : notifications) {
            Animation animation = notification.animation;
            animation.setDirection(notification.timer.hasTimePassed((long) notification.time) ? Direction.BACKWARDS : Direction.FORWARDS);

            if (animation.finished(Direction.BACKWARDS)) {
                notifications.remove(notification);
                continue;
            }

            float x, y;
            animation.setDuration(200);
            actualOffset = Notification.notiStyle.is("White") ? 0 : 3;
            notificationWidth = switch (Notification.notiStyle.getValue()) {
                case "Exhibition" -> {
                    notificationHeight = 27;
                    yield Math.max(100, Math.max(FontManager.axiforma18.getStringWidth(notification.description) + 2, FontManager.axiforma14.getStringWidth(notification.title) + 24));
                }
                case "Xylitol" -> {
                    notificationHeight = 23;
                    yield FontManager.axiforma18.getStringWidth(notification.description) + 25;
                }
                case "White" -> {
                    notificationHeight = 27;
                    yield Math.max(FontManager.axiforma18.getStringWidth(notification.description), FontManager.axiforma14.getStringWidth(notification.title)) + 15;
                }
                case "Simple" -> {
                    notificationHeight = 6 + (FontManager.axiformaBold20.getHeight() - 2) + 2 + (FontManager.tahoma18.getHeight() - 2);
                    yield Math.max(FontManager.tahoma18.getStringWidth(notification.description), FontManager.axiformaBold20.getStringWidth(notification.title)) + 10;
                }
                default -> notificationWidth;
            };

            if (Notification.notiMode.is("Center")) {
                x = (float) ((sr.getScaledWidth() / 2.0f + notificationWidth / 2.0f - notificationWidth) / (Notification.notiAnimation.is("Side") ? animation.getOutput() : 1));
                y = (float) sr.getScaledHeight() / 2.0f + yOffset + 15.0f;
            } else {
                x = (float) (sr.getScaledWidth() - notificationWidth * (Notification.notiAnimation.is("Side") ? animation.getOutput() : 1));
                y = sr.getScaledHeight() - yOffset - notificationHeight - 33.0f;
            }

            GlStateManager.pushMatrix();
            if (Notification.notiAnimation.is("Zoom")) {
                GlStateManager.translate((x + (double) notificationWidth / 2) * (1 - animation.getOutput()), (y + (double) notificationHeight / 2) * (1 - animation.getOutput()), 0.0);
                GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
            }
            notification.render(x, y, notificationWidth, notificationHeight);
            GlStateManager.popMatrix();

            yOffset += (float) ((notificationHeight + actualOffset) * animation.getOutput());
        }
    }

    private void render(float x, float y, float width, float height) {
        float percentage = Math.min((float) this.timer.getPassedTime() / this.time, 1.0f);
        RenderUtil.resetColor();
        switch (Notification.notiStyle.getValue()) {
            case "Exhibition" -> {
                Color bgColor = Notification.notiColor.is("White") ? Color.WHITE : Color.BLACK;
                Color fontColor = Notification.notiColor.is("White") ? Color.BLACK : Color.WHITE;

                RenderUtil.addBloom(() -> {
                    GlStateManager.pushMatrix();
                    if (Notification.notiAnimation.is("Zoom")) {
                        GlStateManager.translate((x + (double) width / 2) * (1 - animation.getOutput()), (y + (double) height / 2) * (1 - animation.getOutput()), 0.0);
                        GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
                    }
                    Gui.drawRect(x, y, x + width, y + height, bgColor.getRGB());
                    GlStateManager.popMatrix();
                });

                Gui.drawRect(x, y, x + width, y + height, bgColor.getRGB());
                Gui.drawRect(x, y + height - 2, x + width * percentage, y + height, this.notificationType.getColor().getRGB());
                RenderUtil.drawImage(new ResourceLocation("client/images/notification/" + this.notificationType.name().toLowerCase() + ".png"), x + 3f, y + 4.5f, 18, 18);

                FontManager.axiforma18.drawString(this.title, x + 22f, (float) (y + 4.5), fontColor.getRGB());
                FontManager.axiforma14.drawString(this.description, x + 22f, (float) (y + 15.5), fontColor.getRGB());
            }

            case "Xylitol" -> {
                Color color = ColorUtil.applyOpacity(ColorUtil.interpolateColorC(Color.BLACK, this.notificationType.getColor(), 0.65f), 70.0f);

                RenderUtil.addBlur(() -> {
                    GlStateManager.pushMatrix();
                    if (Notification.notiAnimation.is("Zoom")) {
                        GlStateManager.translate((x + (double) width / 2) * (1 - animation.getOutput()), (y + (double) height / 2) * (1 - animation.getOutput()), 0.0);
                        GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
                    }
                    Gui.drawRect(x, y, x + width, y + height, Color.BLACK.getRGB());
                    GlStateManager.popMatrix();
                });

                RenderUtil.addBloom(() -> {
                    GlStateManager.pushMatrix();
                    if (Notification.notiAnimation.is("Zoom")) {
                        GlStateManager.translate((x + (double) width / 2) * (1 - animation.getOutput()), (y + (double) height / 2) * (1 - animation.getOutput()), 0.0);
                        GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
                    }
                    Gui.drawRect(x, y, x + width, y + height, Color.BLACK.getRGB());
                    Gui.drawRect(x, y, x + width * percentage, y + height, ColorUtil.applyOpacity(color, 1.0f).getRGB());
                    GlStateManager.popMatrix();
                });

                Gui.drawRect(x, y, x + width, y + height, new Color(0, 0, 0, 70).getRGB());
                Gui.drawRect(x, y, x + width * percentage, y + height, color.getRGB());

                Color iconColor = ColorUtil.applyOpacity(this.notificationType.getColor(), 70);
                Color textColor = ColorUtil.applyOpacity(Color.WHITE, 80.0f);

                FontManager.notiIcon35.drawString(this.notificationType.getIcon(), x + 3.0f, y + FontManager.notiIcon35.getMiddleOfBox(height), iconColor.getRGB());
                FontManager.axiforma18.drawString(this.description, x + 2.8f + (float) FontManager.notiIcon35.getStringWidth(this.notificationType.getIcon()) + 2.0f, y + 8.0f, textColor.getRGB());
            }

            case "White" -> {
                float finalX = this.notificationType == NotificationType.INFO ? x + 3.0f : x;
                Color color = ColorUtil.applyOpacity(this.notificationType.getColor(), 70.0f);

                RenderUtil.addBloom(() -> {
                    GlStateManager.pushMatrix();
                    if (Notification.notiAnimation.is("Zoom")) {
                        GlStateManager.translate((x + (double) width / 2) * (1 - animation.getOutput()), (y + (double) height / 2) * (1 - animation.getOutput()), 0.0);
                        GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
                    }
                    RoundedUtil.drawRoundedRect(x, y, width, height - 3.0f, 3.0f, new Color(243, 243, 243, 255));
                    GlStateManager.popMatrix();
                });

                RoundedUtil.drawRoundedRect(x, y, width, height - 3.0f, 3.0f, new Color(243, 243, 243, 255));

                FontManager.notiIcon40.drawString(this.notificationType.getIcon(), finalX + 3.5f, y + 4.0f, color.getRGB());
                FontManager.axiforma18.drawString(this.title, x + 20.0f, y + 4.0f, new Color(29, 160, 255).getRGB());
                FontManager.axiforma14.drawString(this.description, x + 20.0f, y + 15.0f, 0);
            }

            case "Simple" -> {
                String icon = switch (title) {
                    case "Friend Manager" -> "\uEC2D";
                    case "Config" -> "\uEA21";
                    case "Module" -> "\uEB13";
                    case "IRC" -> "\uEA20";
                    default -> "\uEBF8";
                };
                float textX = x + 2 + 5;
                float textY = y + 6 - 1;

                RenderUtil.addBlur(() -> {
                    GlStateManager.pushMatrix();
                    if (Notification.notiAnimation.is("Zoom")) {
                        GlStateManager.translate((x + (double) width / 2) * (1 - animation.getOutput()), (y + (double) height / 2) * (1 - animation.getOutput()), 0.0);
                        GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
                    }
                    RenderUtil.drawRectWH(x, y, width, height, Color.BLACK.getRGB());
                    GlStateManager.popMatrix();
                });

                RenderUtil.addBloom(() -> {
                    GlStateManager.pushMatrix();
                    if (Notification.notiAnimation.is("Zoom")) {
                        GlStateManager.translate((x + (double) width / 2) * (1 - animation.getOutput()), (y + (double) height / 2) * (1 - animation.getOutput()), 0.0);
                        GlStateManager.scale(animation.getOutput(), animation.getOutput(), 0.0);
                    }
                    RenderUtil.drawRectWH(x, y, width, height, Color.BLACK.getRGB());
                    GlStateManager.popMatrix();
                });

                RenderUtil.drawRectWH(x, y, width, height, ColorUtil.getColor(0, 0, 0, 76));
                RenderUtil.drawRectWH(x, textY, 1, 8, HUD.color(1).getRGB());

                FontManager.material18.drawStringDynamic(icon, textX - 1, textY + 2, 1, 2);
                FontManager.axiformaBold20.drawStringDynamic(title, textX + FontManager.material18.getStringWidth(icon) + 2, y + 6, 2, 6);
                FontManager.tahoma18.drawString(description, textX, textY + FontManager.axiformaBold20.getHeight() - 1, -1);
            }
        }
        RenderUtil.resetColor();
    }

    public static void addNotification(NotificationType type, String title, String description) {
        if (Notification.notiMode.is("Dynamic Island")) {
            Client.instance.getManagers().getManager(DynamicIslandManager.class).addContent(getType(type), title, description, 2000);
        } else {
            notifications.add(new NotificationManager(type, title, description, toggleTime));
        }
    }

    public static void addNotification(NotificationType type, String title, String description, float time) {
        if (Notification.notiMode.is("Dynamic Island")) {
            Client.instance.getManagers().getManager(DynamicIslandManager.class).addContent(getType(type), title, description, (long) (time * 1000));
        } else {
            notifications.add(new NotificationManager(type, title, description, time));
        }
    }

    public static void setToggleTime(float toggleTime) {
        NotificationManager.toggleTime = toggleTime;
    }

    private static DynamicIslandManager.ContentType getType(NotificationType type) {
        return switch (type) {
            case SUCCESS -> DynamicIslandManager.ContentType.SUCCESS;
            case WARNING, DISABLE -> DynamicIslandManager.ContentType.WARNING;
            case INFO -> DynamicIslandManager.ContentType.INFO;
        };
    }

    @Getter
    public enum NotificationType {
        SUCCESS(new Color(20, 250, 90), "A"),
        DISABLE(new Color(255, 30, 30), "B"),
        INFO(Color.DARK_GRAY, "C"),
        WARNING(Color.YELLOW, "D");
        private final Color color;
        private final String icon;

        NotificationType(Color color, String icon) {
            this.color = color;
            this.icon = icon;
        }
    }
}
