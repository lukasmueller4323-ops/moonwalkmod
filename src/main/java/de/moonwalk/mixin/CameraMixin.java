package de.moonwalk.mixin;

import de.moonwalk.MoonwalkClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Free Look: Waehrend des Moonwalks nutzt die Kamera die frei gedrehten Winkel. */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private float moonwalk$yaw2(float yRot) {
		MoonwalkClient.cameraHookSeen = true;
		return MoonwalkClient.moonwalking ? MoonwalkClient.freeYaw : yRot;
	}

	@ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
	private float moonwalk$pitch2(float xRot) {
		return MoonwalkClient.moonwalking ? MoonwalkClient.freePitch : xRot;
	}

	@ModifyVariable(method = "setRotation(FFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private float moonwalk$yaw3(float yRot) {
		MoonwalkClient.cameraHookSeen = true;
		return MoonwalkClient.moonwalking ? MoonwalkClient.freeYaw : yRot;
	}

	@ModifyVariable(method = "setRotation(FFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
	private float moonwalk$pitch3(float xRot) {
		return MoonwalkClient.moonwalking ? MoonwalkClient.freePitch : xRot;
	}
}
