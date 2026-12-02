package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.kitchenware.CuisineTableBlockEntity;
import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import com.y271727uy.moderndelight.recipe.ContainerRecipeInput;
import com.y271727uy.moderndelight.recipe.custom.AssemblyRecipe;
import com.y271727uy.moderndelight.recipe.custom.CuisineRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nullable;
import java.util.Optional;

/** Selects a cuisine recipe (empty clears the output) or requests an electrician's desk result. */
public record UpdateInventoryC2SPacket(BlockPos pos, Optional<Identifier> recipeId) implements CustomPacketPayload {
    public static final Type<UpdateInventoryC2SPacket> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "update_inventory"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateInventoryC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateInventoryC2SPacket::pos,
            ByteBufCodecs.optional(Identifier.STREAM_CODEC), UpdateInventoryC2SPacket::recipeId,
            UpdateInventoryC2SPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateInventoryC2SPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player) || !C2SPacketUtil.canInteract(player, msg.pos)) {
                return;
            }
            Level level = player.level();
            if (level.getBlockEntity(msg.pos) instanceof CuisineTableBlockEntity cuisineTable) {
                cuisineTable.setItem(2, cuisineResult(level, cuisineTable, msg.recipeId.orElse(null)));
            } else if (level.getBlockEntity(msg.pos) instanceof ElectriciansDeskBlockEntity desk && desk.getItem(8).isEmpty()) {
                desk.setItem(8, assemblyResult(level, desk));
            }
        });
    }

    private static ItemStack cuisineResult(Level level, CuisineTableBlockEntity table, @Nullable Identifier recipeId) {
        if (recipeId == null) {
            return ItemStack.EMPTY;
        }
        ContainerRecipeInput input = new ContainerRecipeInput(table);
        return level.getServer().getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, recipeId))
                .map(holder -> holder.value())
                .filter(recipe -> recipe instanceof CuisineRecipe)
                .map(recipe -> (CuisineRecipe) recipe)
                .filter(recipe -> recipe.matches(input, level))
                .map(recipe -> recipe.assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    private static ItemStack assemblyResult(Level level, ElectriciansDeskBlockEntity desk) {
        SimpleContainer inputs = new SimpleContainer(6);
        for (int i = 0; i < inputs.getContainerSize(); i++) {
            inputs.setItem(i, desk.getItem(i));
        }
        ContainerRecipeInput input = new ContainerRecipeInput(inputs);
        return level.getServer().getRecipeManager().getRecipeFor(AssemblyRecipe.Type.INSTANCE, input, level)
                .map(holder -> holder.value().assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    public static void send(BlockPos pos, @Nullable Identifier recipeId) {
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new UpdateInventoryC2SPacket(pos, Optional.ofNullable(recipeId)));
    }
}
