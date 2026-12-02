package com.y271727uy.moderndelight.screen.util;

import com.google.common.base.Preconditions;
import com.y271727uy.moderndelight.util.FluidStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.List;

/**
 * Originally by Flandre923
 **/
public class FluidStackRenderer {
    // 容积
    public final long capacityDrop;
    private final int width;
    private final int height;

    public FluidStackRenderer() {
        this(FluidStack.convertDropletsToMb(8100L), 16, 16);
    }

    public FluidStackRenderer(long capacityDrop, int width, int height) {
        Preconditions.checkArgument(capacityDrop > 0, "capacity must be > 0");
        Preconditions.checkArgument(width > 0, "width must be > 0");
        Preconditions.checkArgument(height > 0, "height must be > 0");
        this.capacityDrop = capacityDrop;
        this.width = width;
        this.height = height;
    }

    /** The still sprite of a fluid's baked 26.1 fluid model. */
    public static TextureAtlasSprite stillSprite(Fluid fluid) {
        return model(fluid).stillMaterial().sprite();
    }

    /** The ARGB tint of a fluid (opaque white when untinted). */
    public static int tint(net.neoforged.neoforge.fluids.FluidStack stack) {
        FluidModel model = model(stack.getFluid());
        if (model.fluidTintSource() == null) {
            return 0xFFFFFFFF;
        }
        return 0xFF000000 | model.fluidTintSource().colorAsStack(stack);
    }

    private static FluidModel model(Fluid fluid) {
        return Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
    }

    // 绘制流体
    public void drawFluid(GuiGraphicsExtractor context, FluidStack fluidStack, int x, int y, int width, int height) {
        if (fluidStack == null || fluidStack.getVariant().isBlank()) {
            return;
        }
        y += height;
        TextureAtlasSprite sprite = stillSprite(fluidStack.getFluid());
        int color = tint(fluidStack.getStack());

        final int drawHeight = (int) (fluidStack.getAmount() / (capacityDrop * 1f) * height);
        int offsetHeight = drawHeight;
        int iteration = 0;
        while (offsetHeight > 0) {
            final int curHeight = Math.min(offsetHeight, height);
            context.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y - offsetHeight, width, curHeight, color);
            offsetHeight -= curHeight;
            iteration++;
            if (iteration > 50) {
                break;
            }
        }
    }

    public List<Component> getTooltip(FluidStack fluidStack) {
        // 返回的提示信息
        List<Component> tooltip = new ArrayList<>();
        if (fluidStack == null || fluidStack.getVariant().isBlank()) {
            return tooltip;
        }
        // 构建第一个信息是显示的流体的类型是什么
        tooltip.add(Component.translatable(fluidStack.getFluid().getFluidType().getDescriptionId()));

        long amount = fluidStack.getAmount();
        // 显示流体的数据
        tooltip.add(Component.literal(FluidStack.convertDropletsToMb(amount) + " mB"));
        return tooltip;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
