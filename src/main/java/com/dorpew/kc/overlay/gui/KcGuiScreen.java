package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.config.Config;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

public abstract class KcGuiScreen extends GuiScreen {

    protected float uiScale = 1.0F;
    protected float offsetX;
    protected float offsetY;

    private boolean draggingPanel;
    private boolean draggingResize;
    private int dragMouseX;
    private int dragMouseY;
    private float dragOffsetX;
    private float dragOffsetY;
    private float dragScale;

    protected abstract void initDesign();

    protected abstract void renderDesign(int mouseX, int mouseY, float partialTicks);

    @Override
    public void initGui() {
        this.uiScale = preferredScale();
        applyOffsets();
        initDesign();
    }

    private float preferredScale() {
        float maxW = this.width * 0.90F;
        float maxH = this.height * 0.76F;
        float fit = Math.min(maxW / Theme.PANEL_W, maxH / Theme.PANEL_H);
        float wanted = (float) Math.max(0.50D, Math.min(2.0D, Config.get().window_scale));
        float scale = fit * wanted;

        float hardCap = Math.min(this.width * 0.96F / Theme.PANEL_W,
                this.height * 0.92F / Theme.PANEL_H);
        if (scale > hardCap) scale = hardCap;
        if (scale < 0.30F) scale = 0.30F;
        return scale;
    }

    private void applyOffsets() {
        float freeX = Math.max(0.0F, this.width - Theme.PANEL_W * uiScale);
        float freeY = Math.max(0.0F, this.height - Theme.PANEL_H * uiScale);
        Config config = Config.get();
        double fx = Math.max(0.0D, Math.min(1.0D, config.window_pos_x));
        double fy = Math.max(0.0D, Math.min(1.0D, config.window_pos_y));
        this.offsetX = freeX * (float) fx;
        this.offsetY = freeY * (float) fy;
    }

    private void savePosition() {
        float freeX = Math.max(0.0F, this.width - Theme.PANEL_W * uiScale);
        float freeY = Math.max(0.0F, this.height - Theme.PANEL_H * uiScale);
        Config config = Config.get();
        config.window_pos_x = freeX <= 0.01F ? 0.5D : offsetX / freeX;
        config.window_pos_y = freeY <= 0.01F ? 0.5D : offsetY / freeY;
        Config.save();
    }

    private void setScale(float scale) {
        float clamped = Math.max(0.50F, Math.min(2.0F, scale));
        Config.get().window_scale = clamped;
        Config.save();
        this.uiScale = preferredScale();
        applyOffsets();
    }

    protected int designX(int mouseX) {
        return Math.round((mouseX - offsetX) / uiScale);
    }

    protected int designY(int mouseY) {
        return Math.round((mouseY - offsetY) / uiScale);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int dmx = designX(mouseX);
        int dmy = designY(mouseY);

        drawGradientRect(0, 0, this.width, this.height, 0x55000000, 0x55000000);

        GlStateManager.pushMatrix();
        GlStateManager.translate(offsetX, offsetY, 0.0F);
        GlStateManager.scale(uiScale, uiScale, 1.0F);

        Ui.roundedRect(0, 0, Theme.PANEL_W, Theme.PANEL_H, Theme.PANEL_RADIUS, Theme.BG, Config.get().alpha());
        renderDesign(dmx, dmy, partialTicks);

        Ui.roundedRect(Theme.PANEL_W / 2.0F - 18, 3, 36, 3, 1, Theme.SEPARATOR, 0.9F);
        Ui.roundedRect(Theme.PANEL_W - 15, Theme.PANEL_H - 15, 9, 9, 2, Theme.SEPARATOR, 0.9F);
        Ui.roundedRect(Theme.PANEL_W - 11, Theme.PANEL_H - 11, 5, 5, 2, Theme.BG, 1.0F);

        GlStateManager.popMatrix();
    }


