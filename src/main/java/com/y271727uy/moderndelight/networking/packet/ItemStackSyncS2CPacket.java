package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.networking.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Supplier;

/** Mirrors a block entity's item list to the players tracking its chunk. */
public class ItemStackSyncS2CPacket {
    private final ItemStack[] list;
    private final BlockPos pos;

    public ItemStackSyncS2CPacket(ItemStack[] list, BlockPos pos) {
        this.list = list;
        this.pos = pos;
    }

    public static void encode(ItemStackSyncS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.list.length);
        for (ItemStack itemStack : msg.list) {
            buf.writeItem(itemStack);
        }
        buf.writeBlockPos(msg.pos);
    }

    public static ItemStackSyncS2CPacket decode(FriendlyByteBuf buf) {
        ItemStack[] list = new ItemStack[buf.readVarInt()];
        for (int i = 0; i < list.length; i++) {
            list[i] = buf.readItem();
        }
        return new ItemStackSyncS2CPacket(list, buf.readBlockPos());
    }

    public static void handle(ItemStackSyncS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.syncItems(msg.pos, msg.list));
        ctx.get().setPacketHandled(true);
    }

    public static void send(BlockPos pos, List<ItemStack> list, Level level) {
        if (!level.isClientSide) {
            NetworkHandler.CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)),
                    new ItemStackSyncS2CPacket(list.toArray(ItemStack[]::new), pos));
        }
    }
}
