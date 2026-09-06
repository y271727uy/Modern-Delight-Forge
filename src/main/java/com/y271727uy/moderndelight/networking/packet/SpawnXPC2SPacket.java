package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SpawnXPC2SPacket(BlockPos pos) implements CustomPacketPayload {
    public static final Type<SpawnXPC2SPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "spawn_xp"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpawnXPC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SpawnXPC2SPacket::pos,
            SpawnXPC2SPacket::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpawnXPC2SPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel world)) {
                return;
            }
            BlockEntity blockEntity = world.getBlockEntity(msg.pos);
            if (blockEntity == null) {
                return;
            }
            String simpleName = blockEntity.getClass().getSimpleName();
            if (simpleName.equals("AdvanceFurnaceBlockEntity") || simpleName.equals("OvenBlockEntity") || simpleName.equals("FreezerBlockEntity")) {
                int experience = takeExperience(blockEntity);
                if (experience != 0) {
                    world.addFreshEntity(new ExperienceOrb(world, msg.pos.getX(), msg.pos.getY() + 1, msg.pos.getZ(), experience));
                }
            }
        });
    }

    private static int takeExperience(Object blockEntity) {
        try {
            Object value = blockEntity.getClass().getMethod("takeExperience").invoke(blockEntity);
            return value instanceof Integer integer ? integer : 0;
        } catch (ReflectiveOperationException ignored) {
        }
        try {
            Object value = blockEntity.getClass().getMethod("getExperience").invoke(blockEntity);
            int experience = value instanceof Integer integer ? integer : 0;
            if (experience != 0) {
                blockEntity.getClass().getMethod("setExperience", int.class).invoke(blockEntity, 0);
            }
            return experience;
        } catch (ReflectiveOperationException ignored) {
            return 0;
        }
    }

    public static void send(BlockPos pos) {
        ;
    }
}
