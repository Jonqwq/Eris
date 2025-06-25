package org.eris.utils.fontRender;

import org.eris.Client;
import net.minecraft.client.Minecraft;

import java.awt.*;
import java.io.InputStream;

public class FontManager {
    public static AWTFontRenderer apple16;
    public static AWTFontRenderer apple18;
    public static AWTFontRenderer apple20;
    public static AWTFontRenderer apple22;
    public static AWTFontRenderer tahoma12;
    public static AWTFontRenderer tahoma14;
    public static AWTFontRenderer tahoma16;
    public static AWTFontRenderer tahoma18;
    public static AWTFontRenderer tahoma20;
    public static AWTFontRenderer tahoma22;
    public static AWTFontRenderer tahoma24;
    public static AWTFontRenderer axiforma24;
    public static AWTFontRenderer axiforma22;
    public static AWTFontRenderer axiforma20;
    public static AWTFontRenderer axiforma28;
    public static AWTFontRenderer axiforma18;
    public static AWTFontRenderer axiforma16;
    public static AWTFontRenderer axiforma14;
    public static AWTFontRenderer axiformaBold18;
    public static AWTFontRenderer axiformaBold20;
    public static AWTFontRenderer axiformaBold26;
    public static AWTFontRenderer axiformaBold35;
    public static AWTFontRenderer axiformaExtraBold28;
    public static AWTFontRenderer axiformaExtraBold36;
    public static AWTFontRenderer axiformaExtraBold100;
    public static AWTFontRenderer notiIcon40;
    public static AWTFontRenderer notiIcon35;
    public static AWTFontRenderer greycliffCFBold20;
    public static AWTFontRenderer greycliffCFBold22;
    public static AWTFontRenderer greycliffCFBold30;
    public static AWTFontRenderer museoSans20;
    public static AWTFontRenderer museoSans38;
    public static AWTFontRenderer icon14;
    public static AWTFontRenderer icon18;
    public static AWTFontRenderer icon24;
    public static AWTFontRenderer icon29;
    public static AWTFontRenderer icon34;
    public static AWTFontRenderer icon36;
    public static AWTFontRenderer icon44;
    public static AWTFontRenderer icon60;
    public static AWTFontRenderer icon70;
    public static AWTFontRenderer material18;
    public static AWTFontRenderer borel70;

    public static void init() {
        axiforma18 = getFont("Axiforma.ttf", 18.0f);
        axiforma14 = getFont("Axiforma.ttf", 14.0f);
        axiforma16 = getFont("Axiforma.ttf", 16.0f);
        axiforma20 = getFont("Axiforma.ttf", 20.0f);
        axiforma22 = getFont("Axiforma.ttf", 22.0f);
        axiforma24 = getFont("Axiforma.ttf", 24.0f);
        axiforma28 = getFont("Axiforma.ttf", 28.0f);
        axiformaBold18 = getFont("Axiforma-Bold.ttf", 18.0f);
        axiformaBold20 = getFont("Axiforma-Bold.ttf", 20.0f);
        axiformaBold26 = getFont("Axiforma-Bold.ttf", 26.0f);
        axiformaBold35 = getFont("Axiforma-Bold.ttf", 35.0f);
        axiformaExtraBold28 = getFont("Axiforma-ExtraBold.ttf", 28.0f);
        axiformaExtraBold36 = getFont("Axiforma-ExtraBold.ttf", 36.0f);
        axiformaExtraBold100 = getFont("Axiforma-ExtraBold.ttf", 100.0f);

        apple16 = getFont("Apple.ttf", 16.0f);
        apple18 = getFont("Apple.ttf", 18.0f);
        apple20 = getFont("Apple.ttf", 20.0f);
        apple22 = getFont("Apple.ttf", 22.0f);

        tahoma12 = getFont("MiSans.ttf", 12.0f);
        tahoma14 = getFont("MiSans.ttf", 14.0f);
        tahoma16 = getFont("MiSans.ttf", 16.0f);
        tahoma18 = getFont("MiSans.ttf", 18.0f);
        tahoma20 = getFont("MiSans.ttf", 20.0f);
        tahoma22 = getFont("MiSans.ttf", 22.0f);
        tahoma24 = getFont("MiSans.ttf", 24.0f);

        museoSans20 = getFont("Museo Sans 900.ttf", 20.0f);
        museoSans38 = getFont("Museo Sans 900.ttf", 38.0f);

        material18 = getFont("material.ttf", 18.0f);
        borel70 = getFont("Borel Regular.ttf", 70.0f);

        icon14 = getFont("icon.ttf", 14.0f);
        icon18 = getFont("icon.ttf", 18.0f);
        icon24 = getFont("icon.ttf", 24.0f);
        icon29 = getFont("icon.ttf", 29.0f);
        icon34 = getFont("icon.ttf", 34.0f);
        icon36 = getFont("icon.ttf", 36.0f);
        icon44 = getFont("icon.ttf", 44.0f);
        icon60 = getFont("icon.ttf", 60.0f);
        icon70 = getFont("icon.ttf", 70.0f);

        notiIcon40 = getFont("noti.ttf", 40.0f);
        notiIcon35 = getFont("noti.ttf", 35.0f);

        greycliffCFBold20 = getFont("Greycliff CF Bold.ttf", 20.0f);
        greycliffCFBold22 = getFont("Greycliff CF Bold.ttf", 22.0f);
        greycliffCFBold30 = getFont("Greycliff CF Bold.ttf", 30.0f);
    }

    private static AWTFontRenderer getFont(String fontName, float fontSize) {
        Font font = new Font("Arial", Font.PLAIN, (int) fontSize);

        try {
            InputStream inputStream = Client.class.getResourceAsStream("/assets/minecraft/client/font/" + fontName);
            assert inputStream != null;
            font = Font.createFont(Font.PLAIN, inputStream);
            font = font.deriveFont(fontSize);
        } catch (Exception exception) {
            Minecraft.logger.error("[FontManager] Failed to get font: {}", String.valueOf(exception));
        }

        return new AWTFontRenderer(font);
    }
}
