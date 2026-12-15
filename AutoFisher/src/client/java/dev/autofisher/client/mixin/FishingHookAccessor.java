package dev.autofisher.client.mixin;

import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Read-only access to the bobber's private "biting" flag. The server sets it when a
 * fish bites and it is synced to the client (DATA_BITING), so this is the same signal
 * the game itself uses. No injections, nothing runs unless we call it.
 */
@Mixin(FishingHook.class)
public interface FishingHookAccessor {
	@Accessor("biting")
	boolean autofisher$isBiting();
}
