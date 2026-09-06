package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.kitchenware.CuisineTableBlockEntity;
import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateInventoryC2SPacket(BlockPos pos, ItemStack itemStack) implements CustomPacketPayload {
    public static final Type<UpdateInventoryC2SPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "update_inventory"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateInventoryC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateInventoryC2SPacket::pos,
            ItemStack.STREAM_CODEC, UpdateInventoryC2SPacket::itemStack,
            UpdateInventoryC2SPacket::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateInventoryC2SPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            BlockEntity blockEntity = player.level().getBlockEntity(msg.pos);
            if (blockEntity instanceof CuisineTableBlockEntity cuisineTable) {
                cuisineTable.setItem(2, msg.itemStack);
            } else if (blockEntity instanceof ElectriciansDeskBlockEntity electriciansDesk) {
                electriciansDesk.setItem(8, msg.itemStack);
            }
        });
    }

    public static void send(BlockPos pos, ItemStack itemStack) {
        ;
    }
}
