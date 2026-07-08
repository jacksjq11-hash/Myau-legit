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
import myau.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BuffEffects extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final ResourceLocation INVENTORY_TEXTURE = new ResourceLocation("textures/gui/container/inventory.png");
    private static final float HEIGHT = 27.0F;
    private static final float GAP = 3.0F;
    private final Map<Integer, Integer> maxEffectDurations = new HashMap<>();

    public final ModeProperty color = new ModeProperty("color", 1, new String[]{"DEFAULT", "HUD"});
    public final ModeProperty posX = new ModeProperty("position-x", 2, new String[]{"LEFT", "MIDDLE", "RIGHT"});
    public final ModeProperty posY = new ModeProperty("position-y", 0, new String[]{"TOP", "MIDDLE", "BOTTOM"});
    public final FloatProperty scale = new FloatProperty("scale", 1.0F, 0.5F, 1.5F);
    public final IntProperty offX = new IntProperty("offset-x", 8, -255, 255);
    public final IntProperty offY = new IntProperty("offset-y", 120, -255, 255);
    public final PercentProperty background = new PercentProperty("background", 25);
    public final BooleanProperty outline = new BooleanProperty("outline", false);
    public final BooleanProperty shadow = new BooleanProperty("shadow", true);

    public BuffEffects() {
        super("BuffEffects", false);
    }

    private String getPotionName(PotionEffect effect) {
        Potion potion = Potion.potionTypes[effect.getPotionID()];
        String name = potion == null ? "Unknown" : I18n.format(potion.getName());
        if (effect.getAmplifier() > 0) {
            name = name + " " + I18n.format("enchantment.level." + (effect.getAmplifier() + 1));
        }
        return name;
    }

    private String getDuration(PotionEffect effect) {
        int seconds = Math.max(0, effect.getDuration() / 20);
        int minutes = seconds / 60;
        seconds %= 60;
        if (minutes >= 60) {
            int hours = minutes / 60;
            minutes %= 60;
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    private int getPotionColor(PotionEffect effect) {
        if (this.color.getValue() == 1) {
            HUD hud = (HUD) Myau.moduleManager.getModule(HUD.class);
            if (hud != null) {
                return hud.getColor(System.currentTimeMillis()).getRGB();
            }
        }
        Potion potion = Potion.potionTypes[effect.getPotionID()];
        return potion == null ? Color.WHITE.getRGB() : potion.getLiquidColor();
    }

    private float getEffectWidth(PotionEffect effect) {
        float contentWidth = Math.max(
                (float) mc.fontRendererObj.getStringWidth(this.getPotionName(effect)),
                (float) mc.fontRendererObj.getStringWidth(this.getDuration(effect))
        );
        return Math.max(95.0F, 29.0F + contentWidth);
    }

    private int getEffectKey(PotionEffect effect) {
        return effect.getPotionID() * 1000 + effect.getAmplifier();
    }

    private void updateMaxDurations(List<PotionEffect> effects) {
        List<Integer> activeKeys = new ArrayList<>();
        for (PotionEffect effect : effects) {
            int key = this.getEffectKey(effect);
            int duration = Math.max(0, effect.getDuration());
            activeKeys.add(key);
            Integer maxDuration = this.maxEffectDurations.get(key);
            if (maxDuration == null || duration > maxDuration) {
                this.maxEffectDurations.put(key, duration);
            }
        }
        this.maxEffectDurations.keySet().removeIf(key -> !activeKeys.contains(key));
    }

    private float getDurationProgress(PotionEffect effect) {
        Integer maxDuration = this.maxEffectDurations.get(this.getEffectKey(effect));
        if (maxDuration == null || maxDuration <= 0) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (float) effect.getDuration() / (float) maxDuration));
    }

    private void drawEffect(PotionEffect effect, float y) {
        int color = this.getPotionColor(effect);
        float width = this.getEffectWidth(effect);
        float progress = this.getDurationProgress(effect);
        float barWidth = (width - 29.0F) * progress;
        int backgroundColor = new Color(0.0F, 0.0F, 0.0F, this.background.getValue().floatValue() / 100.0F).getRGB();
        int outlineColor = this.outline.getValue() ? color | 0xFF000000 : new Color(0, 0, 0, 0).getRGB();

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, y, 0.0F);
        RenderUtil.enableRenderState();
        RenderUtil.drawOutlineRect(0.0F, 0.0F, width, HEIGHT, 1.5F, backgroundColor, outlineColor);
        RenderUtil.drawRect(27.0F, 22.0F, width - 2.0F, 25.0F, new Color(color).darker().getRGB());
        RenderUtil.drawRect(27.0F, 22.0F, 27.0F + barWidth, 25.0F, color | 0xFF000000);
        RenderUtil.disableRenderState();

        Potion potion = Potion.potionTypes[effect.getPotionID()];
        if (potion != null && potion.hasStatusIcon()) {
            int icon = potion.getStatusIconIndex();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableTexture2D();
            mc.getTextureManager().bindTexture(INVENTORY_TEXTURE);
            Gui.drawModalRectWithCustomSizedTexture(
                    4,
                    5,
                    icon % 8 * 18,
                    198 + icon / 8 * 18,
                    18,
                    18,
                    256.0F,
                    256.0F
            );
        }

        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        mc.fontRendererObj.drawString(this.getPotionName(effect), 29.0F, 3.0F, -1, this.shadow.getValue());
        mc.fontRendererObj.drawString(this.getDuration(effect), 29.0F, 13.0F, color | 0xFF000000, this.shadow.getValue());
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

        List<PotionEffect> effects = new ArrayList<>(mc.thePlayer.getActivePotionEffects());
        if (effects.isEmpty()) {
            this.maxEffectDurations.clear();
            return;
        }
        effects.sort(Comparator.comparingInt(PotionEffect::getPotionID));
        this.updateMaxDurations(effects);

        ScaledResolution resolution = new ScaledResolution(mc);
        float scale = this.scale.getValue();
        float listWidth = 95.0F;
        for (PotionEffect effect : effects) {
            listWidth = Math.max(listWidth, this.getEffectWidth(effect));
        }
        float listHeight = (float) effects.size() * HEIGHT + (float) Math.max(0, effects.size() - 1) * GAP;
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
        for (PotionEffect effect : effects) {
            this.drawEffect(effect, rowY);
            rowY += HEIGHT + GAP;
        }
        GlStateManager.popMatrix();
    }

    @Override
    public String[] getSuffix() {
        return new String[]{color.getModeString()};
    }
}
