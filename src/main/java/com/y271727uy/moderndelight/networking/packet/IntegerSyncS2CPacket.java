package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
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

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(IntegerSyncS2CPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (Minecraft.getInstance().level == null) {
                return;
            }
            Object blockEntity = Minecraft.getInstance().level.getBlockEntity(msg.pos);
            if (blockEntity != null && "WoodenPlateBlockEntity".equals(blockEntity.getClass().getSimpleName())) {
                try {
                    blockEntity.getClass().getMethod("setRotate", int.class).invoke(blockEntity, msg.value);
                } catch (ReflectiveOperationException ignored) {
                }
            }
        });
    }

    public static void send(BlockPos pos, int value, Level world) {
        if (!world.isClientSide) {
            PacketDistributor.sendToAllPlayers(new IntegerSyncS2CPacket(value, pos));
        }
    }
}
