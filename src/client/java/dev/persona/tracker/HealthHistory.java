package dev.persona.tracker;

import java.util.HashMap;
import java.util.UUID;

/** Keep no entity references. A gap in observation starts a new baseline. */
public final class HealthHistory {
    private static final class Sample {
        final UUID uuid;
        float hp;
        boolean seen;
        Sample(UUID uuid, float hp) { this.uuid = uuid; this.hp = hp; }
    }
    private final HashMap<Integer, Sample> samples = new HashMap<>();

    public float observe(int id, UUID uuid, float hp) {
        Sample sample = samples.get(id);
        if (sample == null || !sample.uuid.equals(uuid)) {
            sample = new Sample(uuid, hp);
            samples.put(id, sample);
        }
        sample.seen = true;
        float delta = hp - sample.hp;
        float previous = sample.hp;
        sample.hp = hp;
        return previous <= 0 || !Float.isFinite(delta) || Math.abs(delta) < 0.001f ? 0 : delta;
    }

    public void finishTick() {
        samples.values().removeIf(sample -> {
            boolean stale = !sample.seen;
            sample.seen = false;
            return stale;
        });
    }

    public void clear() { samples.clear(); }
}
