package myau.module.modules;

import myau.Myau;
import myau.event.EventTarget;
import myau.events.Render3DEvent;
import myau.mixin.IAccessorRenderManager;
import myau.module.Module;
import myau.util.RenderUtil;
import myau.property.properties.*;
import myau.property.properties.BooleanProperty;
import myau.property.properties.ModeProperty;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBed.EnumPartType;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;

public class BedESP extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final int MAX_SURROUNDING_LAYERS = 8;
    public final CopyOnWriteArraySet<BlockPos> beds = new CopyOnWriteArraySet<>();
    public final ModeProperty mode = new ModeProperty("mode", 0, new String[]{"DEFAULT", "FULL"});
    public final ModeProperty color = new ModeProperty("color", 0, new String[]{"CUSTOM", "HUD"});
    public final ColorProperty customColor;
    public final PercentProperty opacity;
    public final BooleanProperty outline;
    public final BooleanProperty obsidian;
    public final BooleanProperty surroundings;

    private Color getColor() {
        switch (this.color.getValue()) {
            case 0:
                return new Color(this.customColor.getValue());
            case 1:
                return ((HUD) Myau.moduleManager.modules.get(HUD.class)).getColor(System.currentTimeMillis());
            default:
                return new Color(-1);
        }
    }

    private void drawObsidianBox(AxisAlignedBB axisAlignedBB) {
        if (this.outline.getValue()) {
            RenderUtil.drawBoundingBox(axisAlignedBB, 170, 0, 170, 255, 1.5F);
        }
        RenderUtil.drawFilledBox(axisAlignedBB, 170, 0, 170);
    }

    private void drawObsidian(BlockPos blockPos) {
        if (this.outline.getValue()) {
            RenderUtil.drawBlockBoundingBox(blockPos, 1.0, 170, 0, 170, 255, 1.5F);
        }
        RenderUtil.drawBlockBox(
                blockPos, 1.0, 170, 0, 170
        );
    }

    private List<List<ItemStack>> getSurroundingLayers(BlockPos blockPos, BlockPos opposite) {
        List<List<ItemStack>> layers = new ArrayList<>();
        int bedMinX = Math.min(blockPos.getX(), opposite.getX());
        int bedMaxX = Math.max(blockPos.getX(), opposite.getX());
        int bedMinZ = Math.min(blockPos.getZ(), opposite.getZ());
        int bedMaxZ = Math.max(blockPos.getZ(), opposite.getZ());

        for (int layer = 1; layer <= MAX_SURROUNDING_LAYERS; layer++) {
            List<ItemStack> layerStacks = new ArrayList<>();
            int expand = layer - 1;
            int y = blockPos.getY() + layer;

            for (int x = bedMinX - expand; x <= bedMaxX + expand; x++) {
                for (int z = bedMinZ - expand; z <= bedMaxZ + expand; z++) {
                    ItemStack stack = this.getSurroundingIcon(new BlockPos(x, y, z));
                    if (stack != null) {
                        this.addUniqueStack(layerStacks, stack);
                    }
                }
            }

            if (layerStacks.isEmpty()) {
                break;
            }
            layers.add(layerStacks);
        }
        return layers;
    }

    private ItemStack getSurroundingIcon(BlockPos blockPos) {
        IBlockState state = mc.theWorld.getBlockState(blockPos);
        Block block = state.getBlock();
        if (block == Blocks.air || block instanceof BlockBed) {
            return null;
        }
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return null;
        }
        return new ItemStack(item, 1, block.getMetaFromState(state));
    }

    private void addUniqueStack(List<ItemStack> stacks, ItemStack stack) {
        for (ItemStack existing : stacks) {
            if (existing.getItem() == stack.getItem() && existing.getItemDamage() == stack.getItemDamage()) {
                return;
            }
        }
        stacks.add(stack);
    }

    private void drawSurroundingLayers(BlockPos blockPos, BlockPos opposite, List<List<ItemStack>> layers) {
        int minX = Math.min(blockPos.getX(), opposite.getX());
        int maxX = Math.max(blockPos.getX(), opposite.getX());
        int minZ = Math.min(blockPos.getZ(), opposite.getZ());
        int maxZ = Math.max(blockPos.getZ(), opposite.getZ());
        double worldX = ((double) minX + (double) maxX + 1.0) / 2.0;
        double worldY = blockPos.getY() + layers.size() + 1.25;
        double worldZ = ((double) minZ + (double) maxZ + 1.0) / 2.0;
        double distance = mc.getRenderViewEntity().getDistance(worldX, worldY, worldZ);
        double scale = Math.pow(Math.min(Math.max(distance, 6.0), 128.0), 0.75) * 0.0075;

        GlStateManager.pushMatrix();
        GlStateManager.translate(
                worldX - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX(),
                worldY - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY(),
                worldZ - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ()
        );
        GlStateManager.rotate(mc.getRenderManager().playerViewY * -1.0F, 0.0F, 1.0F, 0.0F);
        float flip = mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F;
        GlStateManager.rotate(mc.getRenderManager().playerViewX, flip, 0.0F, 0.0F);
        GlStateManager.scale(-scale, -scale, 1.0);
        GlStateManager.disableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();

        int iconSize = 16;
        int iconGap = 2;
        int rowHeight = iconSize + iconGap;
        int totalHeight = layers.size() * rowHeight;
        for (int i = 0; i < layers.size(); i++) {
            List<ItemStack> layerStacks = layers.get(i);
            int totalWidth = layerStacks.size() * iconSize + Math.max(0, layerStacks.size() - 1) * iconGap;
            int x = -totalWidth / 2;
            int y = -totalHeight + i * rowHeight;
            for (int stackIndex = 0; stackIndex < layerStacks.size(); stackIndex++) {
                RenderUtil.renderItemInGUI(layerStacks.get(stackIndex), x + stackIndex * (iconSize + iconGap), y);
            }
        }

        GlStateManager.enableDepth();
        GlStateManager.resetColor();
        GlStateManager.popMatrix();
    }

    public BedESP() {
        super("BedESP", false);
        this.customColor = new ColorProperty("custom-color", (int) 8085714755840333141L, () -> this.color.getValue() == 0);
        this.opacity = new PercentProperty("opacity", 25);
        this.outline = new BooleanProperty("outline", false);
        this.obsidian = new BooleanProperty("obsidian", true);
        this.surroundings = new BooleanProperty("surroundings", false);
    }

    public double getHeight() {
        return this.mode.getValue() == 1 ? 1.0 : 0.5625;
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (this.isEnabled()) {
            RenderUtil.enableRenderState();
            for (BlockPos blockPos : this.beds) {
                IBlockState state = mc.theWorld.getBlockState(blockPos);
                if (state.getBlock() instanceof BlockBed && state.getValue(BlockBed.PART) == EnumPartType.HEAD) {
                    BlockPos opposite = blockPos.offset(state.getValue(BlockBed.FACING).getOpposite());
                    IBlockState oppositeState = mc.theWorld.getBlockState(opposite);
                    if (oppositeState.getBlock() instanceof BlockBed && oppositeState.getValue(BlockBed.PART) == EnumPartType.FOOT) {
                        if (this.obsidian.getValue()) {
                            for (EnumFacing facing : Arrays.asList(EnumFacing.UP, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST)) {
                                BlockPos offsetX = blockPos.offset(facing);
                                BlockPos offsetZ = opposite.offset(facing);
                                boolean xObsidian = mc.theWorld.getBlockState(offsetX).getBlock() instanceof BlockObsidian;
                                boolean zObsidian = mc.theWorld.getBlockState(offsetZ).getBlock() instanceof BlockObsidian;
                                if (xObsidian && zObsidian) {
                                    this.drawObsidianBox(
                                            new AxisAlignedBB(
                                                    Math.min(offsetX.getX(), offsetZ.getX()),
                                                    offsetX.getY(),
                                                    Math.min(offsetX.getZ(), offsetZ.getZ()),
                                                    Math.max((double) offsetX.getX() + 1.0, (double) offsetZ.getX() + 1.0),
                                                    (double) offsetX.getY() + 1.0,
                                                    Math.max((double) offsetX.getZ() + 1.0, (double) offsetZ.getZ() + 1.0)
                                            )
                                                    .offset(
                                                            -((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX(),
                                                            -((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY(),
                                                            -((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ()
                                                    )
                                    );
                                } else if (xObsidian) {
                                    this.drawObsidian(offsetX);
                                } else if (zObsidian) {
                                    this.drawObsidian(offsetZ);
                                }
                            }
                        }
                        AxisAlignedBB aabb = new AxisAlignedBB(
                                Math.min(blockPos.getX(), opposite.getX()),
                                blockPos.getY(),
                                Math.min(blockPos.getZ(), opposite.getZ()),
                                Math.max((double) blockPos.getX() + 1.0, (double) opposite.getX() + 1.0),
                                (double) blockPos.getY() + this.getHeight(),
                                Math.max((double) blockPos.getZ() + 1.0, (double) opposite.getZ() + 1.0)
                        )
                                .offset(
                                        -((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX(),
                                        -((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY(),
                                        -((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ()
                                );
                        Color color = this.getColor();
                        if (this.outline.getValue()) {
                            RenderUtil.drawBoundingBox(aabb, color.getRed(), color.getGreen(), color.getBlue(), 255, 1.5F);
                        }
                        RenderUtil.drawFilledBox(
                                aabb,
                                color.getRed(),
                                color.getGreen(),
                                color.getBlue()
                        );
                        if (this.surroundings.getValue()) {
                            List<List<ItemStack>> layers = this.getSurroundingLayers(blockPos, opposite);
                            if (!layers.isEmpty()) {
                                RenderUtil.disableRenderState();
                                this.drawSurroundingLayers(blockPos, opposite, layers);
                                RenderUtil.enableRenderState();
                            }
                        }
                    }
                } else {
                    this.beds.remove(blockPos);
                }
            }
            RenderUtil.disableRenderState();
        }
    }

    @Override
    public void onEnabled() {
        if (mc.renderGlobal != null) {
            mc.renderGlobal.loadRenderers();
        }
    }
}
