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
import myau.util.ColorUtil;
import myau.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ArmorStatus extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final float WIDTH = 95.0F;
    private static final float HEIGHT = 27.0F;
    private static final float GAP = 3.0F;

    public final ModeProperty color = new ModeProperty("color", 0, new String[]{"DEFAULT", "HUD"});
    public final ModeProperty posX = new ModeProperty("position-x", 0, new String[]{"LEFT", "MIDDLE", "RIGHT"});
    public final ModeProperty posY = new ModeProperty("position-y", 0, new String[]{"TOP", "MIDDLE", "BOTTOM"});
    public final FloatProperty scale = new FloatProperty("scale", 1.0F, 0.5F, 1.5F);
    public final IntProperty offX = new IntProperty("offset-x", 8, -255, 255);
    public final IntProperty offY = new IntProperty("offset-y", 160, -255, 255);
    public final PercentProperty background = new PercentProperty("background", 25);
    public final BooleanProperty outline = new BooleanProperty("outline", false);
    public final BooleanProperty shadow = new BooleanProperty("shadow", true);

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

    private void drawArmorIcon(ItemStack stack) {
        GlStateManager.pushMatrix();
        GlStateManager.enableDepth();
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 5, 5);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.popMatrix();
    }

    private void drawArmorRow(ItemStack stack, float y) {
        float durability = this.getDurability(stack);
        int percent = Math.round(durability * 100.0F);
        int color = this.getArmorColor(durability);
        int backgroundColor = new Color(0.0F, 0.0F, 0.0F, this.background.getValue().floatValue() / 100.0F).getRGB();
        int outlineColor = this.outline.getValue() ? color | 0xFF000000 : new Color(0, 0, 0, 0).getRGB();
        float barWidth = (WIDTH - 31.0F) * durability;

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, y, 0.0F);
        RenderUtil.enableRenderState();
        RenderUtil.drawOutlineRect(0.0F, 0.0F, WIDTH, HEIGHT, 1.5F, backgroundColor, outlineColor);
        RenderUtil.drawRect(29.0F, 22.0F, WIDTH - 2.0F, 25.0F, ColorUtil.darker(new Color(color), 0.2F).getRGB());
        RenderUtil.drawRect(29.0F, 22.0F, 29.0F + barWidth, 25.0F, color | 0xFF000000);
        RenderUtil.disableRenderState();

        this.drawArmorIcon(stack);

        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        mc.fontRendererObj.drawString(percent + "%", 29.0F, 8.0F, -1, this.shadow.getValue());
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.resetColor();
        GlStateManager.popMatrix();
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || mc.gameSettings.showDebugInfo) {
            return;
        }

        List<ItemStack> armor = this.getEquippedArmor();
        if (armor.isEmpty()) {
            return;
        }

        ScaledResolution resolution = new ScaledResolution(mc);
        float scale = this.scale.getValue();
        float listHeight = (float) armor.size() * HEIGHT + (float) Math.max(0, armor.size() - 1) * GAP;
        float x = this.offX.getValue().floatValue() / scale;
        float y = this.offY.getValue().floatValue() / scale;

        switch (this.posX.getValue()) {
            case 1:
                x += (float) resolution.getScaledWidth() / scale / 2.0F - WIDTH / 2.0F;
                break;
            case 2:
                x *= -1.0F;
                x += (float) resolution.getScaledWidth() / scale - WIDTH;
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
    public String[] getSuffix() {
        return new String[]{color.getModeString()};
    }
}
