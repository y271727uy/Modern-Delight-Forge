package com.y271727uy.moderndelight.recipe;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.util.List;

/**
 * Since 1.21.2 recipes stay on the server. The mod's recipe types are sent to clients so recipe viewers
 * (JEI) can list them; the client keeps the received {@link RecipeMap} here.
 */
public final class ModRecipeSync {
    private static RecipeMap clientRecipes = RecipeMap.EMPTY;

    private ModRecipeSync() {
    }

    /** Recipes of {@code type} received from the server (empty before joining a world). */
    public static <I extends RecipeInput, T extends Recipe<I>> List<T> clientRecipes(RecipeType<T> type) {
        return clientRecipes.byType(type).stream().map(RecipeHolder::value).toList();
    }

    /** Received recipes of {@code type} that match {@code input}, in recipe-map order. */
    public static <I extends RecipeInput, T extends Recipe<I>> List<T> clientRecipesFor(RecipeType<T> type, I input,
                                                                                      net.minecraft.world.level.Level level) {
        return clientRecipes.getRecipesFor(type, input, level).map(RecipeHolder::value).toList();
    }

    /** The id of a received recipe (looked up by identity), or {@code null}. */
    @javax.annotation.Nullable
    public static net.minecraft.resources.Identifier clientRecipeId(Recipe<?> recipe) {
        for (RecipeHolder<?> holder : clientRecipes.values()) {
            if (holder.value() == recipe) {
                return holder.id().identifier();
            }
        }
        return null;
    }

    @EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
    public static final class Server {
        private Server() {
        }

        @SubscribeEvent
        public static void onDatapackSync(OnDatapackSyncEvent event) {
            ModRecipes.RECIPE_TYPES.getEntries().forEach(holder -> event.sendRecipes(holder.get()));
            event.sendRecipes(RecipeType.CAMPFIRE_COOKING);
        }
    }

    @EventBusSubscriber(modid = ModernDelightMain.MOD_ID, value = Dist.CLIENT)
    public static final class Client {
        private Client() {
        }

        // Before recipe viewers, which rebuild their lists from the same event.
        @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
        public static void onRecipesReceived(RecipesReceivedEvent event) {
            clientRecipes = event.getRecipeMap();
        }
    }
}
