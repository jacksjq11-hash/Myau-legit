package myau.ui;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import myau.Myau;
import myau.font.UFontRenderer;
import myau.module.Module;
import myau.module.modules.*;
import myau.ui.components.BindComponent;
import myau.ui.components.CategoryComponent;
import myau.util.ColorUtil;
import myau.util.RenderUtil;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.List;

public class ClickGui extends GuiScreen {
    private static ClickGui instance;
    private static final int HUD_EDITOR_BUTTON_SIZE = 24;
    private static final int HUD_EDITOR_BUTTON_MARGIN = 8;
    private final File configFile = new File("./config/Myau/", "clickgui.txt");
    private final ArrayList<CategoryComponent> categoryList;

    private UFontRenderer modernFontRenderer;
    private FontRenderer currentRenderer;

    public ClickGui() {
        instance = this;

        List<Module> combatModules = new ArrayList<>();
        combatModules.add(Myau.moduleManager.getModule(AimAssist.class));
        combatModules.add(Myau.moduleManager.getModule(AutoClicker.class));
        combatModules.add(Myau.moduleManager.getModule(KillAura.class));
        combatModules.add(Myau.moduleManager.getModule(Wtap.class));
        combatModules.add(Myau.moduleManager.getModule(Velocity.class));
        combatModules.add(Myau.moduleManager.getModule(Reach.class));
        combatModules.add(Myau.moduleManager.getModule(TargetStrafe.class));
        combatModules.add(Myau.moduleManager.getModule(NoHitDelay.class));
        combatModules.add(Myau.moduleManager.getModule(AntiFireball.class));
        combatModules.add(Myau.moduleManager.getModule(LagRange.class));
        combatModules.add(Myau.moduleManager.getModule(HitBox.class));
        combatModules.add(Myau.moduleManager.getModule(MoreKB.class));
        combatModules.add(Myau.moduleManager.getModule(HitSelect.class));
        combatModules.add(Myau.moduleManager.getModule(BackTrack.class));

        List<Module> movementModules = new ArrayList<>();
        movementModules.add(Myau.moduleManager.getModule(AntiAFK.class));
        movementModules.add(Myau.moduleManager.getModule(Fly.class));
        movementModules.add(Myau.moduleManager.getModule(Speed.class));
        movementModules.add(Myau.moduleManager.getModule(LongJump.class));
        movementModules.add(Myau.moduleManager.getModule(Sprint.class));
        movementModules.add(Myau.moduleManager.getModule(Jesus.class));
        movementModules.add(Myau.moduleManager.getModule(Blink.class));
        movementModules.add(Myau.moduleManager.getModule(NoFall.class));
        movementModules.add(Myau.moduleManager.getModule(NoSlow.class));
        movementModules.add(Myau.moduleManager.getModule(KeepSprint.class));
        movementModules.add(Myau.moduleManager.getModule(Eagle.class));
        movementModules.add(Myau.moduleManager.getModule(NoJumpDelay.class));
        movementModules.add(Myau.moduleManager.getModule(AntiVoid.class));
        movementModules.add(Myau.moduleManager.getModule(Stasis.class));

        List<Module> renderModules = new ArrayList<>();
        renderModules.add(Myau.moduleManager.getModule(Animations.class));
        renderModules.add(Myau.moduleManager.getModule(ArmorStatus.class));
        renderModules.add(Myau.moduleManager.getModule(ESP.class));
        renderModules.add(Myau.moduleManager.getModule(Chams.class));
        renderModules.add(Myau.moduleManager.getModule(FullBright.class));
        renderModules.add(Myau.moduleManager.getModule(Tracers.class));
        renderModules.add(Myau.moduleManager.getModule(NameTags.class));
        renderModules.add(Myau.moduleManager.getModule(Xray.class));
        renderModules.add(Myau.moduleManager.getModule(TargetHUD.class));
        renderModules.add(Myau.moduleManager.getModule(Indicators.class));
        renderModules.add(Myau.moduleManager.getModule(BedESP.class));
        renderModules.add(Myau.moduleManager.getModule(BuffEffects.class));
        renderModules.add(Myau.moduleManager.getModule(ItemESP.class));
        renderModules.add(Myau.moduleManager.getModule(ViewClip.class));
        renderModules.add(Myau.moduleManager.getModule(NoHurtCam.class));
        renderModules.add(Myau.moduleManager.getModule(HUD.class));
        renderModules.add(Myau.moduleManager.getModule(GuiModule.class));
        renderModules.add(Myau.moduleManager.getModule(ChestESP.class));
        renderModules.add(Myau.moduleManager.getModule(Trajectories.class));
        renderModules.add(Myau.moduleManager.getModule(Notifications.class));
        renderModules.add(Myau.moduleManager.getModule(WaterMark.class));

        List<Module> playerModules = new ArrayList<>();
        playerModules.add(Myau.moduleManager.getModule(AutoHeal.class));
        playerModules.add(Myau.moduleManager.getModule(AutoTool.class));
        playerModules.add(Myau.moduleManager.getModule(AutoSwap.class));
        playerModules.add(Myau.moduleManager.getModule(ChestAura.class));
        playerModules.add(Myau.moduleManager.getModule(ChestStealer.class));
        playerModules.add(Myau.moduleManager.getModule(FakeLag.class));
        playerModules.add(Myau.moduleManager.getModule(InvManager.class));
        playerModules.add(Myau.moduleManager.getModule(InvWalk.class));
        playerModules.add(Myau.moduleManager.getModule(Scaffold.class));
        playerModules.add(Myau.moduleManager.getModule(AutoBlockIn.class));
        playerModules.add(Myau.moduleManager.getModule(SpeedMine.class));
        playerModules.add(Myau.moduleManager.getModule(FastPlace.class));
        playerModules.add(Myau.moduleManager.getModule(GhostHand.class));
        playerModules.add(Myau.moduleManager.getModule(MCF.class));
        playerModules.add(Myau.moduleManager.getModule(AntiDebuff.class));
        playerModules.add(Myau.moduleManager.getModule(myau.module.modules.Timer.class));

        List<Module> miscModules = new ArrayList<>();
        miscModules.add(Myau.moduleManager.getModule(Spammer.class));
        miscModules.add(Myau.moduleManager.getModule(BedNuker.class));
        miscModules.add(Myau.moduleManager.getModule(BedTracker.class));
        miscModules.add(Myau.moduleManager.getModule(LightningTracker.class));
        miscModules.add(Myau.moduleManager.getModule(NoRotate.class));
        miscModules.add(Myau.moduleManager.getModule(NickHider.class));
        miscModules.add(Myau.moduleManager.getModule(AntiObbyTrap.class));
        miscModules.add(Myau.moduleManager.getModule(AntiObfuscate.class));
        miscModules.add(Myau.moduleManager.getModule(AutoAnduril.class));
        miscModules.add(Myau.moduleManager.getModule(InventoryClicker.class));
        miscModules.add(Myau.moduleManager.getModule(ClientSpoofer.class));
        miscModules.add(Myau.moduleManager.getModule(FlagDetector.class));

        Comparator<Module> comparator = Comparator.comparing(m -> m.getName().toLowerCase());
        combatModules.sort(comparator);
        movementModules.sort(comparator);
        renderModules.sort(comparator);
        playerModules.sort(comparator);
        miscModules.sort(comparator);

        Set<Module> registered = new HashSet<>();
        registered.addAll(combatModules);
        registered.addAll(movementModules);
        registered.addAll(renderModules);
        registered.addAll(playerModules);
        registered.addAll(miscModules);

        for (Module module : Myau.moduleManager.modules.values()) {
            if (!registered.contains(module)) {
                throw new RuntimeException(module.getClass().getName() + " is unregistered to click gui.");
            }
        }

        this.categoryList = new ArrayList<>();
        int topOffset = 5;

        CategoryComponent combat = new CategoryComponent("Combat", combatModules);
        combat.setY(topOffset);
        categoryList.add(combat);
        topOffset += 20;

        CategoryComponent movement = new CategoryComponent("Movement", movementModules);
        movement.setY(topOffset);
        categoryList.add(movement);
        topOffset += 20;

        CategoryComponent render = new CategoryComponent("Render", renderModules);
        render.setY(topOffset);
        categoryList.add(render);
        topOffset += 20;

        CategoryComponent player = new CategoryComponent("Player", playerModules);
        player.setY(topOffset);
        categoryList.add(player);
        topOffset += 20;

        CategoryComponent misc = new CategoryComponent("Misc", miscModules);
        misc.setY(topOffset);
        categoryList.add(misc);

        loadPositions();
        for (CategoryComponent cat : categoryList) {
            cat.updateAllOffsets();
        }
    }