    protected void enableScissor(float dx, float dy, float dw, float dh) {
        int factor = new ScaledResolution(this.mc).getScaleFactor();
        float sx = offsetX + dx * uiScale;
        float sy = offsetY + dy * uiScale;
        int x = (int) (sx * factor);
        int y = (int) (this.mc.displayHeight - (sy + dh * uiScale) * factor);
        int w = (int) (dw * uiScale * factor);
        int h = (int) (dh * uiScale * factor);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x, y, Math.max(0, w), Math.max(0, h));
    }

    protected void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }


    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        int dx = designX(mouseX);
        int dy = designY(mouseY);

        if (mouseButton == 1 && dx >= 0 && dx <= Theme.PANEL_W && dy >= 0 && dy <= Theme.PANEL_H) {
            beginPanelDrag(mouseX, mouseY);
            return;
        }
        if (mouseButton == 0 && dy >= 0 && dy <= 10
                && dx >= Theme.PANEL_W / 2.0F - 30 && dx <= Theme.PANEL_W / 2.0F + 30) {
            beginPanelDrag(mouseX, mouseY);
            return;
        }
        if (mouseButton == 0 && dx >= Theme.PANEL_W - 24 && dy >= Theme.PANEL_H - 24
                && dx <= Theme.PANEL_W && dy <= Theme.PANEL_H) {
            draggingResize = true;
            dragMouseX = mouseX;
            dragMouseY = mouseY;
            dragScale = Config.get().window_scale > 0 ? (float) Config.get().window_scale : 1.0F;
            dragOffsetX = offsetX;
            dragOffsetY = offsetY;
            return;
        }

        handleClick(dx, dy, mouseButton);
    }

    protected void handleClick(int mouseX, int mouseY, int mouseButton) {
    }

    private void beginPanelDrag(int mouseX, int mouseY) {
        draggingPanel = true;
        dragMouseX = mouseX;
        dragMouseY = mouseY;
        dragOffsetX = offsetX;
        dragOffsetY = offsetY;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (draggingPanel) {
            float freeX = Math.max(0.0F, this.width - Theme.PANEL_W * uiScale);
            float freeY = Math.max(0.0F, this.height - Theme.PANEL_H * uiScale);
            offsetX = dragOffsetX + (mouseX - dragMouseX);
            offsetY = dragOffsetY + (mouseY - dragMouseY);
            if (offsetX < 0) offsetX = 0;
            if (offsetY < 0) offsetY = 0;
            if (offsetX > freeX) offsetX = freeX;
            if (offsetY > freeY) offsetY = freeY;
            return;
        }
        if (draggingResize) {
            float dx = mouseX - dragMouseX;
            float dy = mouseY - dragMouseY;
            float delta = (dx / Theme.PANEL_W + dy / Theme.PANEL_H) / 2.0F;
            setScale(dragScale + delta);
            float freeX = Math.max(0.0F, this.width - Theme.PANEL_W * uiScale);
            float freeY = Math.max(0.0F, this.height - Theme.PANEL_H * uiScale);
            offsetX = Math.min(dragOffsetX, freeX);
            offsetY = Math.min(dragOffsetY, freeY);
            return;
        }
        handleDrag(designX(mouseX), designY(mouseY), clickedMouseButton);
    }

    protected void handleDrag(int mouseX, int mouseY, int button) {
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (draggingPanel) {
            draggingPanel = false;
            savePosition();
            return;
        }
        if (draggingResize) {
            draggingResize = false;
            savePosition();
            return;
        }
        handleRelease(designX(mouseX), designY(mouseY), state);
    }

    protected void handleRelease(int mouseX, int mouseY, int state) {
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = org.lwjgl.input.Mouse.getEventDWheel();
        if (wheel == 0) return;

        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL)) {
            setScale((float) Config.get().window_scale + (wheel > 0 ? 0.08F : -0.08F));
            return;
        }
        onScroll(wheel > 0 ? 1 : -1);
    }

    protected void onScroll(int direction) {
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    public static void open(GuiScreen screen) {
        net.minecraft.client.Minecraft.getMinecraft().displayGuiScreen(screen);
    }
}
