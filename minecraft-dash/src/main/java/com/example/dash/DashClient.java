package com.example.dash;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class DashClient implements ClientModInitializer {
    private static KeyBinding dashKey;
    private static int cooldownTicks = 0;

    @Override
    public void onInitializeClient() {
        dashKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.minecraft_dash.dash",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.minecraft_dash.controls"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldownTicks > 0) cooldownTicks--;
            while (dashKey.wasPressed()) performDash(client);
        });
    }

    private static void performDash(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null || player.isSpectator() || cooldownTicks > 0) return;

        Vec3d look = player.getRotationVec(1.0F);
        Vec3d horizontal = new Vec3d(look.x, 0.0, look.z);
        if (horizontal.lengthSquared() < 0.0001) return;

        Vec3d dash = horizontal.normalize().multiply(1.8);
        Vec3d current = player.getVelocity();
        player.setVelocity(dash.x, current.y, dash.z);
        player.velocityModified = true;
        cooldownTicks = 40;
    }
}
