package com.y271727uy.moderndelight.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Registry access for item-stack (de)serialisation in places that have no level at hand
 * (item NBT helpers shared by server logic and client tooltips).
 */
public final class RegistryAccessUtil {
    private RegistryAccessUtil() {
    }

    public static HolderLookup.Provider get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.getDist().isClient()) {
            HolderLookup.Provider client = Client.get();
            if (client != null) {
                return client;
            }
        }
        return RegistryAccess.EMPTY;
    }

    private static final class Client {
        static HolderLookup.Provider get() {
            Minecraft mc = Minecraft.getInstance();
            return mc.level != null ? mc.level.registryAccess() : null;
        }
    }
}
