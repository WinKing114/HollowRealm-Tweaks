package io.github.winking114.hollowrealm.tweaks;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HollowRealmTweaksCacheBenchmarkTest {
    @BeforeAll static void version() { SharedConstants.tryDetectVersion(); }

    @Test void resolvesOnlyTheBottleAndCachesAcrossPackFinderCalls() throws Exception {
        var inputs = Map.of(
                "legendary_monsters", LocalBottleInput.read("HR_REAL_LEGENDARY"),
                "legendary_delicacies", LocalBottleInput.read("HR_REAL_DELICACIES"));
        var reads = new AtomicInteger();
        var resolver = new HollowRealmTweaks.OverrideResolver((modId, path) -> {
            assertEquals(BottleRecipePatch.RESOURCE_PATH, path);
            reads.incrementAndGet();
            return Optional.ofNullable(inputs.get(modId));
        });
        var first = resolver.resolve();
        assertEquals(1, first.size());
        for (int i = 0; i < 10; i++) assertSame(first, resolver.resolve());
        assertEquals(2, reads.get());
    }

    @Test void cachesAnEmptyResultWhenBothOptionalModsAreAbsent() {
        var reads = new AtomicInteger();
        var resolver = new HollowRealmTweaks.OverrideResolver((modId, path) -> {
            reads.incrementAndGet();
            return Optional.empty();
        });
        assertTrue(resolver.resolve().isEmpty());
        assertTrue(resolver.resolve().isEmpty());
        assertEquals(1, reads.get());
    }
}
