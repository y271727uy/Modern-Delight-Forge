package com.y271727uy.moderndelight.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/** Shared validation for client-to-server block entity packets. */
final class C2SPacketUtil {
    /** Same reach as vanilla containers ({@code Container.stillValidBlockEntity}). */
    private static final double MAX_DISTANCE_SQR = 8.0 * 8.0;

    private C2SPacketUtil() {}

    static boolean canInteract(ServerPlayer player, BlockPos pos) {
        return player.isAlive() && !player.isSpectator()
                && player.level().isLoaded(pos)
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= MAX_DISTANCE_SQR;
    }
}
