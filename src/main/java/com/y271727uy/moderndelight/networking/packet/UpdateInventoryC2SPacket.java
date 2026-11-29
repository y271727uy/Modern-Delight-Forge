package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.block.kitchenware.CuisineTableBlockEntity;
import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.recipe.custom.AssemblyRecipe;
import com.y271727uy.moderndelight.recipe.custom.CuisineRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Asks the server to fill the output slot of a cuisine table (with the selected recipe) or of an
 * electrician's desk (with the recipe matching its inputs). The result is always computed server
 * side; the client only names the recipe, it never sends the item itself.
 */
public class UpdateInventoryC2SPacket {
    private final BlockPos pos;
    @Nullable
    private final ResourceLocation recipeId;

    public UpdateInventoryC2SPacket(BlockPos pos, @Nullable ResourceLocation recipeId) {
        this.pos = pos;
        this.recipeId = recipeId;
    }

    public static void encode(UpdateInventoryC2SPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeNullable(msg.recipeId, FriendlyByteBuf::writeResourceLocation);
    }

    public static UpdateInventoryC2SPacket decode(FriendlyByteBuf buf) {
        return new UpdateInventoryC2SPacket(buf.readBlockPos(), buf.readNullable(FriendlyByteBuf::readResourceLocation));
    }

    public static void handle(UpdateInventoryC2SPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && C2SPacketUtil.canInteract(player, msg.pos)) {
            Level level = player.level();
            if (level.getBlockEntity(msg.pos) instanceof CuisineTableBlockEntity cuisineTable) {
                cuisineTable.setItem(2, cuisineResult(level, cuisineTable, msg.recipeId));
            } else if (level.getBlockEntity(msg.pos) instanceof ElectriciansDeskBlockEntity desk && desk.getItem(8).isEmpty()) {
                desk.setItem(8, assemblyResult(level, desk));
            }
        }
        ctx.get().setPacketHandled(true);
    }

    private static ItemStack cuisineResult(Level level, CuisineTableBlockEntity table, @Nullable ResourceLocation recipeId) {
        if (recipeId == null) {
            return ItemStack.EMPTY;
        }
        return level.getRecipeManager().byKey(recipeId)
                .filter(recipe -> recipe instanceof CuisineRecipe)
                .map(recipe -> (CuisineRecipe) recipe)
                .filter(recipe -> recipe.matches(table, level))
                .map(recipe -> recipe.assemble(table, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    private static ItemStack assemblyResult(Level level, ElectriciansDeskBlockEntity desk) {
        SimpleContainer inputs = new SimpleContainer(6);
        for (int i = 0; i < inputs.getContainerSize(); i++) {
            inputs.setItem(i, desk.getItem(i));
        }
        return level.getRecipeManager().getRecipeFor(AssemblyRecipe.Type.INSTANCE, inputs, level)
                .map(recipe -> recipe.assemble(inputs, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** Selects a cuisine recipe ({@code null} clears the output) or requests an electrician's desk result. */
    public static void send(BlockPos pos, @Nullable ResourceLocation recipeId) {
        NetworkHandler.CHANNEL.sendToServer(new UpdateInventoryC2SPacket(pos, recipeId));
    }
}
