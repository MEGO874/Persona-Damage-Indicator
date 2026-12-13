package dev.persona.render;

import java.util.SplittableRandom;
import dev.persona.animation.Motion;

/** All sprite measurements use the same local space, with 100 units per digit height. */
public final class Card {
    public enum Kind { HIT, CRITICAL, HEAL }
    public record Glyph(int index, float x, float tilt, float zoom, float dy) {}
    public final Kind kind;
    public final Glyph[] glyphs;
    public final float tilt;
    public final int variant;
    public final int width;

    public static String format(float delta) {
        float magnitude = Math.abs(delta);
        if (magnitude >= 1000000) return "999999+";
        int tenths = Math.max(1, Math.round(magnitude*10));
        return (delta > 0 ? "+" : "") + tenths/10 + (tenths%10 == 0 ? "" : "." + tenths%10);
    }

    private static int advance(char c) {
        return c == '.' ? 37 : c == '+' ? 72 : c == '1' ? 74 : 81;
    }

    public Card(float delta, float threshold, SplittableRandom rng) {
        kind = delta > 0 ? Kind.HEAL : -delta >= threshold ? Kind.CRITICAL : Kind.HIT;
        String text = format(delta);
        glyphs = new Glyph[text.length()];
        tilt = rng.nextFloat(-0.13f, 0.04f);
        variant = rng.nextInt(2);
        int length = 0;
        for (int i=0; i<text.length(); i++) length += advance(text.charAt(i));
        width = Math.max(300, length + 175);
        float cursor = -length/2f;
        for (int i=0; i<glyphs.length; i++) {
            char c = text.charAt(i);
            int index = c == '.' ? 10 : c == '+' ? 11 : c-'0';
            float angle = (float) Math.toRadians(rng.nextDouble(-8,8));
            glyphs[i] = new Glyph(index, cursor+advance(c)/2f, angle,
                    rng.nextFloat(0.94f,1.07f), rng.nextFloat(-5f,5f));
            cursor += advance(c);
        }
    }

    public float emphasis() { return kind == Kind.CRITICAL ? 1.23f : 1; }

    public interface Canvas {
        void sprite(int u, int v, int w, int h, float x, float y, float sx, float sy, float tilt);
    }

    public void draw(Canvas canvas, float age) {
        int row = kind.ordinal();
        float flare = 1 + 0.18f*(1-Motion.travel(age));
        canvas.sprite(variant*384,384+192*row,384,192,0,0,width/384f*flare,1,tilt);
        for (int i=0; i<glyphs.length; i++) {
            var glyph = glyphs[i];
            float bounce = (float) Math.sin(age*0.93f - i*0.9f) * Math.max(0, 1-age/10);
            float scale = glyph.zoom + bounce * 0.06f;
            canvas.sprite(glyph.index*128,128*row,128,128,glyph.x,glyph.dy-7*bounce,scale,scale,glyph.tilt);
        }
        if (kind != Kind.HIT)
            canvas.sprite(768,384+192*row,384,96,10,-84,0.93f,0.93f,-0.083f);
    }
}