    public static ClickGui getInstance() {
        return instance;
    }

    public FontRenderer getCurrentRenderer() {
        return currentRenderer;
    }

    private FontRenderer getFontRenderer() {
        GuiModule guiModule = (GuiModule) Myau.moduleManager.getModule(GuiModule.class);
        if (guiModule != null && guiModule.modernFont.getValue()) {
            if (modernFontRenderer == null) {
                try {
                    modernFontRenderer = new UFontRenderer("GoogleSans-Regular", 18);
                } catch (Exception e) {
                    modernFontRenderer = null;
                }
            }
            if (modernFontRenderer != null) {
                return modernFontRenderer;
            }
        } else {
            modernFontRenderer = null;
        }
        return mc.fontRendererObj;
    }

    private int getFontHeight() {
        return getFontRenderer().FONT_HEIGHT;
    }

    private int getHudEditorButtonX() {
        return this.width - HUD_EDITOR_BUTTON_MARGIN - HUD_EDITOR_BUTTON_SIZE;
    }

    private int getHudEditorButtonY() {
        return this.height - HUD_EDITOR_BUTTON_MARGIN - HUD_EDITOR_BUTTON_SIZE;
    }

    private boolean isHudEditorButtonHovered(int mouseX, int mouseY) {
        int buttonX = this.getHudEditorButtonX();
        int buttonY = this.getHudEditorButtonY();
        return mouseX >= buttonX && mouseX <= buttonX + HUD_EDITOR_BUTTON_SIZE
                && mouseY >= buttonY && mouseY <= buttonY + HUD_EDITOR_BUTTON_SIZE;
    }

