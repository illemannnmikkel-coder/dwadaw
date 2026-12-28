package xqpa.secret.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xqpa.secret.Freecam;

/** Blocks attacking and using items while in freecam. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void xqpa$attack(CallbackInfoReturnable<Boolean> cir) {
		if (Freecam.camera != null) cir.setReturnValue(false);
	}

	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void xqpa$hold(boolean down, CallbackInfo ci) {
		if (Freecam.camera != null) ci.cancel();
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void xqpa$use(CallbackInfo ci) {
		if (Freecam.camera != null) ci.cancel();
	}
}
