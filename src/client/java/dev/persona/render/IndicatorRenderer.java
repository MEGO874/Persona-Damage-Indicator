package dev.persona.render;

import dev.persona.animation.Flight;
import dev.persona.animation.Motion;
import dev.persona.config.Settings;
import dev.persona.tracker.CombatTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class IndicatorRenderer {
    private final Placement layout = new Placement(CombatTracker.LIMIT);

    public void render(HudCanvas canvas, Minecraft mc, CombatTracker tracker, Settings settings, float partial) {
        if (mc.level == null || mc.player == null) return;
        var camera = canvas.camera(mc);
        Vec3 eye = camera.position();
        var left = camera.leftVector();
        Vec3 forward = new Vec3(camera.forwardVector());
        int w = canvas.width(), h = canvas.height();
        layout.reset();
        for (Flight f : tracker.flights()) {
            float age = f.age + partial;
            float alpha = Motion.alpha(age);
            if (alpha < 0.01f) continue;
            float t = Motion.travel(age);
            float x, y;
            double distance;
            if (f.self && !camera.isDetached() && camera.entity() == mc.player) {
                // The player's own hitbox surrounds the camera in first person.
                distance = 3;
                x = w*0.5f + h*(0.18f + f.lane*t*0.07f);
                y = h*(0.69f - t*0.13f);
            } else {
                var current = mc.level.getEntity(f.id);
                if (current instanceof LivingEntity target && f.uuid.equals(target.getUUID())) {
                    if (target.isInvisibleTo(mc.player)) continue;
                    if (target.isAlive()) f.anchor = Flight.point(target, partial);
                }
                Vec3 anchor = f.anchor;
                distance = anchor.distanceTo(eye);
                if (distance > settings.range() || distance < 0.12) continue;
                if (anchor.subtract(eye).dot(forward) <= 0.1) continue;
                double near = Math.min(1, distance/3);
                float spread = f.lane*(0.15f + t);
                double rise = Motion.height(age)*f.lift;
                Vec3 point = anchor.add(near*(f.driftX*t - spread*left.x()), near*rise,
                                        near*(f.driftZ*t - spread*left.z()));
                if (point.subtract(eye).dot(forward) <= 0.1) continue;
                if (!SightLine.clear(mc.level,eye,anchor,mc.player)) continue;
                // Keep the number on the visible body if its trajectory crosses a ceiling.
                if (!SightLine.clear(mc.level,eye,point,mc.player)) point = anchor;
                Vec3 projected = mc.gameRenderer.projectPointToScreen(point);
                if (!(Math.abs(projected.x) < 1.12 && Math.abs(projected.y) < 1.12)) continue;
                x = (float) ((1+projected.x)*w/2);
                y = (float) ((1-projected.y)*h/2);
                // Maintain separation at range, where world-space travel spans very few pixels.
                x += f.lane*t*h*0.046f;
                y -= t*h*0.03f;
            }
            float scale = h * Motion.size(distance) * settings.scale() * f.card.emphasis()/100;
            float boxW = (f.card.width-100)*scale;
            float boxH = (f.card.kind == Card.Kind.HIT ? 132 : 192)*scale;
            layout.place(x,y,boxW,boxH,Math.signum(f.lane),w,h);
            f.separate(age, layout.x-x, layout.y-y);
            canvas.draw(f.card,x+f.shiftX(),y+f.shiftY(),scale*Motion.pop(age),age,alpha);
        }
    }
}
