package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record ItemStackSyncS2CPacket(BlockPos pos, List<ItemStack> items) implements CustomPacketPayload {
    public static final Type<ItemStackSyncS2CPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "item_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ItemStackSyncS2CPacket::pos,
            ItemStack.OPTIONAL_LIST_STREAM_CODEC, ItemStackSyncS2CPacket::items,
            ItemStackSyncS2CPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ItemStackSyncS2CPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.syncItems(msg.pos, msg.items.toArray(ItemStack[]::new)));
    }

    public static void send(BlockPos pos, List<ItemStack> list, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, new ChunkPos(pos),
                    new ItemStackSyncS2CPacket(pos, new ArrayList<>(list)));
        }
    }
}
