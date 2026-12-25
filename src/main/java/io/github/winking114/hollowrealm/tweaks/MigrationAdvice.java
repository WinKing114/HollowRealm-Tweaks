package io.github.winking114.hollowrealm.tweaks;

import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** A migration hint, not an optional-mod dependency or alternate implementation. */
final class MigrationAdvice {
    private static final AtomicBoolean REPORTED = new AtomicBoolean();
    private MigrationAdvice() {}

    static void onCommonSetup(FMLCommonSetupEvent event) {
        if (!REPORTED.compareAndSet(false, true)) return;
        var mods = ModList.get();
        if (missing(mods.isLoaded("crittersandcompanions"), provides(mods, "hollowrealm_performance_compat",
                "hollowrealm/performance/CoreDataFixes.class"))) {
            LogUtils.getLogger().warn("[HollowRealm Tweaks] Clam loot fix moved to HollowRealm Core 2.7.0 or later. "
                    + "Replace old HollowRealm Fixes/Core in place (same mod ID), do not install both. Tweaks no longer supplies this fix.");
        }
        if (missing(mods.isLoaded("fallen_gems_affixes"), provides(mods, "unison",
                "io/github/winking114/unison/compat/affixes/AffixCompat.class"))) {
            LogUtils.getLogger().warn("[HollowRealm Tweaks] Fallen Gems & Affixes compatibility moved to Unison 0.2.0 or later. "
                    + "Install or upgrade Unison on the host/server; do not restore the retired Tweaks affix overrides.");
        }
    }

    private static boolean provides(ModList mods, String mod, String capabilityClass) {
        var file = mods.getModFileById(mod);
        if (file == null) return false;
        var resource = file.getFile().findResource(capabilityClass);
        return resource != null && Files.isRegularFile(resource);
    }

    static boolean missing(boolean targetInstalled, boolean capabilityPresent) {
        return targetInstalled && !capabilityPresent;
    }
}
