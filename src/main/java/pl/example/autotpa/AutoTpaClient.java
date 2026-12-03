package pl.example.autotpa;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AutoTpaClient implements ClientModInitializer {

    // Ustawienia (zmieniane komendami w grze)
    private static boolean enabled = true;
    private static boolean whitelistOnly = false;
    private static final Set<String> whitelist = new HashSet<>();

    // Opóźnienie w tickach (20 ticków = 1 s), żeby wyglądało naturalnie / nie spamić
    private static final int DELAY_TICKS = 10;
    private static int pendingTicks = -1;

    // Wzorce wiadomości o prośbie TPA - dopisz własne pod swój serwer!
    private static final Pattern TPA_PATTERN = Pattern.compile(
            "(\\w{3,16})\\s+(?:"
                    + "wants to teleport to you"
                    + "|has requested to teleport to you"
                    + "|requested to teleport to you"
                    + "|has requested that you teleport to (?:them|him|her)"
                    + "|prosi o teleportacj\\w*"
                    + "|chce się do ciebie teleportować"
                    + ")",
            Pattern.CASE_INSENSITIVE);

    @Override
    public void onInitializeClient() {
        TpaSpammer.init();
        TeleportAlert.init();

        // Nasłuch czatu (wiadomości serwera i systemowe)
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) handle(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, ts) -> handle(message.getString()));

        // Wysłanie /tpaccept po krótkim opóźnieniu
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingTicks < 0) return;
            if (pendingTicks-- == 0 && client.player != null) {
                client.player.networkHandler.sendChatCommand("tpaccept");
            }
        });

        // Komendy: /autotpa [toggle|only|add <nick>|remove <nick>|list]
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("autotpa")
                        .executes(ctx -> {
                            enabled = !enabled;
                            say("Auto TPA: " + (enabled ? "WŁĄCZONE" : "WYŁĄCZONE"));
                            return 1;
                        })
                        .then(ClientCommandManager.literal("only").executes(ctx -> {
                            whitelistOnly = !whitelistOnly;
                            say("Tylko whitelist: " + (whitelistOnly ? "TAK" : "NIE"));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("list").executes(ctx -> {
                            say("Whitelist: " + (whitelist.isEmpty() ? "(pusta)" : String.join(", ", whitelist)));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("add")
                                .then(ClientCommandManager.argument("nick", StringArgumentType.word()).executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "nick").toLowerCase(Locale.ROOT);
                                    whitelist.add(n);
                                    say("Dodano: " + n);
                                    return 1;
                                })))
                        .then(ClientCommandManager.literal("remove")
                                .then(ClientCommandManager.argument("nick", StringArgumentType.word()).executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "nick").toLowerCase(Locale.ROOT);
                                    whitelist.remove(n);
                                    say("Usunięto: " + n);
                                    return 1;
                                })))));
    }

    private static void handle(String text) {
        if (!enabled) return;
        Matcher m = TPA_PATTERN.matcher(text);
        if (!m.find()) return;
        String nick = m.group(1).toLowerCase(Locale.ROOT);
        if (whitelistOnly && !whitelist.contains(nick)) return;
        pendingTicks = DELAY_TICKS;
    }

    private static void say(String msg) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(Text.literal("[AutoTPA] " + msg), false);
    }
}
