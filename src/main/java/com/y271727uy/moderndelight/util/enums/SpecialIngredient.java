package com.y271727uy.moderndelight.util.enums;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.tag.TagKeys;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;
import java.util.List;

public enum SpecialIngredient{
    BRAISED_BEEF_NOODLE_SOUP("braised_beef_noodle_soup",
            tag(TagKeys.RAW_BEEF),
            item(Items.CARROT),
            tag(TagKeys.CROP_CABBAGE)),
    STEW_CHICKEN_NOODLE_WITH_MUSHROOM("stewed_chicken_noodle_with_mushroom",
            item(Items.BROWN_MUSHROOM),
            item(Items.CHICKEN),
            tag(TagKeys.CROP_CABBAGE)),
    TONKOTSU_RAMEN("tonkotsu_ramen",
            tag(TagKeys.RAW_PORK),
            item(Items.DRIED_KELP),
            item(Items.EGG));
    final String id;
    // Built lazily: item tags are only bound once data packs load.
    private final List<java.util.function.Supplier<Ingredient>> ingredientSuppliers;
    private List<Ingredient> ingredients;

    @SafeVarargs
    SpecialIngredient(String id, java.util.function.Supplier<Ingredient>... ingredients) {
        this.id = id;
        this.ingredientSuppliers = Arrays.asList(ingredients);
    }

    private static java.util.function.Supplier<Ingredient> item(Item item) {
        return () -> Ingredient.of(item);
    }

    private static java.util.function.Supplier<Ingredient> tag(net.minecraft.tags.TagKey<Item> tag) {
        return () -> Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.getOrThrow(tag));
    }

    public String getId() {
        return id;
    }
    public List<Ingredient> getIngredients() {
        if (ingredients == null) {
            ingredients = ingredientSuppliers.stream().map(java.util.function.Supplier::get).toList();
        }
        return ingredients;
    }
    public String toTranslationKey(){
        return "items." + ModernDelightMain.MOD_ID + ".packaged_instant_noodles." + id;
    }
    public boolean match(SimpleContainer match){
        for (Ingredient ingredient : getIngredients()) {
            boolean found = false;
            for (int i = 0; i < match.getContainerSize() && !found; i++) {
                ItemStack stack = match.getItem(i);
                found = !stack.isEmpty() && ingredient.test(stack);
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }
}
