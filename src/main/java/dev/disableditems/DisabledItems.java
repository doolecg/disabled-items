package dev.disableditems;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.trading.MerchantOffer;

public final class DisabledItems {
    public static final String HIDDEN_TAG = "c:hidden_from_recipe_viewers";

    private static final Path FILE = Path.of("config", "disableditems.json");
    private static final Map<String, TagKey<Item>> TAG_KEYS = new ConcurrentHashMap<>();

    private static volatile DisabledItemsConfig config;

    private DisabledItems() {
    }

    public static DisabledItemsConfig config() {
        DisabledItemsConfig c = config;
        if (c == null) {
            c = reload();
        }
        return c;
    }

    public static synchronized DisabledItemsConfig reload() {
        config = DisabledItemsConfig.load(FILE);
        if (config.active()) {
            IdList items = config.items();
            log("{} entries loaded", items.ids().size() + items.namespaces().size() + items.tags().size());
        }
        return config;
    }

    public static boolean isDisabled(ItemStack stack) {
        return !stack.isEmpty() && isDisabled(stack.getItem());
    }

    public static boolean isDisabled(Item item) {
        DisabledItemsConfig c = config();
        if (!c.active()) {
            return false;
        }
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        return c.items().matches(id, tag -> item.builtInRegistryHolder().is(tagKey(tag)));
    }

    private static TagKey<Item> tagKey(String tag) {
        return TAG_KEYS.computeIfAbsent(tag, t -> TagKey.create(Registries.ITEM, Identifier.parse(t)));
    }

    public static boolean makesDisabledItem(Recipe<?> recipe) {
        try {
            for (RecipeDisplay display : recipe.display()) {
                // An armour trim shows a random sample of armour here. It decorates the player's own item and makes no new one.
                if (display.result() instanceof SlotDisplay.SmithingTrimDemoSlotDisplay) {
                    continue;
                }
                for (ItemStack result : display.result().resolveForStacks(ContextMap.EMPTY)) {
                    if (isDisabled(result)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (RuntimeException e) {
            // Some recipes need more context than this to show their result. Those are kept.
            return false;
        }
    }

    public static boolean usesDisabledItem(MerchantOffer offer) {
        return isDisabled(offer.getResult()) || isDisabled(offer.getCostA()) || isDisabled(offer.getCostB());
    }

    public static List<TagEntry> hiddenTagEntries() {
        DisabledItemsConfig c = config();
        List<TagEntry> entries = new ArrayList<>();
        for (String id : c.items().ids()) {
            entries.add(TagEntry.optionalElement(Identifier.parse(id)));
        }
        for (String tag : c.items().tags()) {
            entries.add(TagEntry.optionalTag(Identifier.parse(tag)));
        }
        if (!c.items().namespaces().isEmpty()) {
            for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
                if (c.items().namespaces().contains(id.getNamespace())) {
                    entries.add(TagEntry.optionalElement(id));
                }
            }
        }
        return entries;
    }

    public static void log(String message, Object... args) {
        DisabledItemsConfig.LOGGER.info("Disabled Items: " + message, args);
    }

    public static void tellPlayer(Player player) {
        String message = config().message();
        if (!message.isEmpty() && !player.level().isClientSide()) {
            player.sendOverlayMessage(Component.literal(message));
        }
    }
}
