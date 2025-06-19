package org.eris.ui.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;

public class LaunchUI {
    private static final float ANIMATION_SPEED = 0.1f;
    public static JWindow window;

    public static void start() {
        JWindow splashScreen = new JWindow();
        JPanel content = createContentPanel();

        splashScreen.setContentPane(content);
        splashScreen.setSize(265, 265);
        centerWindow(splashScreen);
        configureSplashScreen(splashScreen);

        window = splashScreen;
    }

    private static void centerWindow(JWindow window) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - window.getWidth()) / 2;
        int y = (screenSize.height - window.getHeight()) / 2;
        window.setLocation(x, y);
    }

    private static void configureSplashScreen(JWindow splashScreen) {
        splashScreen.setBackground(new Color(0, 0, 0, 0));
        splashScreen.setAlwaysOnTop(false);
        splashScreen.setOpacity(0f);
        splashScreen.setVisible(true);
        fadeIn(splashScreen);
    }

    private static JPanel createContentPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D graphics2D = (Graphics2D) graphics.create();
                graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics2D.setColor(Color.PINK);
                graphics2D.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 100, 100));

                drawCircle(graphics2D);
                drawText(graphics2D);
                graphics2D.dispose();
            }

            private void drawText(Graphics2D g2d) {
                g2d.setFont(LaunchUI.getFont());
                g2d.setColor(new Color(59, 59, 59, 255));
                String baseText = "Welcome User";
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(baseText);
                int y = (getHeight() + fm.getAscent()) / 2 + 85;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.drawString(baseText, (getWidth() - textWidth) / 2 + 2, y);
            }

            private void drawCircle(Graphics2D g2d) {
                drawRound(g2d, 200, 200, 200);
                drawRound(g2d, 30, 30, 180);
            }
        };
    }

    private static void drawRound(Graphics2D g2d, int centerX, int centerY, int diameter) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Color.WHITE);
        g2d.fillOval(centerX - diameter / 2, centerY - diameter / 2, diameter, diameter);
        int startX = (int) (centerX + (diameter / 2 - 10) * Math.cos(0 - Math.PI / 2));
        int startY = (int) (centerY + (diameter / 2 - 10) * Math.sin(0 - Math.PI / 2));
        g2d.drawLine(centerX, centerY, startX, startY);
    }

    private static void fadeIn(JWindow splashScreen) {
        Timer fadeInTimer = new Timer(10, event -> {
            float newOpacity = Math.min(splashScreen.getOpacity() + ANIMATION_SPEED, 1f);
            splashScreen.setOpacity(newOpacity);
            if (newOpacity >= 1.0f) ((Timer) event.getSource()).stop();
        });
        fadeInTimer.start();
    }

    public static void fadeOut(JWindow splashScreen) {
        Timer fadeOutTimer = new Timer(10, event -> {
            float newOpacity = Math.max(splashScreen.getOpacity() - ANIMATION_SPEED, 0f);
            splashScreen.setOpacity(newOpacity);
            if (newOpacity <= 0.0f) {
                splashScreen.setVisible(false);
                splashScreen.dispose();
                ((Timer) event.getSource()).stop();
            }
        });
        fadeOutTimer.start();
    }

    private static Font getFont() {
        Font font = null;
        try {
            InputStream inputStream = LaunchUI.class.getResourceAsStream("/assets/minecraft/client/font/MiSans.ttf");
            assert (inputStream != null);
            font = Font.createFont(0, inputStream);
            font = font.deriveFont((float) 36.0);
        } catch (Exception exception) {
            // empty catch block
        }
        return font;
    }
}