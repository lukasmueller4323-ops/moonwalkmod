package de.moonwalk.mixin;

import de.moonwalk.MoonwalkClient;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Free Look: Mausbewegung dreht die Kamera statt den Spieler. Der Spieler laeuft einfach weiter. */
@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true, require = 0)
	private void moonwalk$turn(double yRot, double xRot, CallbackInfo ci) {
		if (MoonwalkClient.isFreeLookActive() && (Object) this == Minecraft.getInstance().player) {
			MoonwalkClient.freeYaw += (float) yRot * 0.15f;
			MoonwalkClient.freePitch = Mth.clamp(MoonwalkClient.freePitch + (float) xRot * 0.15f, -90f, 90f);
			ci.cancel();
		}
	}
}
