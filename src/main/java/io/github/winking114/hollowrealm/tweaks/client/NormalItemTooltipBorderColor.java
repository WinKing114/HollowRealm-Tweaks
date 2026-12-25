/* SPDX-License-Identifier: MIT �� originating Core notice in LICENSE-core-tooltip. */
package io.github.winking114.hollowrealm.tweaks.client;

import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.Files;
import java.util.function.Predicate;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * Applies a rarity-matched colored tooltip border to normal items while never overriding
 * any mod's custom tooltip colors or dedicated tooltip frames (Relics, Moonstone, Malstone,
 * Celestisynth, TravelOptics, Enigmatic Legacy, Covenant, etc.).
 */
@Mod.EventBusSubscriber(modid = "hollowrealm_tweaks", value = Dist.CLIENT)
public final class NormalItemTooltipBorderColor {
    private static volatile Predicate<ItemStack> standardFrame;
    static final int DEFAULT_COMMON_RGB = 0xB8C7DC;
    private static final Set<String> DEDICATED_FRAME_INTERFACES = Set.of(
            "com.moonstone.moonstonemod.moonstoneitem.INightmare",
            "com.ytgld.seeking_immortals.item.nightmare.super_nightmare.extend.INightmare",
            "com.ytgld.malstone.items.init.Twisted",
            "it.hurts.sskirillss.relics.items.relics.base.IRelicItem"
    );
    private static final ClassValue<Boolean> DEDICATED_FRAME_CACHE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return implementsAnyInterface(type, DEDICATED_FRAME_INTERFACES);
        }
    };

    private NormalItemTooltipBorderColor() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltipColor(RenderTooltipEvent.Color event) {
        var frame = standardFrame;
        if (frame == null) {
            frame = resolveFramePolicy();
            standardFrame = frame;
        }
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty()) {
            return;
        }
        if (event.getOriginalBorderStart() != 0x505000FF || event.getOriginalBorderEnd() != 0x5028007F
                || event.getOriginalBackgroundStart() != 0xF0100010 || event.getOriginalBackgroundEnd() != 0xF0100010
                || !isUnmodifiedVanillaBorder(
                event.getBorderStart(), event.getOriginalBorderStart(),
                event.getBorderEnd(), event.getOriginalBorderEnd(),
                event.getBackgroundStart(), event.getOriginalBackgroundStart(),
                event.getBackgroundEnd(), event.getOriginalBackgroundEnd())) {
            return;
        }
        Item item = stack.getItem();
        if (item == null || hasDedicatedTooltipFrame(item.getClass())) {
            return;
        }
        if (!frame.test(stack)) return;
        int rgb = resolveAccentRgb(stack);
        event.setBorderStart(borderStartForRgb(rgb));
        event.setBorderEnd(borderEndForRgb(rgb));
    }

    private static Predicate<ItemStack> resolveFramePolicy() {
        var mods = ModList.get();
        if (mods == null || Boolean.getBoolean("hollowrealm.tweaks.disableRarityBorder")
                || mods.isLoaded("obscure_tooltips") || mods.isLoaded("obscuretooltips")) return stack -> false;
        var oldCore = mods.getModFileById("hollowrealm_performance_compat");
        if (oldCore != null && Files.isRegularFile(oldCore.getFile().findResource("hollowrealm/performance/NormalItemTooltipBorderColor.class"))) {
            return stack -> false;
        }
        if (!mods.isLoaded("legendarytooltips")) return stack -> true;
        if (!mods.getModContainerById("legendarytooltips").map(mod -> "1.4.5".equals(mod.getModInfo().getVersion().toString())).orElse(false)) {
            return stack -> false;
        }
        // In the audited implementation, only the standard no-texture/no-color frame
        // is available to this fallback. Color-only custom definitions and blacklists yield.
        try {
            var config = Class.forName("com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig");
            var frame = Class.forName(config.getName() + "$FrameDefinition");
            var singleton = config.getField("INSTANCE");
            var getter = config.getMethod("getFrameDefinition", ItemStack.class);
            var index = frame.getMethod("index");
            var resource = frame.getMethod("resource");
            var startBorder = frame.getMethod("startBorder");
            var endBorder = frame.getMethod("endBorder");
            var startBackground = frame.getMethod("startBackground");
            var endBackground = frame.getMethod("endBackground");
            return stack -> {
                try {
                    var def = getter.invoke(singleton.get(null), stack);
                    return def != null && (int) index.invoke(def) == -1 && resource.invoke(def) == null
                            && startBorder.invoke(def) == null && endBorder.invoke(def) == null
                            && startBackground.invoke(def) == null && endBackground.invoke(def) == null;
                } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
                    return false;
                }
            };
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return stack -> false;
        }
    }

    static boolean isUnmodifiedVanillaBorder(
            int borderStart, int origBorderStart,
            int borderEnd, int origBorderEnd,
            int bgStart, int origBgStart,
            int bgEnd, int origBgEnd) {
        return borderStart == origBorderStart
                && borderEnd == origBorderEnd
                && bgStart == origBgStart
                && bgEnd == origBgEnd;
    }

    static boolean hasDedicatedTooltipFrame(Class<?> itemClass) {
        return itemClass != null && DEDICATED_FRAME_CACHE.get(itemClass);
    }

    private static boolean implementsAnyInterface(Class<?> cls, Set<String> targetNames) {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            if (targetNames.contains(cur.getName())) {
                return true;
            }
            for (Class<?> iface : cur.getInterfaces()) {
                if (implementsAnyInterface(iface, targetNames)) {
                    return true;
                }
            }
        }
        return false;
    }

    static int resolveAccentRgb(ItemStack stack) {
        Rarity rarity = stack.getRarity();
        Integer rarityRgb = null;
        if (rarity != null && rarity.getStyleModifier() != null) {
            Style styled = rarity.getStyleModifier().apply(Style.EMPTY);
            TextColor color = styled != null ? styled.getColor() : null;
            if (color != null) {
                rarityRgb = color.getValue() & 0xFFFFFF;
            }
        }
        if (rarityRgb != null && rarityRgb != 0xFFFFFF) {
            return rarityRgb;
        }
        Component name = stack.getHoverName();
        if (name != null) {
            TextColor nameColor = name.getStyle().getColor();
            if (nameColor != null) {
                int rgb = nameColor.getValue() & 0xFFFFFF;
                if (rgb != 0xFFFFFF) {
                    return rgb;
                }
            }
        }
        return DEFAULT_COMMON_RGB;
    }

    static int borderStartForRgb(int rgb) {
        return 0xE8000000 | (rgb & 0xFFFFFF);
    }

    static int borderEndForRgb(int rgb) {
        int r = ((rgb >> 16) & 0xFF) * 48 / 100;
        int g = ((rgb >> 8) & 0xFF) * 48 / 100;
        int b = (rgb & 0xFF) * 48 / 100;
        return 0x88000000 | (r << 16) | (g << 8) | b;
    }
}
