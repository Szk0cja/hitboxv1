package com.example.hitbox;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class HitboxMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Ustawienia hitboxow", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "Player Hitbox"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new ConfigScreen(null));
        });
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }

    private void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config cfg = Config.INSTANCE;
        if (!cfg.enabled || mc.world == null || mc.player == null || ctx.consumers() == null) return;

        float delta = ctx.tickCounter().getTickDelta(false);
        Entity target = mc.targetedEntity; // tylko w zasiegu uderzenia
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p.isSpectator() || p.isInvisibleTo(mc.player)) continue;
            if (p == mc.player && (!cfg.showOwn || mc.options.getPerspective().isFirstPerson())) continue;

            int c = p == target ? cfg.targetColor : cfg.normalColor;
            VertexRendering.drawBox(ctx.matrixStack(), lines, box(p, delta).offset(-cam.x, -cam.y, -cam.z),
                    (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f);
        }
    }

    // hitbox w plynnej (interpolowanej) pozycji
    private static Box box(PlayerEntity p, float delta) {
        return p.getBoundingBox().offset(p.getLerpedPos(delta).subtract(p.getPos()));
    }
}
