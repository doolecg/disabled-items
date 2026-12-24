package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import java.util.Collection;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {
    @Shadow
    private Collection<ItemStack> displayItems;
    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method = "buildContents", at = @At("TAIL"))
    private void disableditems$hideFromCreative(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        if (DisabledItems.config().hideFromCreative()) {
            Set<ItemStack> tab = ItemStackLinkedSet.createTypeAndComponentsSet();
            Set<ItemStack> search = ItemStackLinkedSet.createTypeAndComponentsSet();

            for (ItemStack stack : displayItems) {
                if (!DisabledItems.isDisabled(stack)) {
                    tab.add(stack);
                }
            }

            for (ItemStack stack : displayItemsSearchTab) {
                if (!DisabledItems.isDisabled(stack)) {
                    search.add(stack);
                }
            }

            displayItems = tab;
            displayItemsSearchTab = search;
        }
    }
}
