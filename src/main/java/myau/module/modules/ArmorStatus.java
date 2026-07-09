package myau.module.modules;

import myau.Myau;
import myau.event.EventTarget;
import myau.events.Render2DEvent;
import myau.module.Module;
import myau.property.properties.BooleanProperty;
import myau.property.properties.FloatProperty;
import myau.property.properties.IntProperty;
import myau.property.properties.ModeProperty;
import myau.property.properties.PercentProperty;
import myau.ui.HudEditable;
import myau.ui.HudEditorGui;
import myau.util.ColorUtil;
import myau.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ArmorStatus extends Module implements HudEditable {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final float DEFAULT_WIDTH = 118.0F;
    private static final float COMPACT_WIDTH = 72.0F;
    private static final float ICON_ONLY_WIDTH = 31.0F;
    private static final float HEIGHT = 31.0F;
    private static final float GAP = 4.0F;
    private static final float RADIUS = 4.0F;
    private static final int EDITOR_ROWS = 4;

    public final ModeProperty color = new ModeProperty("color", 0, new String[]{"DEFAULT", "HUD"});
    public final ModeProperty posX = new ModeProperty("position-x", 0, new String[]{"LEFT", "MIDDLE", "RIGHT"});
    public final ModeProperty posY = new ModeProperty("position-y", 0, new String[]{"TOP", "MIDDLE", "BOTTOM"});
    public final FloatProperty scale = new FloatProperty("scale", 1.0F, 0.5F, 1.5F);
    public final IntProperty offX = new IntProperty("offset-x", 8, -2000, 2000);
    public final IntProperty offY = new IntProperty("offset-y", 160, -2000, 2000);
    public final PercentProperty background = new PercentProperty("background", 25);
    public final BooleanProperty outline = new BooleanProperty("outline", false);
    public final BooleanProperty shadow = new BooleanProperty("shadow", true);
    public final BooleanProperty showName = new BooleanProperty("show-name", true);
    public final BooleanProperty showDurability = new BooleanProperty("show-durability", true);

    public ArmorStatus() {
        super("ArmorStatus", false);
    }

    private List<ItemStack> getEquippedArmor() {
        List<ItemStack> armor = new ArrayList<>();
        for (int slot = 3; slot >= 0; slot--) {
            ItemStack stack = mc.thePlayer.inventory.armorInventory[slot];
            if (stack != null) {
                armor.add(stack);
            }
        }
        return armor;
    }

    private float getDurability(ItemStack stack) {
        if (!stack.isItemStackDamageable() || stack.getMaxDamage() <= 0) {
            return 1.0F;
        }
        float remaining = (float) (stack.getMaxDamage() - stack.getItemDamage());
        return Math.max(0.0F, Math.min(1.0F, remaining / (float) stack.getMaxDamage()));
    }

    private int getArmorColor(float durability) {
        if (this.color.getValue() == 1) {
            HUD hud = (HUD) Myau.moduleManager.getModule(HUD.class);
            if (hud != null) {
                return hud.getColor(System.currentTimeMillis()).getRGB();
            }
        }
        return ColorUtil.getHealthBlend(durability).getRGB();
    }

    private int withAlpha(int color, int alpha) {
        return ColorUtil.scale(new Color(color), 1.0F, Math.min(Math.max(alpha, 0), 255)).getRGB();
    }

    private float getArmorWidth() {
        if (this.showName.getValue()) {
            return DEFAULT_WIDTH;
        }
        return this.showDurability.getValue() ? COMPACT_WIDTH : ICON_ONLY_WIDTH;
    }

    private String getArmorName(ItemStack stack, float width) {
        return mc.fontRendererObj.trimStringToWidth(stack.getDisplayName(), (int) (width - 36.0F));
    }

    private void drawArmorIcon(ItemStack stack) {
        GlStateManager.pushMatrix();
        GlStateManager.enableDepth();
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 7, 7);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.popMatrix();
    }

    private void drawArmorRow(ItemStack stack, float y) {
        float width = this.getArmorWidth();
        float durability = this.getDurability(stack);
        int percent = Math.round(durability * 100.0F);
        int color = this.getArmorColor(durability);
        int backgroundColor = new Color(0.0F, 0.0F, 0.0F, this.background.getValue().floatValue() / 100.0F).getRGB();
        int outlineColor = this.outline.getValue() ? this.withAlpha(color, 220) : new Color(0, 0, 0, 0).getRGB();
        float trackX = 31.0F;
        float trackY = HEIGHT - 6.0F;
        float trackWidth = width - trackX - 5.0F;
        float barWidth = trackWidth * durability;
        String name = this.showName.getValue() ? this.getArmorName(stack, width) : "";
        String percentText = percent + "%";
        int percentWidth = mc.fontRendererObj.getStringWidth(percentText);

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, y, 0.0F);
        RenderUtil.enableRenderState();
        RenderUtil.drawRoundedRect(1.0F, 2.0F, width, HEIGHT, RADIUS, new Color(0, 0, 0, 50).getRGB());
        RenderUtil.drawRoundedOutlineRect(0.0F, 0.0F, width, HEIGHT, RADIUS, 1.25F, backgroundColor, outlineColor);
        RenderUtil.drawRoundedRect(3.0F, 4.0F, 2.0F, HEIGHT - 8.0F, 1.0F, this.withAlpha(color, 210));
        RenderUtil.drawRoundedRect(5.0F, 6.0F, 20.0F, 20.0F, 3.0F, new Color(0, 0, 0, 70).getRGB());
        if (width > ICON_ONLY_WIDTH) {
            RenderUtil.drawRoundedRect(6.0F, 1.0F, width - 12.0F, 1.0F, 0.5F, this.withAlpha(color, 45));
        }
        if (this.showDurability.getValue() && trackWidth > 0.0F) {
            RenderUtil.drawRoundedRect(trackX, trackY, trackWidth, 3.0F, 1.5F, this.withAlpha(color, 65));
            RenderUtil.drawRoundedRect(trackX, trackY, barWidth, 3.0F, 1.5F, this.withAlpha(color, 235));
        }
        RenderUtil.disableRenderState();

        this.drawArmorIcon(stack);

        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        if (this.showName.getValue()) {
            mc.fontRendererObj.drawString(name, 31.0F, this.showDurability.getValue() ? 5.0F : 11.0F, -1, this.shadow.getValue());
        }
        if (this.showDurability.getValue()) {
            float percentX = this.showName.getValue() ? width - 5.0F - (float) percentWidth : 31.0F;
            float percentY = this.showName.getValue() ? 16.0F : 8.0F;
            mc.fontRendererObj.drawString(percentText, percentX, percentY, color | 0xFF000000, this.shadow.getValue());
        }
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.resetColor();
        GlStateManager.popMatrix();
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || mc.gameSettings.showDebugInfo || mc.currentScreen instanceof HudEditorGui) {
            return;
        }

        List<ItemStack> armor = this.getEquippedArmor();
        if (armor.isEmpty()) {
            return;
        }

        ScaledResolution resolution = new ScaledResolution(mc);
        float scale = this.scale.getValue();
        float listWidth = this.getArmorWidth();
        float listHeight = (float) armor.size() * HEIGHT + (float) Math.max(0, armor.size() - 1) * GAP;
        float x = this.offX.getValue().floatValue() / scale;
        float y = this.offY.getValue().floatValue() / scale;

        switch (this.posX.getValue()) {
            case 1:
                x += (float) resolution.getScaledWidth() / scale / 2.0F - listWidth / 2.0F;
                break;
            case 2:
                x *= -1.0F;
                x += (float) resolution.getScaledWidth() / scale - listWidth;
                break;
            default:
                break;
        }

        switch (this.posY.getValue()) {
            case 1:
                y += (float) resolution.getScaledHeight() / scale / 2.0F - listHeight / 2.0F;
                break;
            case 2:
                y *= -1.0F;
                y += (float) resolution.getScaledHeight() / scale - listHeight;
                break;
            default:
                break;
        }

        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, 1.0F);
        GlStateManager.translate(x, y, -450.0F);
        float rowY = 0.0F;
        for (ItemStack stack : armor) {
            this.drawArmorRow(stack, rowY);
            rowY += HEIGHT + GAP;
        }
        GlStateManager.popMatrix();
    }

    @Override
    public float getHudEditorWidth() {
        return this.getArmorWidth();
    }

    @Override
    public float getHudEditorHeight() {
        return (float) EDITOR_ROWS * HEIGHT + (float) (EDITOR_ROWS - 1) * GAP;
    }

    @Override
    public FloatProperty getHudEditorScale() {
        return this.scale;
    }

    @Override
    public ModeProperty getHudEditorPositionX() {
        return this.posX;
    }

    @Override
    public ModeProperty getHudEditorPositionY() {
        return this.posY;
    }

    @Override
    public IntProperty getHudEditorOffsetX() {
        return this.offX;
    }

    @Override
    public IntProperty getHudEditorOffsetY() {
        return this.offY;
    }

    @Override
    public void renderHudEditorPreview() {
        ItemStack[] stacks = new ItemStack[]{
                new ItemStack(Items.diamond_helmet),
                new ItemStack(Items.diamond_chestplate),
                new ItemStack(Items.diamond_leggings),
                new ItemStack(Items.diamond_boots)
        };
        float rowY = 0.0F;
        for (ItemStack stack : stacks) {
            this.drawArmorRow(stack, rowY);
            rowY += HEIGHT + GAP;
        }
    }

    @Override
    public String[] getSuffix() {
        return new String[]{color.getModeString()};
    }
}
