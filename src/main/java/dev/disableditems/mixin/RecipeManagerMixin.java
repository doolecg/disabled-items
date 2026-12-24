package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import dev.disableditems.RecipeFilter;
import java.util.Collection;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow
    @Final
    private RecipeMap recipes;
    @Shadow
    @Final
    @Mutable
    private Collection<RecipeHolder<?>> learnableRecipes;

    @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
    private void disableditems$removeRecipes(FeatureFlagSet enabledFlags, CallbackInfo ci) {
        if (DisabledItems.config().removeRecipes()) {
            int removed = ((RecipeFilter) (Object) recipes).disableditems$removeIf(h -> DisabledItems.makesDisabledItem(h.value()));
            if (removed > 0) {
                learnableRecipes = learnableRecipes.stream().filter(h -> !DisabledItems.makesDisabledItem(h.value())).toList();
                DisabledItems.log("removed {} recipes", removed);
            }
        }
    }
}
