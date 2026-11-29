package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.networking.client.ClientPacketHandler;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** Syncs a {@code FluidStorageAble} tank (amount in droplets) to the players tracking its chunk. */
public class FluidSyncS2CPacket {
    private final FluidStack fluid;
    private final BlockPos pos;

    public FluidSyncS2CPacket(FluidStack fluid, BlockPos pos) {
        this.fluid = fluid;
        this.pos = pos;
    }

    public static void encode(FluidSyncS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeVarLong(msg.fluid.getAmount());
        buf.writeId(BuiltInRegistries.FLUID, msg.fluid.getFluid());
        buf.writeBlockPos(msg.pos);
    }

    public static FluidSyncS2CPacket decode(FriendlyByteBuf buf) {
        long amount = buf.readVarLong();
        FluidVariant variant = FluidVariant.of(buf.readById(BuiltInRegistries.FLUID));
        return new FluidSyncS2CPacket(new FluidStack(variant, amount), buf.readBlockPos());
    }

    public static void handle(FluidSyncS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.syncFluid(msg.pos, msg.fluid));
        ctx.get().setPacketHandled(true);
    }

    public static void send(BlockPos pos, FluidStack fluid, Level level) {
        if (!level.isClientSide) {
            NetworkHandler.CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)),
                    new FluidSyncS2CPacket(fluid, pos));
        }
    }
}
