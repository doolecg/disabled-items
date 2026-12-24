package dev.disableditems.mixin;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import dev.disableditems.RecipeFilter;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RecipeMap.class)
public abstract class RecipeMapMixin implements RecipeFilter {
    @Shadow
    @Final
    @Mutable
    private Multimap<RecipeType<?>, RecipeHolder<?>> byType;
    @Shadow
    @Final
    @Mutable
    private Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey;

    @Override
    public int disableditems$removeIf(Predicate<RecipeHolder<?>> test) {
        ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> keptByType = ImmutableMultimap.builder();
        ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> keptByKey = ImmutableMap.builder();
        int removed = 0;

        for (RecipeHolder<?> holder : byKey.values()) {
            if (test.test(holder)) {
                removed++;
            } else {
                keptByType.put(holder.value().getType(), holder);
                keptByKey.put(holder.id(), holder);
            }
        }

        if (removed > 0) {
            byType = keptByType.build();
            byKey = keptByKey.build();
        }

        return removed;
    }
}
