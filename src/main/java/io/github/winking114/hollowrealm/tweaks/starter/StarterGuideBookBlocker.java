package io.github.winking114.hollowrealm.tweaks.starter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HexFormat;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.registries.ForgeRegistries;

/** Filters audited starter grants before insertion. Never searches or changes inventory. */
public final class StarterGuideBookBlocker {
    private static final String SPELL_BOOK = "spell_reaction:spell_reaction_guide";
    private static final ResourceLocation TOME = new ResourceLocation("hollowrealm", "starter_eccentric_tome");
    private static final ResourceLocation ADVANCEMENT = new ResourceLocation("hollowrealm", "advancements/starter_eccentric_tome.json");
    private static final ResourceLocation LOOT = new ResourceLocation("hollowrealm", "loot_tables/starter_eccentric_tome.json");
    private static final String ADVANCEMENT_SHA = "0c418c01bb15f65ba5704658ab95400d123ad8b776f714c23c154d8b5ec2085f";
    private static final String LOOT_SHA = "636ba7c3f4e4a0a68d50af32270a42b61ed746eb16af6ad0b259e2bedd989d5a";
    private static final Set<ServerPlayer> NEW = Collections.newSetFromMap(new WeakHashMap<>());

    private StarterGuideBookBlocker() {}

    /** Called only after vanilla attempted both the embedded and per-player data load. */
    public static void observeLoad(ServerPlayer player, CompoundTag loaded) {
        NEW.remove(player);
        if (loaded != null || player.getServer() == null) return;
        var server = player.getServer();
        var id = player.getUUID().toString();
        if (noPlayerFiles(server.getWorldPath(LevelResource.ROOT), id)) NEW.add(player);
    }

    public static void finishLogin(ServerPlayer player) {
        NEW.remove(player);
    }

    static boolean noPlayerFiles(Path root, String id) {
        return Files.notExists(root.resolve("playerdata").resolve(id + ".dat"))
                && Files.notExists(root.resolve("playerdata").resolve(id + ".dat_old"))
                && Files.notExists(root.resolve("stats").resolve(id + ".json"))
                && Files.notExists(root.resolve("advancements").resolve(id + ".json"));
    }

    public static boolean suppress(Player player, ItemStack stack, boolean spellReaction) {
        if (!(player instanceof ServerPlayer serverPlayer) || !NEW.contains(serverPlayer)
                || stack.isEmpty() || stack.getCount() != 1) return false;
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !expectedGrant(id.toString(), stack.getTag(), spellReaction)) return false;
        var server = serverPlayer.getServer();
        if (server == null || !ForgeRegistries.ITEMS.containsKey(new ResourceLocation("eccentrictome", "tome"))) return false;
        var advancement = server.getAdvancements().getAdvancement(TOME);
        return advancement != null && !serverPlayer.getAdvancements().getOrStartProgress(advancement).isDone()
                && matches(serverPlayer, ADVANCEMENT, ADVANCEMENT_SHA) && matches(serverPlayer, LOOT, LOOT_SHA);
    }

    static boolean expectedGrant(String item, CompoundTag tag, boolean spellReaction) {
        if (!spellReaction) return "ars_nouveau:worn_notebook".equals(item) && (tag == null || tag.isEmpty());
        return "patchouli:guide_book".equals(item) && tag != null && tag.size() == 1
                && SPELL_BOOK.equals(tag.getString("patchouli:book"));
    }

    private static boolean matches(ServerPlayer player, ResourceLocation id, String expected) {
        var resource = player.getServer().getResourceManager().getResource(id);
        if (resource.isEmpty()) return false;
        try (var stream = resource.get().open()) {
            var bytes = stream.readNBytes(32769);
            return bytes.length <= 32768 && expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
        } catch (IOException | NoSuchAlgorithmException e) {
            return false;
        }
    }
}
