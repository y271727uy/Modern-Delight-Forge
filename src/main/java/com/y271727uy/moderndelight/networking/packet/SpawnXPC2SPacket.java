package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.util.block_util.ExperienceHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Collects the experience stored in an oven, freezer or advance furnace. */
public class SpawnXPC2SPacket {
    private final BlockPos pos;

    public SpawnXPC2SPacket(BlockPos pos) {
        this.pos = pos;
    }

    public static void encode(SpawnXPC2SPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
    }

    public static SpawnXPC2SPacket decode(FriendlyByteBuf buf) {
        return new SpawnXPC2SPacket(buf.readBlockPos());
    }

    public static void handle(SpawnXPC2SPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && player.level() instanceof ServerLevel level && C2SPacketUtil.canInteract(player, msg.pos)
                && level.getBlockEntity(msg.pos) instanceof ExperienceHolder holder) {
            int experience = holder.takeExperience();
            if (experience > 0) {
                level.addFreshEntity(new ExperienceOrb(level, msg.pos.getX(), msg.pos.getY() + 1, msg.pos.getZ(), experience));
            }
        }
        ctx.get().setPacketHandled(true);
    }

    public static void send(BlockPos pos) {
        NetworkHandler.CHANNEL.sendToServer(new SpawnXPC2SPacket(pos));
    }
}
