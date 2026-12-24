package dev.disableditems.mixin;

import dev.disableditems.DisabledItems;
import dev.disableditems.DisabledItemsConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TagLoader.class)
public abstract class TagLoaderMixin {
    @Shadow
    @Final
    private String directory;

    @Inject(method = "load", at = @At("RETURN"))
    private void disableditems$hideFromRecipeViewers(ResourceManager resources, CallbackInfoReturnable<Map<Identifier, List<TagLoader.EntryWithSource>>> cir) {
        if ("tags/item".equals(directory)) {
            DisabledItemsConfig config = DisabledItems.reload();
            if (config.hideFromRecipeViewers()) {
                List<TagLoader.EntryWithSource> tag = cir.getReturnValue()
                    .computeIfAbsent(Identifier.parse(DisabledItems.HIDDEN_TAG), id -> new ArrayList<>());
                for (TagEntry entry : DisabledItems.hiddenTagEntries()) {
                    tag.add(new TagLoader.EntryWithSource(entry, DisabledItemsConfig.MOD_ID));
                }
            }
        }
    }
}
