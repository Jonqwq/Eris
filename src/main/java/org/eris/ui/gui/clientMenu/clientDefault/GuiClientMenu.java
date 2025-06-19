package org.eris.ui.gui.clientMenu.clientDefault;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.eris.Client;
import org.eris.config.ConfigManager;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.impl.render.HUD;
import org.eris.modules.value.Value;
import org.eris.modules.value.impl.*;
import org.eris.ui.hud.notification.NotificationManager;
import org.eris.utils.fontRender.FontManager;
import org.eris.utils.msic.MouseUtils;
import org.eris.utils.render.*;
import org.eris.utils.render.animation.Animation;
import org.eris.utils.render.animation.AnimationUtil;
import org.eris.utils.render.animation.Direction;
import org.eris.utils.render.animation.impl.DecelerateAnimation;
import org.eris.utils.render.animation.impl.EaseOutExpo;
import org.eris.utils.render.shader.KawaseBloom;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Jon_awa
 * @since 25/3/26 - 25/4/26
 */
public class GuiClientMenu extends GuiScreen {
    private Framebuffer stencilFramebuffer = new Framebuffer(1, 1, false);
    private final List<ConfigInfo> moduleConfigs = new CopyOnWriteArrayList<>();
    private final List<ConfigInfo> hudConfigs = new CopyOnWriteArrayList<>();
    private final List<Module> middleModules = new CopyOnWriteArrayList<>();
    private final List<Module> rightModules = new CopyOnWriteArrayList<>();
    private final List<Module> leftModules = new CopyOnWriteArrayList<>();
    private final Color white = new Color(220, 220, 220);
    private Category.Pages currentPage = Category.Pages.COMBAT;
    private final ArrayList<Runnable> bloomTasks;
    private final Animation configAnimation;
    private final Animation guiAnimation;
    private boolean first = true;
    private boolean isDragging;
    private final float guiWidth = 519;
    private final float guiHeight = 300;
    private float maxDragHeight;
    private float prevDragWheel;
    private float barAnimation;
    private float prevPageY;
    private float dragWheel;
    private float pageY;
    private float dragX;
    private float dragY;
    private float guiX;
    private float guiY;
    @Getter
    private Value<?> editingValue = null;

    public GuiClientMenu() {
        this.bloomTasks = new ArrayList<>();
        this.guiAnimation = new EaseOutExpo(360, 1);
        this.configAnimation = new DecelerateAnimation(200, 0.1, Direction.BACKWARDS);
    }

