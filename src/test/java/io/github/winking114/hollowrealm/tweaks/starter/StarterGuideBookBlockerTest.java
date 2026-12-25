package io.github.winking114.hollowrealm.tweaks.starter;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class StarterGuideBookBlockerTest {
    @Test void onlyExactGrantShapes() {
        assertTrue(StarterGuideBookBlocker.expectedGrant("ars_nouveau:worn_notebook", null, false));
        assertFalse(StarterGuideBookBlocker.expectedGrant("enigmaticlegacy:the_acknowledgment", null, false));
        assertFalse(StarterGuideBookBlocker.expectedGrant("eccentrictome:tome", null, false));
        var tag = new CompoundTag();
        tag.putString("patchouli:book", "spell_reaction:spell_reaction_guide");
        assertTrue(StarterGuideBookBlocker.expectedGrant("patchouli:guide_book", tag, true));
        assertFalse(StarterGuideBookBlocker.expectedGrant("patchouli:guide_book", tag, false));
        tag.putString("owner_data", "keep me");
        assertFalse(StarterGuideBookBlocker.expectedGrant("patchouli:guide_book", tag, true));
        assertFalse(StarterGuideBookBlocker.expectedGrant("ars_nouveau:worn_notebook", tag, false));
    }

    @Test void legacyAndCorruptSaveEvidenceIsNotFresh(@TempDir Path root) throws Exception {
        assertTrue(StarterGuideBookBlocker.noPlayerFiles(root, "profile"));
        for (String file : new String[]{"playerdata/profile.dat", "playerdata/profile.dat_old", "stats/profile.json", "advancements/profile.json"}) {
            Path path = root.resolve(file);
            Files.createDirectories(path.getParent());
            Files.write(path, new byte[0]);
            assertFalse(StarterGuideBookBlocker.noPlayerFiles(root, "profile"));
            Files.delete(path);
        }
    }
}
