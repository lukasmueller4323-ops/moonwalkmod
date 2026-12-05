package de.moonwalk.mixin;

import de.moonwalk.MoonwalkPose;
import de.moonwalk.MoonwalkStateAccess;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ueberschreibt am Ende der normalen Animation die Beine (Moonwalk) und den rechten Arm (Hut). */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(
			method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
			at = @At("TAIL"),
			require = 0)
	private void moonwalk$pose(AvatarRenderState state, CallbackInfo ci) {
		MoonwalkPose.apply((PlayerModel) (Object) this, state, (MoonwalkStateAccess) state);
	}
}
