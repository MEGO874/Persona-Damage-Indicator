package dev.persona.animation;

import dev.persona.render.Card;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class Flight {
    public final Card card;
    public final int id;
    public final UUID uuid;
    public final boolean self;
    public final float driftX, driftZ, lane, lift;
    public Vec3 anchor;
    public int age;
    private float lastFrame = -1;
    private float shiftX, shiftY;

    public Flight(LivingEntity target, boolean self, float delta, float threshold, int serial, SplittableRandom rng) {
        id = target.getId();
        uuid = target.getUUID();
        this.self = self;
        card = new Card(delta, threshold, rng);
        anchor = point(target, 1);
        driftX = rng.nextFloat(-0.32f,0.32f);
        driftZ = rng.nextFloat(-0.32f,0.32f);
        lane = ((serial & 1) == 0 ? -1 : 1) * (0.42f + (serial%6)/2 * 0.26f);
        lift = rng.nextFloat(0.81f,1.12f);
    }

    public static Vec3 point(LivingEntity target, float partial) {
        return target.getPosition(partial).add(0, target.getBbHeight()*0.79, 0);
    }

    /** Ease only collision corrections. Camera movement must remain frame-synchronous. */
    public void separate(float time, float dx, float dy) {
        float weight = lastFrame < 0 ? 1 : (float) -Math.expm1(-1.6 * Math.max(0, time-lastFrame));
        shiftX += (dx-shiftX)*weight;
        shiftY += (dy-shiftY)*weight;
        lastFrame = time;
    }

    public float shiftX() { return shiftX; }
    public float shiftY() { return shiftY; }
}
