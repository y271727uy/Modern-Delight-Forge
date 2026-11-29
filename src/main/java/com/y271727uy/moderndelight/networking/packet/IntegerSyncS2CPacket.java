package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.networking.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** Syncs the rotation of a wooden plate to the players tracking its chunk. */
public class IntegerSyncS2CPacket {
    private final int value;
    private final BlockPos pos;

    public IntegerSyncS2CPacket(int value, BlockPos pos) {
        this.value = value;
        this.pos = pos;
    }

    public static void encode(IntegerSyncS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.value);
        buf.writeBlockPos(msg.pos);
    }

    public static IntegerSyncS2CPacket decode(FriendlyByteBuf buf) {
        return new IntegerSyncS2CPacket(buf.readInt(), buf.readBlockPos());
    }

    public static void handle(IntegerSyncS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.syncPlateRotation(msg.pos, msg.value));
        ctx.get().setPacketHandled(true);
    }

    public static void send(BlockPos pos, int value, Level level) {
        if (!level.isClientSide) {
            NetworkHandler.CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)),
                    new IntegerSyncS2CPacket(value, pos));
        }
    }
}
