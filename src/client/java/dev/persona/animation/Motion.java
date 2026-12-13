package dev.persona.animation;

public final class Motion {
    public static final int LIFE = 26;

    private static float smooth(float x) {
        x = Math.clamp(x, 0f, 1f);
        return x*x*(3-2*x);
    }

    public static float alpha(float age) {
        return smooth((LIFE - age) / (LIFE * 0.2f));
    }

    public static float pop(float age) {
        if (age <= 3.5f) return 0.30f + smooth(age/3.5f);
        if (age < 7) return 1.30f - 0.34f*smooth((age-3.5f)/3.5f);
        if (age < 10) return 0.96f + 0.04f*smooth((age-7)/3);
        return 0.5f + 0.5f*alpha(age);
    }

    public static float travel(float age) {
        return (float) (1 - Math.exp(-age * 0.15));
    }

    public static float height(float age) {
        return travel(age) * 0.84f + 0.014f * age;
    }

    public static float size(double distance) {
        return (float) (0.044 + 0.037 / (1 + distance * 0.09));
    }
}
