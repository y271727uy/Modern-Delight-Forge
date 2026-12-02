package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.client.ClientPacketHandler;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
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

/** Syncs a {@code FluidStorageAble} tank (amount in droplets) to the players tracking its chunk. */
public record FluidSyncS2CPacket(FluidStack fluid, BlockPos pos) implements CustomPacketPayload {
    public static final Type<FluidSyncS2CPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "fluid_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, msg -> msg.fluid.getAmount(),
            ByteBufCodecs.registry(Registries.FLUID), msg -> msg.fluid.getFluid(),
            BlockPos.STREAM_CODEC, FluidSyncS2CPacket::pos,
            (amount, fluid, pos) -> new FluidSyncS2CPacket(new FluidStack(FluidVariant.of(fluid), amount), pos)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FluidSyncS2CPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.syncFluid(msg.pos, msg.fluid));
    }

    public static void send(BlockPos pos, FluidStack fluid, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, new ChunkPos(pos), new FluidSyncS2CPacket(fluid, pos));
        }
    }
}
