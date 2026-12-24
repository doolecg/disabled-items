package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @ModifyVariable(
        method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private Consumer<ItemStack> disableditems$filterLoot(Consumer<ItemStack> output) {
        return !DisabledItems.config().removeFromLoot() ? output : stack -> {
            if (!DisabledItems.isDisabled(stack)) {
                output.accept(stack);
            }
        };
    }
}
