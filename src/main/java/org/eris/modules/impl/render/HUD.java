package org.eris.modules.impl.render;

import net.minecraft.client.shader.Framebuffer;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventRender2D;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.*;
import org.eris.utils.render.ColorUtil;
import org.eris.utils.render.RenderUtil;
import org.eris.utils.render.shader.GaussianBlur;
import org.eris.utils.render.shader.KawaseBloom;
import org.eris.utils.render.shader.KawaseBlur;

import java.awt.*;

public class HUD extends Module {
    public static TextValue clientName = new TextValue("Client Name", Client.name);
    public static ModeValue colorMode = new ModeValue("Color Mode", new String[]{"Fade", "Static", "Double"}, "Double");
    public static ColorValue mainColor = new ColorValue("Main Color", Color.PINK.getRGB());
    public static ColorValue secondColor = new ColorValue("Second Color", Color.ORANGE.getRGB(), () -> colorMode.is("Double"));
    public final BoolValue hotBar = new BoolValue("Hotbar", true);
    public final ModeValue chatBgStyle = new ModeValue("Chat Background Style", new String[]{"Normal", "GradientAlpha", "Colored"}, "Normal");
    public final BoolValue chatAnimation = new BoolValue("ChatAnimation", true);
    public final BoolValue chatBlur = new BoolValue("Chat Blur", true, () -> !chatBgStyle.is("GradientAlpha"));
    public final BoolValue blurValue = new BoolValue("Blur", false);
    public final ModeValue blurMode = new ModeValue("Blur Mode", new String[]{"Kawase", "Gaussian"}, "Kawase", blurValue::getValue);
    public final NumberValue blurIterations = new NumberValue("Blur Iterations", 2, 1, 8, 1, blurValue::getValue);
    public final NumberValue blurOffset = new NumberValue("Blur Offset", 3, 1, 10, 1, blurValue::getValue);
    public final BoolValue bloomValue = new BoolValue("Bloom", false);
    public final NumberValue bloomIterations = new NumberValue("Bloom Iterations", 3, 1, 8, 1, bloomValue::getValue);
    public final NumberValue bloomOffset = new NumberValue("Bloom Offset", 1, 1, 10, 1, bloomValue::getValue);
    private Framebuffer stencilFramebuffer = new Framebuffer(1, 1, false);

    public HUD() {
        super("HUD", Category.Render);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        for (org.eris.ui.hud.HUD hud : Client.instance.getHudManager().hudObjects.values()) {
            if (hud.module.isState()) {
                hud.draw(event.getPartialTicks());
            }
        }
    }

    public static Color color(int tick) {
        return switch (colorMode.getValue()) {
            case "Fade" -> ColorUtil.fade(5, tick * 20, new Color(mainColor.getColorAsInt()), 1);
            case "Static" -> mainColor.getColor();
            case "Double" -> {
                tick *= 100;
                yield new Color(RenderUtil.colorSwitch(mainColor.getColor(), secondColor.getColor(), 2000, -tick / 40, 75, 2));
            }
            default -> throw new IllegalStateException("Unexpected value: " + colorMode.getValue());
        };
    }

    public void drawBlur() {
        switch (blurMode.getValue()) {
            case "Kawase" -> {
                stencilFramebuffer = RenderUtil.createFrameBuffer(stencilFramebuffer);
                stencilFramebuffer.framebufferClear();
                stencilFramebuffer.bindFramebuffer(false);

                for (Runnable runnable : RenderUtil.getBlurTasks()) {
                    runnable.run();
                }
                RenderUtil.getBlurTasks().clear();

                stencilFramebuffer.unbindFramebuffer();
                KawaseBlur.renderBlur(stencilFramebuffer.framebufferTexture, blurIterations.getValue().intValue(), blurOffset.getValue().intValue());
            }

            case "Gaussian" -> {
                GaussianBlur.startBlur();
                for (Runnable runnable : RenderUtil.getBlurTasks()) {
                    runnable.run();
                }
                RenderUtil.getBlurTasks().clear();
                GaussianBlur.endBlur(blurIterations.getValue().intValue(), blurOffset.getValue().intValue());
            }
        }
    }

    public void drawBloom() {
        stencilFramebuffer = RenderUtil.createFrameBuffer(stencilFramebuffer);
        stencilFramebuffer.framebufferClear();
        stencilFramebuffer.bindFramebuffer(false);

        for (Runnable runnable : RenderUtil.getBloomTasks()) {
            runnable.run();
        }
        RenderUtil.getBloomTasks().clear();

        stencilFramebuffer.unbindFramebuffer();
        KawaseBloom.renderBloom(stencilFramebuffer.framebufferTexture, bloomIterations.getValue().intValue(), bloomOffset.getValue().intValue());
    }
}
