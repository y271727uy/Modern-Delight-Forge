package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.CuisineTableBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntity;
import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import com.y271727uy.moderndelight.block.power.TeslaCoilBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Arrays;

public record ChangeBlockEntityDataC2SPacket(BlockPos pos, int[] array) implements CustomPacketPayload {
    public static final Type<ChangeBlockEntityDataC2SPacket> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "change_be_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeBlockEntityDataC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ChangeBlockEntityDataC2SPacket::pos,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()).map(
                    list -> list.stream().mapToInt(Integer::intValue).toArray(),
                    array -> Arrays.stream(array).boxed().toList()
            ), ChangeBlockEntityDataC2SPacket::array,
            ChangeBlockEntityDataC2SPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChangeBlockEntityDataC2SPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player) || msg.array.length == 0
                    || !C2SPacketUtil.canInteract(player, msg.pos)) {
                return;
            }
            BlockEntity blockEntity = player.level().getBlockEntity(msg.pos);
            int action = msg.array[0];
            if (blockEntity instanceof ElectriciansDeskBlockEntity electriciansDesk) {
                handleElectriciansDesk(player, msg.pos, action, electriciansDesk);
            } else if (blockEntity instanceof IndustrialFermenterBlockEntity fermenter) {
                switch (action) {
                    case 1 -> fermenter.setClosing();
                    case 2 -> fermenter.reduceFix();
                    case 3 -> fermenter.addFix();
                    case 4 -> fermenter.clear();
                    default -> {
                    }
                }
            } else if (blockEntity instanceof TeslaCoilBlockEntity teslaCoil) {
                if (action == 1 || action == 2) {
                    teslaCoil.setShowParticle(action == 2);
                }
            } else if (blockEntity instanceof ACDCConverterBlockEntity converter) {
                switch (action) {
                    case 1 -> converter.addWorkSpeed(1);
                    case 2 -> converter.reduceWorkSpeed(1);
                    case 3 -> converter.addWorkSpeed(5);
                    case 4 -> converter.reduceWorkSpeed(5);
                    default -> {
                    }
                }
                int mode = msg.array.length > 1 ? msg.array[1] : 0;
                if (mode == 1 || mode == 2) {
                    converter.setACMode(mode == 2);
                }
                converter.setChanged();
            } else if (blockEntity instanceof IceCreamMakerBlockEntity iceCreamMaker) {
                switch (action) {
                    case 1 -> iceCreamMaker.changeIceCream1();
                    case 2 -> iceCreamMaker.changeIceCream2();
                    case 3 -> iceCreamMaker.changeIceCream3();
                    default -> {
                    }
                }
            } else if (blockEntity instanceof CuisineTableBlockEntity cuisineTable && action == 1) {
                cuisineTable.setCanOpen(true);
            }
        });
    }

    private static void handleElectriciansDesk(ServerPlayer player, BlockPos pos, int action,
                                               ElectriciansDeskBlockEntity electriciansDesk) {
        switch (action) {
            case 1 -> electriciansDesk.setCanCraft(true);
            case 2 -> {
                electriciansDesk.setCanCraft(false);
                for (int i = 0; i < 6; i++) {
                    electriciansDesk.removeItem(i, 1);
                }
                player.level().playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            case 3 -> {
                electriciansDesk.removeItem(6, 1);
                electriciansDesk.removeItem(7, 1);
                electriciansDesk.setOccupied(true);
            }
            case 4 -> electriciansDesk.setOccupied(false);
            case 5 -> electriciansDesk.setCanCraft(false);
            default -> {
                return;
            }
        }
        electriciansDesk.setChanged();
    }

    public static void send(BlockPos pos, int[] array) {
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new ChangeBlockEntityDataC2SPacket(pos, array));
    }
}
