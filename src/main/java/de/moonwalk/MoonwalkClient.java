package de.moonwalk;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MoonwalkClient implements ClientModInitializer {
	public static final String MOD_ID = "moonwalk";

	/** GLFW_KEY_KP_ADD = Plus-Taste auf dem Nummernblock. */
	private static final int DEFAULT_TOGGLE_KEY = 334;

	// ---- Zustand ----
	/** Mod per Hotkey eingeschaltet? */
	public static boolean enabled = false;
	/** Gerade im Moonwalk (Mod aktiv + S gehalten)? */
	public static boolean moonwalking = false;

	/** Hut-Fortschritt (0..1) und Wert vom letzten Tick zum Interpolieren. */
	public static float hatProgress = 0f;
	public static float hatProgressPrev = 0f;

	// ---- Free Look ----
	public static float freeYaw = 0f;
	public static float freePitch = 0f;
	/** Wird vom Kamera-Mixin gesetzt. Nur wenn der Hook greift, wird die Maus umgeleitet. */
	public static boolean cameraHookSeen = false;
	private static CameraType previousCamera = null;

	// ---- Musik ----
	private static final SoundEvent SONG_EVENT =
			SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "billie_jean"));
	private static SoundInstance song = null;

	// ---- Hut ----
	public static final ItemStackRenderState HAT_RENDER = new ItemStackRenderState();
	private static ItemStack hatStack = null;

	private static KeyMapping toggleKey;

	public static boolean isFreeLookActive() {
		return moonwalking && cameraHookSeen;
	}

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.moonwalk.toggle",
				InputConstants.Type.KEYSYM,
				DEFAULT_TOGGLE_KEY,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(MoonwalkClient::tick);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register(
				(entityType, entityRenderer, registrationHelper, context) -> {
					if (entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
						@SuppressWarnings("unchecked")
						RenderLayerParent<AvatarRenderState, PlayerModel> parent =
								(RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) avatarRenderer;
						registrationHelper.register(new HatLayer(parent));
					}
				});
	}

	private static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;

		while (toggleKey.consumeClick()) {
			enabled = !enabled;
			if (player != null) {
				player.sendSystemMessage(Component.translatable(
						enabled ? "message.moonwalk.on" : "message.moonwalk.off"));
			}
		}

		boolean now = enabled
				&& player != null
				&& player.isAlive()
				&& mc.options.keyDown.isDown()
				&& !mc.options.keyUp.isDown()
				&& !player.isPassenger()
				&& !player.isInWater()
				&& !player.isFallFlying()
				&& !player.getAbilities().flying;

		if (now && !moonwalking) {
			startMoonwalk(mc, player);
		} else if (!now && moonwalking) {
			stopMoonwalk(mc);
		}
		moonwalking = now;

		// Hut-Fortschritt weich nach oben bzw. unten fahren
		hatProgressPrev = hatProgress;
		float target = now ? 1f : 0f;
		if (target > hatProgress) {
			hatProgress = Math.min(target, hatProgress + 0.06f);
		} else {
			hatProgress = Math.max(target, hatProgress - 0.08f);
		}
	}

	private static void startMoonwalk(Minecraft mc, LocalPlayer player) {
		// Free Look beginnt mit der aktuellen Blickrichtung, Kamera nach hinten setzen
		freeYaw = player.getYRot();
		freePitch = player.getXRot();
		previousCamera = mc.options.getCameraType();
		if (previousCamera != CameraType.THIRD_PERSON_BACK) {
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}

		stopSong(mc);
		song = SimpleSoundInstance.forUI(SONG_EVENT, 1.0F, 1.0F);
		mc.getSoundManager().play(song);
	}

	private static void stopMoonwalk(Minecraft mc) {
		if (previousCamera != null) {
			mc.options.setCameraType(previousCamera);
			previousCamera = null;
		}
		stopSong(mc);
	}

	private static void stopSong(Minecraft mc) {
		if (song != null) {
			mc.getSoundManager().stop(song);
			song = null;
		}
	}

	/** Aktualisiert das 3D-Modell des Huts (wird beim Auslesen des Spieler-Zustands aufgerufen). */
	public static void updateHatRenderState(Minecraft mc) {
		if (hatStack == null) {
			hatStack = new ItemStack(Items.STICK);
			hatStack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(MOD_ID, "fedora"));
		}
		mc.getItemModelResolver().updateForTopItem(
				HAT_RENDER, hatStack, ItemDisplayContext.HEAD, mc.level, null, 0);
	}
}
