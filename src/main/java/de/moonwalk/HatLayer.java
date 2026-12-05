package de.moonwalk;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Zeichnet den weissen Hut: erst in der rechten Hand, dann (wenn die Hand oben ist)
 * auf dem Kopf. Die Hand bleibt dabei per Armpose am Hutrand (siehe MoonwalkPose).
 */
public class HatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Ab diesem Fortschritt sitzt der Hut auf dem Kopf. */
	private static final float ON_HEAD = 0.75f;

	public HatLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
			AvatarRenderState state, float yRot, float xRot) {
		float progress = ((MoonwalkStateAccess) state).moonwalk$getProgress();
		if (progress <= 0f) {
			return;
		}
		ItemStackRenderState hat = MoonwalkClient.HAT_RENDER;
		if (hat.isEmpty()) {
			return;
		}

		PlayerModel model = this.getParentModel();
		poseStack.pushPose();

		if (progress < ON_HEAD) {
			// Hut in der rechten Hand: an den Arm haengen, Arm-Neigung ausgleichen,
			// damit der Hut aufrecht bleibt
			model.rightArm.translateAndRotate(poseStack);
			poseStack.translate(-0.0625f, 0.65f, 0f);
			poseStack.mulPose(Axis.XP.rotation(-model.rightArm.xRot));
			poseStack.mulPose(Axis.YP.rotationDegrees(180f));
			poseStack.scale(0.45f, -0.45f, -0.45f);
			// Krempe in die Handmitte schieben
			poseStack.translate(0f, -6.4f / 16f, 0f);
		} else {
			// Hut auf dem Kopf (gleiche Anordnung wie bei Koepfen/Helmen im Spiel)
			model.head.translateAndRotate(poseStack);
			poseStack.translate(0f, -0.25f, 0f);
			poseStack.mulPose(Axis.YP.rotationDegrees(180f));
			poseStack.scale(0.625f, -0.625f, -0.625f);
		}

		hat.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}
}
