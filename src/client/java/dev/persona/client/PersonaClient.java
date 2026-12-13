package dev.persona.client;

import dev.persona.config.Settings;
import dev.persona.render.HudCanvas;
import dev.persona.render.IndicatorRenderer;
import dev.persona.tracker.CombatTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resources.Identifier;

public final class PersonaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var settings = Settings.load();
        var tracker = new CombatTracker();
        var renderer = new IndicatorRenderer();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tracker.tick(mc, settings));
        var id = Identifier.fromNamespaceAndPath("persona_damage_indicator","numbers");
        HudCanvas.register(id, renderer, tracker, settings);
    }
}
