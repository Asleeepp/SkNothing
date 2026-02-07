package me.asleepp;

import ch.njol.skript.Skript;
import org.bukkit.plugin.java.JavaPlugin;
import org.skriptlang.skript.addon.SkriptAddon;
import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import java.lang.reflect.Field;

public class SkNothing extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("");
        getLogger().warning("Please note that the only intention of this plugin is to unregister every syntax from Skript.");
        getLogger().warning("If you have accidentally installed this (somehow), please uninstall this plugin.");
        getLogger().info("");

        try {
            int skriptElements = 0;
            SyntaxRegistry skriptRegistry = getActualRegistry(Skript.instance().syntaxRegistry());
            for (SyntaxInfo<?> syntaxInfo : skriptRegistry.elements()) {
                skriptRegistry.unregister(syntaxInfo);
                skriptElements++;
            }
            this.getLogger().info("Unregistered " + skriptElements + " elements from Skript (& addons).");

            // Addons might have their own syntaxRegistry, but when I tested with SkBee, it seemed to use Skript's syntaxRegistry
            // so no clue
            getServer().getScheduler().runTaskLater(this, () -> {
                for (SkriptAddon addon : Skript.instance().addons()) {
                    try {
                        SyntaxRegistry addonRegistry = getActualRegistry(addon.syntaxRegistry());
                        for (SyntaxInfo<?> syntaxInfo : addonRegistry.elements()) {
                            addonRegistry.unregister(syntaxInfo);
                        }
                    } catch (Exception e) {
                        this.getLogger().warning("Failed to unregister from addon " + addon.name() + ": " + e.getMessage());
                    }
                }
            }, 1L);

        } catch (Exception e) {
            this.getLogger().severe("failed to unregister: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private SyntaxRegistry getActualRegistry(SyntaxRegistry wrappedRegistry) throws Exception {
        SyntaxRegistry registry = wrappedRegistry;

        for (Field field : registry.getClass().getDeclaredFields()) {
            if (SyntaxRegistry.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                SyntaxRegistry unwrapped = (SyntaxRegistry) field.get(registry);
                if (unwrapped != null) {
                    registry = unwrapped;
                    break;
                }
            }
        }

        return registry;
    }
}