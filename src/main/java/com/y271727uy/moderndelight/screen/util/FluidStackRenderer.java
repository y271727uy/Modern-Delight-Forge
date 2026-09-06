package com.y271727uy.moderndelight.screen.util;

import com.google.common.base.Preconditions;
import com.y271727uy.moderndelight.util.FluidStack;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class FluidStackRenderer {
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

    public void drawFluid(Object context, FluidStack fluidStack, int x, int y, int width, int height) {
    }

    public List<Component> getTooltip(FluidStack fluidStack) {
        return new ArrayList<>();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
