package com.y271727uy.moderndelight.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.y271727uy.moderndelight.item.tools.HolderItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Item model type {@code moderndelight:holder_contents}: draws the item held by the tongs. Replaces the 1.20 BEWLR,
 * which drew holder_base, the held item and holder_up; the two halves are now plain layers of a composite model.
 * <p>
 * The held item is drawn with the display transform of {@code transforms_from} (the tongs' own model) rather than
 * its own, as the BEWLR did, by resolving it into a nested render state without a display context.
 */
public class HolderContentsItemModel implements ItemModel {
    private final ItemTransforms transforms;
    private final Matrix4fc transformation;

    public HolderContentsItemModel(ItemTransforms transforms, Matrix4fc transformation) {
        this.transforms = transforms;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ItemStack held = HolderItem.getHoldingStack(item);
        output.appendModelIdentityElement(this);
        if (held.isEmpty()) {
            return;
        }
        ItemStackRenderState heldState = new ItemStackRenderState();
        resolver.appendItemLayers(heldState, held, ItemDisplayContext.NONE, level, owner, seed);
        if (heldState.isEmpty()) {
            return;
        }
        // the held stack changes what is drawn, so it must be part of the identity used for GUI caching
        output.appendModelIdentityElement(held.getItem());
        if (heldState.isAnimated()) {
            output.setAnimated();
        }
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        layer.setItemTransform(this.transforms.getTransform(displayContext));
        layer.setLocalTransform(this.transformation);
        layer.setupSpecialModel(NestedRenderer.INSTANCE, heldState);
    }

    private enum NestedRenderer implements SpecialModelRenderer<ItemStackRenderState> {
        INSTANCE;

        @Override
        public void submit(@Nullable ItemStackRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                           int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
            if (state != null) {
                state.submit(poseStack, collector, lightCoords, overlayCoords, outlineColor);
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
        }

        @Override
        public @Nullable ItemStackRenderState extractArgument(ItemStack stack) {
            return null;
        }
    }

    public record Unbaked(Identifier transformsFrom, Optional<Transformation> transformation) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("transforms_from").forGetter(Unbaked::transformsFrom),
                Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(this.transformsFrom);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ItemTransforms transforms = context.blockModelBaker().getModel(this.transformsFrom).getTopTransforms();
            return new HolderContentsItemModel(transforms, Transformation.compose(transformation, this.transformation));
        }
    }
}
