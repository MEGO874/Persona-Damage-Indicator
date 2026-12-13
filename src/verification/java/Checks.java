import dev.persona.animation.Motion;
import dev.persona.render.Card;
import dev.persona.render.Placement;
import dev.persona.tracker.HealthHistory;
import java.util.*;

public final class Checks {
    private static void expect(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }
    public static void main(String[] args) {
        var hp = new HealthHistory();
        UUID mob = UUID.randomUUID(), next = UUID.randomUUID();
        expect(hp.observe(4,mob,15) == 0, "initial metadata");
        hp.finishTick();
        expect(hp.observe(4,mob,9) == -6, "hit");
        expect(hp.observe(4,mob,9) == 0, "duplicate");
        expect(hp.observe(4,mob,9.5f) == .5f, "regeneration");
        expect(hp.observe(4,mob,0) == -9.5f, "death");
        expect(hp.observe(4,mob,20) == 0, "respawn");
        expect(hp.observe(4,next,6) == 0, "recycled entity id");
        hp.finishTick();
        hp.finishTick();
        expect(hp.observe(4,next,2) == 0, "re-entry");
        hp.clear();
        expect(hp.observe(4,next,17) == 0, "new world");
        expect(Card.format(-6.9999f).equals("7") && Card.format(1.53f).equals("+1.5"), "format");
        expect(Motion.pop(3.5f) == 1.3f && Motion.pop(10) == 1, "overshoot");
        expect(Motion.alpha(20) == 1 && Motion.alpha(24) < 0.5 && Motion.alpha(26) == 0, "fade");
        expect(Motion.size(0) < .09 && Motion.size(20) > .05, "distance");
        var rng = new SplittableRandom(123);
        for (int i=0; i<500; i++) {
            var card = new Card(-8,8,rng);
            expect(card.kind == Card.Kind.CRITICAL, "threshold");
            for (var glyph : card.glyphs)
                expect(Math.abs(glyph.tilt()) <= Math.toRadians(8), "angle");
        }
        expect(new Card(8,8,rng).kind == Card.Kind.HEAL, "large heal");
        expect(new Card(-7,8,rng).kind == Card.Kind.HIT, "normal");
        var layout = new Placement(100);
        Set<String> slots = new HashSet<>();
        for (int i=0; i<100; i++) {
            layout.place(400,250,60,42,1,800,500);
            if (i<9) expect(slots.add(layout.x + "/" + layout.y), "stacking " + i);
        }
        layout.reset();
        layout.place(400,250,60,42,1,800,500);
        expect(layout.x == 400 && layout.y == 250, "reset");
        System.out.println("PASS: health, formatting, colors, animation, projection size and layout");
    }
}
