package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void disableditems$blockUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (DisabledItems.config().preventUse() && DisabledItems.isDisabled(self)) {
            DisabledItems.tellPlayer(player);
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void disableditems$blockUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (DisabledItems.config().preventUse() && DisabledItems.isDisabled(self)) {
            if (context.getPlayer() != null) {
                DisabledItems.tellPlayer(context.getPlayer());
            }

            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}
