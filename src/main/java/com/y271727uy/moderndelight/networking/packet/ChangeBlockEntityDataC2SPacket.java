package com.y271727uy.moderndelight.networking.packet;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Arrays;
import java.util.List;

public record ChangeBlockEntityDataC2SPacket(BlockPos pos, int[] array) implements CustomPacketPayload {
    public static final Type<ChangeBlockEntityDataC2SPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "change_be_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeBlockEntityDataC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ChangeBlockEntityDataC2SPacket::pos,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()).map(
                    list -> list.stream().mapToInt(Integer::intValue).toArray(),
                    array -> Arrays.stream(array).boxed().toList()
            ), ChangeBlockEntityDataC2SPacket::array,
            ChangeBlockEntityDataC2SPacket::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChangeBlockEntityDataC2SPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            BlockEntity blockEntity = player.level().getBlockEntity(msg.pos);
            if (blockEntity == null) {
                return;
            }
            if (blockEntity instanceof ElectriciansDeskBlockEntity electriciansDesk) {
                handleElectriciansDesk(player, msg.pos, msg.array, electriciansDesk);
                return;
            }
            String simpleName = blockEntity.getClass().getSimpleName();
            if ("TeslaCoilBlockEntity".equals(simpleName)) {
                if (msg.array[0] == 1) {
                    invoke(blockEntity, "setShowParticle", false);
                } else if (msg.array[0] == 2) {
                    invoke(blockEntity, "setShowParticle", true);
                }
            } else if ("ACDCConverterBlockEntity".equals(simpleName)) {
                if (msg.array[0] == 1) {
                    invoke(blockEntity, "addWorkSpeed", 1);
                } else if (msg.array[0] == 2) {
                    invoke(blockEntity, "reduceWorkSpeed", 1);
                } else if (msg.array[0] == 3) {
                    invoke(blockEntity, "addWorkSpeed", 5);
                } else if (msg.array[0] == 4) {
                    invoke(blockEntity, "reduceWorkSpeed", 5);
                }
                if (msg.array.length > 1) {
                    if (msg.array[1] == 1) {
                        invoke(blockEntity, "setACMode", false);
                    } else if (msg.array[1] == 2) {
                        invoke(blockEntity, "setACMode", true);
                    }
                }
                blockEntity.setChanged();
            } else if ("IceCreamMakerBlockEntity".equals(simpleName)) {
                if (msg.array[0] == 1) {
                    invoke(blockEntity, "changeIceCream1");
                } else if (msg.array[0] == 2) {
                    invoke(blockEntity, "changeIceCream2");
                } else if (msg.array[0] == 3) {
                    invoke(blockEntity, "changeIceCream3");
                }
            } else if ("CuisineTableBlockEntity".equals(simpleName) && msg.array[0] == 1) {
                invoke(blockEntity, "setCanOpen", true);
            }
        });
    }

    private static void handleElectriciansDesk(ServerPlayer player, BlockPos pos, int[] array,
                                                ElectriciansDeskBlockEntity electriciansDesk) {
        if (array.length == 0) {
            return;
        }
        switch (array[0]) {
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

    private static void invoke(Object target, String methodName, Object... args) {
        try {
            Class<?>[] types = new Class<?>[args.length];
            for (int i = 0; i < args.length; i++) {
                types[i] = args[i] instanceof Integer ? int.class : args[i] instanceof Boolean ? boolean.class : args[i].getClass();
            }
            target.getClass().getMethod(methodName, types).invoke(target, args);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    public static void send(BlockPos pos, int[] array) {
        ;
    }
}
