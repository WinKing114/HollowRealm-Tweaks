package io.github.winking114.hollowrealm.tweaks.mixin;

import io.github.winking114.hollowrealm.tweaks.starter.StarterGuideBookBlocker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.inolia_zaicek.spell_reaction.event.GuideBookEvent", remap = false)
public abstract class SpellReactionStarterGrantMixin {
    @Redirect(method = "onPlayerLoggedIn(Lnet/minecraftforge/event/entity/player/PlayerEvent$PlayerLoggedInEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"), require = 1, allow = 1)
    private static void hr$filterStarterGrant(Player player, ItemStack stack) {
        if (!StarterGuideBookBlocker.suppress(player, stack, true)) ItemHandlerHelper.giveItemToPlayer(player, stack);
    }
}
