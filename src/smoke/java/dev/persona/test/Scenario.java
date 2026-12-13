package dev.persona.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Opt-in development client only. Never included in normal builds. */
public final class Scenario implements ClientModInitializer {
    private int tick;
    private boolean started;
    private final String name = "Ink-" + System.currentTimeMillis();

    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::step);
    }

    private void step(Minecraft mc) {
        if (!started && ${screen} instanceof TitleScreen && ${overlay} == null) {
            started = true;
            var config = WorldDataConfiguration.DEFAULT;
            var settings = new LevelSettings(name,GameType.CREATIVE,${settings});
            mc.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(42L,false,false),
                    WorldPresets::${dimensions}, ${screen});
        }
        if (!started || mc.player == null || mc.level == null || !mc.hasSingleplayerServer()) return;
        var connection = mc.player.connection;
        switch (++tick) {
            case 20 -> {
                connection.sendCommand("gamerule minecraft:send_command_feedback false");
                connection.sendCommand("time set noon");
                connection.sendCommand("fill -15 69 -12 15 69 25 minecraft:grass_block");
                connection.sendCommand("tp @s 0.5 70 -1.5 0 6");
            }
            case 36 -> {
                connection.sendCommand("summon cow 2.5 70 4.5 {NoAI:1b,Tags:[a],Rotation:[180f,0f]}");
                connection.sendCommand("summon iron_golem 0.5 70 5.5 {NoAI:1b,Tags:[b],Rotation:[180f,0f]}");
                connection.sendCommand("summon sheep -1.5 70 4.5 {NoAI:1b,Tags:[c],Health:2f,Rotation:[180f,0f]}");
            }
            case 100, 176, 248 -> {
                connection.sendCommand("damage @e[tag=a,limit=1] 3");
                connection.sendCommand("damage @e[tag=b,limit=1] 14");
                connection.sendCommand("effect give @e[tag=c] instant_health 1 0");
            }
            case 113, 189, 261, 343 -> Screenshot.grab(mc.gameDirectory, "scene-"+tick+".png",
                    ${target},1, msg -> System.out.println(msg.getString()));
            case 140 -> {
                connection.sendCommand("fill -4 70 2 4 74 2 stone");
                connection.sendCommand("data merge entity @e[tag=c,limit=1] {Health:2f}");
            }
            case 215 -> {
                connection.sendCommand("fill -4 70 2 4 74 2 oak_leaves[persistent=true]");
                connection.sendCommand("data merge entity @e[tag=c,limit=1] {Health:2f}");
            }
            case 290 -> {
                connection.sendCommand("fill -4 70 2 4 74 2 air");
                connection.sendCommand("summon iron_golem 6.5 70 18.5 {NoAI:1b,Tags:[far]}");
                connection.sendCommand("gamemode survival");
            }
            case 324, 336 -> connection.sendCommand("damage @e[tag=b,limit=1] 5");
            case 331 -> {
                connection.sendCommand("damage @s 4");
                connection.sendCommand("damage @e[tag=far,limit=1] 16");
            }
            case 380 -> mc.stop();
        }
    }
}
