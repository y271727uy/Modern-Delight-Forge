package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record IntegerSyncS2CPacket(int value, BlockPos pos) implements CustomPacketPayload {
    public static final Type<IntegerSyncS2CPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "int_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, IntegerSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, IntegerSyncS2CPacket::value,
            BlockPos.STREAM_CODEC, IntegerSyncS2CPacket::pos,
            IntegerSyncS2CPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(IntegerSyncS2CPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.syncPlateRotation(msg.pos, msg.value));
    }

    public static void send(BlockPos pos, int value, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, new ChunkPos(pos), new IntegerSyncS2CPacket(value, pos));
        }
    }
}