    private int getHudAccentColor() {
        HUD hud = (HUD) Myau.moduleManager.getModule(HUD.class);
        if (hud != null) {
            return hud.getColor(System.currentTimeMillis()).getRGB();
        }
        return new Color(60, 162, 253).getRGB();
    }

    private void drawHudEditorButton(int mouseX, int mouseY) {
        int buttonX = this.getHudEditorButtonX();
        int buttonY = this.getHudEditorButtonY();
        boolean hovered = this.isHudEditorButtonHovered(mouseX, mouseY);
        int accent = this.getHudAccentColor();
        int background = new Color(0, 0, 0, hovered ? 190 : 150).getRGB();
        int outline = hovered ? accent : ColorUtil.scale(new Color(accent), 1.0F, 145).getRGB();

        RenderUtil.drawRoundedOutlineRect(buttonX, buttonY, HUD_EDITOR_BUTTON_SIZE, HUD_EDITOR_BUTTON_SIZE, 5.0F, 1.25F, background, outline);
        RenderUtil.enableRenderState();
        RenderUtil.drawLine((float) buttonX + 7.0F, (float) buttonY + 17.0F, (float) buttonX + 16.0F, (float) buttonY + 8.0F, 3.0F, new Color(235, 235, 235, 235).getRGB());
        RenderUtil.disableRenderState();
        RenderUtil.drawRoundedRect((float) buttonX + 14.0F, (float) buttonY + 5.0F, 6.0F, 6.0F, 1.5F, accent);
        RenderUtil.drawRoundedRect((float) buttonX + 5.0F, (float) buttonY + 16.0F, 5.0F, 3.0F, 1.0F, new Color(235, 235, 235, 210).getRGB());
    }

    @Override
    public void initGui() {
        super.initGui();
    }

