package de.moonwalk;

import java.lang.reflect.Field;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

/** Beinbewegung des Moonwalks und Armpose fuer den Hut. */
public final class MoonwalkPose {
	private static final float TWO_PI = (float) (Math.PI * 2.0);

	private static final Field LEFT_PANTS = find("leftPants");
	private static final Field RIGHT_PANTS = find("rightPants");
	private static final Field LEFT_SLEEVE = find("leftSleeve");
	private static final Field RIGHT_SLEEVE = find("rightSleeve");

	private MoonwalkPose() {
	}

	public static void apply(PlayerModel model, AvatarRenderState state, MoonwalkStateAccess access) {
		boolean active = access.moonwalk$isActive();
		float progress = access.moonwalk$getProgress();
		if (!active && progress <= 0f) {
			return;
		}

		if (active) {
			// 0 = Spieler steht, 1 = Spieler laeuft: dazwischen weich uebergehen
			float speed = Mth.clamp(state.walkAnimationSpeed * 2.0f, 0f, 1f);
			float phase = state.walkAnimationPos * 0.75f;
			float right = legAngle(phase);
			float left = legAngle(phase + (float) Math.PI);

			model.rightLeg.xRot = Mth.lerp(speed, model.rightLeg.xRot, right);
			model.leftLeg.xRot = Mth.lerp(speed, model.leftLeg.xRot, left);
			model.rightLeg.yRot = 0f;
			model.leftLeg.yRot = 0f;
			model.rightLeg.zRot = 0f;
			model.leftLeg.zRot = 0f;

			// linker Arm schwingt locker gegengleich zum rechten Bein mit
			model.leftArm.xRot = Mth.lerp(speed, model.leftArm.xRot, -right * 0.7f);
		}

		if (progress > 0f) {
			// Rechter Arm: erst etwas nach vorne (mit Hut), dann hoch zum Kopf, dann Hand am Hutrand
			float blend = Mth.clamp(progress / 0.15f, 0f, 1f);
			float pre = Mth.clamp(progress / 0.30f, 0f, 1f);
			float raise = smooth(Mth.clamp((progress - 0.30f) / 0.45f, 0f, 1f));

			float x = Mth.lerp(raise, -0.45f * pre, -2.6f);
			float y = Mth.lerp(raise, 0f, -0.45f);
			float z = Mth.lerp(raise, 0f, 0.10f);

			model.rightArm.xRot = Mth.lerp(blend, model.rightArm.xRot, x);
			model.rightArm.yRot = Mth.lerp(blend, model.rightArm.yRot, y);
			model.rightArm.zRot = Mth.lerp(blend, model.rightArm.zRot, z);
		}

		// Jacken-/Hosen-Overlays mitziehen, falls sie eigene Teile sind
		copy(LEFT_PANTS, model.leftLeg, "left_pants", model);
		copy(RIGHT_PANTS, model.rightLeg, "right_pants", model);
		copy(LEFT_SLEEVE, model.leftArm, "left_sleeve", model);
		copy(RIGHT_SLEEVE, model.rightArm, "right_sleeve", model);
	}

	/**
	 * Winkel eines Beins ueber einen Zyklus (Phase in Bogenmass).
	 * Erste Haelfte: Fuss steht flach und gleitet nach hinten.
	 * Zweite Haelfte: Ferse hebt sich, Bein holt wieder nach vorne aus.
	 */
	private static float legAngle(float phase) {
		float w = phase / TWO_PI;
		w -= Mth.floor(w);
		if (w < 0.5f) {
			float t = w / 0.5f;
			return -0.30f + 0.40f * t;
		}
		float t = (w - 0.5f) / 0.5f;
		return 0.10f - 0.40f * t + 0.55f * Mth.sin((float) Math.PI * t);
	}

	private static float smooth(float t) {
		return t * t * (3f - 2f * t);
	}

	private static Field find(String name) {
		try {
			Field f = PlayerModel.class.getDeclaredField(name);
			f.setAccessible(true);
			return f;
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static void copy(Field field, ModelPart source, String childName, PlayerModel model) {
		if (field == null || source.hasChild(childName)) {
			return; // gibt es nicht, oder haengt ohnehin schon am Bein/Arm dran
		}
		try {
			ModelPart target = (ModelPart) field.get(model);
			if (target != null) {
				target.copyFrom(source);
			}
		} catch (Throwable ignored) {
		}
	}
}
