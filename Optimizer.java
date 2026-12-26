package dev.optimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public class Optimizer implements ClientModInitializer {
    public static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("optimizer").executes(context -> {
                enabled = !enabled;
                context.getSource().sendFeedback(Component.literal("Crystal Optimizer: " + (enabled ? "ON" : "OFF")));
                return 1;
            })));
    }
}
