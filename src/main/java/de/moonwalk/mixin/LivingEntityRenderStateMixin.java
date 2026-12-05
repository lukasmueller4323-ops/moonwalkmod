package de.moonwalk.mixin;

import de.moonwalk.MoonwalkStateAccess;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements MoonwalkStateAccess {
	@Unique
	private float moonwalk$progress;
	@Unique
	private boolean moonwalk$active;

	@Override
	public float moonwalk$getProgress() {
		return this.moonwalk$progress;
	}

	@Override
	public void moonwalk$setProgress(float value) {
		this.moonwalk$progress = value;
	}

	@Override
	public boolean moonwalk$isActive() {
		return this.moonwalk$active;
	}

	@Override
	public void moonwalk$setActive(boolean value) {
		this.moonwalk$active = value;
	}
}
