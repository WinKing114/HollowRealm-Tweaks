package io.github.winking114.hollowrealm.tweaks;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class HRTweaksMixinPluginTest {
    private static final String PKG = "io.github.winking114.hollowrealm.tweaks.mixin.";

    @AfterEach
    void tearDown() {
        HRTweaksMixinPlugin.resetVersionCacheForTests();
    }

    private static byte[] loadClassBytesFromMods(String classPath) throws IOException {
        Path modsDir = Path.of(System.getProperty("hrtweaks.mods", "../deps/mods"));
        assertTrue(Files.isDirectory(modsDir), "Missing mods directory for fingerprint check: " + modsDir);
        String[] candidateJars = {
                "fallen_gems_affixes-1.20.1-2.1.5.jar",
                "[Iron的法术与魔法书] irons_spellbooks-1.20.1-3.16.4.jar"
        };
        for (String jarName : candidateJars) {
            Path jarPath = modsDir.resolve(jarName);
            if (!Files.isRegularFile(jarPath)) {
                continue;
            }
            try (ZipFile zip = new ZipFile(jarPath.toFile())) {
                ZipEntry entry = zip.getEntry(classPath);
                if (entry != null) {
                    try (InputStream in = zip.getInputStream(entry)) {
                        return in.readAllBytes();
                    }
                }
            }
        }
        return null;
    }

    @Test
    void appliesAllThreeMixinsWhenAuditedVersionsAndBytecodeMatch() throws Exception {
        HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                "apotheosis", "7.4.8",
                "ancientreforging", "1.3",
                "fallen_gems_affixes", "1.20.1-2.1.4",
                "irons_spellbooks", "1.20.1-3.16.4",
                "forbidden_tiers", "1.0.0"
        ));
        HRTweaksMixinPlugin.setResourceLookupForTests(HRTweaksMixinPluginTest::loadClassBytesFromMods);

        HRTweaksMixinPlugin plugin = new HRTweaksMixinPlugin();
        assertTrue(plugin.shouldApplyMixin("net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingTableTile", PKG + "FabledReforgingTableTileMixin"));
        assertTrue(plugin.shouldApplyMixin("net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingMenu", PKG + "FabledReforgingMenuMixin"));
        assertTrue(plugin.shouldApplyMixin("net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingMenu$FabledResultSlot", PKG + "FabledResultSlotMixin"));
        assertTrue(plugin.shouldApplyMixin("io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));
    }

    @Test
    void acceptsAlternateAuditedModStrings() {
        HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                "apotheosis", "7.4.8",
                "ancientreforging", "1.3",
                "fallen_gems_affixes", "1.20.1-2.1.5",
                "irons_spellbooks", "1.20.1-3.16.4",
                "forbidden_tiers", "1.0.1"
        ));
        HRTweaksMixinPlugin.setResourceLookupForTests(HRTweaksMixinPluginTest::loadClassBytesFromMods);

        HRTweaksMixinPlugin plugin = new HRTweaksMixinPlugin();
        assertTrue(plugin.shouldApplyMixin("net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingTableTile", PKG + "FabledReforgingTableTileMixin"));
        assertTrue(plugin.shouldApplyMixin("net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingMenu", PKG + "FabledReforgingMenuMixin"));
        assertTrue(plugin.shouldApplyMixin("net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingMenu$FabledResultSlot", PKG + "FabledResultSlotMixin"));
        assertTrue(plugin.shouldApplyMixin("io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));
    }

    @Test
    void failsClosedOnMissingModOrVersionMismatchOrBytecodeTamper() {
        HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                "apotheosis", "7.4.8",
                "fallen_gems_affixes", "1.20.1-2.1.4",
                "irons_spellbooks", "1.20.1-3.16.4",
                "forbidden_tiers", "2.0.0"
        ));
        HRTweaksMixinPlugin.setResourceLookupForTests(HRTweaksMixinPluginTest::loadClassBytesFromMods);

        HRTweaksMixinPlugin missingModPlugin = new HRTweaksMixinPlugin();
        assertFalse(missingModPlugin.shouldApplyMixin("x", PKG + "FabledReforgingTableTileMixin"));
        assertFalse(missingModPlugin.shouldApplyMixin("x", PKG + "FabledReforgingMenuMixin"));
        assertFalse(missingModPlugin.shouldApplyMixin("x", PKG + "FabledResultSlotMixin"));
        assertFalse(missingModPlugin.shouldApplyMixin("x", PKG + "RandomizeSpellFunctionMixin"));
        assertFalse(missingModPlugin.shouldApplyMixin("x", PKG + "UnknownMixin"));

        HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                "apotheosis", "7.4.8",
                "ancientreforging", "1.3",
                "fallen_gems_affixes", "1.20.1-2.1.4",
                "irons_spellbooks", "1.20.1-3.16.4",
                "forbidden_tiers", "1.0.0"
        ));
        HRTweaksMixinPlugin.setResourceLookupForTests(path -> {
            byte[] real = loadClassBytesFromMods(path);
            if (HRTweaksMixinPlugin.FABLED_RESULT_SLOT_CLASS.equals(path) && real != null) {
                byte[] copy = real.clone();
                copy[copy.length - 1] ^= 0x5A;
                return copy;
            }
            return real;
        });

        HRTweaksMixinPlugin tamperedSlotPlugin = new HRTweaksMixinPlugin();
        assertFalse(tamperedSlotPlugin.shouldApplyMixin("x", PKG + "FabledReforgingTableTileMixin"));
        assertFalse(tamperedSlotPlugin.shouldApplyMixin("x", PKG + "FabledReforgingMenuMixin"));
        assertFalse(tamperedSlotPlugin.shouldApplyMixin("x", PKG + "FabledResultSlotMixin"));
        assertTrue(tamperedSlotPlugin.shouldApplyMixin("x", PKG + "RandomizeSpellFunctionMixin"));
    }

    @Test
    void acceptsAuditedIss3165WithExactHashAndFailsClosedOnVersionOrHashDrift() throws Exception {
        assertEquals(
                "510c40788f7077a6505b65a86eb843232d601402e914ddd5ba5a90a6f8a9b5d2",
                HRTweaksMixinPlugin.RANDOMIZE_SPELL_SHA256_BY_VERSION.get("1.20.1-3.16.5"));

        // 1. Cross-version mismatch: declaring 3.16.5 while serving 3.16.4 bytecode must fail closed.
        HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                "irons_spellbooks", "1.20.1-3.16.5",
                "forbidden_tiers", "1.0.0"
        ));
        HRTweaksMixinPlugin.setResourceLookupForTests(HRTweaksMixinPluginTest::loadClassBytesFromMods);
        assertFalse(new HRTweaksMixinPlugin().shouldApplyMixin(
                "io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));

        // 2. Unaudited ISS version must fail closed even with real class bytes.
        HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                "irons_spellbooks", "1.20.1-3.16.6",
                "forbidden_tiers", "1.0.0"
        ));
        assertFalse(new HRTweaksMixinPlugin().shouldApplyMixin(
                "io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));

        // 3. When audited ISS 3.16.5 JAR is supplied via HR_REAL_ISS_3165, verify exact-byte positive & tampered negative.
        String iss3165Env = System.getenv("HR_REAL_ISS_3165");
        if (iss3165Env != null && !iss3165Env.isBlank() && Files.isRegularFile(Path.of(iss3165Env))) {
            byte[] real3165;
            try (ZipFile zip = new ZipFile(iss3165Env)) {
                ZipEntry entry = zip.getEntry(HRTweaksMixinPlugin.RANDOMIZE_SPELL_CLASS);
                assertNotNull(entry, "Missing RandomizeSpellFunction.class in HR_REAL_ISS_3165");
                try (InputStream in = zip.getInputStream(entry)) {
                    real3165 = in.readAllBytes();
                }
            }
            HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                    "irons_spellbooks", "1.20.1-3.16.5",
                    "forbidden_tiers", "1.0.0"
            ));
            HRTweaksMixinPlugin.setResourceLookupForTests(path ->
                    HRTweaksMixinPlugin.RANDOMIZE_SPELL_CLASS.equals(path) ? real3165 : loadClassBytesFromMods(path));
            assertTrue(new HRTweaksMixinPlugin().shouldApplyMixin(
                    "io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));

            // Declaring 3.16.4 with 3.16.5 bytes must fail closed.
            HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                    "irons_spellbooks", "1.20.1-3.16.4",
                    "forbidden_tiers", "1.0.0"
            ));
            assertFalse(new HRTweaksMixinPlugin().shouldApplyMixin(
                    "io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));

            // Flipping 1 byte of 3.16.5 bytecode must fail closed.
            byte[] tampered3165 = real3165.clone();
            tampered3165[tampered3165.length - 1] ^= 0x5A;
            HRTweaksMixinPlugin.setInstalledVersionsForTests(Map.of(
                    "irons_spellbooks", "1.20.1-3.16.5",
                    "forbidden_tiers", "1.0.0"
            ));
            HRTweaksMixinPlugin.setResourceLookupForTests(path ->
                    HRTweaksMixinPlugin.RANDOMIZE_SPELL_CLASS.equals(path) ? tampered3165 : loadClassBytesFromMods(path));
            assertFalse(new HRTweaksMixinPlugin().shouldApplyMixin(
                    "io.redspace.ironsspellbooks.loot.RandomizeSpellFunction", PKG + "RandomizeSpellFunctionMixin"));
        }
    }
}
