package org.eris.ui.gui.clickgui.xylitol;

import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.eris.Client;
import org.eris.config.ConfigManager;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.impl.render.ClickGUI;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.*;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.fontRender.AWTFontRenderer;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.Rectangle;
import org.eris.utils.render.*;
import org.eris.utils.render.animation.AnimationUtil;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class XylitolClickGui extends GuiScreen {
    public static XylitolClickGui instance = new XylitolClickGui();
    public float width = 520.0f;
    public final float height = 420.0f;
    private static final ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
    public static float x = (float) sr.getScaledWidth() / 2 - 30;
    public static float y = (float) sr.getScaledHeight() / 2 + 15;
    public float search = 300.0f;
    public float visibleAnimation;
    private boolean quitting = false;
    private boolean dragging;
    private float dragX;
    private float dragY;
    public int wheel = Mouse.hasWheel() ? Mouse.getDWheel() * 2 : 0;
    private List<Module> leftModules = new CopyOnWriteArrayList<>();
    private List<Module> rightModules = new CopyOnWriteArrayList<>();
    private List[] lists = new List[0];
    @Setter
    private Category.Pages current = Category.Pages.COMBAT;
    private NumberValue currentSliding = null;
    private Value<?> dropdownItem;
    private TextValue currentEditing;
    private Rectangle protectArea;
    private final InputField searchTextField = new InputField(FontManager.axiforma16);
    private boolean searching = false;
    private final float[] moduleWheel = new float[]{0.0f, 0.0f};
    private String tooltip = null;
    private float scrollAni;
    private static AWTFontRenderer font;
    private float scrollY;

    public XylitolClickGui() {
        instance = this;
        this.dropdownItem = null;
        this.protectArea = null;
        this.init();
    }

    public void init() {
        font = FontManager.axiforma18;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        float width;
        this.tooltip = null;
        this.visibleAnimation = AnimationUtil.smooth(this.visibleAnimation, this.quitting ? 0.0f : 100.0f, 0.2f);
        if (this.quitting) {
            this.currentEditing = null;
            if (Display.isActive() && !this.mc.inGameHasFocus) {
                this.mc.inGameHasFocus = true;
                this.mc.mouseHelper.grabMouseCursor();
            }
            if (Math.round(this.visibleAnimation) <= 2) {
                this.mc.displayGuiScreen(null);
            }
        }
        if (!Mouse.isButtonDown(0) && this.dragging) {
            this.dragging = false;
        }
        if (this.dragging) {
            x = (float) mouseX - this.dragX;
            y = (float) mouseY - this.dragY;
        }
        if (!this.quitting) {
            RenderUtil.addBlur(() -> RoundedUtil.drawRoundedRect(x, y, this.width, 420.0f, 6.0f, new Color(255, 255, 255)));
            RoundedUtil.drawRoundedRect(x, y, this.width, 420.0f, 6.0f, new Color(255, 255, 255, 200));
        }

        // Render Left Bar (Categories)
        this.width = (width = (float) Math.max(FontManager.museoSans38.getStringWidth(Client.name.toUpperCase()), FontManager.museoSans38.getStringWidth("NOVOLINE"))) > (float) FontManager.museoSans38.getStringWidth("NOVOLINE") ? AnimationUtil.smooth(this.width, 520.0f + width - (float) FontManager.museoSans38.getStringWidth("NOVOLINE"), 0.5f) : AnimationUtil.smooth(this.width, 520.0f, 0.5f);
        FontManager.museoSans38.drawCenteredString(Client.name.toUpperCase(), (float) ((double) x + 7.7 + (double) (width / 2.0f)), y + 12.0f, this.getColor(new Color(51, 51, 51)).getRGB());
        float pageY = 56.0f;
        for (Category.Pages cate : Category.Pages.values()) {
            String head = StringUtils.left(cate.name(), 1);
            String display = cate.name().substring(1);
            if (cate == this.current) {
                RoundedUtil.drawRoundedRect(x + 8.0f, y + pageY, width, 16.0f, 4.0f, this.getColor(220, 220, 220));
            }
            float finalPageY = pageY;
            cate.animation.draw(() -> RoundedUtil.drawRoundedRect(x + 8.0f, y + finalPageY, width, 16.0f, 4.0f, this.getColor(7, 50, 74, 230)));
            try {
                RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/" + cate.name().toLowerCase() + ".png"), x + 10.0f, y + pageY + 2.0f, 12.0, 12.0, this.getColor(3, 168, 245).getRGB());
            } catch (Exception ignored) {
            }
            String text = head + display.toLowerCase();
            text = text.replaceAll("_", " ");
            if (cate.gradient) {
                String finalText = text;
                GlStateManager.pushMatrix();
                GradientUtil.applyGradientHorizontal(x + 26.0f, y + finalPageY + 4.5f, font.getStringWidth(text), font.getHeight(), Math.round(this.visibleAnimation / 100.0f), this.getColor(HUD.color(1)), this.getColor(HUD.color(89)), () -> {
                    GlStateManager.enableAlpha();
                    GlStateManager.alphaFunc(516, 0.0f);
                    font.drawString(finalText, x + 26.0f, y + finalPageY + 4.5f, this.getColor(255, 255, 255).getRGB());
                });
                GlStateManager.popMatrix();
            } else {
                font.drawString(text, x + 26.0f, y + pageY + 5.0f, this.getColor(38, 38, 38).getRGB());
            }
            pageY += 26.0f;
        }

        // 限制渲染区域
        StencilUtil.initStencilToWrite();
        RoundedUtil.drawRoundedRect(x, y, this.width, 420.0f, 6.0f, this.getColor(255, 255, 255));
        StencilUtil.readStencilBuffer();

        // 绘制白色背景
        RenderUtil.addBlur(() -> RenderUtil.drawRectWH(x + width + 16.0f, y, this.width - width - 16.0f, 420.0, this.getColor(255, 255, 255).getRGB()));
        RenderUtil.drawRectWH(x + width + 16.0f, y, this.width - width, 420.0, this.getColor(240, 239, 238, 200).getRGB());
        Gui.drawRect(x + width + 8.0f + 8.0f, y + 40.0f, x + this.width, y + 41.0f, this.getColor(217, 217, 217).getRGB());
        StencilUtil.endStencilBuffer();

        if (this.current == Category.Pages.CONFIGS) {
            // Configs页面上方的两个按钮
            boolean hovered = MouseUtils.isHovering(x + width + 16.0f + 4.0f, y + 10.0f, 89.0f, 20.0f, mouseX, mouseY);
            RoundedUtil.drawRoundedRectOutline(x + width + 16.0f + 4.0f, y + 10.0f, 89.0f, 20.0f, 4.0f, 0.1f, this.getColor(217, 217, 217), hovered ? this.getColor(new Color(-16734222)) : this.getColor(217, 217, 217));
            font.drawCenteredString("Create Config", x + width + 16.0f + 4.0f + 44.5f, y + 17.0f, this.getColor(0, 0, 0).getRGB());
            boolean hovered2 = MouseUtils.isHovering(x + width + 16.0f + 96.0f, y + 10.0f, 89.0f, 20.0f, mouseX, mouseY);
            RoundedUtil.drawRoundedRectOutline(x + width + 16.0f + 96.0f, y + 10.0f, 89.0f, 20.0f, 4.0f, 0.1f, this.getColor(217, 217, 217), hovered2 ? this.getColor(new Color(-16734222)) : this.getColor(217, 217, 217));
            font.drawCenteredString("Open directory", x + width + 16.0f + 96.0f + 44.5f, y + 17.0f, this.getColor(0, 0, 0).getRGB());
        } else {
            // 搜索栏
            RoundedUtil.drawRoundedRectOutline(x + width + 16.0f + 10.0f, y + 10.0f, this.search, 20.0f, 4.0f, 0.1f, this.getColor(242, 241, 240), this.getColor(217, 217, 217));
            if (!this.searching) {
                RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/search.png"), x + width + 16.0f + 10.0f + 3.0f, y + 13.0f, 14.0, 14.0, this.getColor(150, 150, 150, 100).getRGB());
            }
            this.searchTextField.setBackgroundText("Press CTRL+F to search with in gui..");
            this.searchTextField.setDrawingLine(false);
            this.searchTextField.setXPosition(x + width + 16.0f + 10.0f + 3.0f + (float) (this.searching ? 0 : 16));
            this.searchTextField.setYPosition(y + 13.0f);
            this.searchTextField.setWidth(this.search);
            this.searchTextField.setHeight(20.0f);
            this.searchTextField.setDrawingBackground(false);
            this.searchTextField.drawTextBox(mouseX, mouseY);
        }

        // 限制渲染模块的范围
        StencilUtil.initStencilToWrite();
        RenderUtil.drawRectWH(x, y + 45.0f, this.width, 374.0, this.getColor(201, 201, 201).getRGB());
        StencilUtil.readStencilBuffer();
        this.wheel = Mouse.hasWheel() ? Mouse.getDWheel() * 12 : 0;

        if (this.current.module) {
            // 渲染模块
            float left = this.render(this.leftModules, x + width + 24.0f, mouseX, mouseY);
            float right = this.render(this.rightModules, x + width + 24.0f + 198.0f, mouseX, mouseY);
            // 鼠标滚轮限制
            float[] nextWheel = RenderUtil.getNextWheelPosition(this.wheel, this.moduleWheel, y + 10.0f, y + 290.0f, Math.max(left, right), 0.0f, MouseUtils.isHovering(x + 120.0f, y + 40.0f, this.width - 120.0f, this.height - 40.0f, mouseX, mouseY));
            this.moduleWheel[0] = nextWheel[0];
            this.moduleWheel[1] = Math.max(left, right) > this.height ? Math.max(nextWheel[1], -Math.max(left, right) + this.height - 60.0f) : nextWheel[1];
        } else if (this.current == Category.Pages.CONFIGS) {
            // 配置文件列表
            Client client = Client.instance;
            float configY = y + 40.0f + 8.0f + 14.0f + this.scrollAni;
            FontManager.tahoma16.drawString("- My Items", x + width + 16.0f + 6.0f, configY - 14.0f, this.getColor(77, 77, 77).getRGB());
            float configSize = client.getConfigManager().getModuleConfigs().size() * 42;
            if (configSize > this.height - 60.0f) {
                this.scrollY = Math.max(this.scrollY, -configSize + this.height - 60.0f);
                if (MouseUtils.isHovering(x + width + 16.0f, 0.0f, 370.0f, 420.0f, mouseX, mouseY)) {
                    this.scrollAni = AnimationUtil.smooth(this.scrollAni, this.scrollY * 2.0f, 0.2f);
                } else {
                    this.scrollY = this.scrollAni;
                }
            }
            for (String[] config : client.getConfigManager().getModuleConfigs()) {
                if (!config[0].equals("alts.json") && !config[0].equals("hud.json")) {
                    RoundedUtil.drawRoundedRectOutline(x + width + 16.0f + 6.0f, configY, 370.0f, 36.0f, 4.0f, 0.1f, this.getColor(230, 230, 230), this.getColor(217, 217, 217));
                    FontManager.tahoma18.drawString(config[0], x + width + 16.0f + 12.0f, configY + 6.0f, this.getColor(0, 0, 0).getRGB());
                    FontManager.tahoma18.drawString(EnumChatFormatting.GRAY + "Modified: " + EnumChatFormatting.RESET + "2077/7/7 " + EnumChatFormatting.GRAY + "Author: " + EnumChatFormatting.RESET + "null", x + width + 16.0f + 12.0f, configY + 8.0f + 12.0f, this.getColor(3, 146, 214).getRGB());
                    boolean fuck = MouseUtils.isHovering(x + width + 16.0f + 6.0f + 290.0f - 6.0f, configY + 8.0f, 76.0f, 20.0f, mouseX, mouseY);
                    if ("modules.json".equals(config[0])) {
                        RoundedUtil.drawRoundedRectOutline(x + width + 16.0f + 6.0f + 290.0f - 6.0f, configY + 8.0f, 76.0f, 20.0f, 4.0f, 0.1f, this.getColor(217, 217, 217), fuck ? this.getColor(new Color(-16734222)) : this.getColor(217, 217, 217));
                        RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/save.png"), x + width + 16.0f + 6.0f + 290.0f + 10.0f, configY + 8.0f + 2.0f, 16.0, 16.0, this.getColor(201, 201, 201).getRGB());
                        FontManager.tahoma16.drawString("Save", x + width + 16.0f + 6.0f + 290.0f + 30.0f, configY + 8.0f + 8.0f, this.getColor(201, 201, 201).getRGB());
                    } else {
                        RoundedUtil.drawRoundedRect(x + width + 16.0f + 6.0f + 290.0f - 6.0f, configY + 8.0f, 76.0f, 20.0f, 4.0f, fuck ? this.getColor(new Color(-16734222)) : this.getColor(new Color(1933999)));
                        RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/read.png"), x + width + 16.0f + 6.0f + 290.0f + 10.0f, configY + 8.0f + 2.0f, 16.0, 16.0, fuck ? -1 : this.getColor(201, 201, 201).getRGB());
                        FontManager.tahoma16.drawString("Load", x + width + 16.0f + 6.0f + 290.0f + 30.0f, configY + 8.0f + 8.0f, fuck ? -1 : this.getColor(201, 201, 201).getRGB());
                    }
                    configY += 42.0f;
                }
            }
        }
        StencilUtil.endStencilBuffer();

        // 绘制头像的圆
        RenderUtil.drawFilledCircle(x + 16.0f, y + 420.0f - 15.0f, 26.0f, this.getColor(20, 20, 20).getRGB());
        GlStateManager.disableTexture2D();
        GlStateManager.color(1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableTexture2D();
        GlStateManager.color(1.0f, 1.0f, 1.0f);
        RenderUtil.drawFilledCircle(x + 16.0f, y + 420.0f - 15.0f, 26.0f, -1);
        GlStateManager.disableTexture2D();
        // User信息
        font.drawString(Client.getUser(), x + 34.0f, y + 420.0f - 30.0f + 6.0f, this.getColor(0, 0, 0).getRGB());
        font.drawString(EnumChatFormatting.GRAY + "Till: ", x + 34.0f, y + 420.0f - 30.0f + 18.0f, this.getColor(3, 168, 245).getRGB());
        font.drawString("idk", x + 34.0f + (float) font.getStringWidth("Till: "), y + 420.0f - 30.0f + 18.0f, this.getColor(3, 168, 245).getRGB());

        if (this.dropdownItem != null && this.protectArea != null) {
            // 绘制选择Mode的菜单
            if (this.dropdownItem instanceof ModeValue property) {
                property.animation = AnimationUtil.smooth(property.animation, 255.0f, 0.5f);
                RoundedUtil.drawRoundedRect(this.protectArea.getX(), this.protectArea.getY(), this.protectArea.getWidth(), this.protectArea.getHeight() + 1.0f, 4.0f, this.getColor(RenderUtil.reAlpha(new Color(240, 240, 240), (int) property.animation)));
                int buttonY = 0;
                for (String s : property.getModes()) {
                    font.drawString(s, this.protectArea.getX() + 3.0f, this.protectArea.getY() + (float) buttonY + 6.0f, !property.is(s) ? this.getColor(RenderUtil.reAlpha(new Color(77, 77, 77), (int) property.animation)).getRGB() : this.getColor(RenderUtil.reAlpha(new Color(0, 0, 0), (int) property.animation)).getRGB());
                    buttonY += 14;
                }
            }
            // 绘制调色板
            if (this.dropdownItem instanceof ColorValue cp) {
                Color valColor = cp.getColor();
                HSBData hsbData = new HSBData(valColor);
                float[] hsb = new float[]{hsbData.getHue(), hsbData.getSaturation(), hsbData.getBrightness(), hsbData.getAlpha()};

                // 绘制主颜色区域
                RoundedUtil.drawRoundedRectOutline(this.protectArea.getX(), this.protectArea.getY(), this.protectArea.getWidth(), this.protectArea.getHeight() + 1.0f, 2.0f, 0.1f, this.getColor(5, 16, 26), this.getColor(217, 217, 217));
                RenderUtil.drawRectWH(this.protectArea.getX() + 3.0f, this.protectArea.getY() + 3.0f, 61.0, 61.0, this.getColor(0, 0, 0).getRGB());
                RenderUtil.drawRectWH((double) this.protectArea.getX() + 3.5, (double) this.protectArea.getY() + 3.5, 60.0, 60.0, this.getColor(Color.getHSBColor(hsb[0], 1.0f, 1.0f)).getRGB());
                RenderUtil.drawHGradientRect((double) this.protectArea.getX() + 3.5, (double) this.protectArea.getY() + 3.5, 60.0, 60.0, this.getColor(Color.getHSBColor(hsb[0], 0.0f, 1.0f)).getRGB(), 15);
                RenderUtil.drawVGradientRect((double) this.protectArea.getX() + 3.5, (double) this.protectArea.getY() + 3.5, 60.0, 60.0, 15, this.getColor(Color.getHSBColor(hsb[0], 1.0f, 0.0f)).getRGB());
                RenderUtil.drawRectWH((double) this.protectArea.getX() + 3.5 + (double) (hsb[1] * 60.0f) - 0.5, (double) this.protectArea.getY() + 3.5 + (double) ((1.0f - hsb[2]) * 60.0f) - 0.5, 1.5, 1.5, this.getColor(0, 0, 0).getRGB());
                RenderUtil.drawRectWH((double) this.protectArea.getX() + 3.5 + (double) (hsb[1] * 60.0f), (double) this.protectArea.getY() + 3.5 + (double) ((1.0f - hsb[2]) * 60.0f), 0.5, 0.5, this.getColor(valColor).getRGB());

                boolean onSB = MouseUtils.isHovering(this.protectArea.getX() + 3.0f, this.protectArea.getY() + 3.0f, 61.0f, 61.0f, mouseX, mouseY);

                if (onSB && Mouse.isButtonDown(0)) {
                    hsbData.setSaturation(Math.min(Math.max(((float) mouseX - this.protectArea.getX() - 3.0f) / 60.0f, 0.0f), 1.0f));
                    hsbData.setBrightness(1.0f - Math.min(Math.max(((float) mouseY - this.protectArea.getY() - 3.0f) / 60.0f, 0.0f), 1.0f));
                    cp.setValue(hsbData.getAsColor().getRGB());
                }

                RenderUtil.drawRectWH(this.protectArea.getX() + 67.0f, this.protectArea.getY() + 3.0f, 10.0, 61.0, this.getColor(0, 0, 0).getRGB());

                // 绘制色相条
                for (float f = 0.0f; f < 5.0f; f += 1.0f) {
                    Color lasCol = Color.getHSBColor(f / 5.0f, 1.0f, 1.0f);
                    Color tarCol = Color.getHSBColor(Math.min(f + 1.0f, 5.0f) / 5.0f, 1.0f, 1.0f);
                    RenderUtil.drawVGradientRect((double) this.protectArea.getX() + 67.5, (double) this.protectArea.getY() + 3.5 + (double) (f * 12.0f), 9.0, 12.0, this.getColor(lasCol).getRGB(), this.getColor(tarCol).getRGB());
                }

                RenderUtil.drawRectWH((double) this.protectArea.getX() + 67.5, this.protectArea.getY() + 2.0f + hsb[0] * 60.0f, 9.0, 2.0, this.getColor(0, 0, 0).getRGB());
                RenderUtil.drawRectWH((double) this.protectArea.getX() + 67.5, (double) this.protectArea.getY() + 2.5 + (double) (hsb[0] * 60.0f), 9.0, 1.0, this.getColor(204, 198, 255).getRGB());
                boolean onHue = MouseUtils.isHovering(this.protectArea.getX() + 67.0f, this.protectArea.getY() + 3.0f, 10.0f, 61.0f, mouseX, mouseY);

                if (onHue && Mouse.isButtonDown(0)) {
                    hsbData.setHue(Math.min(Math.max(((float) mouseY - this.protectArea.getY() - 3.0f) / 60.0f, 0.0f), 1.0f));
                    cp.setValue(hsbData.getAsColor().getRGB());
                }

                if (cp.isAlphaChangeable()) {
                    RenderUtil.drawRectWH(this.protectArea.getX() + 3.0f, this.protectArea.getY() + 67.0f, 61.0, 9.0, this.getColor(0, 0, 0).getRGB());
                    for (int xPosition = 0; xPosition < 30; ++xPosition) {
                        for (int yPosition = 0; yPosition < 4; ++yPosition) {
                            RenderUtil.drawRectWH((double) this.protectArea.getX() + 3.5 + (double) (xPosition * 2), (double) this.protectArea.getY() + 67.5 + (double) (yPosition * 2), 2.0, 2.0, yPosition % 2 == 0 == (xPosition % 2 == 0) ? this.getColor(255, 255, 255).getRGB() : this.getColor(190, 190, 190).getRGB());
                        }
                    }
                    RenderUtil.drawHGradientRect((double) this.protectArea.getX() + 3.5, (double) this.protectArea.getY() + 67.5, 60.0, 8.0, 15, this.getColor(Color.getHSBColor(hsb[0], 1.0f, 1.0f)).getRGB());
                    RenderUtil.drawRectWH((double) this.protectArea.getX() + 2.5 + (double) (hsb[3] * 60.0f), (double) this.protectArea.getY() + 67.5, 2.0, 8.0, this.getColor(0, 0, 0).getRGB());
                    RenderUtil.drawRectWH(this.protectArea.getX() + 3.0f + hsb[3] * 60.0f, (double) this.protectArea.getY() + 67.5, 1.0, 8.0, this.getColor(204, 198, 255).getRGB());
                    boolean onAlpha = MouseUtils.isHovering(this.protectArea.getX() + 3.0f, this.protectArea.getY() + 67.0f, 61.0f, 9.0f, mouseX, mouseY);
                    if (onAlpha && Mouse.isButtonDown(0)) {
                        hsbData.setAlpha(Math.min(Math.max(((float) mouseX - this.protectArea.getX() - 3.0f) / 60.0f, 0.0f), 1.0f));
                    }
                }
            }
        }

        // 模块介绍 (似乎无法正常工作)
        if (this.tooltip != null && !this.tooltip.isEmpty()) {
            RenderUtil.addBlur(() -> RoundedUtil.drawRoundedRect(mouseX + 6, mouseY + 6, font.getStringWidth(this.findLongestString(this.tooltip.split("\n"))) + 10, this.tooltip.split("\n").length * 14 + (this.tooltip.split("\n").length == 1 ? 0 : 4), 2.0f, new Color(10, 19, 30, 255)));
            RoundedUtil.drawRoundedRect(mouseX + 6, mouseY + 6, font.getStringWidth(this.findLongestString(this.tooltip.split("\n"))) + 10, this.tooltip.split("\n").length * 14 + (this.tooltip.split("\n").length == 1 ? 0 : 4), 2.0f, new Color(255, 255, 255, 30));
            RoundedUtil.drawRoundedRect(mouseX + 6, mouseY + 6, font.getStringWidth(this.findLongestString(this.tooltip.split("\n"))) + 10, this.tooltip.split("\n").length * 14 + (this.tooltip.split("\n").length == 1 ? 0 : 4), 2.0f, new Color(10, 19, 30, 100));
            float y = 5.0f;
            for (String s : this.tooltip.split("\n")) {
                font.drawString(s, mouseX + 6 + 4, (float) (mouseY + 6) + y, this.getColor(255, 255, 255).getRGB());
                if (this.tooltip.split("\n").length == 1) continue;
                y += 14.0f;
            }
        }
    }

    public static double round(double value, double inc) {
        if (inc == 0.0) {
            return value;
        }
        if (inc == 1.0) {
            return Math.round(value);
        }
        double halfOfInc = inc / 2.0;
        double floored = Math.floor(value / inc) * inc;
        if (value >= floored + halfOfInc) {
            return new BigDecimal(Math.ceil(value / inc) * inc).doubleValue();
        }
        return new BigDecimal(floored).doubleValue();
    }

    private float render(List<Module> modules, float offset, int mouseX, int mouseY) {
        float moduleY = 0.0f + this.moduleWheel[1];
        for (Module module : modules) {
            FontManager.tahoma16.drawString(module.getName().toUpperCase(), offset + 4.0f, y + 50.0f + moduleY, new Color(134, 134, 133).getRGB());
            int predictionHeight = 16;
            for (Value<?> property : module.getValues()) {
                if (!property.isAvailable()) continue;
                predictionHeight = (int) ((float) predictionHeight + property.getHeight());
            }
            RoundedUtil.drawRoundedRect(offset, y + 46.0f + (float) FontManager.tahoma16.getHeight() + 4.0f + moduleY, 190.0f, predictionHeight, 4.0f, this.getColor(128, 128, 128, 50));
            font.drawString("Enabled", offset + 4.0f, y + 50.0f + (moduleY += 10.0f) + 6.0f, module.isState() ? this.getColor(0, 0, 0).getRGB() : this.getColor(77, 77, 77).getRGB());
            RoundedUtil.drawRoundedRectOutline(offset + 162.0f, 2.0f + y + 48.0f + moduleY + 5.0f, 23.0f, 12.0f, 6.0f, 0.1f, module.isState() ? this.getColor(3, 168, 245) : this.getColor(230, 230, 230), this.getColor(220, 220, 220));
            if (MouseUtils.isHovering(offset + 168.0f, y + 50.0f + moduleY + 5.0f, 16.0f, 8.0f, mouseX, mouseY)) {
                this.tooltip = "Fuck you.";
            }
            module.guiAnimation = AnimationUtil.smooth(module.guiAnimation, module.isState() ? 10.0f : 0.0f, 0.5f);
            RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/shadow.png"), offset + 160.0f + module.guiAnimation, 2.0f + y + 44.0f + moduleY + 9.0f, 16, 16);
            RenderUtil.drawFilledCircle(offset + 168.0f + module.guiAnimation, 2.0f + y + 50.0f + moduleY + 9.0f, 10.0f, this.getColor(255, 255, 255).getRGB());
            if (!module.getValues().isEmpty()) {
                RenderUtil.drawRectWH(offset + 4.0f, y + 50.0f + moduleY + 18.0f, 182.0, 0.5, this.getColor(217, 217, 217).getRGB());
            }
            moduleY += 18.0f;
            for (Value<?> property : module.getValues()) {
                if (!property.isAvailable()) continue;
                if (property instanceof BoolValue bp) {
                    font.drawString(property.getName(), offset + 4.0f, y + 50.0f + moduleY + 6.0f + 2.0f, bp.getValue() ? this.getColor(0, 0, 0).getRGB() : this.getColor(77, 77, 77).getRGB());
                    RoundedUtil.drawRoundedRectOutline(offset + 162.0f, 2.0f + y + 48.0f + moduleY + 5.0f, 23.0f, 12.0f, 6.0f, 0.1f, bp.getValue() ? this.getColor(3, 168, 245) : this.getColor(230, 230, 230), this.getColor(220, 220, 220));
                    property.animation = AnimationUtil.smooth(property.animation, bp.getValue() ? 10.0f : 0.0f, 0.5f);
                    RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/shadow.png"), offset + 160.0f + property.animation, 2.0f + y + 44.0f + moduleY + 9.0f, 16, 16);
                    RenderUtil.drawFilledCircle(offset + 168.0f + property.animation, 2.0f + y + 50.0f + moduleY + 9.0f, 10.0f, this.getColor(255, 255, 255).getRGB());
                }
                if (property instanceof ColorValue cp) {
                    font.drawString(property.getName(), offset + 4.0f, y + 50.0f + moduleY + 6.0f + 2.0f, this.getColor(77, 77, 77).getRGB());
                    RenderUtil.drawFilledCircle(offset + 175.0f, 2.0f + y + 50.0f + moduleY + 9.0f, 11.0f, this.getColor(new Color(cp.getColorAsInt())).getRGB());
                    if (this.dropdownItem == cp) {
                        this.protectArea = new Rectangle(offset + 100.0f, 2.0f + y + moduleY + 50.0f + 24.0f, 80.0f, cp.isAlphaChangeable() ? 80.0f : 67.0f);
                    }
                }
                if (property instanceof NumberValue dp) {
                    String display = String.valueOf(dp.getValue());
                    if (display.endsWith(".0")) {
                        display = display.substring(0, display.length() - 2);
                    } else if (display.startsWith("0.")) {
                        display = "." + display.substring(2);
                    } else if (display.startsWith("-0.")) {
                        display = "-" + display.substring(2);
                    }
                    font.drawString(property.getName(), offset + 4.0f, y + 50.0f + moduleY + 6.0f + 2.0f, dp.sliding ? this.getColor(0, 0, 0).getRGB() : this.getColor(77, 77, 77).getRGB());
                    FontManager.tahoma14.drawCenteredString(display, offset + 190.0f - 13.0f, 2.0f + y + 50.0f + moduleY + 6.0f, this.getColor(145, 166, 179).getRGB());
                    RoundedUtil.drawRoundedRect(offset + 96.0f, 2.0f + y + 50.0f + moduleY + 8.0f, 70.0f, 2.0f, 2.0f, this.getColor(255, 255, 255));
                    double ratio = (dp.getValue() - dp.getMin()) / (dp.getMax() - dp.getMin());
                    int displayLength = (int) (ratio * 70.0);
                    displayLength = Math.min(displayLength, 70);
                    dp.animatedLength = AnimationUtil.smooth(dp.animatedLength, displayLength, 0.2f);
                    RoundedUtil.drawRoundedRect(offset + 92.0f, 2.0f + y + 50.0f + moduleY + 8.0f, dp.animatedLength, 2.0f, 2.0f, this.getColor(3, 168, 245));
                    dp.animation = AnimationUtil.smooth(dp.animation, dp.sliding ? 10.0f : 8.0f, 0.2f);
                    RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/shadow.png"), 84.0f + offset + dp.animatedLength, 2.0f + y + 42.0f + moduleY + 9.0f, 16, 16);
                    RenderUtil.drawFilledCircle(92.0f + offset + dp.animatedLength, 2.0f + y + 50.0f + moduleY + 9.0f, dp.animation, this.getColor(3, 168, 245).getRGB());
                    if (dp.sliding) {
                        double num = Math.max(dp.getMin(), Math.min(dp.getMax(), XylitolClickGui.round((double) ((float) mouseX - (offset + 92.0f)) * (dp.getMax() - dp.getMin()) / 70.0 + dp.getMin(), dp.getInc())));
                        num = (double) Math.round(num * (1.0 / dp.getInc())) / (1.0 / dp.getInc());
                        dp.setValue(num);
                    }
                }
                if (property instanceof ModeValue sp) {
                    sp.setHeight(24.0f);
                    font.drawString(property.getName(), offset + 4.0f, y + 50.0f + moduleY + 9.0f + 1.0f, this.getColor(77, 77, 77).getRGB());
                    RoundedUtil.drawRoundedRectOutline(offset + 100.0f, y + 50.0f + moduleY + 3.5f, 80.0f, 16.0f, 4.0f, 0.1f, this.getColor(242, 242, 242), this.getColor(217, 217, 217));
                    MaskUtil.defineMask();
                    RoundedUtil.drawRoundedRectOutline(offset + 100.0f, y + 50.0f + moduleY + 3.5f, 80.0f, 16.0f, 4.0f, 0.1f, this.getColor(242, 242, 242), this.getColor(217, 217, 217));
                    MaskUtil.finishDefineMask();
                    MaskUtil.drawOnMask();
                    try {
                        font.drawString(sp.getValue(), offset + 104.0f, y + 50.0f + moduleY + 9.0f, this.getColor(77, 77, 77).getRGB());
                    } catch (Exception dp) {
                        // empty catch block
                    }
                    MaskUtil.resetMask();
                    float spmaxWidth = 0.0f;
                    for (String s : sp.getModes()) {
                        float f = font.getStringWidth(s) + 12;
                        if (!(f > spmaxWidth)) continue;
                        spmaxWidth = f;
                    }
                    if (this.dropdownItem == sp) {
                        this.protectArea = new Rectangle(offset + 100.0f, y + moduleY + 50.0f + 24.0f, Math.max(spmaxWidth, 80.0f), 14 * sp.getModes().length);
                    }
                }
                if (property instanceof TextValue tp) {
                    boolean isMe = this.currentEditing == tp;
                    font.drawString(property.getName(), offset + 4.0f, y + 50.0f + moduleY + 9.0f + 2.0f, this.getColor(255, 255, 255).getRGB());
                    RoundedUtil.drawRoundedRectOutline(offset + 100.0f, y + 50.0f + moduleY + 3.5f, 80.0f, 18.0f, 2.0f, 0.1f, this.getColor(230, 230, 230), isMe ? this.getColor(201, 201, 201).brighter() : this.getColor(217, 217, 217));
                    MaskUtil.defineMask();
                    RoundedUtil.drawRoundedRectOutline(offset + 100.0f, y + 50.0f + moduleY + 3.5f, 80.0f, 18.0f, 2.0f, 0.1f, this.getColor(230, 230, 230), isMe ? this.getColor(201, 201, 201).brighter() : this.getColor(217, 217, 217));
                    MaskUtil.finishDefineMask();
                    MaskUtil.drawOnMask();
                    font.drawString(tp.getValue() + (isMe ? "_" : ""), offset + 104.0f, y + 50.0f + moduleY + 9.0f, this.getColor(77, 77, 77).getRGB());
                    RenderUtil.drawRectWH(offset + 104.0f, y + 50.0f + moduleY + 9.0f, font.getStringWidth(tp.getText()), font.getHeight(), this.getColor(255, 255, 255, 100).getRGB());
                    MaskUtil.resetMask();
                }
                moduleY += property.getHeight();
                List<Value<?>> visible = new ArrayList<>(module.getValues());
                visible.removeIf(Value::isHidden);
                if (visible.indexOf(property) == visible.size() - 1) continue;
                RenderUtil.drawRectWH(offset + 4.0f, y + 50.0f + moduleY, 182.0, 0.5, this.getColor(217, 217, 217).getRGB());
            }
            moduleY += 4.0f;
        }
        return moduleY - this.moduleWheel[1];
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Client.instance.getModuleManager().getModule(ClickGUI.class).posX = x;
        Client.instance.getModuleManager().getModule(ClickGUI.class).posY = y;
        Client.instance.getConfigManager().saveModuleConfig("modules.json");
        this.dropdownItem = null;
        this.searching = false;
        this.quitting = false;
    }

    @Override
    public void handleMouseInput() throws IOException {
        this.scrollY += (float) Mouse.getEventDWheel();
        if (this.scrollY >= 0.0f) {
            this.scrollY = 0.0f;
        }
        super.handleMouseInput();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_RETURN && this.searching) {
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            Client.instance.getModuleManager().getModule(ClickGUI.class).posX = x;
            Client.instance.getModuleManager().getModule(ClickGUI.class).posY = y;
            Client.instance.getConfigManager().saveModuleConfig("modules.json");
            this.mc.displayGuiScreen(null);
        }
        if (GuiScreen.isKeyComboCtrlF(keyCode)) {
            this.searching = !this.searching;
            if (this.searching) {
                this.lists = new List[]{this.leftModules, this.rightModules};
                this.searchTextField.setText("");
            } else {
                this.leftModules = this.lists[0];
                this.rightModules = this.lists[1];
                this.resetModuleList();
            }
            return;
        }
        if (this.currentEditing != null) {
            try {
                if (keyCode == Keyboard.KEY_BACK && !this.currentEditing.getValue().isEmpty()) {
                    this.currentEditing.setValue(!this.currentEditing.getText().isEmpty() ? "" : this.currentEditing.getValue().substring(0, this.currentEditing.getValue().length() - 1));
                    this.currentEditing.setText("");
                    return;
                }
                if (GuiScreen.isKeyComboCtrlA(keyCode)) {
                    this.currentEditing.setText(this.currentEditing.getValue());
                    return;
                }
                if (GuiScreen.isKeyComboCtrlC(keyCode)) {
                    GuiScreen.setClipboardString(this.currentEditing.getText());
                    return;
                }
                if (GuiScreen.isKeyComboCtrlV(keyCode)) {
                    if (this.currentEditing.getText().isEmpty() && (this.currentEditing.getValue() + GuiScreen.getClipboardString()).length() > 22) {
                        this.currentEditing.setText("");
                        return;
                    }
                    this.currentEditing.setValue(!this.currentEditing.getText().isEmpty() ? GuiScreen.getClipboardString() : this.currentEditing.getValue() + GuiScreen.getClipboardString());
                    this.currentEditing.setText("");
                    return;
                }
                if (GuiScreen.isCtrlKeyDown()) {
                    return;
                }
                if (keyCode == Keyboard.KEY_ESCAPE) {
                    this.currentEditing.setText("");
                    this.currentEditing = null;
                    return;
                }
                if (this.currentEditing.getValue().length() > 22) {
                    return;
                }
                this.currentEditing.setValue(!this.currentEditing.getText().isEmpty() ? ChatAllowedCharacters.filterAllowedCharacters(String.valueOf(typedChar)) : this.currentEditing.getValue() + ChatAllowedCharacters.filterAllowedCharacters(String.valueOf(typedChar)));
                this.currentEditing.setText("");
                return;
            } catch (Exception ignored) {
            }
        }
        if (this.searching) {
            this.searchTextField.setFocused(true);
            this.searchTextField.keyTyped(typedChar, keyCode);
            this.resetModuleList();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private Color getColor(int r, int g, int b) {
        return RenderUtil.reAlpha(new Color(r, g, b), Math.round(this.visibleAnimation / 100.0f * 255.0f));
    }

    private Color getColor(int r, int g, int b, int a) {
        return RenderUtil.reAlpha(new Color(r, g, b), Math.round(this.visibleAnimation / 100.0f * (float) a));
    }

    private Color getColor(Color color) {
        return RenderUtil.reAlpha(color, Math.round(this.visibleAnimation / 100.0f * (float) color.getAlpha()));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (this.currentSliding != null) {
            this.currentSliding.sliding = false;
            this.currentSliding = null;
        }
    }

    public String findLongestString(String[] strArray) {
        String longestString = "";
        for (String str : strArray) {
            if (font.getStringWidth(str) <= font.getStringWidth(longestString)) continue;
            longestString = str;
        }
        return longestString;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.resetModuleList();
    }

    private void click(List<Module> modules, float offset, int mouseX, int mouseY, int mouseButton) {
        float moduleY = 0.0f + this.moduleWheel[1];
        for (Module module : modules) {
            if (MouseUtils.isHovering(offset + 4.0f, y + 50.0f + (moduleY += 10.0f) + 4.0f, 184.0f, 12.0f, mouseX, mouseY)) {
                if (mouseButton == 0) {
                    module.toggle();
                }
                return;
            }
            moduleY += 18.0f;
            for (Value<?> property : module.getValues()) {
                if (property.isHidden()) continue;
                if (property instanceof BoolValue bp) {
                    if (MouseUtils.isHovering(offset + 4.0f, y + 50.0f + moduleY + 5.0f, 184.0f, 12.0f, mouseX, mouseY) && mouseButton == 0) {
                        bp.setValue(!bp.getValue());
                        return;
                    }
                }
                if (property instanceof NumberValue dp) {
                    if (MouseUtils.isHovering(offset + 88.0f, y + 50.0f + moduleY + 2.0f, 78.0f, 16.0f, mouseX, mouseY) && mouseButton == 0) {
                        dp.sliding = true;
                        this.currentSliding = dp;
                    }
                }
                if (property instanceof ModeValue sp) {
                    if (MouseUtils.isHovering(offset + 4.0f, y + 50.0f + moduleY + 6.0f, 184.0f, 18.0f, mouseX, mouseY) && mouseButton == 0) {
                        if (this.dropdownItem != property) {
                            this.dropdownItem = sp;
                            sp.animation = 100.0f;
                            this.protectArea = new Rectangle(offset + 100.0f, y + moduleY + 50.0f + 24.0f, 80.0f, 14 * sp.getModes().length);
                        } else {
                            this.dropdownItem = null;
                            this.protectArea = null;
                        }
                    }
                }
                if (property instanceof TextValue tp) {
                    if (MouseUtils.isHovering(offset + 4.0f, y + 50.0f + moduleY + 6.0f, 184.0f, 18.0f, mouseX, mouseY) && mouseButton == 0) {
                        this.currentEditing = tp;
                    } else if (this.currentEditing == tp) {
                        this.currentEditing = null;
                    }
                }
                if (property instanceof ColorValue cp) {
                    if (MouseUtils.isHovering((float) ((double) (offset + 175.0f) - 5.5), (float) ((double) (y + 50.0f + moduleY + 9.0f) - 5.5), 11.0f, 11.0f, mouseX, mouseY)) {
                        if (mouseButton == 0) {
                            this.dropdownItem = cp;
                            this.protectArea = new Rectangle(offset + 100.0f, y + moduleY + 50.0f + 24.0f, 80.0f, cp.isAlphaChangeable() ? 80.0f : 67.0f);
                        }
                    }
                }
                moduleY += property.getHeight();
            }
            moduleY += 4.0f;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (this.dropdownItem != null && this.protectArea != null) {
            if (this.dropdownItem instanceof ModeValue property) {
                int buttonY = 0;
                String[] stringArray = property.getModes();
                for (String string : stringArray) {
                    boolean isHovering = MouseUtils.isHovering(this.protectArea.getX() + 0.5f, this.protectArea.getY() + (float) buttonY + 0.5f, this.protectArea.getWidth() - 1.0f, 14.0f, mouseX, mouseY);
                    if (isHovering && mouseButton == 0) {
                        property.setValue(string);
                        this.dropdownItem = null;
                        this.protectArea = null;
                        return;
                    }
                    buttonY += 14;
                }
            }
            if (this.dropdownItem instanceof ColorValue) {
                if (!MouseUtils.isHovering(this.protectArea.getX(), this.protectArea.getY(), this.protectArea.getWidth(), this.protectArea.getHeight() + 1.0f, mouseX, mouseY)) {
                    this.dropdownItem = null;
                    this.protectArea = null;
                }
                return;
            }
        }
        if (!MouseUtils.isHovering(x, y, this.width, 420.0f, mouseX, mouseY)) {
            return;
        }
        float width = Math.max(FontManager.museoSans38.getStringWidth(Client.name.toUpperCase()), FontManager.museoSans38.getStringWidth("NOVOLINE"));
        if (MouseUtils.isHovering(x + width + 16.0f + 10.0f, y + 10.0f, 200.0f, 20.0f, mouseX, mouseY) && this.current != Category.Pages.CONFIGS) {
            this.searching = !this.searching;
            if (this.searching) {
                this.lists = new List[]{this.leftModules, this.rightModules};
                this.searchTextField.setText("");
            } else {
                this.leftModules = this.lists[0];
                this.rightModules = this.lists[1];
                this.resetModuleList();
            }
            this.searchTextField.setText("");
        }
        float pageY = 44.0f;
        if (this.current == Category.Pages.CONFIGS) {
            boolean bl = MouseUtils.isHovering(x + width + 16.0f + 4.0f, y + 10.0f, 89.0f, 20.0f, mouseX, mouseY);
            if (bl) {
                this.mc.displayGuiScreen(new SavePresetScreen(this));
            }
            if (MouseUtils.isHovering(x + width + 16.0f + 96.0f, y + 10.0f, 89.0f, 20.0f, mouseX, mouseY)) {
                Desktop.getDesktop().open(ConfigManager.clientDir);
            }
        }
        if (this.current == Category.Pages.CONFIGS) {
            Client client = Client.instance;
            float configY = y + 40.0f + 8.0f + 14.0f + this.scrollAni;
            for (String[] string : client.getConfigManager().getModuleConfigs()) {
                boolean fuck = MouseUtils.isHovering(x + width + 16.0f + 6.0f + 290.0f - 6.0f, configY + 8.0f, 76.0f, 20.0f, mouseX, mouseY);
                if (fuck && mouseButton == 0) {
                    if ("modules.json".equals(string[0])) {
                        Client.instance.getConfigManager().saveModuleConfig(string[0]);
                        NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Config", "Config successfully saved.");
                    } else {
                        Client.instance.getConfigManager().loadModuleConfig(string[0]);
                        NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Config", "Config successfully loaded.");
                    }
                }
                configY += 42.0f;
            }
        }
        if (MouseUtils.isHovering(x, y + 44.0f, width + 10.0f, 240.0f, mouseX, mouseY)) {
            for (Category category : Category.values()) {
                pageY += 12.0f;
                for (Category.Pages cate : category.getSubPages()) {
                    if (MouseUtils.isHovering(x + 8.0f, y + pageY, width, 16.0f, mouseX, mouseY) && mouseButton == 0) {
                        if (cate != this.current) {
                            cate.animation.mouseClicked(mouseX, mouseY);
                        }
                        this.scrollAni = 0.0f;
                        this.scrollY = 0.0f;
                        this.current = cate;
                        this.dropdownItem = null;
                        this.protectArea = null;
                        this.currentEditing = null;
                        this.moduleWheel[0] = 0.0f;
                        this.moduleWheel[1] = 0.0f;
                        this.resetModuleList();
                        return;
                    }
                    pageY += 26.0f;
                }
                pageY += 4.0f;
            }
        }
        if (this.current.module && MouseUtils.isHovering(x + width + 16.0f + 8.0f, y + 40.0f, 400.0f, 400.0f, mouseX, mouseY)) {
            this.click(this.leftModules, x + width + 24.0f, mouseX, mouseY, mouseButton);
            this.click(this.rightModules, x + width + 24.0f + 198.0f, mouseX, mouseY, mouseButton);
        }
        if (mouseButton == 0 && MouseUtils.isHovering(x, y, 520.0f, 43.0f, mouseX, mouseY)) {
            this.dragX = (float) mouseX - x;
            this.dragY = (float) mouseY - y;
            this.dragging = true;
        }
    }

    public void resetModuleList() {
        int updateIndex;
        this.leftModules.clear();
        this.rightModules.clear();
        ArrayList<Module> allList = new ArrayList<>();
        if (this.searching) {
            for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {
                if (!module.getName().toLowerCase().replace(" ", "").contains(this.searchTextField.getText().toLowerCase().replace(" ", "")))
                    continue;
                allList.add(module);
            }
        } else {
            allList.addAll(Client.instance.getModuleManager().getModsByPage(this.current));
        }
        allList.sort((o1, o2) -> o2.getValues().size() - o1.getValues().size());
        for (updateIndex = 0; updateIndex <= allList.size() - 1; updateIndex += 2) {
            this.leftModules.add(allList.get(updateIndex));
        }
        for (updateIndex = 1; updateIndex <= allList.size() - 1; updateIndex += 2) {
            this.rightModules.add(allList.get(updateIndex));
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    public static class SavePresetScreen extends GuiScreen {
        private final GuiScreen parent;
        private GuiTextField nameField;

        public SavePresetScreen(GuiScreen parent) {
            this.parent = parent;
        }

        @Override
        protected void keyTyped(char typedChar, int keyCode) throws IOException {
            super.keyTyped(typedChar, keyCode);
            this.nameField.textboxKeyTyped(typedChar, keyCode);
            if (keyCode == 1) {
                this.mc.displayGuiScreen(this.parent);
            }
            this.nameField.setText(this.nameField.getText().replace(" ", "").replace("#", "").replace("_NONE", ""));
        }

        @Override
        public void initGui() {
            this.nameField = new GuiTextField(0, Minecraft.getMinecraft().fontRendererObj, this.width / 2 - 100, this.height / 6 + 20, 200, 20);
            this.buttonList.add(new GuiButton(3, this.width / 2 - 100, this.height / 6 + 40 + 110, "Add"));
            this.buttonList.add(new GuiButton(4, this.width / 2 - 100, this.height / 6 + 40 + 132, "Cancel"));
        }

        @Override
        protected void actionPerformed(GuiButton button) throws IOException {
            if (button.id == 3) {
                Client.instance.getConfigManager().saveModuleConfig(this.nameField.getText());
                this.mc.displayGuiScreen(this.parent);
            }
            if (button.id == 4) {
                this.mc.displayGuiScreen(this.parent);
            }
        }

        @Override
        protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
            this.nameField.mouseClicked(mouseX, mouseY, mouseButton);
            super.mouseClicked(mouseX, mouseY, mouseButton);
        }

        @Override
        public void updateScreen() {
            this.nameField.updateCursorCounter();
            super.updateScreen();
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            this.drawDefaultBackground();
            this.drawCenteredString(this.fontRendererObj, "Name", this.width / 2 - 89, this.height / 6 + 10, 0xFFFFFF);
            this.nameField.drawTextBox();
            this.drawCenteredString(this.fontRendererObj, "Adding Preset", this.width / 2, 30, 0xFFFFFF);
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }

    public static class BindScreen extends GuiScreen {
        private final Module target;
        private final GuiScreen parent;

        public BindScreen(Module module, GuiScreen parent) {
            this.target = module;
            this.parent = parent;
        }

        @Override
        protected void keyTyped(char typedChar, int keyCode) throws IOException {
            super.keyTyped(typedChar, keyCode);
            if (keyCode == 1) {
                this.mc.displayGuiScreen(this.parent);
            }
            if (keyCode != 1 && keyCode != Keyboard.KEY_DELETE) {
                this.target.setKey(keyCode);
                this.mc.displayGuiScreen(this.parent);
            }
            if (keyCode == Keyboard.KEY_DELETE) {
                this.target.setKey(Keyboard.KEY_NONE);
                this.mc.displayGuiScreen(this.parent);
            }
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            this.drawDefaultBackground();
            this.drawCenteredString(this.fontRendererObj, "Press any key to bind " + EnumChatFormatting.YELLOW + this.target.getName(), this.width / 2, 150, 0xFFFFFF);
            this.drawCenteredString(this.fontRendererObj, "Press Delete key to remove the bind.", this.width / 2, 170, 0xFFFFFF);
            super.drawScreen(mouseX, mouseY, partialTicks);
        }
    }
}
