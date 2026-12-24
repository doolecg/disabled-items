package dev.disableditems;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The settings in {@code config/disableditems.json}. A file that cannot be read disables nothing. */
public final class DisabledItemsConfig {
    public static final String MOD_ID = "disableditems";

    static final Logger LOGGER = LoggerFactory.getLogger("Disabled Items");

    private static final long MAX_FILE_BYTES = 1024 * 1024;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static final DisabledItemsConfig OFF = new DisabledItemsConfig(new FileLayout(), IdList.EMPTY);

    private final IdList items;
    private final boolean removeRecipes;
    private final boolean hideFromCreative;
    private final boolean hideFromRecipeViewers;
    private final boolean removeFromLoot;
    private final boolean removeFromTrades;
    private final boolean preventUse;
    private final boolean removeFromInventories;
    private final boolean preventPickup;
    private final String message;

    private DisabledItemsConfig(FileLayout file, IdList items) {
        this.items = items;
        removeRecipes = file.removeRecipes;
        hideFromCreative = file.hideFromCreative;
        hideFromRecipeViewers = file.hideFromRecipeViewers;
        removeFromLoot = file.removeFromLoot;
        removeFromTrades = file.removeFromTrades;
        preventUse = file.preventUse;
        removeFromInventories = file.removeFromInventories;
        preventPickup = file.preventPickup;
        message = file.message == null ? "" : file.message;
    }

    public IdList items() {
        return items;
    }

    public boolean active() {
        return !items.isEmpty();
    }

    public boolean removeRecipes() {
        return active() && removeRecipes;
    }

    public boolean hideFromCreative() {
        return active() && hideFromCreative;
    }

    public boolean hideFromRecipeViewers() {
        return active() && hideFromRecipeViewers;
    }

    public boolean removeFromLoot() {
        return active() && removeFromLoot;
    }

    public boolean removeFromTrades() {
        return active() && removeFromTrades;
    }

    public boolean preventUse() {
        return active() && preventUse;
    }

    public boolean removeFromInventories() {
        return active() && removeFromInventories;
    }

    public boolean preventPickup() {
        return active() && preventPickup;
    }

    public String message() {
        return message;
    }

    public static DisabledItemsConfig load(Path file) {
        FileLayout layout;
        if (Files.isRegularFile(file)) {
            layout = read(file);
            if (layout == null) {
                return OFF;
            }
        } else {
            layout = FileLayout.example();
            write(file, layout);
        }

        List<String> problems = new ArrayList<>();
        IdList items = IdList.parse(layout.items, problems);
        for (String problem : problems) {
            LOGGER.warn("{}: skipping {}", file, problem);
        }
        return new DisabledItemsConfig(layout, items);
    }

    private static FileLayout read(Path file) {
        try {
            if (Files.size(file) > MAX_FILE_BYTES) {
                LOGGER.warn("{} is over 1 MB, so it was not read. Nothing is disabled.", file);
                return null;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                FileLayout layout = GSON.fromJson(reader, FileLayout.class);
                return layout == null ? new FileLayout() : layout;
            }
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Could not read {}: {}. Nothing is disabled until it is fixed.", file, e.getMessage());
            return null;
        }
    }

    private static void write(Path file, FileLayout layout) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(layout, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not create {}: {}", file, e.getMessage());
        }
    }

    /** The file as written on disk. Field names are the option names. */
    private static final class FileLayout {
        String _help = "List items to disable: \"minecraft:elytra\", every item of a mod: \"somemod:*\", or a tag: \"#c:ingots/copper\". Changes apply on /reload or restart.";
        List<String> items = new ArrayList<>();
        boolean removeRecipes = true;
        boolean hideFromCreative = true;
        boolean hideFromRecipeViewers = true;
        boolean removeFromLoot = true;
        boolean removeFromTrades = true;
        boolean preventUse = true;
        boolean removeFromInventories = true;
        boolean preventPickup = true;
        String message = "This item is disabled in this modpack.";

        static FileLayout example() {
            return new FileLayout();
        }
    }
}
