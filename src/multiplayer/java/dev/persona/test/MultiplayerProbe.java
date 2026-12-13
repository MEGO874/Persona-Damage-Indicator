package dev.persona.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.LivingEntity;
import java.util.HashMap;
import java.util.Map;

/** Isolated observer for the localhost regression test. Uses normal health sync only. */
public final class MultiplayerProbe implements ClientModInitializer {
    private final Map<Integer, Float> health = new HashMap<>();
    private int tick, stage, capture;

    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::observe);
    }

    private void observe(Minecraft mc) {
        if (++tick > 6000) { mc.stop(); return; }
        if (mc.player == null || mc.level == null || mc.hasSingleplayerServer()) return;
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity target)) continue;
            float hp = target.getHealth();
            Float previous = health.put(e.getId(), hp);
            if (previous == null || previous == hp) continue;
            System.out.printf("PROBE %d %s HP %s -> %s (%s)%n", tick,
                    e.getName().getString(), previous, hp, mc.options.getCameraType());
            if (e == mc.player) {
                stage++;
                capture = tick + 12;
            }
        }
        if (stage == 0) return;
        if (tick == capture) {
            String file = "mp-" + stage + ".png";
            Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), 1,
                    msg -> System.out.println("PROBE saved " + file));
        }
        if (tick == capture + 16 && stage == 4) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            System.out.println("PROBE third person");
        }
        if (tick == capture + 25 && stage == 6) mc.stop();
    }
}
