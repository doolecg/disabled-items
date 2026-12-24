package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @Inject(method = "getOffers", at = @At("RETURN"))
    private void disableditems$filterTrades(CallbackInfoReturnable<MerchantOffers> cir) {
        AbstractVillager self = (AbstractVillager) (Object) this;
        MerchantOffers offers = cir.getReturnValue();
        if (offers != null && !self.level().isClientSide() && DisabledItems.config().removeFromTrades()) {
            offers.removeIf(DisabledItems::usesDisabledItem);
        }
    }
}
