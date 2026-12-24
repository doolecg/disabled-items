package dev.disableditems;

import java.util.function.Predicate;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Added to {@code RecipeMap} by a mixin. */
public interface RecipeFilter {
    /** Drops every recipe that passes the test and returns how many were dropped. */
    int disableditems$removeIf(Predicate<RecipeHolder<?>> test);
}
