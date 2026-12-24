package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow
    @Final
    public Player player;

    @Inject(method = "tick", at = @At("HEAD"))
    private void disableditems$purge(CallbackInfo ci) {
        if (!player.level().isClientSide() && player.tickCount % 10 == 0 && DisabledItems.config().removeFromInventories()) {
            Inventory self = (Inventory) (Object) this;

            for (int slot = 0; slot < self.getContainerSize(); slot++) {
                if (DisabledItems.isDisabled(self.getItem(slot))) {
                    self.setItem(slot, ItemStack.EMPTY);
                }
            }
        }
    }
}
