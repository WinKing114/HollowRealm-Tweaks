package io.github.winking114.hollowrealm.tweaks;

import java.util.zip.ZipFile;
import org.junit.jupiter.api.Assumptions;

final class LocalBottleInput {
    static byte[] read(String variable) throws Exception {
        var path = System.getenv(variable);
        Assumptions.assumeTrue(path != null, "Set " + variable + " to the audited local JAR");
        try (var jar = new ZipFile(path);
             var stream = jar.getInputStream(jar.getEntry(BottleRecipePatch.RESOURCE_PATH))) {
            return stream.readAllBytes();
        }
    }
}
