package com.tuusuario.obsislot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Blocks;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class ObsidianSlotMod implements ClientModInitializer {
    private static boolean enabled = false;
    private static KeyBinding toggleKey;
    private static final float LOW_HEALTH = 6.0f; // 3 corazones. Pon 0 para quitar el auto-apagado

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.obsislot.toggle", InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_R, KeyBinding.Category.MISC));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                client.player.sendMessage(
                    Text.literal("Obsidiana/Cristal: " + (enabled ? "ON" : "OFF")), true);
            }

            if (enabled && client.player.getHealth() <= LOW_HEALTH) {
                enabled = false;
                client.player.sendMessage(Text.literal("Poca vida: OFF"), true);
                return;
            }

            if (!enabled || client.currentScreen != null
                    || !client.options.useKey.isPressed()) return;

            HitResult hit = client.crosshairTarget;
            if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
                var state = client.world.getBlockState(bhr.getBlockPos());
                boolean base = state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.BEDROCK);
                client.player.getInventory().setSelectedSlot(base ? 7 : 8);
            }
        });
    }
}
