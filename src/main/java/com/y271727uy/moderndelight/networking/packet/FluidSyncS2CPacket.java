package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.util.FluidStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FluidSyncS2CPacket(FluidStack fluid, BlockPos pos) implements CustomPacketPayload {
    public static final Type<FluidSyncS2CPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "fluid_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, msg -> msg.fluid.amount_droplets,
            ResourceLocation.STREAM_CODEC, msg -> BuiltInRegistries.FLUID.getKey(msg.fluid.getFluid()),
            BlockPos.STREAM_CODEC, FluidSyncS2CPacket::pos,
            (amount, id, pos) -> {
                Fluid fluid = BuiltInRegistries.FLUID.get(id);
                return new FluidSyncS2CPacket(new FluidStack(
                        new net.neoforged.neoforge.fluids.FluidStack(fluid, (int) FluidStack.convertDropletsToMb(amount)),
                        amount), pos);
            }
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FluidSyncS2CPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (Minecraft.getInstance().level == null) {
                return;
            }
            Object blockEntity = Minecraft.getInstance().level.getBlockEntity(msg.pos);
            if (blockEntity == null) {
                return;
            }
            try {
                blockEntity.getClass().getMethod("setFluid", FluidStack.class).invoke(blockEntity, msg.fluid);
            } catch (ReflectiveOperationException ignored) {
            }
        });
    }

    public static void send(BlockPos pos, FluidStack fluid, Level world) {
        if (!world.isClientSide) {
            PacketDistributor.sendToAllPlayers(new FluidSyncS2CPacket(fluid, pos));
        }
    }
}
