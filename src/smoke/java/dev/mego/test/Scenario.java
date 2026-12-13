package dev.mego.test;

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
        if (Boolean.getBoolean("persona.iconScene")) {
            iconScene(mc, ++tick);
            return;
        }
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

    private void iconScene(Minecraft mc, int frame) {
        var c = mc.player.connection;
        switch (frame) {
            case 18 -> {
                c.sendCommand("gamerule minecraft:send_command_feedback false");
                c.sendCommand("time set noon");
                c.sendCommand("fill -12 69 -10 12 69 20 grass_block");
                c.sendCommand("gamemode spectator");
                c.sendCommand("tp @s 0.5 70 0.85 6 -5");
            }
            case 36 -> {
                c.sendCommand("fill -9 70 8 9 79 8 black_concrete");
                c.sendCommand("fill -9 70 6 -3 76 7 dark_oak_leaves[persistent=true]");
                c.sendCommand("fill 3 70 6 9 76 7 dark_oak_leaves[persistent=true]");
                c.sendCommand("fill 2 70 6 2 76 6 dark_oak_log");
                c.sendCommand("fill -2 70 6 -2 76 6 dark_oak_log");
                c.sendCommand("fill -1 70 7 1 76 7 spruce_leaves[persistent=true]");
                c.sendCommand("setblock 2 70 4 red_mushroom");
                c.sendCommand("setblock -1 70 4 red_mushroom");
                c.sendCommand("summon creeper 0.5 70 3.5 {NoAI:1b,Silent:1b,Tags:[model],Rotation:[167f,0f]}");
            }
            case 49 -> c.sendCommand("attribute @e[tag=model,limit=1] minecraft:max_health base set 1000");
            case 56 -> c.sendCommand("data merge entity @e[tag=model,limit=1] {Health:1000f}");
            case 124 -> c.sendCommand("tp @s 0.5 70 1.25 -6 -5");
            case 157 -> c.sendCommand("tp @s 0.5 70 1.35 9 -5");
            case 192 -> {
                c.sendCommand("tp @s 0.5 70 1.3 -9 -5");
                c.sendCommand("fill -5 70 6 5 77 7 black_concrete");
                for (int i=-3; i<=3; i++) {
                    c.sendCommand("fill "+i+" "+(71+i)+" 6 "+i+" "+(72+i)+" 6 red_concrete");
                    c.sendCommand("setblock "+i+" "+(74+i)+" 6 red_concrete");
                }
            }
            case 227 -> c.sendCommand("tp @s 0.5 70 1.2 12 -5");
            case 262 -> c.sendCommand("tp @s 0.5 70 0.85 -12 -5");
            case 297 -> c.sendCommand("tp @s 0.5 70 1.25 6 -5");
            case 332 -> c.sendCommand("tp @s 0.5 70 1.45 -6 -5");
            case 375 -> mc.stop();
        }
        if (frame < 100 || frame > 355) return;
        int age = (frame-100)%35;
        if (age == 0) c.sendCommand("damage @e[tag=model,limit=1] 99");
        if (age >= 10 && age <= 18)
            Screenshot.grab(mc.gameDirectory, "close-"+frame+".png",
                    ${target},1,msg -> System.out.println(msg.getString()));
    }
}
