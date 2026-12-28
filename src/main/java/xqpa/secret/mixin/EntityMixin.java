package xqpa.secret.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xqpa.secret.Freecam;

/** Sends mouse movement to the camera instead of the player. */
@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void xqpa$turn(double yaw, double pitch, CallbackInfo ci) {
		if (Freecam.camera != null && (Object) this == Minecraft.getInstance().player) {
			Freecam.camera.turn(yaw, pitch);
			ci.cancel();
		}
	}
}
