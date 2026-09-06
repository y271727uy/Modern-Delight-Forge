package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record ItemStackSyncS2CPacket(BlockPos pos, List<ItemStack> items) implements CustomPacketPayload {
    public static final Type<ItemStackSyncS2CPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "item_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ItemStackSyncS2CPacket::pos,
            ItemStack.OPTIONAL_LIST_STREAM_CODEC, ItemStackSyncS2CPacket::items,
            ItemStackSyncS2CPacket::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ItemStackSyncS2CPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (Minecraft.getInstance().level == null) {
                return;
            }
            Object blockEntity = Minecraft.getInstance().level.getBlockEntity(msg.pos);
            if (blockEntity == null) {
                return;
            }
            try {
                Object items = blockEntity.getClass().getMethod("getItems").invoke(blockEntity);
                if (items instanceof List<?> list) {
                    @SuppressWarnings("unchecked")
                    List<ItemStack> stacks = (List<ItemStack>) list;
                    for (int i = 0; i < msg.items.size() && i < stacks.size(); i++) {
                        stacks.set(i, msg.items.get(i));
                    }
                }
            } catch (ReflectiveOperationException ignored) {
            }
        });
    }

    public static void send(BlockPos pos, List<ItemStack> list, Level world) {
        if (!world.isClientSide) {
            PacketDistributor.sendToAllPlayers(new ItemStackSyncS2CPacket(pos, new ArrayList<>(list)));
        }
    }
}
