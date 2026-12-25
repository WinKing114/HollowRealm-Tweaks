package io.github.winking114.hollowrealm.tweaks;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(HollowRealmTweaks.MOD_ID)
public final class HollowRealmTweaks {
    public static final String MOD_ID = "hollowrealm_tweaks";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation BOTTLE = new ResourceLocation("legendary_monsters", "recipes/bottle_of_annihilation.json");
    private final OverrideResolver resolver = new OverrideResolver(HollowRealmTweaks::readModResource);

    public HollowRealmTweaks() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::addCompatibilityPack);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(MigrationAdvice::onCommonSetup);
    }

    private void addCompatibilityPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        Map<ResourceLocation, byte[]> overrides = resolver.resolve();
        if (overrides.isEmpty()) return;
        var pack = CompatPackResources.createPack(overrides);
        if (pack == null) throw new IllegalStateException("Built-in compatibility pack metadata could not be read");
        event.addRepositorySource(consumer -> consumer.accept(pack));
        LOGGER.info("[HollowRealm Tweaks] REGISTER {}: restored audited eight-bottle recipe", CompatPackResources.PACK_ID);
    }

    private static Optional<byte[]> readModResource(String modId, String path) {
        var target = ModList.get().getModFileById(modId);
        if (target == null) return Optional.empty();
        Path resource = target.getFile().findResource(path);
        if (resource == null || !Files.isRegularFile(resource)) return Optional.empty();
        try {
            return Optional.of(Files.readAllBytes(resource));
        } catch (IOException failure) {
            LOGGER.warn("[HollowRealm Tweaks] SKIP {} {}: cannot read target resource", modId, path, failure);
            return Optional.empty();
        }
    }

    @FunctionalInterface
    interface ResourceReader {
        Optional<byte[]> read(String modId, String path);
    }

    static final class OverrideResolver {
        private final ResourceReader reader;
        private Map<ResourceLocation, byte[]> cached;

        OverrideResolver(ResourceReader reader) {
            this.reader = reader;
        }

        synchronized Map<ResourceLocation, byte[]> resolve() {
            if (cached == null) cached = buildOverrides(reader);
            return cached;
        }
    }

    static Map<ResourceLocation, byte[]> buildOverrides(ResourceReader reader) {
        return reader.read("legendary_monsters", BottleRecipePatch.RESOURCE_PATH)
                .flatMap(author -> reader.read("legendary_delicacies", BottleRecipePatch.RESOURCE_PATH)
                        .flatMap(addon -> BottleRecipePatch.apply(author, addon)))
                .map(bytes -> Map.of(BOTTLE, bytes))
                .orElseGet(Map::of);
    }
}