    @Override
    public void initGui() {
        final ScaledResolution sr = new ScaledResolution(mc);
        this.guiAnimation.setDirection(Direction.FORWARDS);
        this.resetModuleList();
        if (this.first) {
            this.guiX = (sr.getScaledWidth() - this.guiWidth) / 2;
            this.guiY = (sr.getScaledHeight() - this.guiHeight) / 2;
            this.first = false;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        final ScaledResolution sr = new ScaledResolution(this.mc);

        if (!Mouse.isButtonDown(0) && this.isDragging) {
            this.isDragging = false;
        }

        // ensure you can see the gui
        if (this.isDragging) {
            this.guiX = (float) mouseX - this.dragX;
            this.guiY = (float) mouseY - this.dragY;
        }

        if (this.guiX < 0) {
            this.guiX = 0;
        }

        if (this.guiY < 0) {
            this.guiY = 0;
        }

        if (this.guiX > sr.getScaledWidth()) {
            this.guiX = sr.getScaledWidth() - this.guiWidth;
        }

        if (this.guiY > sr.getScaledHeight()) {
            this.guiY = sr.getScaledHeight() - this.guiHeight;
        }

        // gui size animation
        GlStateManager.pushMatrix();
        GlStateManager.translate((this.guiX + this.guiWidth / 2) * (1 - this.guiAnimation.getOutput()), (this.guiY + this.guiHeight / 2) * (1 - this.guiAnimation.getOutput()), 0);
        GlStateManager.scale(this.guiAnimation.getOutput(), this.guiAnimation.getOutput(), 0);

        // draw background
        RenderUtil.addBloom(() -> {
            GlStateManager.pushMatrix();
            GlStateManager.translate((this.guiX + this.guiWidth / 2) * (1 - this.guiAnimation.getOutput()), (this.guiY + this.guiHeight / 2) * (1 - this.guiAnimation.getOutput()), 0);
            GlStateManager.scale(this.guiAnimation.getOutput(), this.guiAnimation.getOutput(), 0);
            RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight, 12, this.getColor(Color.WHITE));
            GlStateManager.popMatrix();
        });
        RenderUtil.addBlur(() -> {
            GlStateManager.pushMatrix();
            GlStateManager.translate((this.guiX + this.guiWidth / 2) * (1 - this.guiAnimation.getOutput()), (this.guiY + this.guiHeight / 2) * (1 - this.guiAnimation.getOutput()), 0);
            GlStateManager.scale(this.guiAnimation.getOutput(), this.guiAnimation.getOutput(), 0);
            RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight, 12, this.white);
            GlStateManager.popMatrix();
        });
        RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight, 12, this.getColor(new Color(255, 255, 255, 130)));

        // limit render area
        StencilUtil.initStencilToWrite();
        RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight, 12, this.white);
        StencilUtil.readStencilBuffer();

        // render right part
        this.drawBloom();
        if (this.currentPage != Category.Pages.CONFIGS) {
            // ensure you can see the modules correctly
            if (this.prevDragWheel > 0 || this.maxDragHeight <= this.guiHeight) {
                this.prevDragWheel = AnimationUtil.smooth(this.prevDragWheel, 0, 0.3f);
            } else if (this.prevDragWheel < -this.maxDragHeight + this.guiHeight - 3) {
                this.prevDragWheel = AnimationUtil.smooth(this.prevDragWheel, -this.maxDragHeight + this.guiHeight - 3, 0.3f);
            }

            this.dragWheel = AnimationUtil.smooth(this.dragWheel, this.prevDragWheel, 0.2f);

            // render modules
            float leftHeight = this.renderModules(this.leftModules, this.guiX + 33, mouseX, mouseY);
            float middleHeight = this.renderModules(this.middleModules, this.guiX + 196, mouseX, mouseY);
            float rightHeight = this.renderModules(this.rightModules, this.guiX + 359, mouseX, mouseY);

            this.maxDragHeight = Math.max(Math.max(leftHeight, middleHeight), rightHeight);
        } else {
            // ensure you can see the configs correctly
            if (this.prevDragWheel > 0 || this.maxDragHeight <= this.guiHeight) {
                this.prevDragWheel = AnimationUtil.smooth(this.prevDragWheel, 0, 0.3f);
            } else if (this.prevDragWheel < -this.maxDragHeight + this.guiHeight - 50 && this.maxDragHeight > this.guiHeight) {
                this.prevDragWheel = AnimationUtil.smooth(this.prevDragWheel, -this.maxDragHeight + this.guiHeight - 50, 0.3f);
            }

            this.dragWheel = AnimationUtil.smooth(this.dragWheel, this.prevDragWheel, 0.2f);

            // render configs
            float leftHeight = this.renderConfigs(this.moduleConfigs, this.guiX + 38, mouseX, mouseY, 0);
            float rightHeight = this.renderConfigs(this.hudConfigs, this.guiX + 279, mouseX, mouseY, 1);

            this.maxDragHeight = Math.max(leftHeight, rightHeight);
        }

        // render left bar (categories)
        float barPageY = 56;
        this.pageY = isDragging ? this.prevPageY : AnimationUtil.smooth(this.pageY, this.prevPageY, 0.5f);

        this.barAnimation = AnimationUtil.smooth(this.barAnimation * 100, (MouseUtils.isHovering(this.guiX, this.guiY, 26 + 54 * this.barAnimation, this.guiHeight, mouseX, mouseY) && this.guiAnimation.getOutput() == 1) ? 100 : 0, 0.15f) / 100;

        if (this.barAnimation > 0) {
            RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight + 0.1f, 12, this.getColor(new Color(30, 30, 30, (int) (130 * this.barAnimation))));
            RenderUtil.drawBlur(() -> RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight, 12, this.getColor(new Color(30, 30, 30, (int) (255 * this.barAnimation)))), 2, 3);
            RenderUtil.addBloom(() -> {
                GlStateManager.pushMatrix();
                GlStateManager.translate((this.guiX + this.guiWidth / 2) * (1 - this.guiAnimation.getOutput()), (this.guiY + this.guiHeight / 2) * (1 - this.guiAnimation.getOutput()), 0);
                GlStateManager.scale(this.guiAnimation.getOutput(), this.guiAnimation.getOutput(), 0);
                RoundedUtil.drawRoundedRect(this.guiX, this.guiY, this.guiWidth, this.guiHeight, 12, this.getColor(new Color(30, 30, 30, (int) (255 * this.barAnimation))));
                RenderUtil.startGlScissor((int) Math.ceil(this.guiX) - 2, (int) Math.ceil(this.guiY) - 1, 28, (int) Math.ceil(this.guiHeight) + 2);
                RoundedUtil.drawRoundedRect(this.guiX, this.guiY, 35, this.guiHeight, 12, this.getColor(Color.WHITE));
                RenderUtil.stopGlScissor();
                RenderUtil.startGlScissor((int) Math.ceil(this.guiX) + 25, (int) Math.ceil(this.guiY) - 1, 80, (int) Math.ceil(this.guiHeight) + 2);
                RoundedUtil.drawRoundedRect(this.guiX, this.guiY, 26 + 54 * this.barAnimation, this.guiHeight, 12 * this.barAnimation, this.getColor(Color.WHITE));
                RenderUtil.stopGlScissor();
                GlStateManager.popMatrix();
            });
        }

        RoundedUtil.drawRoundedRect(this.guiX, this.guiY, 26 + (54 * this.barAnimation), this.guiHeight, 12 * this.barAnimation, this.getColor(this.white));
        StencilUtil.endStencilBuffer();

        // render the bar which shows the category you had chosen
        RenderUtil.drawBloom(() -> {
            GlStateManager.pushMatrix();
            GlStateManager.translate((this.guiX + this.guiWidth / 2) * (1 - this.guiAnimation.getOutput()), (this.guiY + this.guiHeight / 2) * (1 - this.guiAnimation.getOutput()), 0);
            GlStateManager.scale(this.guiAnimation.getOutput(), this.guiAnimation.getOutput(), 0);
            RoundedUtil.drawGradientRoundedRect(this.guiX + 4, this.pageY - 1, 18 + 55 * this.barAnimation, 18, 6, this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)), this.getColor(HUD.color(4)));
            GlStateManager.popMatrix();
        });
        RoundedUtil.drawGradientRoundedRect(this.guiX + 4, this.pageY - 1, 18 + 55 * this.barAnimation, 18, 6, this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)), this.getColor(HUD.color(4)));

        boolean scissorStarted = false;
        if (this.guiAnimation.getOutput() == 1) {
            RenderUtil.startGlScissor((int) this.guiX, (int) this.guiY, (int) (24 + Math.ceil(55 * this.barAnimation)), (int) this.guiHeight);
            scissorStarted = true;
        }

        // render client logo
        GlStateManager.pushMatrix();
        {
            GradientUtil.applyGradientHorizontal(this.guiX + 1 + 7 * this.barAnimation, this.guiY + 6, (float) (FontManager.icon70.getStringWidth("x") + FontManager.axiformaBold35.getStringWidth(Client.name) + 7), 25, (float) this.guiAnimation.getOutput(), this.getColor(HUD.mainColor.getColor()), this.getColor(HUD.secondColor.getColor()), () -> {
                GlStateManager.enableAlpha();
                GlStateManager.alphaFunc(516, 0.0f);
                FontManager.icon70.drawString("x", this.guiX + 1 + 7 * this.barAnimation, this.guiY + 6, Color.BLACK.getRGB());
                if (this.guiAnimation.getOutput() == 1) {
                    FontManager.axiformaBold35.drawString(Client.name, this.guiX + 28 + 7 * this.barAnimation, this.guiY + 10, Color.BLACK.getRGB());
                    FontManager.axiforma14.drawString(Client.version, this.guiX + 27 + FontManager.axiformaBold35.getStringWidth(Client.name) - FontManager.axiforma14.getStringWidth(Client.version) + 7 * this.barAnimation, this.guiY + 27, Color.BLACK.getRGB());
                }
            });
        }
        GlStateManager.popMatrix();

        // render categories
        for (Category.Pages page : Category.Pages.values()) {
            String head = StringUtils.left(page.name(), 1);
            String display = page.name().substring(1);
            String name = head + display.toLowerCase();

            if (currentPage == page) {
                this.prevPageY = this.guiY + barPageY;
                RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/" + name.toLowerCase() + ".png"), this.guiX + 7, this.guiY + barPageY + 2, 12, 12, this.getColor(this.white).getRGB());
            } else {
                if (MouseUtils.isHovering(this.guiX + 2, this.guiY + barPageY - 2, 23 + 52 * this.barAnimation, 18, mouseX, mouseY)) {
                    RoundedUtil.drawRoundedRect(this.guiX + 4, this.guiY + barPageY - 1, 18 + 55 * this.barAnimation, 18, 6, this.getColor(new Color(20, 20, 20, 60)));
                }

                RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/" + name.toLowerCase() + ".png"), this.guiX + 7, this.guiY + barPageY + 2, 12, 12, this.getColor(Color.GRAY).getRGB());
            }

            if (this.barAnimation != 0 && this.guiAnimation.getOutput() == 1) {
                FontManager.axiforma18.drawString(name, this.guiX + 25.7f, this.guiY + barPageY + 5, this.getColor(new Color(38, 38, 38)).getRGB());
            }

            barPageY += 26;
        }

        if (scissorStarted) {
            RenderUtil.stopGlScissor();
        }

        if (prevPageY == 0 && pageY == 0) {
            this.prevPageY = this.guiY + barPageY;
        }

        GlStateManager.popMatrix();

        if (this.guiAnimation.finished(Direction.BACKWARDS)) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (this.guiAnimation.getOutput() != 1) {
            return;
        }

        // set left bar (Categories)
        float barPageY = 56.0f;
        if (MouseUtils.isHovering(this.guiX + 2, this.guiY + 55, 23 + 52 * this.barAnimation, this.guiHeight - 55, mouseX, mouseY)) {
            for (Category.Pages page : Category.Pages.values()) {
                if (MouseUtils.isHovering(this.guiX + 2, this.guiY + barPageY - 2, 23 + 52 * this.barAnimation, 18, mouseX, mouseY) && this.currentPage != page && mouseButton == 0) {
                    this.prevDragWheel = 0;
                    this.dragWheel = -100;
                    this.currentPage = page;
                    this.editingValue = null;

                    if (page != Category.Pages.CONFIGS) {
                        this.resetModuleList();
                    } else {
                        this.configAnimation.reset();
                        this.resetConfigList();
                    }

                    for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {
                        module.setAnimationAlpha(0);
                        module.getMenuSizeAnimation().reset();
                        for (Value<?> value : module.getValues()) {
                            value.setAnimation(0);
                            if (value instanceof NumberValue nv) {
                                nv.setAnimatedLength(0);
                            } else if (value instanceof MultiNumberValue mnv) {
                                mnv.setAnimatedL(0);
                                mnv.setAnimatedR(0);
                            }
                        }
                    }

                    return;
                }
                barPageY += 26.0f;
            }
        }

        if (MouseUtils.isHovering(this.guiX + 33, this.guiY, this.guiWidth - 33, this.guiHeight, mouseX, mouseY) && this.barAnimation == 0) {
            if (this.currentPage != Category.Pages.CONFIGS) {
                this.click(this.leftModules, this.guiX + 33, mouseX, mouseY, mouseButton);
                this.click(this.middleModules, this.guiX + 196, mouseX, mouseY, mouseButton);
                this.click(this.rightModules, this.guiX + 359, mouseX, mouseY, mouseButton);
            } else {
                this.click(this.moduleConfigs, this.guiX + 38, mouseX, mouseY, mouseButton, 0);
                this.click(this.hudConfigs, this.guiX + 279, mouseX, mouseY, mouseButton, 1);
            }
        }

        // change gui's X&Y
        if (mouseButton == 0 && MouseUtils.isHovering(this.guiX, this.guiY, 26 + 54 * this.barAnimation, 52, mouseX, mouseY)) {
            this.dragX = (float) mouseX - this.guiX;
            this.dragY = (float) mouseY - this.guiY;
            this.isDragging = true;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.editingValue != null) {
            if (this.editingValue instanceof TextValue tv) {
                String oldValue = tv.getValue().replaceAll("\\n", "");
                String value = null;

                if (keyCode == Keyboard.KEY_BACK && !oldValue.isEmpty()) {
                    value = oldValue.substring(0, oldValue.length() - 1);
                } else if (isKeyComboCtrlV(keyCode)) {
                    value = oldValue + getClipboardString();
                } else if (isEnterKeyDown() || keyCode == Keyboard.KEY_ESCAPE) {
                    this.editingValue = null;
                    return;
                }

                List<String> texts = new ArrayList<>();

                if (value == null) {
                    value = oldValue + ChatAllowedCharacters.filterAllowedCharacters(String.valueOf(typedChar));
                }

                while (!value.isEmpty()) {
                    String trimmed = FontManager.axiforma18.trimStringToWidth(value, 121);

                    if (trimmed.isEmpty()) {
                        break;
                    }

                    texts.add(trimmed);
                    value = value.substring(trimmed.length());
                }

                StringBuilder finalValue = new StringBuilder();
                for (int i = 0; i < texts.size(); i++) {
                    finalValue.append(texts.get(i));
                    if (i < texts.size() - 1) {
                        finalValue.append("\n");
                    }
                }

                tv.setValue(finalValue.toString());
            }
            return;
        }

        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.guiAnimation.setDirection(Direction.BACKWARDS);
            this.editingValue = null;
            this.isDragging = false;
            this.bloomTasks.clear();
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (this.editingValue != null) {
            if (this.editingValue instanceof NumberValue nv) {
                nv.setSliding(false);
            } else if (this.editingValue instanceof MultiNumberValue mnv) {
                mnv.setSlidingL(false);
                mnv.setSlidingR(false);
            } else if (this.editingValue instanceof ColorValue cv) {
                cv.setSliding(false);
            }

            if (!(this.editingValue instanceof TextValue)) {
                this.editingValue = null;
            }
        }

        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void handleMouseInput() throws IOException {
        if (prevDragWheel <= 0 && MouseUtils.isHovering(this.guiX + 33, this.guiY, this.guiWidth - 33, this.guiHeight, Mouse.getEventX() * this.width / this.mc.displayWidth, this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1)) {
            this.prevDragWheel += Mouse.getEventDWheel() * 0.5f;
        }

        super.handleMouseInput();
    }

    @Override
    public void onGuiClosed() {
        for (Module module : Client.instance.getModuleManager().getModuleMap().values()) {
            module.setAnimationAlpha(0);
            for (Value<?> value : module.getValues()) {
                value.setAnimation(0);
                if (value instanceof NumberValue nv) {
                    nv.setAnimatedLength(0);
                } else if (value instanceof MultiNumberValue mnv) {
                    mnv.setAnimatedL(0);
                    mnv.setAnimatedR(0);
                }
            }
        }
        Client.instance.getConfigManager().saveModuleConfig("modules.json");
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private float renderModules(List<Module> modules, float posX, int mouseX, int mouseY) {
        float moduleY = this.guiY + this.dragWheel + 5;

        for (Module module : modules) {
            float bgHeight = 20;

            for (Value<?> value : module.getValues()) {
                if (value.getHeight() == 0 && value.getAimHeight() == 0) continue;
                bgHeight += value.getHeight();
            }

            module.setAnimationAlpha((int) AnimationUtil.smooth(module.getAnimationAlpha(), module.isState() ? 150 : 0, 0.1f));

            float finalModuleY = moduleY;
            float finalBgHeight = bgHeight;
            int radius = finalBgHeight == 20 ? 8 : 9;

            if (module.getMenuSizeAnimation().finished(Direction.FORWARDS) && !Mouse.isButtonDown(0)) {
                module.getMenuSizeAnimation().changeDirection();
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(posX + 77.5, moduleY + (finalBgHeight / 2), 0.0);
            GlStateManager.scale(1 - module.getMenuSizeAnimation().getOutput(), 1 - module.getMenuSizeAnimation().getOutput(), 0.0);
            GlStateManager.translate(-posX - 77.5, -moduleY - (finalBgHeight / 2), 0.0);

            RoundedUtil.drawRoundedRect(posX, moduleY, 155, finalBgHeight, radius, this.getColor(this.white));

            if (module.getAnimationAlpha() != 0) {
                this.bloomTasks.add(() -> {
                    GlStateManager.pushMatrix();
                    GlStateManager.translate(posX + 77.5, finalModuleY + (finalBgHeight / 2), 0.0);
                    GlStateManager.scale(this.guiAnimation.getOutput(), this.guiAnimation.getOutput(), 0);
                    GlStateManager.scale(1 - module.getMenuSizeAnimation().getOutput(), 1 - module.getMenuSizeAnimation().getOutput(), 0.0);
                    GlStateManager.translate(-posX - 77.5, -finalModuleY - (finalBgHeight / 2), 0.0);
                    RoundedUtil.drawGradientRoundedRect(posX, finalModuleY, 155, finalBgHeight, radius, this.getColor(RenderUtil.reAlpha(HUD.color(1), module.getAnimationAlpha() + 105)), this.getColor(RenderUtil.reAlpha(HUD.color(1), module.getAnimationAlpha() + 105)), this.getColor(RenderUtil.reAlpha(HUD.color(4), module.getAnimationAlpha() + 105)), this.getColor(RenderUtil.reAlpha(HUD.color(4), module.getAnimationAlpha() + 105)));
                    GlStateManager.popMatrix();
                });
                RoundedUtil.drawGradientRoundedRect(posX, moduleY, 155, finalBgHeight, radius, this.getColor(RenderUtil.reAlpha(HUD.color(1), module.getAnimationAlpha())), this.getColor(RenderUtil.reAlpha(HUD.color(1), module.getAnimationAlpha())), this.getColor(RenderUtil.reAlpha(HUD.color(4), module.getAnimationAlpha())), this.getColor(RenderUtil.reAlpha(HUD.color(4), module.getAnimationAlpha())));
            }

            FontManager.axiformaBold20.drawString(module.getName(), posX + 5, moduleY + 6, this.getColor(module.isState() ? white : new Color(64, 64, 64, 200)).getRGB());

            moduleY += 20;

            for (Value<?> value : module.getValues()) {
                if (value.isHidden()) {
                    value.setAimHeight(0);
                    value.setAnimation(0);
                    if (value instanceof NumberValue nv) {
                        nv.setAnimatedLength(0);
                    } else if (value instanceof MultiNumberValue mnv) {
                        mnv.setAnimatedL(0);
                        mnv.setAnimatedR(0);
                    }
                } else {
                    value.setAimHeight(value.getNormalHeight());
                }

                value.setHeight(AnimationUtil.smooth(value.getHeight(), value.getAimHeight(), 0.4f));

                if (value.getHeight() == 0 && value.getAimHeight() == 0) continue;

                boolean scissorStarted = false;
                if (this.guiAnimation.getOutput() == 1 && module.getMenuSizeAnimation().getOutput() == 0) {
                    RenderUtil.startGlScissor((int) posX, (int) moduleY, 155, (int) value.getHeight());
                    scissorStarted = true;
                }

                if (value instanceof BoolValue bv) {
                    bv.setAnimation(AnimationUtil.smooth(bv.getAnimation() * 10,  bv.getValue() ? 10 : 0, 0.2f) / 10);
                    FontManager.axiforma18.drawString(bv.getName(), posX + 6, moduleY + 7, this.getColor(new Color((int) (128 * (1 - bv.getAnimation())), (int) (128 * (1 - bv.getAnimation())), (int) (128 * (1 - bv.getAnimation())))).getRGB());
                    RoundedUtil.drawRoundedRect(posX + 136, moduleY + 6, 10, 10, 2.5f, this.getColor(Color.GRAY));
                    RoundedUtil.drawRoundedRect(posX + 137, moduleY + 7, 8, 8, 2, this.getColor(white));

                    if (bv.getAnimation() != 0) {
                        GlStateManager.pushMatrix();
                        GlStateManager.translate((posX + 141) * (1 - bv.getAnimation()), (moduleY + 11) * (1 - bv.getAnimation()), 0);
                        GlStateManager.scale(bv.getAnimation(), bv.getAnimation(), 0);
                        RoundedUtil.drawGradientRoundedRect(posX + 137, moduleY + 7, 8, 8, 2, this.getColor(HUD.color(4)), this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)));
                        FontManager.icon18.drawString("A", posX + 137.5f, moduleY + 9.5f, this.getColor(white).getRGB());
                        GlStateManager.popMatrix();
                    }

                    moduleY += bv.getHeight();
                } else if (value instanceof NumberValue nv) {
                    double percentage = (nv.getValue() - nv.getMin()) / (nv.getMax() - nv.getMin());
                    double displayLength = percentage * 140;

                    String valueText = String.valueOf(nv.getValue());
                    if (valueText.endsWith(".0")) {
                        valueText = valueText.substring(0, valueText.length() - 2);
                    }

                    nv.setAnimatedLength(AnimationUtil.smooth(nv.getAnimatedLength(), (float) displayLength, 0.2f));
                    nv.setSliderSize(AnimationUtil.smooth(nv.getSliderSize(), (MouseUtils.isHovering((float) (posX + displayLength), moduleY + 17, 10, 10, mouseX, mouseY) || nv.isSliding()) ? 2 : 0, 0.2f));
                    nv.setAnimation(AnimationUtil.smooth(nv.getAnimation(), module.isState() ? 1 : 0, 0.1f));

                    FontManager.axiforma18.drawString(nv.getName(), posX + 6, moduleY + 7, this.getColor(Color.BLACK).getRGB());
                    FontManager.axiforma14.drawString(valueText, posX + 145 - FontManager.axiforma14.getStringWidth(valueText), moduleY + 9, this.getColor(Color.BLACK).getRGB());

                    RoundedUtil.drawRoundedRect(posX + 6, moduleY + 20, 140, 2, 1.5f, this.getColor(new Color((int) (128 + 72 * nv.getAnimation()), (int) (128 + 72 * nv.getAnimation()), (int) (128 + 72 * nv.getAnimation()))));

                    if (displayLength != 0) {
                        if (module.isState()) {
                            RoundedUtil.drawRoundedRect(posX + 6, moduleY + 20, nv.getAnimatedLength(), 2, 1.5f, this.getColor(Color.GRAY));
                        } else {
                            RoundedUtil.drawGradientRoundedRect(posX + 6, moduleY + 20.5f, nv.getAnimatedLength(), 1, 1.5f, this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)), this.getColor(HUD.color(4)));
                        }
                    }

                    RoundedUtil.drawRoundedRect(posX + 2.5f + nv.getAnimatedLength() - nv.getSliderSize() / 2, moduleY + 17.5f - nv.getSliderSize() / 2, 7 + nv.getSliderSize(), 7 + nv.getSliderSize(), 3 + nv.getSliderSize() / 2, this.getColor(Color.DARK_GRAY));
                    RoundedUtil.drawRoundedRect(posX + 3.5f + nv.getAnimatedLength() - nv.getSliderSize() / 2, moduleY + 18.5f - nv.getSliderSize() / 2, 5 + nv.getSliderSize(), 5 + nv.getSliderSize(), 2 + nv.getSliderSize() / 2, this.getColor(white));

                    if (nv.isSliding()) {
                        double v = Math.max(nv.getMin(), Math.min(nv.getMax(), this.round((mouseX - posX - 6) * ((nv.getMax() - nv.getMin()) / 140D) + nv.getMin(), nv.getInc())));
                        nv.setValue((double) Math.round(v * (1.0 / nv.getInc())) / (1.0 / nv.getInc()));
                    }

                    moduleY += nv.getHeight();
                } else if (value instanceof MultiNumberValue mnv) {
                    double percentageL = (mnv.getValue()[0] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                    double percentageR = (mnv.getValue()[1] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                    float minX = (float) (percentageL * 140);
                    float maxX = (float) (percentageR * 140);

                    String minValue = String.valueOf(mnv.getValue()[0]);
                    String maxValue = String.valueOf(mnv.getValue()[1]);

                    if (minValue.endsWith(".0")) {
                        minValue = minValue.substring(0, minValue.length() - 2);
                    }

                    if (maxValue.endsWith(".0")) {
                        maxValue = maxValue.substring(0, maxValue.length() - 2);
                    }

                    mnv.setAnimatedL(AnimationUtil.smooth(mnv.getAnimatedL(), minX, 0.2f));
                    mnv.setAnimatedR(AnimationUtil.smooth(mnv.getAnimatedR(), maxX, 0.2f));
                    mnv.setLSliderSize(AnimationUtil.smooth(mnv.getLSliderSize(), mnv.isSlidingL() ? 2 : 0, 0.2f));
                    mnv.setRSliderSize(AnimationUtil.smooth(mnv.getRSliderSize(), mnv.isSlidingR() ? 2 : 0, 0.2f));
                    mnv.setAnimation(AnimationUtil.smooth(mnv.getAnimation(), module.isState() ? 1 : 0, 0.1f));

                    FontManager.axiforma18.drawString(mnv.getName(), posX + 6, moduleY + 7, this.getColor(Color.BLACK).getRGB());
                    FontManager.axiforma14.drawString(minValue + "-" + maxValue, posX + 145 - FontManager.axiforma14.getStringWidth(minValue + "-" + maxValue), moduleY + 9, this.getColor(Color.BLACK).getRGB());

                    RoundedUtil.drawRoundedRect(posX + 6, moduleY + 20, 140, 2, 1.5f, this.getColor(new Color((int) (128 + 72 * mnv.getAnimation()), (int) (128 + 72 * mnv.getAnimation()), (int) (128 + 72 * mnv.getAnimation()))));

                    if (maxX != 0) {
                        if (module.isState()) {
                            RoundedUtil.drawRoundedRect(posX + 6 + mnv.getAnimatedL(), moduleY + 20, mnv.getAnimatedR() - mnv.getAnimatedL(), 2, 1.5f, this.getColor(Color.GRAY));
                        } else {
                            RoundedUtil.drawGradientRoundedRect(posX + 6 + mnv.getAnimatedL(), moduleY + 20.5f, mnv.getAnimatedR() - mnv.getAnimatedL(), 1, 1.5f, this.getColor(HUD.color(1)), this.getColor(HUD.color(1)), this.getColor(HUD.color(4)), this.getColor(HUD.color(4)));
                        }
                    }

                    // left slider
                    RoundedUtil.drawRoundedRect(posX + 2.5f + mnv.getAnimatedL() - mnv.getLSliderSize() / 2, moduleY + 17.5f - mnv.getLSliderSize() / 2, 7 + mnv.getLSliderSize(), 7 + mnv.getLSliderSize(), 3 + mnv.getLSliderSize() / 2, this.getColor(Color.DARK_GRAY));
                    RoundedUtil.drawRoundedRect(posX + 3.5f + mnv.getAnimatedL() - mnv.getLSliderSize() / 2, moduleY + 18.5f - mnv.getLSliderSize() / 2, 5 + mnv.getLSliderSize(), 5 + mnv.getLSliderSize(), 2 + mnv.getLSliderSize() / 2, this.getColor(white));

                    // right slider
                    RoundedUtil.drawRoundedRect(posX + 2.5f + mnv.getAnimatedR() - mnv.getRSliderSize() / 2, moduleY + 17.5f - mnv.getRSliderSize() / 2, 7 + mnv.getRSliderSize(), 7 + mnv.getRSliderSize(), 3 + mnv.getRSliderSize() / 2, this.getColor(Color.DARK_GRAY));
                    RoundedUtil.drawRoundedRect(posX + 3.5f + mnv.getAnimatedR() - mnv.getRSliderSize() / 2, moduleY + 18.5f - mnv.getRSliderSize() / 2, 5 + mnv.getRSliderSize(), 5 + mnv.getRSliderSize(), 2 + mnv.getRSliderSize() / 2, this.getColor(white));

                    double possibleValue = this.round((mouseX - posX - 6) * ((mnv.getMax() - mnv.getMin()) / 140) + mnv.getMin(), mnv.getInc());
                    if (mnv.isSlidingR()) {
                        if (possibleValue < mnv.getValue()[0]) {
                            mnv.setSlidingR(false);
                            mnv.setSlidingL(true);
                        } else {
                            double v = Math.max(mnv.getValue()[0], Math.min(mnv.getMax(), possibleValue));
                            mnv.setValue(new double[]{mnv.getValue()[0], Math.round(v * (1.0 / mnv.getInc())) / (1.0 / mnv.getInc())});
                        }
                    } else if (mnv.isSlidingL()) {
                        if (possibleValue > mnv.getValue()[1]) {
                            mnv.setSlidingR(true);
                            mnv.setSlidingL(false);
                        } else {
                            double v = Math.max(mnv.getMin(), Math.min(mnv.getValue()[1], possibleValue));
                            mnv.setValue(new double[]{Math.round(v * (1.0 / mnv.getInc())) / (1.0 / mnv.getInc()), mnv.getValue()[1]});
                        }
                    }

                    moduleY += mnv.getHeight();
                } else if (value instanceof ModeValue mv) {
                    mv.setNormalHeight(mv.isUnfold() ? 52 + mv.getModes().length * (FontManager.axiformaBold18.getHeight() + 6) : 44);
                    mv.setAnimation(AnimationUtil.smooth(mv.getAnimation() * 10, mv.isUnfold() ? 10 : 0, 0.3f) / 10);

                    FontManager.axiforma18.drawString(mv.getName(), posX + 6, moduleY + 7, this.getColor(Color.BLACK).getRGB());
                    RoundedUtil.drawRoundedRect(posX + 7, moduleY + 19, 140, 18, 6, this.getColor(Color.GRAY));
                    RoundedUtil.drawRoundedRect(posX + 8, moduleY + 20, 138, 16, 5.5f, this.getColor(white));
                    FontManager.axiformaBold18.drawString(mv.getValue(), posX + 14, moduleY + 25, this.getColor(Color.DARK_GRAY).getRGB());

                    GlStateManager.pushMatrix();
                    GlStateManager.translate(posX + 138, moduleY + 28, 0);
                    GlStateManager.rotate(-180 * mv.getAnimation(), 0, 0, 1);
                    FontManager.icon24.drawString("S", -4, -3, this.getColor(Color.DARK_GRAY).getRGB());
                    GlStateManager.popMatrix();

                    if (mv.isUnfold()) {
                        float y = moduleY + 50;
                        GlStateManager.pushMatrix();
                        GlStateManager.translate(posX + 77, moduleY + 43, 0);
                        GlStateManager.scale(1, mv.getAnimation(), 0);
                        GlStateManager.translate(-posX - 77, -moduleY - 43, 0);

                        RoundedUtil.drawRoundedRect(posX + 7, moduleY + 43, 140, mv.getModes().length * (FontManager.axiformaBold18.getHeight() + 6) + 2, 8, this.getColor(Color.GRAY));
                        RoundedUtil.drawRoundedRect(posX + 8, moduleY + 44, 138, mv.getModes().length * (FontManager.axiformaBold18.getHeight() + 6), 7.5f, this.getColor(white));

                        for (String name : mv.getModes()) {
                            if (mv.is(name)) {
                                mv.setYAnimation(AnimationUtil.smooth(mv.getYAnimation(), y - moduleY - 53, 0.3f));
                                RoundedUtil.drawGradientRoundedRect(posX + 10, moduleY + 49 + mv.getYAnimation(), 134, FontManager.axiformaBold18.getHeight() + 2, 5.5f, this.getColor(RenderUtil.reAlpha(HUD.color(1).darker(), 180)), this.getColor(RenderUtil.reAlpha(HUD.color(1).darker(), 180)), this.getColor(RenderUtil.reAlpha(HUD.color(4).darker(), 180)), this.getColor(RenderUtil.reAlpha(HUD.color(4).darker(), 180)));
                            }

                            FontManager.axiformaBold18.drawString(name, posX + 14, y, mv.is(name) ? this.getColor(white).getRGB() : this.getColor(Color.DARK_GRAY).getRGB());

                            y += FontManager.axiformaBold18.getHeight() + 6;
                        }

                        GlStateManager.popMatrix();
                    }

                    moduleY += mv.getHeight();
                } else if (value instanceof ColorValue cv) {
                    final HSBData hsbData = new HSBData(cv.getColor());
                    float alpha = (float) (15 >> 24 & 0xFF) / 255.0f;
                    float red = (float) (15 >> 16 & 0xFF) / 255.0f;
                    float green = (float) (15 >> 8 & 0xFF) / 255.0f;
                    float blue = (float) (15 & 0xFF) / 255.0f;

                    cv.setColorBarY(AnimationUtil.smooth(cv.getColorBarY(), hsbData.getHue() * 60, 0.3f));
                    cv.setPosAnimation(new float[]{AnimationUtil.smooth(cv.getPosAnimation()[0], hsbData.getSaturation() * 60, 0.3f), AnimationUtil.smooth(cv.getPosAnimation()[1], (1 - hsbData.getBrightness()) * 60, 0.3f)});
                    cv.setAnimation(AnimationUtil.smooth(cv.getAnimation(), MouseUtils.isHovering(posX + 23 + hsbData.getSaturation() * 60, moduleY + 17 + (1 - hsbData.getBrightness()) * 70, 12, 12, mouseX, mouseY) || (cv.isSliding() && MouseUtils.isHovering(posX + 24, moduleY + 18, 72, 72, mouseX, mouseY)) ? 2 : 0, 0.2f));
                    cv.setSliderSize(AnimationUtil.smooth(cv.getSliderSize(), MouseUtils.isHovering(posX + 109, moduleY + 22 + hsbData.getHue() * 60, 17, 5, mouseX, mouseY) || (cv.isSliding() && MouseUtils.isHovering(posX + 112, moduleY + 23, 11, 62, mouseX, mouseY)) ? 0.5f : 0, 0.1f));

                    FontManager.axiforma18.drawString(cv.getName(), posX + 6, moduleY + 7, this.getColor(Color.BLACK).getRGB());
                    RoundedUtil.drawRoundedRect(posX + 30, moduleY + 24, 60, 60, 10, this.getColor(Color.getHSBColor(hsbData.getHue(), 1.0f, 1.0f)));
                    RoundedUtil.drawGradientWithAlphaRoundedRect(posX + 30, moduleY + 24, 60, 60, 10, this.getColor(Color.getHSBColor(hsbData.getHue(), 0.0f, 1.0f)), this.getColor(Color.getHSBColor(hsbData.getHue(), 0.0f, 1.0f)), this.getColor(new Color(red, green, blue, alpha)), this.getColor(new Color(red, green, blue, alpha)));
                    RoundedUtil.drawGradientWithAlphaRoundedRect(posX + 30, moduleY + 24, 60, 60, 10, this.getColor(Color.getHSBColor(hsbData.getHue(), 1.0f, 0.0f)), this.getColor(new Color(red, green, blue, alpha)), this.getColor(Color.getHSBColor(hsbData.getHue(), 1.0f, 0.0f)), this.getColor(new Color(red, green, blue, alpha)));
                    RoundedUtil.drawRoundedRect(posX + 26 + cv.getPosAnimation()[0] - cv.getAnimation() / 2, moduleY + 20 + cv.getPosAnimation()[1] - cv.getAnimation() / 2, 8 + cv.getAnimation(), 8 + cv.getAnimation(), 3.5f + cv.getAnimation() / 2, this.getColor(Color.DARK_GRAY));
                    RoundedUtil.drawRoundedRect(posX + 27 + cv.getPosAnimation()[0] - cv.getAnimation() / 2, moduleY + 21 + cv.getPosAnimation()[1] - cv.getAnimation() / 2, 6 + cv.getAnimation(), 6 + cv.getAnimation(), 2.5f + cv.getAnimation() / 2, this.getColor(cv.getColor()));

                    // render color bar
                    RoundedUtil.drawColorBar(posX + 113, moduleY + 24, 9, 60, 3, 5);
                    RoundedUtil.drawRoundedRect(posX + 110 - cv.getSliderSize(), moduleY + 23 + cv.getColorBarY() - cv.getSliderSize(), 15 + cv.getSliderSize() * 2, 3 + cv.getSliderSize() * 2, 1.5f, this.getColor(Color.DARK_GRAY));
                    RoundedUtil.drawRoundedRect(posX + 110.8f - cv.getSliderSize(), moduleY + 23.8f + cv.getColorBarY() - cv.getSliderSize(), 13.4f + cv.getSliderSize() * 2, 1.6f + cv.getSliderSize() * 2, 1, this.getColor(this.white));

                    if (cv.isSliding()) {
                        if (MouseUtils.isHovering(posX + 24, moduleY + 18, 72, 72, mouseX, mouseY)) {
                            hsbData.setSaturation(Math.max(0, Math.min(1, (mouseX - posX - 30) / 60.1f)));
                            hsbData.setBrightness(Math.max(0, Math.min(1, 1 - (mouseY - moduleY - 24) / 60.1f)));
                            cv.setValue(hsbData.getAsColor().getRGB());
                        } else if (MouseUtils.isHovering(posX + 112, moduleY + 23, 11, 62, mouseX, mouseY)) {
                            hsbData.setHue(Math.max(0, Math.min(1, (mouseY - moduleY - 24) / 60.1f)));
                            cv.setValue(hsbData.getAsColor().getRGB());
                        }
                    }

                    moduleY += cv.getHeight();
                } else if (value instanceof TextValue tv) {
                    String[] texts = tv.getValue().split("\\n");

                    int height = (FontManager.axiforma18.getHeight() + 2) * (texts.length - 1);
                    tv.setNormalHeight(height + 44);

                    FontManager.axiforma18.drawString(tv.getName(), posX + 6, moduleY + 7, this.getColor(Color.BLACK).getRGB());
                    RoundedUtil.drawRoundedRect(posX + 7, moduleY + 19, 140, 18 + height, 6, this.getColor(Color.GRAY));
                    RoundedUtil.drawRoundedRect(posX + 8, moduleY + 20, 138, 16 + height, 5.5f, this.getColor(this.white));

                    for (int i = 0; i < texts.length; ++i) {
                        float yPos = moduleY + 25 + (FontManager.axiforma18.getHeight() + 2) * i;

                        String displayText = texts[i];

                        if (this.editingValue == tv && i == texts.length - 1 && tv.getTimer().hasTimePassed(400)) {
                            displayText += "|";
                        }

                        if (tv.getTimer().hasTimePassed(800)) {
                            tv.getTimer().reset();
                        }

                        FontManager.axiforma18.drawString(displayText, posX + 14, yPos, this.getColor(Color.DARK_GRAY).getRGB());
                    }

                    moduleY += tv.getHeight();
                }

                if (scissorStarted) {
                    RenderUtil.stopGlScissor();
                }
            }

            GlStateManager.popMatrix();
            moduleY += 7;
        }

        return moduleY - this.guiY - this.dragWheel - 5;
    }

    private void click(List<Module> modules, float posX, int mouseX, int mouseY, int mouseButton) {
        float moduleY = this.guiY + this.dragWheel + 5;
        this.drawBloom();

        for (Module module : modules) {
            if (MouseUtils.isHovering(posX, moduleY, 155, 20, mouseX, mouseY)) {
                if (mouseButton == 0) {
                    module.toggle();
                    module.getMenuSizeAnimation().setDirection(Direction.FORWARDS);
                }
                return;
            }

            moduleY += 20;

            for (Value<?> value : module.getValues()) {
                if (value.getHeight() == 0 && value.getAimHeight() == 0) continue;

                if (value instanceof BoolValue bv) {
                    if (MouseUtils.isHovering(posX, moduleY, 155, bv.getHeight(), mouseX, mouseY) && mouseButton == 0) {
                        bv.setValue(!bv.getValue());
                    }

                    moduleY += bv.getHeight();
                } else if (value instanceof NumberValue nv) {
                    if (MouseUtils.isHovering(posX + 6, moduleY + 17, 140, 10, mouseX, mouseY) && mouseButton == 0) {
                        nv.setSliding(true);
                        this.editingValue = nv;
                    }

                    moduleY += nv.getHeight();
                } else if (value instanceof MultiNumberValue mnv) {
                    double percentageL = (mnv.getValue()[0] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                    double percentageR = (mnv.getValue()[1] - mnv.getMin()) / (mnv.getMax() - mnv.getMin());
                    float minX = (float) (percentageL * 140);
                    float maxX = (float) (percentageR * 140);

                    if (MouseUtils.isHovering(posX, moduleY + 17, minX + 10, 10, mouseX, mouseY) && mouseButton == 0) {
                        mnv.setSlidingL(true);
                        this.editingValue = mnv;
                    } else if (MouseUtils.isHovering(posX + 1 + maxX, moduleY + 17, 150 - maxX, 10, mouseX, mouseY) && mouseButton == 0) {
                        mnv.setSlidingR(true);
                        this.editingValue = mnv;
                    }

                    moduleY += mnv.getHeight();
                } else if (value instanceof ModeValue mv) {
                    if (MouseUtils.isHovering(posX + 7, moduleY + 19, 140, 18, mouseX, mouseY) && (mouseButton == 0 || mouseButton == 1)) {
                        mv.setUnfold(!mv.isUnfold());
                    }

                    if (mv.isUnfold()) {
                        float y = moduleY + 50;

                        for (String name : mv.getModes()) {
                            if (MouseUtils.isHovering(posX + 8, y - 3, 138, FontManager.axiformaBold18.getHeight() + 6, mouseX, mouseY) && mouseButton == 0) {
                                mv.setValue(name);
                            }

                            y += FontManager.axiformaBold18.getHeight() + 6;
                        }
                    }

                    moduleY += mv.getHeight();
                } else if (value instanceof ColorValue cv) {
                    final HSBData hsbData = new HSBData(cv.getColor());

                    if ((MouseUtils.isHovering(posX + 23 + hsbData.getSaturation() * 60, moduleY + 17 + (1 - hsbData.getBrightness()) * 60, 12, 12, mouseX, mouseY) || MouseUtils.isHovering(posX + 109, moduleY + 22 + hsbData.getHue() * 60, 17, 5, mouseX, mouseY)) && mouseButton == 0) {
                        cv.setSliding(true);
                        this.editingValue = cv;
                    }

                    moduleY += cv.getHeight();
                } else if (value instanceof TextValue tv) {
                    String[] texts = tv.getValue().split("\\n");
                    int height = (FontManager.axiforma18.getHeight() + 2) * (texts.length - 1);

                    if (MouseUtils.isHovering(posX + 7, moduleY + 19, 140, 18 + height, mouseX, mouseY) && mouseButton == 0) {
                        if (this.editingValue != tv) {
                            tv.getTimer().reset();
                            this.editingValue = tv;
                        }
                    } else {
                        if (this.editingValue == tv) {
                            this.editingValue = null;
                        }
                    }

                    moduleY += tv.getHeight();
                }
            }

            moduleY += 7;
        }
    }

    private float renderConfigs(List<ConfigInfo> configs, float posX, int mouseX, int mouseY, int mode) {
        float renderY = this.guiY + this.dragWheel;
        float configSize = configs.size() * 45 + 31;

        GlStateManager.pushMatrix();
        if (this.configAnimation.getOutput() != 0) {
            GlStateManager.translate(posX + 115, renderY + 10 + configSize / 2f, 0);
            GlStateManager.scale(1 - this.configAnimation.getOutput(), 1 - this.configAnimation.getOutput(), 1);
            GlStateManager.translate(-posX - 115, -renderY - 10 - configSize / 2f, 0);
        }

        RoundedUtil.drawRoundedRect(posX, renderY + 10, 230, configSize, 12, this.getColor(this.white));
        RoundedUtil.drawRoundedRect(posX + 180, renderY + 16, 16, 16, 7.5f, this.getColor(new Color(84, 168, 143, 160)));
        RoundedUtil.drawRoundedRect(posX + 202, renderY + 16, 16, 16, 7.5f, this.getColor(new Color(168, 141, 84, 160)));
        FontManager.axiformaBold26.drawString(mode == 0 ? "Module Configs" : "HUD Configs", posX + 12, renderY + 18, this.getColor(Color.GRAY).getRGB());
        FontManager.icon44.drawString("d", posX + 180.5f, renderY + 16, this.getColor(this.white).getRGB());
        FontManager.icon36.drawString("T", posX + 204, renderY + 18.5f, this.getColor(this.white).getRGB());

        renderY += 10;

        for (ConfigInfo config : configs) {

            if (config.getLoadButtonSize().finished(Direction.FORWARDS) && !Mouse.isButtonDown(0)) {
                config.getLoadButtonSize().changeDirection();
            }

            if (config.getSaveButtonSize().finished(Direction.FORWARDS) && !Mouse.isButtonDown(0)) {
                config.getSaveButtonSize().changeDirection();
            }

            RoundedUtil.drawRoundedRect(posX + 10, renderY + 30, 210, 35, 8, this.getColor(Color.DARK_GRAY));
            RoundedUtil.drawRoundedRect(posX + 11, renderY + 31, 208, 33, 7, this.getColor(new Color(190, 190, 190)));

            config.setSaveAnimation(AnimationUtil.smooth(config.getSaveAnimation(), MouseUtils.isHovering(posX + 167, renderY + 38, 20, 20, mouseX, mouseY) ? 1 : 0, 0.3f));
            config.setLoadAnimation(AnimationUtil.smooth(config.getLoadAnimation(), MouseUtils.isHovering(posX + 193, renderY + 38, 20, 20, mouseX, mouseY) ? 1 : 0, 0.3f));

            GlStateManager.pushMatrix();
            if (config.getSaveButtonSize().getOutput() != 0) {
                GlStateManager.translate(posX + 177, renderY + 48, 0);
                GlStateManager.scale(1 - config.getSaveButtonSize().getOutput(), 1 - config.getSaveButtonSize().getOutput(), 1);
                GlStateManager.translate(-posX - 177, -renderY - 48, 0);
            }
            RoundedUtil.drawRoundedRect(posX + 167, renderY + 38, 20, 20, 5, this.getColor(new Color(207, 149, 0)));
            RoundedUtil.drawRoundedRect(posX + 168, renderY + 39, 18, 18, 4.5f, this.getColor(new Color((int) (190 + 17 * config.getSaveAnimation()), (int) (190 - 41 * config.getSaveAnimation()), (int) (190 - 190 * config.getSaveAnimation()))));
            RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/save.png"), posX + 169, renderY + 40, 16, 16, this.getColor(this.white).getRGB());
            GlStateManager.popMatrix();

            GlStateManager.pushMatrix();
            if (config.getLoadButtonSize().getOutput() != 0) {
                GlStateManager.translate(posX + 203, renderY + 48, 0);
                GlStateManager.scale(1 - config.getLoadButtonSize().getOutput(), 1 - config.getLoadButtonSize().getOutput(), 1);
                GlStateManager.translate(-posX - 203, -renderY - 48, 0);
            }
            RoundedUtil.drawRoundedRect(posX + 193, renderY + 38, 20, 20, 5, this.getColor(new Color(0, 111, 149)));
            RoundedUtil.drawRoundedRect(posX + 194, renderY + 39, 18, 18, 4.5f, this.getColor(new Color((int) (190 - 190 * config.getLoadAnimation()), (int) (190 - 79 * config.getLoadAnimation()), (int) (190 - 41 * config.getLoadAnimation()))));
            RenderUtil.drawImage(new ResourceLocation("client/images/clickGui/read.png"), posX + 195, renderY + 40, 16, 16, this.getColor(this.white).getRGB());
            GlStateManager.popMatrix();

            FontManager.axiforma22.drawString(config.name, posX + 16, renderY + 36, this.getColor(Color.DARK_GRAY).getRGB());
            FontManager.axiforma16.drawString("Modified Time: " + config.date, posX + 16, renderY + 52, this.getColor(Color.GRAY).getRGB());
            renderY += 45;
        }

        GlStateManager.popMatrix();

        return renderY - this.guiY - this.dragWheel - 10;
    }

    private void click(List<ConfigInfo> configs, float posX, int mouseX, int mouseY, int mouseButton, int mode) throws IOException {
        float posY = this.guiY + this.dragWheel;
        boolean canOpen = MouseUtils.isHovering(posX + 179, posY + 15, 18, 18, mouseX, mouseY);
        boolean canRefresh = MouseUtils.isHovering(posX + 201, posY + 15, 18, 18, mouseX, mouseY);

        if (mode == 0) {
            if (canOpen && mouseButton == 0) {
                Desktop.getDesktop().open(ConfigManager.moduleDir);
            } else if (canRefresh && mouseButton == 0) {
                this.moduleConfigs.clear();
                for (String[] configInfo : Client.instance.getConfigManager().getModuleConfigs()) {
                    this.moduleConfigs.add(new ConfigInfo(configInfo[0], configInfo[1], 0, 0, new EaseOutExpo(200, 0.1), new EaseOutExpo(200, 0.1)));
                }
            }
        } else if (mode == 1) {
            if (canOpen && mouseButton == 0) {
                Desktop.getDesktop().open(ConfigManager.hudDir);
            } else if (canRefresh && mouseButton == 0) {
                this.hudConfigs.clear();
                for (String[] configInfo : Client.instance.getConfigManager().getHudConfigs()) {
                    this.hudConfigs.add(new ConfigInfo(configInfo[0], configInfo[1], 0, 0, new EaseOutExpo(200, 0.1), new EaseOutExpo(200, 0.1)));
                }
            }
        }

        posY += 10;

        for (ConfigInfo config : configs) {
            boolean canSave = MouseUtils.isHovering(posX + 167, posY + 38, 20, 20, mouseX, mouseY);
            boolean canLoad = MouseUtils.isHovering(posX + 193, posY + 38, 20, 20, mouseX, mouseY);

            if (mode == 0) {
                if (canSave && mouseButton == 0) {
                    config.getSaveButtonSize().setDirection(Direction.FORWARDS);
                    Client.instance.getConfigManager().saveModuleConfig(config.name + ".json");
                    NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Config Manager", "Saved Module Config: " + config.name + ".json");
                } else if (canLoad && mouseButton == 0) {
                    config.getLoadButtonSize().setDirection(Direction.FORWARDS);
                    Client.instance.getConfigManager().loadModuleConfig(config.name + ".json");
                    NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Config Manager", "Loaded Module Config: " + config.name + ".json");
                }
            } else if (mode == 1) {
                if (canSave && mouseButton == 0) {
                    config.getSaveButtonSize().setDirection(Direction.FORWARDS);
                    Client.instance.getConfigManager().saveHudConfig(config.name + ".json");
                    NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Config Manager", "Saved Hud Config: " + config.name + ".json");
                } else if (canLoad && mouseButton == 0) {
                    config.getLoadButtonSize().setDirection(Direction.FORWARDS);
                    Client.instance.getConfigManager().loadHudConfig(config.name + ".json");
                    NotificationManager.addNotification(NotificationManager.NotificationType.SUCCESS, "Config Manager", "Loaded Hud Config: " + config.name + ".json");
                }
            }

            posY += 45;
        }
    }

    private void resetConfigList() {
        this.moduleConfigs.clear();
        this.hudConfigs.clear();

        for (String[] config : Client.instance.getConfigManager().getModuleConfigs()) {
            this.moduleConfigs.add(new ConfigInfo(config[0], config[1], 0, 0, new EaseOutExpo(200, 0.1), new EaseOutExpo(200, 0.1)));
        }

        for (String[] config : Client.instance.getConfigManager().getHudConfigs()) {
            this.hudConfigs.add(new ConfigInfo(config[0], config[1], 0, 0, new EaseOutExpo(200, 0.1), new EaseOutExpo(200, 0.1)));
        }
    }

    private void resetModuleList() {
        this.leftModules.clear();
        this.rightModules.clear();
        this.middleModules.clear();
        ArrayList<Module> modules = new ArrayList<>(Client.instance.getModuleManager().getModsByPage(this.currentPage));
        modules.sort((module1, module2) -> (int) (module2.getTotalValueHeight() - module1.getTotalValueHeight()));

        float[] groupHeights = new float[3];
        List<List<Module>> groups = new ArrayList<>();
        groups.add(this.leftModules);
        groups.add(this.middleModules);
        groups.add(this.rightModules);

        for (Module module : modules) {
            float height = 7;

            for (Value<?> value : module.getValues()) {
                if (value.isHidden()) continue;
                height += value.getHeight();
            }

            int index = 0;
            float minHeight = groupHeights[0];

            for (int i = 1; i < 3; ++i) {
                if (groupHeights[i] < minHeight) {
                    minHeight = groupHeights[i];
                    index = i;
                }
            }

            groups.get(index).add(module);
            groupHeights[index] += height;
        }
    }

    private void drawBloom() {
        HUD hud = Client.instance.getModuleManager().getModule(HUD.class);

        if (hud != null && !this.mc.gameSettings.ofFastRender && hud.bloomValue.getValue()) {
            this.stencilFramebuffer = RenderUtil.createFrameBuffer(this.stencilFramebuffer);
            this.stencilFramebuffer.framebufferClear();
            this.stencilFramebuffer.bindFramebuffer(false);

            for (Runnable runnable : this.bloomTasks) {
                runnable.run();
            }

            this.bloomTasks.clear();
            this.stencilFramebuffer.unbindFramebuffer();
            KawaseBloom.renderBloom(this.stencilFramebuffer.framebufferTexture, hud.bloomIterations.getValue().intValue(), hud.bloomOffset.getValue().intValue());
        }
    }

    private double round(double value, double inc) {
        if (inc <= 0) {
            return -114514.1919810F;
        } else if (inc == 1) {
            return Math.round(value);
        } else {
            return Math.round(value / inc) * inc;
        }
    }

    private Color getColor(Color color) {
        return RenderUtil.reAlpha(color, Math.min((int) (color.getAlpha() * this.guiAnimation.getOutput()), 255));
    }

    @Getter
    @Setter
    private static class ConfigInfo {
        private final String name;
        private final String date;
        private float saveAnimation;
        private float loadAnimation;
        private final EaseOutExpo saveButtonSize;
        private final EaseOutExpo loadButtonSize;

        ConfigInfo(String name, String date, float saveAnimation, float loadAnimation, EaseOutExpo saveButtonSize, EaseOutExpo loadButtonSize) {
            this.name = name;
            this.date = date;
            this.saveAnimation = saveAnimation;
            this.loadAnimation = loadAnimation;
            this.saveButtonSize = saveButtonSize;
            this.loadButtonSize = loadButtonSize;
        }
    }
}