    @Override
    public void drawScreen(int x, int y, float p) {
        drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 100).getRGB());

        currentRenderer = getFontRenderer();

        currentRenderer.drawStringWithShadow("Myau " + Myau.version, 4, this.height - 3 - currentRenderer.FONT_HEIGHT * 2, new Color(60, 162, 253).getRGB());
        currentRenderer.drawStringWithShadow("dev, Mornly", 4, this.height - 3 - currentRenderer.FONT_HEIGHT, new Color(60, 162, 253).getRGB());

        for (CategoryComponent category : categoryList) {
            category.render(currentRenderer);
            category.handleDrag(x, y);

            for (Component module : category.getModules()) {
                module.update(x, y);
            }
        }

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            int scrollDir = wheel > 0 ? 1 : -1;
            for (CategoryComponent category : categoryList) {
                category.onScroll(x, y, scrollDir);
            }
        }

        this.drawHudEditorButton(x, y);
    }

    @Override
    public void mouseClicked(int x, int y, int mouseButton) {
        if (mouseButton == 0 && this.isHudEditorButtonHovered(x, y)) {
            this.mc.displayGuiScreen(new HudEditorGui());
            return;
        }

        for (CategoryComponent category : categoryList) {
            category.updateAllOffsets();
        }

        Iterator<CategoryComponent> btnCat = categoryList.iterator();
        while (true) {
            CategoryComponent category;
            do {
                do {
                    if (!btnCat.hasNext()) {
                        return;
                    }

                    category = btnCat.next();
                    if (category.insideArea(x, y) && !category.isHovered(x, y) && !category.mousePressed(x, y) && mouseButton == 0) {
                        category.mousePressed(true);
                        category.xx = x - category.getX();
                        category.yy = y - category.getY();
                    }

                    if (category.mousePressed(x, y) && mouseButton == 0) {
                        category.setOpened(!category.isOpened());
                    }

                    if (category.isHovered(x, y) && mouseButton == 0) {
                        category.setPin(!category.isPin());
                    }
                } while (!category.isOpened());
            } while (category.getModules().isEmpty());

            for (Component c : category.getModules()) {
                c.mouseDown(x, y, mouseButton);
            }
        }
    }

    @Override
    public void mouseReleased(int x, int y, int mouseButton) {
        for (CategoryComponent category : categoryList) {
            category.updateAllOffsets();
        }

        Iterator<CategoryComponent> iterator = categoryList.iterator();

        CategoryComponent categoryComponent;
        while (iterator.hasNext()) {
            categoryComponent = iterator.next();
            if (mouseButton == 0) {
                categoryComponent.mousePressed(false);
            }
        }

        iterator = categoryList.iterator();

        while (true) {
            do {
                do {
                    if (!iterator.hasNext()) {
                        return;
                    }

                    categoryComponent = iterator.next();
                } while (!categoryComponent.isOpened());
            } while (categoryComponent.getModules().isEmpty());

            for (Component component : categoryComponent.getModules()) {
                component.mouseReleased(x, y, mouseButton);
            }
        }
    }

    @Override
    public void keyTyped(char typedChar, int key) {
        boolean hasBinding = false;
        for (CategoryComponent cat : categoryList) {
            for (Component comp : cat.getModules()) {
                if (comp instanceof BindComponent && ((BindComponent) comp).isBinding) {
                    hasBinding = true;
                    break;
                }
            }
            if (hasBinding) break;
        }

        if (hasBinding) {
            for (CategoryComponent cat : categoryList) {
                for (Component comp : cat.getModules()) {
                    comp.keyTyped(typedChar, key);
                }
            }
        } else {
            if (key == 1) {
                this.mc.displayGuiScreen(null);
            } else {
                for (CategoryComponent cat : categoryList) {
                    if (!cat.isOpened()) continue;
                    for (Component comp : cat.getModules()) {
                        comp.keyTyped(typedChar, key);
                    }
                }
            }
        }
    }

    @Override
    public void onGuiClosed() {
        savePositions();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void savePositions() {
        JsonObject json = new JsonObject();
        for (CategoryComponent cat : categoryList) {
            JsonObject pos = new JsonObject();
            pos.addProperty("x", cat.getX());
            pos.addProperty("y", cat.getY());
            pos.addProperty("open", cat.isOpened());
            json.add(cat.getName(), pos);
        }
        try (FileWriter writer = new FileWriter(configFile)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(json, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadPositions() {
        if (!configFile.exists()) return;
        try (FileReader reader = new FileReader(configFile)) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            for (CategoryComponent cat : categoryList) {
                if (json.has(cat.getName())) {
                    JsonObject pos = json.getAsJsonObject(cat.getName());
                    cat.setX(pos.get("x").getAsInt());
                    cat.setY(pos.get("y").getAsInt());
                    cat.setOpened(pos.get("open").getAsBoolean());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
