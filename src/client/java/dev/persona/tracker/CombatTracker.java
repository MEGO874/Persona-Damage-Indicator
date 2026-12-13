package dev.persona.tracker;

import dev.persona.animation.Flight;
import dev.persona.animation.Motion;
import dev.persona.config.Settings;
import java.util.ArrayDeque;
import java.util.SplittableRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class CombatTracker {
    public static final int LIMIT = 100;
    private final HealthHistory history = new HealthHistory();
    private final ArrayDeque<Flight> active = new ArrayDeque<>(LIMIT);
    private final SplittableRandom rng = new SplittableRandom();
    private ClientLevel world;
    private Player local;
    private int serial;

    public Iterable<Flight> flights() { return active; }

    public void tick(Minecraft mc, Settings settings) {
        if (world != mc.level || local != mc.player) {
            world = mc.level;
            local = mc.player;
            active.clear();
            history.clear();
        }
        if (world == null || local == null || mc.isPaused()) return;
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        active.removeIf(f -> (f.self && firstPerson) || ++f.age >= Motion.LIFE);
        for (var entity : world.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity target) || target.isRemoved() || target.isSpectator()) continue;
            boolean self = target == local;
            if (!(self ? settings.showSelf() : target instanceof Player ? settings.showPlayers() : settings.showMobs())) continue;
            if (!self && (target.distanceToSqr(local) > settings.range()*settings.range() || target.isInvisibleTo(local))) continue;
            float delta = history.observe(target.getId(), target.getUUID(), target.getHealth());
            // Keep sampling local HP so switching back to third person cannot replay hidden events.
            if (self && firstPerson) continue;
            if (delta == 0 || (delta > 0 && !settings.showHealing())) continue;
            if (active.size() >= LIMIT) active.removeFirst();
            active.addLast(new Flight(target, self, delta, settings.criticalHp(), serial++, rng));
        }
        history.finishTick();
    }
}
