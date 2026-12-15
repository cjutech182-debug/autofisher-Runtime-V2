package dev.autofisher.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.autofisher.client.mixin.FishingHookAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Client-side auto fisher.
 *
 * Usage: hold a fishing rod, press O to turn it on, cast once. From then on it reels in
 * when the fish bites and recasts. It only recasts lines it reeled in itself, so it never
 * fights your manual fishing and never spams casts if the bobber lands somewhere useless.
 *
 * Cost: one tick callback that returns immediately while the mod is off.
 */
public final class AutoFisherClient implements ClientModInitializer {
	// Human-ish reaction times, in ticks (20 ticks = 1 second). Tweak to taste.
	private static final int REEL_DELAY_MIN = 2;
	private static final int REEL_DELAY_MAX = 5;
	private static final int RECAST_DELAY_MIN = 12;
	private static final int RECAST_DELAY_MAX = 20;

	private static final int NONE = -1;

	private KeyMapping toggleKey;
	private boolean enabled;
	private int reelDelay = NONE;   // ticks until we reel in after a bite
	private int recastDelay = NONE; // ticks until we cast again after reeling in

	@Override
	public void onInitializeClient() {
		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.autofisher.toggle",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_O,
				KeyMapping.Category.MISC
		));
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private void tick(Minecraft mc) {
		while (toggleKey.consumeClick()) {
			enabled = !enabled;
			reset();
			if (mc.player != null) {
				mc.gui.setOverlayMessage(Component.translatable(enabled ? "autofisher.on" : "autofisher.off"), false);
			}
		}

		if (!enabled) return; // zero work while off

		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.gameMode == null) {
			reset(); // left the world
			return;
		}
		if (mc.gui.screen() != null) return; // pause while any menu is open

		InteractionHand hand = rodHand(player);
		if (hand == null) {
			reset(); // not holding a rod
			return;
		}

		FishingHook hook = player.fishing;

		if (hook != null) {
			// We just reeled in; the old bobber may linger a tick or two, still flagged as biting.
			if (recastDelay != NONE) return;

			if (reelDelay == NONE) {
				if (!((FishingHookAccessor) hook).autofisher$isBiting()) return;
				reelDelay = rand(REEL_DELAY_MIN, REEL_DELAY_MAX);
			}
			if (reelDelay-- > 0) return;

			use(mc, player, hand); // reels in
			reelDelay = NONE;
			recastDelay = rand(RECAST_DELAY_MIN, RECAST_DELAY_MAX);
			return;
		}

		// No bobber out.
		reelDelay = NONE;
		if (recastDelay != NONE && --recastDelay <= 0) {
			recastDelay = NONE;
			use(mc, player, hand); // casts
		}
	}

	private void reset() {
		reelDelay = NONE;
		recastDelay = NONE;
	}

	private static InteractionHand rodHand(LocalPlayer player) {
		if (player.getMainHandItem().getItem() == Items.FISHING_ROD) return InteractionHand.MAIN_HAND;
		if (player.getOffhandItem().getItem() == Items.FISHING_ROD) return InteractionHand.OFF_HAND;
		return null;
	}

	/** Same path as a normal right-click: sends the vanilla use-item packet. */
	private static void use(Minecraft mc, LocalPlayer player, InteractionHand hand) {
		InteractionResult result = mc.gameMode.useItem(player, hand);
		if (result.consumesAction()) {
			player.swing(hand, SwingAnimation.DEFAULT, false);
		}
	}

	private static int rand(int min, int max) {
		return ThreadLocalRandom.current().nextInt(min, max + 1);
	}
}
