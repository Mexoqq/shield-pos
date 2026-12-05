package dev.shieldpos;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ShieldPosClient implements ClientModInitializer {
    private static boolean openNextTick = false;

    @Override
    public void onInitializeClient() {
        ShieldConfig.load();

        // opening a screen straight from a command gets eaten by the chat screen closing,
        // so open it on the next client tick
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openNextTick) { openNextTick = false; mc.setScreen(new ShieldPosScreen()); }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("shieldpos")
                .executes(c -> { openNextTick = true; return 1; })
                .then(ClientCommandManager.literal("reset").executes(c -> {
                    ShieldConfig.INSTANCE.resetAll(); ShieldConfig.save();
                    c.getSource().sendFeedback(Component.literal("Shield position reset")); return 1; }))));
    }

}
