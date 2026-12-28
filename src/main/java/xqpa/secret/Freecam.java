package xqpa.secret;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class Freecam implements ClientModInitializer {
	private static final double SPEED = 0.6;        // blocks per tick
	private static final double SPRINT_SPEED = 1.8;

	public static RemotePlayer camera; // null when freecam is off

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("xqpa_secret", "main"));
		KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.xqpa_secret.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_F6, category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (toggle.consumeClick()) {
				if (camera == null) enable(mc); else disable(mc);
			}
			if (camera != null) tick(mc);
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> camera = null);
	}

	private static void enable(Minecraft mc) {
		if (mc.player == null || mc.level == null) return;
		if (!mc.player.onGround()) {
			mc.player.sendOverlayMessage(Component.literal("Stand on the ground first"));
			return;
		}
		camera = new RemotePlayer(mc.level, mc.player.getGameProfile());
		camera.snapTo(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
				mc.player.getYRot(), mc.player.getXRot());
		mc.player.input = new ClientInput(); // body stays still
		mc.setCameraEntity(camera);
		mc.player.sendOverlayMessage(Component.literal("Freecam ON"));
	}

	private static void disable(Minecraft mc) {
		camera = null;
		if (mc.player == null) return;
		mc.player.input = new KeyboardInput(mc.options);
		mc.setCameraEntity(mc.player);
		mc.player.sendOverlayMessage(Component.literal("Freecam OFF"));
	}

	private static void tick(Minecraft mc) {
		// Turn off on death, respawn, dimension change or damage
		if (mc.player == null || !mc.player.isAlive() || mc.level != camera.level()
				|| mc.player.hurtTime > 0) {
			disable(mc);
			return;
		}

		double forward = axis(mc.options.keyUp, mc.options.keyDown);
		double left = axis(mc.options.keyLeft, mc.options.keyRight);
		double up = axis(mc.options.keyJump, mc.options.keyShift);

		double yaw = Math.toRadians(camera.getYRot());
		Vec3 move = new Vec3(
				left * Math.cos(yaw) - forward * Math.sin(yaw),
				up,
				forward * Math.cos(yaw) + left * Math.sin(yaw));
		if (move.lengthSqr() > 0) {
			move = move.normalize().scale(mc.options.keySprint.isDown() ? SPRINT_SPEED : SPEED);
		}

		camera.setOldPosAndRot(); // smooth motion between ticks
		camera.setPos(camera.position().add(move));
	}

	private static double axis(KeyMapping positive, KeyMapping negative) {
		return (positive.isDown() ? 1 : 0) - (negative.isDown() ? 1 : 0);
	}
}
