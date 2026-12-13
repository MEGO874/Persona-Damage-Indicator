package dev.persona.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.${gui};
import net.minecraft.resources.Identifier;

/** The few API names that differ between game versions are substituted by Gradle. */
public final class HudCanvas implements Card.Canvas {
    private static final Identifier INK = Identifier.fromNamespaceAndPath("persona_damage_indicator", "textures/ink.png");
    private final ${gui} graphics;
    private int tint;

    public static void register(Identifier id, IndicatorRenderer renderer,
                                dev.persona.tracker.CombatTracker tracker, dev.persona.config.Settings settings) {
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CROSSHAIR, id,
                ${callback} -> renderer.render(new HudCanvas(graphics), Minecraft.getInstance(), tracker,
                        settings, ${partial}));
    }

    public HudCanvas(${gui} graphics) { this.graphics = graphics; }
    public Camera camera(Minecraft mc) { return mc.gameRenderer.${camera}(); }
    public int width() { return graphics.guiWidth(); }
    public int height() { return graphics.guiHeight(); }

    public void draw(Card card, float x, float y, float scale, float age, float alpha) {
        var pose = graphics.pose();
        tint = (Math.round(255*alpha) << 24) | 0xffffff;
        pose.pushMatrix();
        try {
            pose.translate(x,y);
            pose.scale(scale,scale);
            card.draw(this, age);
        } finally {
            pose.popMatrix();
        }
    }

    @Override
    public void sprite(int u, int v, int w, int h, float x, float y, float sx, float sy, float tilt) {
        var pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(x,y);
            pose.rotate(tilt);
            pose.scale(sx,sy);
            graphics.blit(${pipeline}, INK, -w/2, -h/2, u, v, w, h, 2048, 1024, tint);
        } finally {
            pose.popMatrix();
        }
    }
}
