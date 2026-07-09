package myau.ui;

import myau.Myau;
import myau.module.Module;
import myau.module.modules.ArmorStatus;
import myau.module.modules.BuffEffects;
import myau.module.modules.HUD;
import myau.module.modules.TargetHUD;
import myau.property.properties.IntProperty;
import myau.util.ColorUtil;
import myau.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HudEditorGui extends GuiScreen {
    private final List<HudEditable> entries = new ArrayList<>();
    private HudEditable dragging;
    private float dragOffsetX;
    private float dragOffsetY;

    public HudEditorGui() {
        this.addEditable(Myau.moduleManager.getModule(TargetHUD.class));
        this.addEditable(Myau.moduleManager.getModule(ArmorStatus.class));
        this.addEditable(Myau.moduleManager.getModule(BuffEffects.class));
    }

    private void addEditable(Module module) {
        if (module instanceof HudEditable) {
            this.entries.add((HudEditable) module);
        }
    }

    private int getAccentColor(long offset) {
        HUD hud = (HUD) Myau.moduleManager.getModule(HUD.class);
        if (hud != null) {
            return hud.getColor(System.currentTimeMillis(), offset).getRGB();
        }
        return new Color(60, 162, 253).getRGB();
    }

    private Bounds getBounds(HudEditable entry) {
        float scale = entry.getHudEditorScale().getValue();
        float width = entry.getHudEditorWidth() * scale;
        float height = entry.getHudEditorHeight() * scale;
        float x = entry.getHudEditorOffsetX().getValue();
        float y = entry.getHudEditorOffsetY().getValue();

        switch (entry.getHudEditorPositionX().getValue()) {
            case 1:
                x += (float) this.width / 2.0F - width / 2.0F;
                break;
            case 2:
                x *= -1.0F;
                x += (float) this.width - width;
                break;
            default:
                break;
        }

        switch (entry.getHudEditorPositionY().getValue()) {
            case 1:
                y += (float) this.height / 2.0F - height / 2.0F;
                break;
            case 2:
                y *= -1.0F;
                y += (float) this.height - height;
                break;
            default:
                break;
        }

        return new Bounds(x, y, width, height);
    }

    private void moveEntry(HudEditable entry, float screenX, float screenY) {
        float scale = entry.getHudEditorScale().getValue();
        float width = entry.getHudEditorWidth() * scale;
        float height = entry.getHudEditorHeight() * scale;
        int offX;
        int offY;

        switch (entry.getHudEditorPositionX().getValue()) {
            case 1:
                offX = Math.round(screenX - (float) this.width / 2.0F + width / 2.0F);
                break;
            case 2:
                offX = Math.round((float) this.width - width - screenX);
                break;
            default:
                offX = Math.round(screenX);
                break;
        }

        switch (entry.getHudEditorPositionY().getValue()) {
            case 1:
                offY = Math.round(screenY - (float) this.height / 2.0F + height / 2.0F);
                break;
            case 2:
                offY = Math.round((float) this.height - height - screenY);
                break;
            default:
                offY = Math.round(screenY);
                break;
        }

        this.setClamped(entry.getHudEditorOffsetX(), offX);
        this.setClamped(entry.getHudEditorOffsetY(), offY);
    }

    private void setClamped(IntProperty property, int value) {
        property.setValue(Math.max(property.getMinimum(), Math.min(property.getMaximum(), value)));
    }

    private HudEditable getHoveredEntry(int mouseX, int mouseY) {
        for (int i = this.entries.size() - 1; i >= 0; i--) {
            HudEditable entry = this.entries.get(i);
            if (this.getBounds(entry).containsZone(mouseX, mouseY)) {
                return entry;
            }
        }
        return null;
    }

    private void drawEntry(HudEditable entry, int index, int mouseX, int mouseY) {
        Bounds bounds = this.getBounds(entry);
        boolean hovered = bounds.containsZone(mouseX, mouseY) || entry == this.dragging;
        int color = this.getAccentColor(index);
        int outline = hovered ? color : ColorUtil.scale(new Color(color), 1.0F, 135).getRGB();
        int bg = new Color(0, 0, 0, hovered ? 85 : 55).getRGB();

        RenderUtil.drawRoundedOutlineRect(bounds.x - 3.0F, bounds.y - 14.0F, bounds.width + 6.0F, bounds.height + 17.0F, 4.0F, 1.25F, bg, outline);
        RenderUtil.drawRoundedRect(bounds.x, bounds.y - 11.0F, (float) this.fontRendererObj.getStringWidth(((Module) entry).getName()) + 8.0F, 10.0F, 3.0F, new Color(0, 0, 0, 140).getRGB());
        this.fontRendererObj.drawStringWithShadow(((Module) entry).getName(), bounds.x + 4.0F, bounds.y - 10.0F, hovered ? color : -1);

        GlStateManager.pushMatrix();
        GlStateManager.scale(entry.getHudEditorScale().getValue(), entry.getHudEditorScale().getValue(), 1.0F);
        GlStateManager.translate(bounds.x / entry.getHudEditorScale().getValue(), bounds.y / entry.getHudEditorScale().getValue(), -450.0F);
        entry.renderHudEditorPreview();
        GlStateManager.popMatrix();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 65).getRGB());

        if (this.dragging != null) {
            if (Mouse.isButtonDown(0)) {
                this.moveEntry(this.dragging, (float) mouseX - this.dragOffsetX, (float) mouseY - this.dragOffsetY);
            } else {
                this.dragging = null;
            }
        }

        for (int i = 0; i < this.entries.size(); i++) {
            this.drawEntry(this.entries.get(i), i, mouseX, mouseY);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            HudEditable hovered = this.getHoveredEntry(mouseX, mouseY);
            if (hovered != null) {
                Bounds bounds = this.getBounds(hovered);
                this.dragging = hovered;
                this.dragOffsetX = (float) mouseX - bounds.x;
                this.dragOffsetY = (float) mouseY - bounds.y;
                return;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0) {
            this.dragging = null;
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            this.mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static class Bounds {
        private final float x;
        private final float y;
        private final float width;
        private final float height;

        private Bounds(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        private boolean contains(int mouseX, int mouseY) {
            return (float) mouseX >= this.x && (float) mouseX <= this.x + this.width
                    && (float) mouseY >= this.y && (float) mouseY <= this.y + this.height;
        }

        private boolean containsZone(int mouseX, int mouseY) {
            return (float) mouseX >= this.x - 3.0F && (float) mouseX <= this.x + this.width + 3.0F
                    && (float) mouseY >= this.y - 14.0F && (float) mouseY <= this.y + this.height + 3.0F;
        }
    }
}
