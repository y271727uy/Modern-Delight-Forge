package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.util.block_util.ExperienceHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SpawnXPC2SPacket(BlockPos pos) implements CustomPacketPayload {
    public static final Type<SpawnXPC2SPacket> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "spawn_xp"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpawnXPC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SpawnXPC2SPacket::pos,
            SpawnXPC2SPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpawnXPC2SPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player && player.level() instanceof ServerLevel level
                    && C2SPacketUtil.canInteract(player, msg.pos)
                    && level.getBlockEntity(msg.pos) instanceof ExperienceHolder holder) {
                int experience = holder.takeExperience();
                if (experience > 0) {
                    level.addFreshEntity(new ExperienceOrb(level, msg.pos.getX(), msg.pos.getY() + 1, msg.pos.getZ(), experience));
                }
            }
        });
    }

    public static void send(BlockPos pos) {
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new SpawnXPC2SPacket(pos));
    }
}
