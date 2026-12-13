package dev.persona.config;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;
import java.nio.file.Files;

public record Settings(boolean showSelf, boolean showHealing, boolean showPlayers,
                       boolean showMobs, float criticalHp, int range, float scale) {
    public static Settings load() {
        var file = FabricLoader.getInstance().getConfigDir().resolve("persona_damage_indicator.json");
        var defaults = new Settings(true, true, true, true, 8, 40, 1);
        var gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, gson.toJson(defaults));
                return defaults;
            }
            var data = gson.toJsonTree(defaults).getAsJsonObject();
            var edits = com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            edits.entrySet().forEach(e -> data.add(e.getKey(), e.getValue()));
            Settings s = gson.fromJson(data, Settings.class);
            if (!Float.isFinite(s.scale) || !Float.isFinite(s.criticalHp)) return defaults;
            return new Settings(s.showSelf, s.showHealing, s.showPlayers, s.showMobs,
                    Math.clamp(s.criticalHp, 0.1f, 1000000f), Math.clamp(s.range, 4, 96),
                    Math.clamp(s.scale, 0.5f, 2f));
        } catch (Exception e) {
            LoggerFactory.getLogger("persona_damage_indicator").warn("Using defaults, could not read {}", file, e);
            return defaults;
        }
    }
}
