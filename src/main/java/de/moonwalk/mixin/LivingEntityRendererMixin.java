package de.moonwalk.mixin;

import de.moonwalk.MoonwalkClient;
import de.moonwalk.MoonwalkStateAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kopiert die Moonwalk-Werte beim Auslesen des eigenen Spielers in den Render-State. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			at = @At("TAIL"),
			require = 0)
	private void moonwalk$extract(LivingEntity entity, LivingEntityRenderState state, float partialTick,
			CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (entity != mc.player) {
			return;
		}
		float progress = Mth.lerp(partialTick, MoonwalkClient.hatProgressPrev, MoonwalkClient.hatProgress);
		MoonwalkStateAccess access = (MoonwalkStateAccess) state;
		access.moonwalk$setProgress(progress);
		access.moonwalk$setActive(MoonwalkClient.moonwalking);
		if (progress > 0f) {
			MoonwalkClient.updateHatRenderState(mc);
		}
	}
}
