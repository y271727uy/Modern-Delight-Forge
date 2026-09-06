package com.y271727uy.moderndelight.networking;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.networking.packet.ChangeBlockEntityDataC2SPacket;
import com.y271727uy.moderndelight.networking.packet.FluidSyncS2CPacket;
import com.y271727uy.moderndelight.networking.packet.IntegerSyncS2CPacket;
import com.y271727uy.moderndelight.networking.packet.ItemStackSyncS2CPacket;
import com.y271727uy.moderndelight.networking.packet.SpawnXPC2SPacket;
import com.y271727uy.moderndelight.networking.packet.UpdateInventoryC2SPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class NetworkHandler {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(UpdateInventoryC2SPacket.TYPE, UpdateInventoryC2SPacket.STREAM_CODEC, UpdateInventoryC2SPacket::handle);
        registrar.playToServer(SpawnXPC2SPacket.TYPE, SpawnXPC2SPacket.STREAM_CODEC, SpawnXPC2SPacket::handle);
        registrar.playToServer(ChangeBlockEntityDataC2SPacket.TYPE, ChangeBlockEntityDataC2SPacket.STREAM_CODEC, ChangeBlockEntityDataC2SPacket::handle);
        registrar.playToClient(ItemStackSyncS2CPacket.TYPE, ItemStackSyncS2CPacket.STREAM_CODEC, ItemStackSyncS2CPacket::handle);
        registrar.playToClient(IntegerSyncS2CPacket.TYPE, IntegerSyncS2CPacket.STREAM_CODEC, IntegerSyncS2CPacket::handle);
        registrar.playToClient(FluidSyncS2CPacket.TYPE, FluidSyncS2CPacket.STREAM_CODEC, FluidSyncS2CPacket::handle);
    }

    public static void registerC2SPacket() {
    }

    public static void registerS2CPacket() {
    }
}
