package org.eris.utils.render;

import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Setter
@Getter
public class HSBData {
    private float hue;
    private float saturation;
    private float brightness;
    private float alpha = 1.0f;

    public HSBData(Color color) {
        float[] hsbColor = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        this.hue = hsbColor[0];
        this.saturation = hsbColor[1];
        this.brightness = hsbColor[2];
    }

    public Color getAsColor() {
        Color beforeReAlpha = Color.getHSBColor(this.hue, this.saturation, this.brightness);
        return new Color(beforeReAlpha.getRed(), beforeReAlpha.getGreen(), beforeReAlpha.getBlue(), Math.round(255.0f * this.alpha));
    }
}
