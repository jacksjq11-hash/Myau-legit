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

public class BuffEffects extends Module implements HudEditable {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final ResourceLocation INVENTORY_TEXTURE = new ResourceLocation("textures/gui/container/inventory.png");
    private static final float HEIGHT = 31.0F;
    private static final float GAP = 4.0F;
    private static final float RADIUS = 4.0F;
    private static final int EDITOR_ROWS = 3;
    private final Map<Integer, Integer> maxEffectDurations = new HashMap<>();

    public final ModeProperty color = new ModeProperty("color", 1, new String[]{"DEFAULT", "HUD"});
    public final ModeProperty posX = new ModeProperty("position-x", 2, new String[]{"LEFT", "MIDDLE", "RIGHT"});
    public final ModeProperty posY = new ModeProperty("position-y", 0, new String[]{"TOP", "MIDDLE", "BOTTOM"});
    public final FloatProperty scale = new FloatProperty("scale", 1.0F, 0.5F, 1.5F);
    public final IntProperty offX = new IntProperty("offset-x", 8, -2000, 2000);
    public final IntProperty offY = new IntProperty("offset-y", 120, -2000, 2000);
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
        return Math.max(124.0F, 40.0F + contentWidth);
    }

    private int withAlpha(int color, int alpha) {
        return ColorUtil.scale(new Color(color), 1.0F, Math.min(Math.max(alpha, 0), 255)).getRGB();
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
        this.drawEffect(effect, y, this.getDurationProgress(effect));
    }

    private void drawEffect(PotionEffect effect, float y, float progress) {
        int color = this.getPotionColor(effect);
        float width = this.getEffectWidth(effect);
        float trackX = 31.0F;
        float trackY = HEIGHT - 6.0F;
        float trackWidth = width - trackX - 5.0F;
        float barWidth = trackWidth * progress;
        int backgroundColor = new Color(0.0F, 0.0F, 0.0F, this.background.getValue().floatValue() / 100.0F).getRGB();
        int outlineColor = this.outline.getValue() ? this.withAlpha(color, 220) : new Color(0, 0, 0, 0).getRGB();
        String potionName = mc.fontRendererObj.trimStringToWidth(this.getPotionName(effect), (int) (width - 36.0F));
        String duration = this.getDuration(effect);

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, y, 0.0F);
        RenderUtil.enableRenderState();
        RenderUtil.drawRoundedRect(1.0F, 2.0F, width, HEIGHT, RADIUS, new Color(0, 0, 0, 50).getRGB());
        RenderUtil.drawRoundedOutlineRect(0.0F, 0.0F, width, HEIGHT, RADIUS, 1.25F, backgroundColor, outlineColor);
        RenderUtil.drawRoundedRect(3.0F, 4.0F, 2.0F, HEIGHT - 8.0F, 1.0F, this.withAlpha(color, 210));
        RenderUtil.drawRoundedRect(5.0F, 6.0F, 20.0F, 20.0F, 3.0F, new Color(0, 0, 0, 70).getRGB());
        RenderUtil.drawRoundedRect(6.0F, 1.0F, width - 12.0F, 1.0F, 0.5F, this.withAlpha(color, 45));
        RenderUtil.drawRoundedRect(trackX, trackY, trackWidth, 3.0F, 1.5F, this.withAlpha(color, 65));
        RenderUtil.drawRoundedRect(trackX, trackY, barWidth, 3.0F, 1.5F, this.withAlpha(color, 235));
        RenderUtil.disableRenderState();

        Potion potion = Potion.potionTypes[effect.getPotionID()];
        if (potion != null && potion.hasStatusIcon()) {
            int icon = potion.getStatusIconIndex();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableTexture2D();
            mc.getTextureManager().bindTexture(INVENTORY_TEXTURE);
            Gui.drawModalRectWithCustomSizedTexture(
                    6,
                    7,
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
        mc.fontRendererObj.drawString(potionName, 31.0F, 5.0F, -1, this.shadow.getValue());
        mc.fontRendererObj.drawString(duration, 31.0F, 16.0F, color | 0xFF000000, this.shadow.getValue());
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

        List<PotionEffect> effects = new ArrayList<>(mc.thePlayer.getActivePotionEffects());
        if (effects.isEmpty()) {
            this.maxEffectDurations.clear();
            return;
        }
        effects.sort(Comparator.comparingInt(PotionEffect::getPotionID));
        this.updateMaxDurations(effects);

        ScaledResolution resolution = new ScaledResolution(mc);
        float scale = this.scale.getValue();
        float listWidth = 124.0F;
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

    private List<PotionEffect> getEditorEffects() {
        List<PotionEffect> effects = new ArrayList<>();
        effects.add(new PotionEffect(Potion.moveSpeed.id, 2200, 1));
        effects.add(new PotionEffect(Potion.damageBoost.id, 1600, 0));
        effects.add(new PotionEffect(Potion.regeneration.id, 900, 0));
        return effects;
    }

    @Override
    public float getHudEditorWidth() {
        float width = 124.0F;
        for (PotionEffect effect : this.getEditorEffects()) {
            width = Math.max(width, this.getEffectWidth(effect));
        }
        return width;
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
        List<PotionEffect> effects = this.getEditorEffects();
        float rowY = 0.0F;
        for (int i = 0; i < effects.size(); i++) {
            this.drawEffect(effects.get(i), rowY, Math.max(0.25F, 0.85F - (float) i * 0.24F));
            rowY += HEIGHT + GAP;
        }
    }

    @Override
    public String[] getSuffix() {
        return new String[]{color.getModeString()};
    }
}
