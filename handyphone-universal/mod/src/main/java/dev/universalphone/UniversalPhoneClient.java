package dev.universalphone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.*;

public final class UniversalPhoneClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("phone")
                .executes(ctx -> {
                    var client = net.minecraft.client.MinecraftClient.getInstance();
                    client.send(() -> client.setScreen(new PhoneScreen()));
                    return 1;
                })
                .then(literal("connect")
                    .then(argument("username", net.minecraft.command.argument.StringArgumentType.word())
                        .then(argument("password", net.minecraft.command.argument.StringArgumentType.word())
                            .executes(ctx -> {
                                String user = net.minecraft.command.argument.StringArgumentType.getString(ctx, "username");
                                String pass = net.minecraft.command.argument.StringArgumentType.getString(ctx, "password");
                                PhoneClient.connect(user, pass, msg -> tell(msg));
                                return 1;
                            }))))
                .then(literal("send")
                    .then(argument("recipient", net.minecraft.command.argument.StringArgumentType.word())
                        .then(argument("message", net.minecraft.command.argument.StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String to = net.minecraft.command.argument.StringArgumentType.getString(ctx, "recipient");
                                String body = net.minecraft.command.argument.StringArgumentType.getString(ctx, "message");
                                PhoneClient.sendMessage(to, body, msg -> tell(msg));
                                return 1;
                            }))))
                .then(literal("inbox").executes(ctx -> {
                    PhoneClient.printInbox(msg -> tell(msg));
                    return 1;
                }))
                .then(literal("disconnect").executes(ctx -> {
                    PhoneClient.disconnect();
                    tell("Disconnected from Universal Phone service.");
                    return 1;
                }))
            )
        );
    }

    private static void tell(String message) {
        var client = net.minecraft.client.MinecraftClient.getInstance();
        client.execute(() -> {
            if (client.player != null) client.player.sendMessage(Text.literal("[Phone] " + message), false);
        });
    }
}
